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

public record AvatarUpdatePayload(
        UUID owner,
        String hash
) implements CustomPacketPayload {
    public static final Type<AvatarUpdatePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "avatar_update"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, AvatarUpdatePayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            AvatarUpdatePayload::owner,
            ByteBufCodecs.stringUtf8(64),
            AvatarUpdatePayload::hash,
            AvatarUpdatePayload::new
    );

    @Override
    public @NotNull Type<AvatarUpdatePayload> type() {
        return TYPE;
    }
}
