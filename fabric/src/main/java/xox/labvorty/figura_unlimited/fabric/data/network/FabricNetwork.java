package xox.labvorty.figura_unlimited.fabric.data.network;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.data.figura.AvatarAdminCommands;
import xox.labvorty.figura_unlimited.data.figura.ServerAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ServerConnection;
import xox.labvorty.figura_unlimited.data.network.*;
import xox.labvorty.figura_unlimited.platform.fabric.ServerConfigImpl;

import java.util.function.BiConsumer;
import java.util.function.Function;

public final class FabricNetwork {
    private static final ServerConnection CONNECTION = new ServerConnection();
    private static final ServerAvatarSync AVATAR_SYNC = new ServerAvatarSync(CONNECTION);

    public static void init() {
        registerReceivers();
        registerEvents();
    }

    private static void registerReceivers() {
        register(AvatarPingRequestPayload.TYPE, AvatarPingRequestPayload::decode, AVATAR_SYNC::onPing);
        register(ClientHelloPayload.TYPE, ClientHelloPayload::decode, (player, payload) -> {
            CONNECTION.onHello(player, payload);
            AVATAR_SYNC.onPlayerReady(player);
        });
        register(AvatarUploadStartPayload.TYPE, AvatarUploadStartPayload::decode, AVATAR_SYNC::onStart);
        register(AvatarUploadChunkPayload.TYPE, AvatarUploadChunkPayload::decode, AVATAR_SYNC::onChunk);
        register(AvatarUploadEndPayload.TYPE, AvatarUploadEndPayload::decode, AVATAR_SYNC::onEnd);
        register(AvatarRequestPayload.TYPE, AvatarRequestPayload::decode, AVATAR_SYNC::onRequest);
        register(AvatarDeleteRequestPayload.TYPE, AvatarDeleteRequestPayload::decode, AVATAR_SYNC::onDelete);
    }

    private static <T extends PacketPayload> void register(
            ResourceLocation id,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<ServerPlayer, T> handler
    ) {
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, listener, buf, responseSender) -> {
            T payload = decoder.apply(buf);
            server.execute(() -> handler.accept(player, payload));
        });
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
