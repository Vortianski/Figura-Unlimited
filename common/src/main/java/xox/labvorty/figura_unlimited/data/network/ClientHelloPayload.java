package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

public record ClientHelloPayload(
        int protocolVersion
) implements CustomPacketPayload {
    public static final Type<ClientHelloPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "client_hello"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientHelloPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ClientHelloPayload::protocolVersion,
            ClientHelloPayload::new
    );

    @Override
    public @NotNull Type<ClientHelloPayload> type() {
        return TYPE;
    }
}