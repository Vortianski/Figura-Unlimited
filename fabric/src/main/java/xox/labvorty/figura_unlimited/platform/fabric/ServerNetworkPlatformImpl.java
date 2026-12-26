package xox.labvorty.figura_unlimited.platform.fabric;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.data.network.PacketPayload;

public final class ServerNetworkPlatformImpl {
    public static void sendToPlayer(
            ServerPlayer player,
            PacketPayload payload
    ) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.encode(buf);
        ServerPlayNetworking.send(player, payload.type(), buf);
    }

    public static boolean canSend(
            ServerPlayer player,
            ResourceLocation type
    ) {
        return player.connection != null && ServerPlayNetworking.canSend(player, type);
    }
}