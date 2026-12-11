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

public record AvatarDownloadStartPayload(
        UUID requestId,
        UUID owner,
        String hash,
        int totalSize
) implements CustomPacketPayload {
    public static final Type<AvatarDownloadStartPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_download_start"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarDownloadStartPayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarDownloadStartPayload::requestId,
            UUIDUtil.STREAM_CODEC,
            AvatarDownloadStartPayload::owner,
            ByteBufCodecs.stringUtf8(64),
            AvatarDownloadStartPayload::hash,
            ByteBufCodecs.VAR_INT,
            AvatarDownloadStartPayload::totalSize,
            AvatarDownloadStartPayload::new
    );

    @Override
    public @NotNull Type<AvatarDownloadStartPayload> type() {
        return TYPE;
    }
}