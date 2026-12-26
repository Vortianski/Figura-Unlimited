package xox.labvorty.figura_unlimited.platform;

import net.minecraft.resources.ResourceLocation;
import xox.labvorty.figura_unlimited.data.network.PacketPayload;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ClientNetworkPlatform {
    private static volatile Implementation implementation;

    public static void register(
            Consumer<PacketPayload> sender,
            Predicate<ResourceLocation> canSend
    ) {
        implementation = new Implementation(sender, canSend);
    }

    private static Implementation getImplementation() {
        return Objects.requireNonNull(implementation, "Client network platform is not registered");
    }

    public static void sendToServer(PacketPayload payload) {
        getImplementation().sender().accept(payload);
    }

    public static boolean canSend(ResourceLocation type) {
        return getImplementation().canSend().test(type);
    }

    private record Implementation(
            Consumer<PacketPayload> sender,
            Predicate<ResourceLocation> canSend
    ) {}
}
