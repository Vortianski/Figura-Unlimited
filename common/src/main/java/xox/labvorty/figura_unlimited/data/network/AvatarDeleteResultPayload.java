package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDeleteResultPayload(
        UUID requestId,
        boolean success,
        String message
) implements CustomPacketPayload {
    public static final Type<AvatarDeleteResultPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_delete_result"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarDeleteResultPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarDeleteResultPayload::requestId,
            ByteBufCodecs.BOOL,
            AvatarDeleteResultPayload::success,
            ByteBufCodecs.stringUtf8(256),
            AvatarDeleteResultPayload::message,
            AvatarDeleteResultPayload::new);

    @Override
    public @NotNull Type<AvatarDeleteResultPayload> type() {
        return TYPE;
    }
}
