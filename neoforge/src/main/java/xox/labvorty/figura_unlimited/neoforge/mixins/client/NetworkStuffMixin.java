package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.backend2.NetworkStuff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;

@Mixin(value = NetworkStuff.class, remap = false)
public abstract class NetworkStuffMixin {
    @Inject(
            method = "uploadAvatar",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void figura_unlimited$uploadAvatar(
            Avatar avatar,
            CallbackInfo ci
    ) {
        if (!ClientConnection.isActive()) return;

        ci.cancel();

        if (avatar == null || avatar.nbt == null) return;

        ClientAvatarSync.uploadAvatar(avatar.nbt);
    }

    @Inject(
            method = "canUpload",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void figura_unlimited$canUpload(
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ClientConnection.isActive()) return;

        cir.setReturnValue(ClientAvatarSync.canUpload() && !ClientAvatarSync.isUploading());
    }

    @Inject(
            method = "getSizeLimit",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void figura_unlimited$getSizeLimit(
            CallbackInfoReturnable<Integer> cir
    ) {
        if (!ClientConnection.isActive()) return;

        cir.setReturnValue(ClientConnection.getMaxAvatarSize());
    }
}