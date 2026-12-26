package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.PingLimits;

public record AvatarPingRequestPayload(
        String hash,
        int id,
        boolean sync,
        byte[] data
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_ping_request");

    public static AvatarPingRequestPayload decode(FriendlyByteBuf buf) {
        return new AvatarPingRequestPayload(
                buf.readUtf(64),
                buf.readInt(),
                buf.readBoolean(),
                buf.readByteArray(PingLimits.MAX_BYTES)
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUtf(hash, 64);
        buf.writeInt(id);
        buf.writeBoolean(sync);
        buf.writeByteArray(data);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
