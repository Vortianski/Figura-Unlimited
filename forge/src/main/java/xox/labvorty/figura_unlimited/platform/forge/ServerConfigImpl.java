package xox.labvorty.figura_unlimited.platform.forge;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServerConfigImpl {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.IntValue MAX_AVATAR_SIZE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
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