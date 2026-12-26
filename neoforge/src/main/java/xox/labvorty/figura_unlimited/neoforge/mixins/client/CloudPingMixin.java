package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import org.figuramc.figura.backend2.websocket.S2CMessageHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;

import java.nio.ByteBuffer;

@Mixin(value = S2CMessageHandler.class, remap = false)
public abstract class CloudPingMixin {
    @Inject(method = "ping", at = @At("HEAD"), cancellable = true)
    private static void figura_unlimited$ignoreCloudPing(ByteBuffer bytes, CallbackInfo ci) {
        if (ClientConnection.isActive()) ci.cancel();
    }
}
