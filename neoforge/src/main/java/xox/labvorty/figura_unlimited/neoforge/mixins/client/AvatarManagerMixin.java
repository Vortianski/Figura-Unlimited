package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import net.minecraft.client.Minecraft;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.figura_unlimited.neoforge.client.ServerAvatarClient;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;

import java.nio.file.Path;
import java.util.UUID;

@Mixin(value = AvatarManager.class, remap = false)
public abstract class AvatarManagerMixin {
    @Inject(method = "getAvatarForPlayer", at = @At("HEAD"), cancellable = true)
    private static void figura_unlimited$getAvatarForPlayer(UUID owner, CallbackInfoReturnable<Avatar> cir) {
        if (!ClientConnection.isActive()) return;
        if (AvatarManager.panic || Minecraft.getInstance().level == null) {
            cir.setReturnValue(null);
            return;
        }

        ServerAvatarClient.requestAvatar(owner);
        cir.setReturnValue(AvatarManager.getLoadedAvatar(owner));
    }

    @Inject(method = "loadLocalAvatar", at = @At("TAIL"))
    private static void figura_unlimited$localSelection(Path path, CallbackInfo ci) {
        ServerAvatarClient.onLocalSelection(path != null);
    }

    @Inject(method = "clearAllAvatars", at = @At("TAIL"))
    private static void figura_unlimited$clearAll(CallbackInfo ci) {
        ServerAvatarClient.reset();
    }
}
