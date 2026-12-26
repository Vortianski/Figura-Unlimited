package xox.labvorty.figura_unlimited.forge.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ServerAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ServerConnection;
import xox.labvorty.figura_unlimited.data.network.*;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ForgeNetwork {
    private static final String PROTOCOL = String.valueOf(FiguraUnlimitedMod.VERSION);
    private static final ServerConnection CONNECTION = new ServerConnection();
    private static final ServerAvatarSync AVATAR_SYNC = new ServerAvatarSync(CONNECTION);

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "main"),
            () -> PROTOCOL,
            NetworkRegistry.acceptMissingOr(PROTOCOL),
            NetworkRegistry.acceptMissingOr(PROTOCOL)
    );

    public static void init() {
        registerServer(0, AvatarPingRequestPayload.class, AvatarPingRequestPayload::decode, AVATAR_SYNC::onPing);
        registerServer(1, ClientHelloPayload.class, ClientHelloPayload::decode, (player, payload) -> {
            CONNECTION.onHello(player, payload);
            AVATAR_SYNC.onPlayerReady(player);
        });
        registerServer(2, AvatarUploadStartPayload.class, AvatarUploadStartPayload::decode, AVATAR_SYNC::onStart);
        registerServer(3, AvatarUploadChunkPayload.class, AvatarUploadChunkPayload::decode, AVATAR_SYNC::onChunk);
        registerServer(4, AvatarUploadEndPayload.class, AvatarUploadEndPayload::decode, AVATAR_SYNC::onEnd);
        registerServer(5, AvatarRequestPayload.class, AvatarRequestPayload::decode, AVATAR_SYNC::onRequest);
        registerServer(6, AvatarDeleteRequestPayload.class, AvatarDeleteRequestPayload::decode, AVATAR_SYNC::onDelete);
        registerClient(7, AvatarPingPayload.class, AvatarPingPayload::decode, payload -> ForgeClientPayloads.onAvatarPing(payload));
        registerClient(8, ServerHelloPayload.class, ServerHelloPayload::decode, payload -> ForgeClientPayloads.onServerHello(payload));
        registerClient(9, AvatarUploadResultPayload.class, AvatarUploadResultPayload::decode, payload -> ForgeClientPayloads.onAvatarUploadResult(payload));
        registerClient(10, AvatarDownloadStartPayload.class, AvatarDownloadStartPayload::decode, payload -> ForgeClientPayloads.onAvatarDownloadStart(payload));
        registerClient(11, AvatarDownloadChunkPayload.class, AvatarDownloadChunkPayload::decode, payload -> ForgeClientPayloads.onAvatarDownloadChunk(payload));
        registerClient(12, AvatarDownloadEndPayload.class, AvatarDownloadEndPayload::decode, payload -> ForgeClientPayloads.onAvatarDownloadEnd(payload));
        registerClient(13, AvatarUpdatePayload.class, AvatarUpdatePayload::decode, payload -> ForgeClientPayloads.onAvatarUpdate(payload));
        registerClient(14, AvatarDeleteResultPayload.class, AvatarDeleteResultPayload::decode, payload -> ForgeClientPayloads.onAvatarDeleteResult(payload));
    }

    private static <T extends PacketPayload> void registerServer(
            int id,
            Class<T> type,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<ServerPlayer, T> handler
    ) {
        CHANNEL.messageBuilder(type, id, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PacketPayload::encode)
                .decoder(decoder)
                .consumerMainThread((payload, context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) {
                        handler.accept(player, payload);
                    }
                })
                .add();
    }

    private static <T extends PacketPayload> void registerClient(
            int id,
            Class<T> type,
            Function<FriendlyByteBuf, T> decoder,
            Consumer<T> handler
    ) {
        CHANNEL.messageBuilder(type, id, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PacketPayload::encode)
                .decoder(decoder)
                .consumerMainThread((payload, context) -> handler.accept(payload))
                .add();
    }

    public static ServerConnection getConnection() {
        return CONNECTION;
    }

    public static ServerAvatarSync getAvatarSync() {
        return AVATAR_SYNC;
    }
}
