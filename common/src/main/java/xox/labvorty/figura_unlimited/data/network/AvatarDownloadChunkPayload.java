package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDownloadChunkPayload(
        UUID requestId,
        int index,
        byte[] data
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_download_chunk");

    public static AvatarDownloadChunkPayload decode(FriendlyByteBuf buf) {
        return new AvatarDownloadChunkPayload(
                buf.readUUID(),
                buf.readVarInt(),
                buf.readByteArray(FiguraUnlimitedMod.MAX_CHUNK_SIZE)
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(requestId);
        buf.writeVarInt(index);
        buf.writeByteArray(data);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
