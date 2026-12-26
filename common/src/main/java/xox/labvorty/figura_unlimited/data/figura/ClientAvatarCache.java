package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Properties;
import java.util.concurrent.*;

public final class ClientAvatarCache {
    private static final long MIB = 1024L * 1024;
    private static final int DEFAULT_CACHE_MIB = 256;
    private static volatile Settings settings;
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(
            1,
            1,
            30,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(4),
            task -> {
                Thread t = new Thread(task, "Figura Unlimited cache");
                t.setDaemon(true);
                return t;
            }
    );

    static {
        WORKER.allowCoreThreadTimeOut(true);
    }

    public static synchronized void configure(Path gameDirectory) {
        Path directory = gameDirectory
                .toAbsolutePath()
                .normalize()
                .resolve("figura_unlimited")
                .resolve("cache");
        Settings previous = settings;
        if (previous != null && directory.equals(previous.directory())) return;
        settings = new Settings(directory, -1);
        submit(() -> {
            configured();
            return null;
        });
    }

    private static Settings configured() {
        for (;;) {
            Settings current = settings;
            if (current == null || current.budget() >= 0) return current;
            long budget = loadBudget(current.directory().getParent());
            Settings loaded = new Settings(current.directory(), budget);
            synchronized (ClientAvatarCache.class) {
                if (settings != current) continue;
                settings = loaded;
            }
            try {
                if (Files.isDirectory(loaded.directory())) trim(loaded.directory(), budget);
            } catch (IOException e) {
                FiguraUnlimitedMod.LOGGER.debug("Could not trim avatar cache", e);
            }

            return loaded;
        }
    }

    private static long loadBudget(Path root) {
        Path file = root.resolve("client.properties");
        Properties properties = new Properties();
        try {
            Files.createDirectories(root);
            if (Files.exists(file)) {
                try (BufferedReader in = Files.newBufferedReader(file)) {
                    properties.load(in);
                }
            } else {
                properties.setProperty("cacheMiB", String.valueOf(DEFAULT_CACHE_MIB));
                try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW)) {
                    properties.store(
                            writer,
                            "Figura Unlimited client cache. Restart Minecraft after editing. 0 disables the cache."
                    );
                }
            }

            int mib = Integer.parseInt(properties.getProperty("cacheMiB", String.valueOf(DEFAULT_CACHE_MIB)).trim());
            if (mib >= 0 && mib <= 16_384) return mib * MIB;
            FiguraUnlimitedMod.LOGGER.warn("Invalid cacheMiB; using {}", DEFAULT_CACHE_MIB);
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.warn("Could not load client cache settings", e);
        }

        return DEFAULT_CACHE_MIB * MIB;
    }

    static <T> Future<T> submit(Callable<T> work) {
        try {
            return WORKER.submit(work);
        } catch (RejectedExecutionException e) {
            return null;
        }
    }

    static void purge() {
        WORKER.purge();
    }

    static boolean validHash(String hash) {
        return hash != null && hash.matches("[0-9a-f]{64}");
    }

    static CompoundTag read(String hash) {
        Settings config = configured();
        if (config == null || config.budget() == 0 || !validHash(hash)) return null;
        Path dir = config.directory();
        Path file = dir.resolve(hash + ".nbt");
        try {
            if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > config.budget()) return null;
            byte[] data;
            try (InputStream in = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
                data = in.readNBytes(FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE + 1);
            }

            CompoundTag tag = decode(hash, data);
            try {
                Files.setLastModifiedTime(file, FileTime.fromMillis(System.currentTimeMillis()));
            } catch (IOException ignored) {

            }

            return tag;
        } catch (Exception e) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {

            }

            FiguraUnlimitedMod.LOGGER.debug("Ignoring invalid cached avatar {}", hash, e);

            return null;
        }
    }

    static CompoundTag decode(String hash, byte[] data) throws Exception {
        if (!validHash(hash)
                || data.length == 0
                || data.length > FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE
                || !hash.equals(AvatarHash.calculate(data))
        ) throw new IOException("Invalid avatar hash or size");

        return AvatarCompression.decompress(data);
    }

    static void store(String hash, byte[] verifiedData) {
        Settings config = configured();
        if (config == null
                || config.budget() == 0
                || !validHash(hash)
                || verifiedData.length > config.budget()
        ) return;
        Path dir = config.directory();
        Path temp = null;
        try {
            Files.createDirectories(dir);
            temp = Files.createTempFile(dir, "avatar-", ".tmp");
            Files.write(temp, verifiedData);
            Path target = dir.resolve(hash + ".nbt");
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }

            trim(dir, config.budget());
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.debug("Could not cache avatar {}", hash, e);
        }

        finally {
            if (temp != null) try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {

            }
        }
    }

    private static void trim(Path dir, long budget) throws IOException {
        record Entry(Path path, long size, long modified) {}
        var entries = new ArrayList<Entry>();
        long total = 0;
        try (var files = Files.newDirectoryStream(dir, "*.nbt")) {
            for (Path file : files) {
                String name = file.getFileName().toString();
                if (!validHash(name.substring(0, name.length() - 4)) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) continue;
                long size = Files.size(file);
                total += size;
                entries.add(new Entry(file, size, Files.getLastModifiedTime(file, LinkOption.NOFOLLOW_LINKS).toMillis()));
            }
        }
        entries.sort(Comparator.comparingLong(Entry::modified));
        for (Entry entry : entries) {
            if (total <= budget) break;
            if (Files.deleteIfExists(entry.path())) total -= entry.size();
        }
    }

    private record Settings(Path directory, long budget) {}
}
