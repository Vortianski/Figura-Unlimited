package xox.labvorty.figura_unlimited.platform.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ServerConfigImpl {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("figura_unlimited-server.json");
    private static Config config = new Config();

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                Config loaded = GSON.fromJson(
                        Files.readString(PATH),
                        Config.class
                );

                if (loaded != null && loaded.maxAvatarSize > 0) {
                    config = loaded;
                }
            } else {
                save();
            }
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.error(
                    "Failed to load server configuration", e
            );
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(config));
        } catch (IOException e) {
            FiguraUnlimitedMod.LOGGER.error(
                    "Failed to save server configuration", e
            );
        }
    }

    public static int getMaxAvatarSize() {
        return Math.min(config.maxAvatarSize, FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE);
    }

    private static final class Config {
        private int maxAvatarSize = 1024 * 1024;
    }
}