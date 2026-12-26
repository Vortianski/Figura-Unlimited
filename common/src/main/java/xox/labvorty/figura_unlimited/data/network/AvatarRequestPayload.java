package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarRequestPayload(
        UUID requestId,
        UUID owner,
        boolean metadataOnly
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_request");

    public AvatarRequestPayload(UUID requestId, UUID owner) {
        this(requestId, owner, false);
    }

    public static AvatarRequestPayload decode(FriendlyByteBuf buf) {
        return new AvatarRequestPayload(
                buf.readUUID(),
                buf.readUUID(),
                buf.readBoolean()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(requestId);
        buf.writeUUID(owner);
        buf.writeBoolean(metadataOnly);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
