package xox.labvorty.figura_unlimited.data.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public interface PacketPayload {
    ResourceLocation type();

    void encode(FriendlyByteBuf buf);
}
