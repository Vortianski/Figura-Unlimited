package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDeleteRequestPayload(
        UUID requestId
) implements CustomPacketPayload {
    public static final Type<AvatarDeleteRequestPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_delete_request"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarDeleteRequestPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarDeleteRequestPayload::requestId,
            AvatarDeleteRequestPayload::new
    );

    @Override
    public @NotNull Type<AvatarDeleteRequestPayload> type() {
        return TYPE;
    }
}
