package xox.labvorty.figura_unlimited.fabric.data.network;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import xox.labvorty.figura_unlimited.data.figura.AvatarAdminCommands;
import xox.labvorty.figura_unlimited.data.figura.ServerAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ServerConnection;
import xox.labvorty.figura_unlimited.data.network.*;
import xox.labvorty.figura_unlimited.platform.fabric.ServerConfigImpl;

public final class FabricNetwork {
    private static final ServerConnection CONNECTION = new ServerConnection();
    private static final ServerAvatarSync AVATAR_SYNC = new ServerAvatarSync(CONNECTION);

    public static void init() {
        registerPayloads();
        registerReceivers();
        registerEvents();
    }

    private static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(AvatarPingRequestPayload.TYPE, AvatarPingRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarPingPayload.TYPE, AvatarPingPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AvatarUploadStartPayload.TYPE, AvatarUploadStartPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AvatarUploadChunkPayload.TYPE, AvatarUploadChunkPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AvatarUploadEndPayload.TYPE, AvatarUploadEndPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AvatarRequestPayload.TYPE, AvatarRequestPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AvatarDeleteRequestPayload.TYPE, AvatarDeleteRequestPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ServerHelloPayload.TYPE, ServerHelloPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarUploadResultPayload.TYPE, AvatarUploadResultPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarDownloadStartPayload.TYPE, AvatarDownloadStartPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarDownloadChunkPayload.TYPE, AvatarDownloadChunkPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarDownloadEndPayload.TYPE, AvatarDownloadEndPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarUpdatePayload.TYPE, AvatarUpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AvatarDeleteResultPayload.TYPE, AvatarDeleteResultPayload.CODEC);
    }

    private static void registerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(AvatarPingRequestPayload.TYPE, (payload, context) -> AVATAR_SYNC.onPing(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(ClientHelloPayload.TYPE, (payload, context) -> {
            CONNECTION.onHello(context.player(), payload);
            AVATAR_SYNC.onPlayerReady(context.player());
        });
        ServerPlayNetworking.registerGlobalReceiver(AvatarUploadStartPayload.TYPE, (payload, context) -> AVATAR_SYNC.onStart(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(AvatarUploadChunkPayload.TYPE, (payload, context) -> AVATAR_SYNC.onChunk(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(AvatarUploadEndPayload.TYPE, (payload, context) -> AVATAR_SYNC.onEnd(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(AvatarRequestPayload.TYPE, (payload, context) -> AVATAR_SYNC.onRequest(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(AvatarDeleteRequestPayload.TYPE, (payload, context) -> AVATAR_SYNC.onDelete(context.player(), payload));
    }

    private static void registerEvents() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> AvatarAdminCommands.register(dispatcher, AVATAR_SYNC));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            CONNECTION.clear();
            ServerConfigImpl.load();
            AVATAR_SYNC.initialize(server);
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> CONNECTION.onJoin(handler.getPlayer(), AVATAR_SYNC.getTuning().uploadCooldownMs()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            AVATAR_SYNC.onDisconnect(handler.getPlayer());
            CONNECTION.onDisconnect(handler.getPlayer());
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> AVATAR_SYNC.tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            AVATAR_SYNC.clear();
            CONNECTION.clear();
        });
    }

    public static ServerConnection getConnection() {
        return CONNECTION;
    }

    public static ServerAvatarSync getAvatarSync() {
        return AVATAR_SYNC;
    }
}
