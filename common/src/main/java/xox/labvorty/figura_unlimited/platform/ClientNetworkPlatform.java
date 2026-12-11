package xox.labvorty.figura_unlimited.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientNetworkPlatform {
    @ExpectPlatform
    public static void sendToServer(CustomPacketPayload payload) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean canSend(CustomPacketPayload.Type<?> type) {
        throw new AssertionError();
    }
}
