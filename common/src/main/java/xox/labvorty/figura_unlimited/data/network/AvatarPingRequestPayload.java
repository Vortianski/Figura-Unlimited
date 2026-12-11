package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.PingLimits;

public record AvatarPingRequestPayload(
        String hash,
        int id,
        boolean sync,
        byte[] data
) implements CustomPacketPayload {
    public static final Type<AvatarPingRequestPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_ping_request"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarPingRequestPayload> CODEC = new StreamCodec<>() {
        @Override
        public @NotNull AvatarPingRequestPayload decode(RegistryFriendlyByteBuf buf) {
            return new AvatarPingRequestPayload(
                    buf.readUtf(64),
                    buf.readInt(),
                    buf.readBoolean(),
                    buf.readByteArray(PingLimits.MAX_BYTES)
            );
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, AvatarPingRequestPayload payload) {
            buf.writeUtf(payload.hash(), 64);
            buf.writeInt(payload.id());
            buf.writeBoolean(payload.sync());
            buf.writeByteArray(payload.data());
        }
    };

    @Override
    public @NotNull Type<AvatarPingRequestPayload> type() {
        return TYPE;
    }
}
