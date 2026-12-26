package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarRequestPayload(
        UUID requestId,
        UUID owner,
        boolean metadataOnly
) implements CustomPacketPayload {
    public AvatarRequestPayload(UUID requestId, UUID owner) {
        this(requestId, owner, false);
    }

    public static final Type<AvatarRequestPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_request"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarRequestPayload> CODEC = new StreamCodec<>() {
        @Override
        public @NotNull AvatarRequestPayload decode(RegistryFriendlyByteBuf buf) {
            return new AvatarRequestPayload(
                    buf.readUUID(),
                    buf.readUUID(),
                    buf.readBoolean()
            );
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, AvatarRequestPayload value) {
            buf.writeUUID(value.requestId());
            buf.writeUUID(value.owner());
            buf.writeBoolean(value.metadataOnly());
        }
    };

    @Override
    public @NotNull Type<AvatarRequestPayload> type() {
        return TYPE;
    }
}
