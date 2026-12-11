package xox.labvorty.figura_unlimited.platform.neoforge;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ServerConfigImpl {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.IntValue MAX_AVATAR_SIZE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("assets");

        MAX_AVATAR_SIZE = builder
                .comment(
                        "Maximum compressed avatar size in bytes."
                )
                .defineInRange(
                        "maxAvatarSize",
                        1024 * 1024,
                        1,
                        Integer.MAX_VALUE
                );

        builder.pop();

        SPEC = builder.build();
    }

    public static int getMaxAvatarSize() {
        return Math.min(MAX_AVATAR_SIZE.get(), xox.labvorty.figura_unlimited.FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE);
    }
}