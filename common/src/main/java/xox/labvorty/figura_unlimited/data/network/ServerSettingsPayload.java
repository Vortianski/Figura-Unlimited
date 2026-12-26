package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

public record ServerSettingsPayload(
        int uploadCooldownMs
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "server_settings");

    public static ServerSettingsPayload decode(FriendlyByteBuf buf) {
        return new ServerSettingsPayload(
                buf.readVarInt()
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(uploadCooldownMs);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
