package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarUploadStartPayload(
        UUID transferId,
        int totalSize
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_upload_start");

    public static AvatarUploadStartPayload decode(FriendlyByteBuf buf) {
        return new AvatarUploadStartPayload(
                buf.readUUID(),
                buf.readVarInt()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(transferId);
        buf.writeVarInt(totalSize);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
