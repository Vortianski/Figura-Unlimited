package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDownloadEndPayload(
        UUID requestId
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_download_end");

    public static AvatarDownloadEndPayload decode(FriendlyByteBuf buf) {
        return new AvatarDownloadEndPayload(
                buf.readUUID()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(requestId);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
