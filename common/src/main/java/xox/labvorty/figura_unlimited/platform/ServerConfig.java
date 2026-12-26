package xox.labvorty.figura_unlimited.platform;

import java.util.Objects;
import java.util.function.IntSupplier;

public final class ServerConfig {
    private static volatile IntSupplier maxAvatarSize;

    public static void register(IntSupplier getter) {
        maxAvatarSize = Objects.requireNonNull(getter);
    }

    public static int getMaxAvatarSize() {
        return Objects.requireNonNull(maxAvatarSize, "Server config platform is not registered").getAsInt();
    }
}
