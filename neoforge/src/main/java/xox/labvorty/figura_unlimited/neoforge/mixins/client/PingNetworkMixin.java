package xox.labvorty.figura_unlimited.neoforge.mixins.client;

import org.figuramc.figura.backend2.NetworkStuff;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.figura_unlimited.neoforge.client.ClientPingSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;

@Mixin(value = NetworkStuff.class, remap = false)
public abstract class PingNetworkMixin {
    @Inject(method = "sendPing", at = @At("HEAD"), cancellable = true)
    private static void figura_unlimited$sendPing(int id, boolean sync, byte[] data, CallbackInfo ci) {
        if (!ClientConnection.isActive()) return;

        ci.cancel();
        ClientPingSync.send(id, sync, data);
    }
}
