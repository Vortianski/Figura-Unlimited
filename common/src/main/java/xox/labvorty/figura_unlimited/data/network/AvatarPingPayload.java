package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.PingLimits;

import java.util.UUID;

public record AvatarPingPayload(
        UUID owner,
        String hash,
        int id,
        byte[] data
) implements CustomPacketPayload {
    public static final Type<AvatarPingPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_ping"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarPingPayload> CODEC = new StreamCodec<>() {
        @Override
        public @NotNull AvatarPingPayload decode(RegistryFriendlyByteBuf buf) {
            return new AvatarPingPayload(
                    buf.readUUID(),
                    buf.readUtf(64),
                    buf.readInt(),
                    buf.readByteArray(PingLimits.MAX_BYTES)
            );
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, AvatarPingPayload payload) {
            buf.writeUUID(payload.owner());
            buf.writeUtf(payload.hash(), 64);
            buf.writeInt(payload.id());
            buf.writeByteArray(payload.data());
        }
    };

    @Override
    public @NotNull Type<AvatarPingPayload> type() {
        return TYPE;
    }
}
