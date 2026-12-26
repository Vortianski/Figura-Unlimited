package xox.labvorty.figura_unlimited.platform.forge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import xox.labvorty.figura_unlimited.data.network.PacketPayload;
import xox.labvorty.figura_unlimited.forge.data.network.ForgeNetwork;

public final class ServerNetworkPlatformImpl {
    public static void sendToPlayer(ServerPlayer player, PacketPayload payload) {
        ForgeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    public static boolean canSend(ServerPlayer player, ResourceLocation type) {
        return player.connection != null && ForgeNetwork.CHANNEL.isRemotePresent(player.connection.connection);
    }
}
