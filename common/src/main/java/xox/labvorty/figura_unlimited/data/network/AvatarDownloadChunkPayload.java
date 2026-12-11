package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDownloadChunkPayload(
        UUID requestId,
        int index,
        byte[] data
) implements CustomPacketPayload {
    public static final Type<AvatarDownloadChunkPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_download_chunk"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarDownloadChunkPayload> CODEC = new StreamCodec<>() {
        @Override
        public @NotNull AvatarDownloadChunkPayload decode(
                RegistryFriendlyByteBuf buf
        ) {
            return new AvatarDownloadChunkPayload(
                    buf.readUUID(),
                    buf.readVarInt(),
                    buf.readByteArray(
                            FiguraUnlimitedMod.MAX_CHUNK_SIZE
                    )
            );
        }

        @Override
        public void encode(
                RegistryFriendlyByteBuf buf,
                AvatarDownloadChunkPayload payload
        ) {
            buf.writeUUID(payload.requestId());
            buf.writeVarInt(payload.index());
            buf.writeByteArray(payload.data());
        }
    };

    @Override
    public @NotNull Type<AvatarDownloadChunkPayload> type() {
        return TYPE;
    }
}