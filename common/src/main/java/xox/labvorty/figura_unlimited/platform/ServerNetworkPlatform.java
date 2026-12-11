package xox.labvorty.figura_unlimited.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class ServerNetworkPlatform {
    @ExpectPlatform
    public static void sendToPlayer(
            ServerPlayer player,
            CustomPacketPayload payload
    ) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean canSend(
            ServerPlayer player,
            CustomPacketPayload.Type<?> type
    ) {
        throw new AssertionError();
    }
}