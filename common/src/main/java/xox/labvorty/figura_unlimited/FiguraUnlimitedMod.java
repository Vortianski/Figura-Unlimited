package xox.labvorty.figura_unlimited;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public final class FiguraUnlimitedMod {
    public static final String MOD_ID = "figura_unlimited";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final int VERSION = 1;
    public static final long MAX_NBT_SIZE = 32L * 1024 * 1024;
    public static final int MAX_CHUNK_SIZE = 24_000;
    public static final long UPLOAD_TIMEOUT = 30_000L;
    public static final long UPLOAD_COOLDOWN = 3_000L;
    public static final long MAX_PENDING_UPLOAD_BYTES = 64L * 1024 * 1024;
    public static final long DOWNLOAD_TIMEOUT = 30_000L;
    public static final int MAX_DOWNLOAD_SIZE = 32 * 1024 * 1024;
    public static final long MAX_PENDING_DOWNLOAD_BYTES = 64L * 1024 * 1024;
    public static final int MAX_PENDING_DOWNLOADS = 64;

    public static void init() {

    }
}
