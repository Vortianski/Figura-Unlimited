package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarUploadChunkPayload(
        UUID transferId,
        int index,
        byte[] data
) implements CustomPacketPayload {
    public static final Type<AvatarUploadChunkPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_upload_chunk"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarUploadChunkPayload> CODEC = new StreamCodec<>() {
        @Override
        public @NotNull AvatarUploadChunkPayload decode(
                RegistryFriendlyByteBuf buf
        ) {
            return new AvatarUploadChunkPayload(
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
                AvatarUploadChunkPayload payload
        ) {
            buf.writeUUID(payload.transferId());
            buf.writeVarInt(payload.index());
            buf.writeByteArray(payload.data());
        }
    };

    @Override
    public @NotNull Type<AvatarUploadChunkPayload> type() {
        return TYPE;
    }
}