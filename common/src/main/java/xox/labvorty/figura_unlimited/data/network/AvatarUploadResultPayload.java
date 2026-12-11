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

public record AvatarUploadResultPayload(
        UUID transferId,
        boolean success,
        String message
) implements CustomPacketPayload {
    public static final Type<AvatarUploadResultPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_upload_result"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarUploadResultPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarUploadResultPayload::transferId,
            ByteBufCodecs.BOOL,
            AvatarUploadResultPayload::success,
            ByteBufCodecs.stringUtf8(256),
            AvatarUploadResultPayload::message,
            AvatarUploadResultPayload::new
    );

    @Override
    public @NotNull Type<AvatarUploadResultPayload> type() {
        return TYPE;
    }
}