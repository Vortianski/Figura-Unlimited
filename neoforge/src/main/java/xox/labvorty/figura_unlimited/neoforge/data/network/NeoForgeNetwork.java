package xox.labvorty.figura_unlimited.neoforge.data.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ServerAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ServerConnection;
import xox.labvorty.figura_unlimited.data.network.*;

@EventBusSubscriber
public final class NeoForgeNetwork {
    private static final ServerConnection CONNECTION = new ServerConnection();
    private static final ServerAvatarSync AVATAR_SYNC = new ServerAvatarSync(CONNECTION);

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(String.valueOf(FiguraUnlimitedMod.VERSION)).optional();
        registrar.playToServer(AvatarPingRequestPayload.TYPE, AvatarPingRequestPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) AVATAR_SYNC.onPing(player, payload); });
        registrar.playToClient(AvatarPingPayload.TYPE, AvatarPingPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarPing(payload));
        registrar.playToServer(ClientHelloPayload.TYPE, ClientHelloPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) { CONNECTION.onHello(player, payload); AVATAR_SYNC.onPlayerReady(player); } });
        registrar.playToServer(AvatarUploadStartPayload.TYPE, AvatarUploadStartPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) AVATAR_SYNC.onStart(player, payload); });
        registrar.playToServer(AvatarUploadChunkPayload.TYPE, AvatarUploadChunkPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) AVATAR_SYNC.onChunk(player, payload); });
        registrar.playToServer(AvatarUploadEndPayload.TYPE, AvatarUploadEndPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) AVATAR_SYNC.onEnd(player, payload); });
        registrar.playToServer(AvatarRequestPayload.TYPE, AvatarRequestPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) AVATAR_SYNC.onRequest(player, payload); });
        registrar.playToServer(AvatarDeleteRequestPayload.TYPE, AvatarDeleteRequestPayload.CODEC, (payload, context) -> { if (context.player() instanceof ServerPlayer player) AVATAR_SYNC.onDelete(player, payload); });
        registrar.playToClient(ServerHelloPayload.TYPE, ServerHelloPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onServerHello(payload));
        registrar.playToClient(AvatarUploadResultPayload.TYPE, AvatarUploadResultPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarUploadResult(payload));
        registrar.playToClient(AvatarDownloadStartPayload.TYPE, AvatarDownloadStartPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarDownloadStart(payload));
        registrar.playToClient(AvatarDownloadChunkPayload.TYPE, AvatarDownloadChunkPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarDownloadChunk(payload));
        registrar.playToClient(AvatarDownloadEndPayload.TYPE, AvatarDownloadEndPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarDownloadEnd(payload));
        registrar.playToClient(AvatarUpdatePayload.TYPE, AvatarUpdatePayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarUpdate(payload));
        registrar.playToClient(AvatarDeleteResultPayload.TYPE, AvatarDeleteResultPayload.CODEC, (payload, context) -> NeoForgeClientPayloads.onAvatarDeleteResult(payload));
    }
    public static ServerConnection getConnection() {
        return CONNECTION;
    }

    public static ServerAvatarSync getAvatarSync() {
        return AVATAR_SYNC;
    }
}
