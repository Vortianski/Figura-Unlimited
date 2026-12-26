package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.PingLimits;

import java.util.UUID;

public record AvatarPingPayload(
        UUID owner,
        String hash,
        int id,
        byte[] data
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_ping");

    public static AvatarPingPayload decode(FriendlyByteBuf buf) {
        return new AvatarPingPayload(
                buf.readUUID(),
                buf.readUtf(64),
                buf.readInt(),
                buf.readByteArray(PingLimits.MAX_BYTES)
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(owner);
        buf.writeUtf(hash, 64);
        buf.writeInt(id);
        buf.writeByteArray(data);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
