package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarDownloadEndPayload(
        UUID requestId
) implements CustomPacketPayload {
    public static final Type<AvatarDownloadEndPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_download_end"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarDownloadEndPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarDownloadEndPayload::requestId,
            AvatarDownloadEndPayload::new
    );

    @Override
    public @NotNull Type<AvatarDownloadEndPayload> type() {
        return TYPE;
    }
}