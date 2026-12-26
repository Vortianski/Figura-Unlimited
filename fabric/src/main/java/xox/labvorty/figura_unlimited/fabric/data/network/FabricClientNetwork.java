package xox.labvorty.figura_unlimited.fabric.data.network;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDeletion;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDownload;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.data.network.*;
import xox.labvorty.figura_unlimited.fabric.client.ClientPingSync;
import xox.labvorty.figura_unlimited.fabric.client.ServerAvatarClient;

import java.util.function.Consumer;
import java.util.function.Function;

public final class FabricClientNetwork {
    public static void init() {
        registerReceivers();
        registerEvents();
    }

    private static void registerReceivers() {
        register(AvatarPingPayload.TYPE, AvatarPingPayload::decode, ClientPingSync::receive);
        register(ServerHelloPayload.TYPE, ServerHelloPayload::decode, ClientConnection::onHello);
        register(AvatarUploadResultPayload.TYPE, AvatarUploadResultPayload::decode, ClientAvatarSync::onUploadResult);
        register(AvatarDownloadStartPayload.TYPE, AvatarDownloadStartPayload::decode, ClientAvatarDownload::onStart);
        register(AvatarDownloadChunkPayload.TYPE, AvatarDownloadChunkPayload::decode, ClientAvatarDownload::onChunk);
        register(AvatarDownloadEndPayload.TYPE, AvatarDownloadEndPayload::decode, ClientAvatarDownload::onEnd);
        register(AvatarUpdatePayload.TYPE, AvatarUpdatePayload::decode, ServerAvatarClient::onUpdate);
        register(AvatarDeleteResultPayload.TYPE, AvatarDeleteResultPayload::decode, ClientAvatarDeletion::onResult);
    }

    private static <T extends PacketPayload> void register(
            ResourceLocation id,
            Function<FriendlyByteBuf, T> decoder,
            Consumer<T> handler
    ) {
        ClientPlayNetworking.registerGlobalReceiver(id, (client, listener, buf, responseSender) -> {
            T payload = decoder.apply(buf);
            client.execute(() -> handler.accept(payload));
        });
    }

    private static void registerEvents() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientAvatarSync.tick();
            ClientAvatarDownload.tick();
            ClientAvatarDeletion.tick();
            ServerAvatarClient.tick();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientAvatarSync.onDisconnect();
            ClientAvatarDownload.reset();
            ClientAvatarDeletion.reset();
            ServerAvatarClient.reset();
            ClientConnection.reset();
        });
    }
}
