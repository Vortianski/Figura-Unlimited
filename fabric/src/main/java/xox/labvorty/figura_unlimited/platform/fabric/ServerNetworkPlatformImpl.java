package xox.labvorty.figura_unlimited.platform.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class ServerNetworkPlatformImpl {
    public static void sendToPlayer(
            ServerPlayer player,
            CustomPacketPayload payload
    ) {
        ServerPlayNetworking.send(player, payload);
    }

    public static boolean canSend(
            ServerPlayer player,
            CustomPacketPayload.Type<?> type
    ) {
        return player.connection != null && ServerPlayNetworking.canSend(player, type);
    }
}