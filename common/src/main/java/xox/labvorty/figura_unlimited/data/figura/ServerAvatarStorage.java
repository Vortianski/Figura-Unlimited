package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

public final class ServerAvatarStorage {
    private static final String ROOT_FOLDER = FiguraUnlimitedMod.MOD_ID;
    private static final String AVATARS_FOLDER = "avatars";
    private static final String PLAYERS_FOLDER = "players";
    private long maxStorageBytes = ServerTuning.DEFAULT.storageBytes();
    private final Map<UUID, PlayerAvatarRef> players = new HashMap<>();
    private final Map<String, Integer> references = new HashMap<>();
    private Path rootDir;
    private Path avatarsDir;
    private Path playersDir;
    private long storedBytes;
    private boolean initialized;
    private volatile Index index = new Index(false, Map.of(), 0);

    public void setStorageBudget(long bytes) {
        maxStorageBytes = bytes;
    }

    private void publish() {
        Map<String, Long> sizes = new HashMap<>();
        Map<UUID, Entry> entries = new HashMap<>();
        players.forEach((owner, ref) -> entries.put(owner, new Entry(ref.hash(), sizes.computeIfAbsent(ref.hash(), hash -> getFileSizeSafe(getAvatarPath(hash))))));
        index = new Index(initialized, Map.copyOf(entries), storedBytes);
    }

    Entry getEntry(UUID owner) {
        return index.entries().get(owner);
    }

    public void initialize(MinecraftServer server) {
        clear();

        rootDir = server
                .getWorldPath(LevelResource.ROOT)
                .resolve(ROOT_FOLDER);
        avatarsDir = rootDir.resolve(AVATARS_FOLDER);
        playersDir = rootDir.resolve(PLAYERS_FOLDER);

        try {
            Files.createDirectories(avatarsDir);
            Files.createDirectories(playersDir);

            loadPlayerMetadata();
            cleanupOrphanAvatarFiles();
            storedBytes = calculateStoredBytes();

            initialized = true;
            publish();

            FiguraUnlimitedMod.LOGGER.info(
                    "Initialized avatar storage: {} players, {} bytes",
                    players.size(),
                    storedBytes
            );
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.error(
                    "Failed to initialize avatar storage",
                    e
            );

            clear();
        }
    }

    public boolean isInitialized() {
        return index.ready();
    }

    public boolean put(AvatarData avatar) {
        if (!initialized) return false;
        if (avatar == null || avatar.data() == null) return false;
        UUID owner = avatar.owner();
        String newHash = avatar.hash();

        if (!isValidHash(newHash)) return false;

        Path newAvatarPath = getAvatarPath(newHash);

        PlayerAvatarRef previous = players.get(owner);
        String oldHash = previous == null ? null : previous.hash();

        try {
            long projectedBytes = storedBytes;

            if (!Files.exists(newAvatarPath)) {
                projectedBytes += avatar.size();
            }

            if (oldHash != null && !oldHash.equals(newHash)) {
                int refCount = references.getOrDefault(oldHash, 0);

                if (refCount <= 1) {
                    projectedBytes -= getFileSizeSafe(
                            getAvatarPath(oldHash)
                    );
                }
            }

            if (projectedBytes > maxStorageBytes) {
                return false;
            }

            if (!Files.exists(newAvatarPath)) {
                writeAvatarFile(newHash, avatar.data());
            }

            writePlayerMetadata(owner, newHash);

            if (oldHash != null && !oldHash.equals(newHash)) {
                decrementReference(oldHash);
            }

            players.put(owner, new PlayerAvatarRef(newHash));

            if (!newHash.equals(oldHash)) {
                incrementReference(newHash);
            }

            if (oldHash != null && !oldHash.equals(newHash)) {
                deleteAvatarIfUnreferenced(oldHash);
            }

            storedBytes = calculateStoredBytes();
            publish();

            return true;

        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.error(
                    "Failed to store avatar for {}",
                    owner,
                    e
            );

            return false;
        }
    }

    public AvatarData get(UUID owner) {
        return get(owner, getHash(owner), FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE);
    }

    public AvatarData get(UUID owner, String expectedHash, int limit) {
        if (!initialized) return null;
        PlayerAvatarRef ref = players.get(owner);

        if (ref == null || !ref.hash().equals(expectedHash) || limit <= 0) return null;

        try {
            Path avatarPath = getAvatarPath(ref.hash());

            if (!Files.exists(avatarPath)) {
                FiguraUnlimitedMod.LOGGER.warn(
                        "Missing avatar file for player {}: {}",
                        owner,
                        ref.hash()
                );

                remove(owner);

                return null;
            }

            try (InputStream input = Files.newInputStream(avatarPath)) {
                byte[] data = input.readNBytes(
                        Math.min(limit, FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE) + 1
                );

                if (data.length == 0
                        || data.length > limit || data.length > FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE
                        || !ref.hash().equals(AvatarHash.calculate(data))) {
                    return null;
                }

                return new AvatarData(owner, ref.hash(), data);
            }

        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.error(
                    "Failed to read avatar for {}",
                    owner,
                    e
            );

            return null;
        }
    }

    public String getHash(UUID owner) {
        Entry entry = index.entries().get(owner);
        return entry == null ? null : entry.hash();
    }

    public boolean contains(UUID owner) {
        return index.entries().containsKey(owner);
    }

