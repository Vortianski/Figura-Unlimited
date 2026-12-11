package xox.labvorty.figura_unlimited.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;

public final class ServerConfig {
    @ExpectPlatform
    public static int getMaxAvatarSize() {
        throw new AssertionError();
    }
}
