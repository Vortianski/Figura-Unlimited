package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

public record ClientHelloPayload(
        int protocolVersion
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "client_hello");

    public static ClientHelloPayload decode(FriendlyByteBuf buf) {
        return new ClientHelloPayload(
                buf.readVarInt()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(protocolVersion);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
