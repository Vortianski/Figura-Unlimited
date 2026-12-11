package xox.labvorty.figura_unlimited.platform.neoforge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ServerNetworkPlatformImpl {
    public static void sendToPlayer(
            ServerPlayer player,
            CustomPacketPayload payload
    ) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static boolean canSend(
            ServerPlayer player,
            CustomPacketPayload.Type<?> type
    ) {
        return player.connection != null && player.connection.hasChannel(type);
    }
}