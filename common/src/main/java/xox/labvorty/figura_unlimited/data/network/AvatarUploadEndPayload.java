package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarUploadEndPayload(
        UUID transferId
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_upload_end");

    public static AvatarUploadEndPayload decode(FriendlyByteBuf buf) {
        return new AvatarUploadEndPayload(
                buf.readUUID()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(transferId);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
