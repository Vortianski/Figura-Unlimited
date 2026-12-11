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

public record AvatarUploadStartPayload(
        UUID transferId,
        int totalSize
) implements CustomPacketPayload {
    public static final Type<AvatarUploadStartPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_upload_start"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarUploadStartPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarUploadStartPayload::transferId,
            ByteBufCodecs.VAR_INT,
            AvatarUploadStartPayload::totalSize,
            AvatarUploadStartPayload::new
    );

    @Override
    public @NotNull Type<AvatarUploadStartPayload> type() {
        return TYPE;
    }
}