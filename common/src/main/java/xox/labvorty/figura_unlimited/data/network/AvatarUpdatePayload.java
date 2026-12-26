package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

import java.util.UUID;

public record AvatarUpdatePayload(
        UUID owner,
        String hash
) implements PacketPayload {
    public static final ResourceLocation TYPE = new ResourceLocation(FiguraUnlimitedMod.MOD_ID, "avatar_update");

    public static AvatarUpdatePayload decode(FriendlyByteBuf buf) {
        return new AvatarUpdatePayload(
                buf.readUUID(),
                buf.readUtf(64)
        );
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(owner);
        buf.writeUtf(hash, 64);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }
}
