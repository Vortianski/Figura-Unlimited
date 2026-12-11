package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

public record ServerSettingsPayload(int uploadCooldownMs) implements CustomPacketPayload {
    public static final Type<ServerSettingsPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    FiguraUnlimitedMod.MOD_ID,
                    "server_settings"
            )
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerSettingsPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ServerSettingsPayload::uploadCooldownMs,
            ServerSettingsPayload::new
    );

    @Override
    public @NotNull Type<ServerSettingsPayload> type() {
        return TYPE;
    }
}
