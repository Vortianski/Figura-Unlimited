package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarUploadChunkPayload(
        UUID transferId,
        int index,
        byte[] data
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_upload_chunk");

    public static AvatarUploadChunkPayload decode(FriendlyByteBuf buf) {
        return new AvatarUploadChunkPayload(
                buf.readUUID(),
                buf.readVarInt(),
                buf.readByteArray(FiguraUnlimitedMod.MAX_CHUNK_SIZE)
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(transferId);
        buf.writeVarInt(index);
        buf.writeByteArray(data);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