    public boolean remove(UUID owner) {
        if (!initialized) return false;
        PlayerAvatarRef removed = players.get(owner);
        if (removed == null) return true;
        try {
            Files.deleteIfExists(getPlayerMetadataPath(owner));
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.error("Failed to delete player metadata for {}", owner, e);
            return false;
        }

        players.remove(owner);
        decrementReference(removed.hash());
        deleteAvatarIfUnreferenced(removed.hash());
        storedBytes = calculateStoredBytes();
        publish();

        return true;
    }

    public long getStoredBytes() {
        return index.bytes();
    }

    public int size() {
        return index.entries().size();
    }

    public void clear() {
        players.clear();
        references.clear();

        rootDir = null;
        avatarsDir = null;
        playersDir = null;

        storedBytes = 0L;
        initialized = false;
        index = new Index(false, Map.of(), 0);
    }

    private void loadPlayerMetadata() throws Exception {
        players.clear();
        references.clear();

        if (!Files.exists(playersDir)) return;

        try (Stream<Path> stream = Files.list(playersDir)) {
            for (Path path : stream.toList()) {
                String fileName = path.getFileName().toString();

                if (!fileName.endsWith(".dat")) continue;
                UUID owner;

                try {
                    owner = UUID.fromString(
                            fileName.substring(
                                    0,
                                    fileName.length() - 4
                            )
                    );
                } catch (Exception e) {
                    FiguraUnlimitedMod.LOGGER.warn(
                            "Skipping invalid player metadata file: {}",
                            fileName
                    );

                    continue;
                }

                CompoundTag tag = readTag(path);

                if (tag == null) continue;
                String hash = tag.getString("Hash");

                if (!isValidHash(hash)) {
                    FiguraUnlimitedMod.LOGGER.warn(
                            "Skipping invalid avatar hash for player {}",
                            owner
                    );

                    Files.deleteIfExists(path);

                    continue;
                }

                Path avatarPath = getAvatarPath(hash);

                if (!Files.exists(avatarPath)) {
                    FiguraUnlimitedMod.LOGGER.warn(
                            "Missing avatar file {} referenced by {}",
                            hash,
                            owner
                    );

                    Files.deleteIfExists(path);

                    continue;
                }

                players.put(owner, new PlayerAvatarRef(hash));
                incrementReference(hash);
            }
        }
    }

    private void cleanupOrphanAvatarFiles() throws Exception {
        if (!Files.exists(avatarsDir)) return;

        try (Stream<Path> stream = Files.list(avatarsDir)) {
            for (Path path : stream.toList()) {
                String fileName = path.getFileName().toString();

                if (!fileName.endsWith(".nbt")) continue;
                String hash = fileName.substring(
                        0,
                        fileName.length() - 4
                );

                if (!isValidHash(hash)) {
                    Files.deleteIfExists(path);
                    continue;
                }

                if (!references.containsKey(hash)) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private long calculateStoredBytes() {
        long total = 0L;

        for (String hash : references.keySet()) {
            total += getFileSizeSafe(getAvatarPath(hash));
        }

        return total;
    }

    private void writeAvatarFile(String hash, byte[] data) throws Exception {
        Path target = getAvatarPath(hash);
        Path temp = target.resolveSibling(hash + ".tmp");

        Files.write(temp, data);

        try {
            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (Exception ignored) {
            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private void writePlayerMetadata(UUID owner, String hash) throws Exception {
        CompoundTag tag = new CompoundTag();
        tag.putString("Hash", hash);

        Path target = getPlayerMetadataPath(owner);
        Path temp = target.resolveSibling(owner + ".tmp");

        try (OutputStream output = Files.newOutputStream(temp)) {
            NbtIo.writeCompressed(tag, output);
        }

        try {
            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
            );
        } catch (Exception ignored) {
            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private CompoundTag readTag(Path path) {
        try (InputStream input = Files.newInputStream(path)) {
            return NbtIo.readCompressed(
                    input,
                    NbtAccounter.create(64 * 1024L)
            );
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.warn(
                    "Failed to read metadata file {}",
                    path.getFileName(),
                    e
            );

            return null;
        }
    }

    private void incrementReference(String hash) {
        references.merge(hash, 1, Integer::sum);
    }

    private void decrementReference(String hash) {
        Integer current = references.get(hash);

        if (current == null) return;

        if (current <= 1) {
            references.remove(hash);
        } else {
            references.put(hash, current - 1);
        }
    }

    private void deleteAvatarIfUnreferenced(String hash) {
        if (references.containsKey(hash)) return;

        try {
            Files.deleteIfExists(getAvatarPath(hash));
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.warn(
                    "Failed to delete orphaned avatar {}",
                    hash,
                    e
            );
        }
    }

    private Path getAvatarPath(String hash) {
        return avatarsDir.resolve(hash + ".nbt");
    }

    private Path getPlayerMetadataPath(UUID owner) {
        return playersDir.resolve(owner + ".dat");
    }

    private long getFileSizeSafe(Path path) {
        try {
            return Files.exists(path) ? Files.size(path) : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    private boolean isValidHash(String hash) {
        if (hash == null || hash.length() != 64) return false;

        for (int i = 0; i < hash.length(); i++) {
            char c = hash.charAt(i);

            boolean digit = c >= '0' && c <= '9';
            boolean lower = c >= 'a' && c <= 'f';

            if (!digit && !lower) return false;
        }

        return true;
    }

    private record PlayerAvatarRef(String hash) {}
    record Entry(String hash, long size) {}
    private record Index(boolean ready, Map<UUID, Entry> entries, long bytes) {}
}
