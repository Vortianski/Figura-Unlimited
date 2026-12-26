package xox.labvorty.figura_unlimited.platform.fabric;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.data.network.PacketPayload;

public final class ClientNetworkPlatformImpl {
    public static void sendToServer(PacketPayload payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.encode(buf);
        ClientPlayNetworking.send(payload.type(), buf);
    }

    public static boolean canSend(ResourceLocation type) {
        return Minecraft.getInstance().getConnection() != null && ClientPlayNetworking.canSend(type);
    }
}