package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

public record ServerHelloPayload(
        int protocolVersion,
        int maxAvatarSize,
        int uploadCooldownMs
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "server_hello_v2");

    public static ServerHelloPayload decode(FriendlyByteBuf buf) {
        return new ServerHelloPayload(
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(protocolVersion);
        buf.writeVarInt(maxAvatarSize);
        buf.writeVarInt(uploadCooldownMs);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
