package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDownloadStartPayload(
        UUID requestId,
        UUID owner,
        String hash,
        int totalSize
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_download_start");

    public static AvatarDownloadStartPayload decode(FriendlyByteBuf buf) {
        return new AvatarDownloadStartPayload(
                buf.readUUID(),
                buf.readUUID(),
                buf.readUtf(64),
                buf.readVarInt()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(requestId);
        buf.writeUUID(owner);
        buf.writeUtf(hash, 64);
        buf.writeVarInt(totalSize);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
