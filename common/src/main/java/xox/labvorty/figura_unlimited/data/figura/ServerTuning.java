package xox.labvorty.figura_unlimited.data.figura;

import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

public record ServerTuning(
        long storageBytes,
        long pendingUploadBytes,
        long queuedDownloadBytes,
        int queuedTransfers,
        int chunksPerTick,
        int pingRate,
        int pingBurst,
        int pingDeliveriesPerSecond,
        int uploadCooldownMs
) {
    private static final long MIB = 1024L * 1024;
    public static final int MAX_COOLDOWN_MS = 60_000;
    public static final ServerTuning DEFAULT = new ServerTuning(256*MIB,64*MIB,64*MIB,64,32,32,64,4096,(int) FiguraUnlimitedMod.UPLOAD_COOLDOWN);

    public static ServerTuning load(Path world) {
        Path file = world.resolve("figura_unlimited").resolve("limits.properties");
        Properties p = new Properties();
        try {
            Files.createDirectories(file.getParent());
            if (Files.exists(file)) {
                try (BufferedReader in = Files.newBufferedReader(file)) {
                    p.load(in);
                }
            } else {
                p.setProperty("storageMiB", "256");
                p.setProperty("pendingUploadMiB", "64");
                p.setProperty("queuedDownloadMiB", "64");
                p.setProperty("queuedTransfers", "64");
                p.setProperty("downloadChunksPerTick", "32");
                p.setProperty("pingRate", "32");
                p.setProperty("pingBurst", "64");
                p.setProperty("pingDeliveriesPerSecond", "4096");
                p.setProperty("uploadCooldownMs", String.valueOf(DEFAULT.uploadCooldownMs()));
                try (BufferedWriter out = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW)) {
                    p.store(out, "Figura Unlimited server limits. Restart server after editing.");
                }
            }

            return new ServerTuning(
                    value(p,"storageMiB",256,1,16384)*MIB,
                    value(p,"pendingUploadMiB",64,32,256)*MIB,
                    value(p,"queuedDownloadMiB",64,32,256)*MIB,
                    value(p,"queuedTransfers",64,1,256),
                    value(p,"downloadChunksPerTick",32,4,128),
                    value(p,"pingRate",32,1,256),
                    value(p,"pingBurst",64,1,512),
                    value(p,"pingDeliveriesPerSecond",4096,1,32768),
                    value(p,"uploadCooldownMs",DEFAULT.uploadCooldownMs(),0,MAX_COOLDOWN_MS)
            );
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.warn("Could not load Figura Unlimited limits; using defaults", e);
            return DEFAULT;
        }
    }
    private static int value(Properties p, String key, int fallback, int min, int max) {
        String raw = p.getProperty(key);
        if (raw == null) return fallback;
        try {
            int n = Integer.parseInt(raw.trim());
            if (n >= min && n <= max) return n;
        } catch (NumberFormatException ignored) {

        }

        FiguraUnlimitedMod.LOGGER.warn("Invalid {} (expected {}..{}); using {}", key,min,max,fallback);

        return fallback;
    }
}
