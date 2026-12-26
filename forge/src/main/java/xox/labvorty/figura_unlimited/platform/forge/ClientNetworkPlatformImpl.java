package xox.labvorty.figura_unlimited.platform.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.data.network.PacketPayload;
import xox.labvorty.figura_unlimited.forge.data.network.ForgeNetwork;

public final class ClientNetworkPlatformImpl {
    public static void sendToServer(PacketPayload payload) {
        ForgeNetwork.CHANNEL.sendToServer(payload);
    }

    public static boolean canSend(ResourceLocation type) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();

        return connection != null && ForgeNetwork.CHANNEL.isRemotePresent(connection.getConnection());
    }
}
