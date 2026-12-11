package xox.labvorty.figura_unlimited.platform.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientNetworkPlatformImpl {
    public static void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    public static boolean canSend(CustomPacketPayload.Type<?> type) {
        return Minecraft.getInstance().getConnection() != null && ClientPlayNetworking.canSend(type);
    }
}