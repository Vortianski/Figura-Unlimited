package xox.labvorty.figura_unlimited.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public final class FiguraPlatform {
    @ExpectPlatform
    public static CompoundTag getLocalAvatar() {
        throw  new AssertionError();
    }

    @ExpectPlatform
    public static void loadAvatar(UUID uuid, CompoundTag compoundTag) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void removeAvatar(UUID uuid) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void setUploaded(boolean uploaded) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void runPing(UUID owner, int id, byte[] data) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static long getProfiler(UUID owner) {
        throw new AssertionError();
    }
}
