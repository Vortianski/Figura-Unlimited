package xox.labvorty.figura_unlimited.platform.neoforge;

import net.minecraft.nbt.CompoundTag;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import xox.labvorty.figura_unlimited.neoforge.mixin_helpers.AvatarAccessor;

import java.util.UUID;

public final class FiguraPlatformImpl {
    public static CompoundTag getLocalAvatar() {
        Avatar avatar = AvatarManager.getLoadedAvatar(
                FiguraMod.getLocalPlayerUUID()
        );

        if (avatar == null || avatar.nbt == null)
            return null;

        return avatar.nbt.copy();
    }

    public static void loadAvatar(UUID owner, CompoundTag nbt) {
        AvatarManager.setAvatar(owner, nbt);
    }

    public static void removeAvatar(UUID owner) {
        AvatarManager.clearAvatars(owner);
    }

    public static void setUploaded(boolean uploaded) {
        AvatarManager.localUploaded = uploaded;
    }

    public static void runPing(UUID owner, int id, byte[] data) {
        Avatar avatar = AvatarManager.getLoadedAvatar(owner);

        if (avatar != null) {
            avatar.runPing(id, data);
        }
    }

    public static long getProfiler(UUID owner) {
        Avatar avatar = AvatarManager.getAvatarForPlayer(owner);

        if (avatar == null) return 0;
        return ((AvatarAccessor)avatar).figura_unlimited$grabNanos();
    }
}