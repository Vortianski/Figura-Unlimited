package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDeleteResultPayload(
        UUID requestId,
        boolean success,
        String message
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_delete_result");

    public static AvatarDeleteResultPayload decode(FriendlyByteBuf buf) {
        return new AvatarDeleteResultPayload(
                buf.readUUID(),
                buf.readBoolean(),
                buf.readUtf(256)
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(requestId);
        buf.writeBoolean(success);
        buf.writeUtf(message, 256);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
