package xox.labvorty.figura_unlimited.fabric.data.network;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDeletion;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDownload;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.data.network.*;
import xox.labvorty.figura_unlimited.fabric.client.ClientPingSync;
import xox.labvorty.figura_unlimited.fabric.client.ServerAvatarClient;

public final class FabricClientNetwork {
    public static void init() {
        registerReceivers();
        registerEvents();
    }

    private static void registerReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(AvatarPingPayload.TYPE, (payload, context) -> ClientPingSync.receive(payload));
        ClientPlayNetworking.registerGlobalReceiver(ServerHelloPayload.TYPE, (payload, context) -> ClientConnection.onHello(payload));
        ClientPlayNetworking.registerGlobalReceiver(AvatarUploadResultPayload.TYPE, (payload, context) -> ClientAvatarSync.onUploadResult(payload));
        ClientPlayNetworking.registerGlobalReceiver(AvatarDownloadStartPayload.TYPE, (payload, context) -> ClientAvatarDownload.onStart(payload));
        ClientPlayNetworking.registerGlobalReceiver(AvatarDownloadChunkPayload.TYPE, (payload, context) -> ClientAvatarDownload.onChunk(payload));
        ClientPlayNetworking.registerGlobalReceiver(AvatarDownloadEndPayload.TYPE, (payload, context) -> ClientAvatarDownload.onEnd(payload));
        ClientPlayNetworking.registerGlobalReceiver(AvatarUpdatePayload.TYPE, (payload, context) -> ServerAvatarClient.onUpdate(payload));
        ClientPlayNetworking.registerGlobalReceiver(AvatarDeleteResultPayload.TYPE, (payload, context) -> ClientAvatarDeletion.onResult(payload));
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
