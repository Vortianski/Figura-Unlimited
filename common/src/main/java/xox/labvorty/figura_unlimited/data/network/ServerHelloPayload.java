package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

public record ServerHelloPayload(
        int protocolVersion,
        int maxAvatarSize,
        int uploadCooldownMs
) implements CustomPacketPayload {
    public static final Type<ServerHelloPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "server_hello_v2"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerHelloPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ServerHelloPayload::protocolVersion,
            ByteBufCodecs.VAR_INT,
            ServerHelloPayload::maxAvatarSize,
            ByteBufCodecs.VAR_INT,
            ServerHelloPayload::uploadCooldownMs,
            ServerHelloPayload::new
    );

    @Override
    public @NotNull Type<ServerHelloPayload> type() {
        return TYPE;
    }
}