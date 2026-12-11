package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarUploadEndPayload(
        UUID transferId
) implements CustomPacketPayload {
    public static final Type<AvatarUploadEndPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_upload_end"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarUploadEndPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarUploadEndPayload::transferId,
            AvatarUploadEndPayload::new
    );

    @Override
    public @NotNull Type<AvatarUploadEndPayload> type() {
        return TYPE;
    }
}