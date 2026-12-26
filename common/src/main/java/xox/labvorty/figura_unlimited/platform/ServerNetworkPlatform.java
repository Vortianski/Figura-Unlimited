package xox.labvorty.figura_unlimited.platform;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.data.network.PacketPayload;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

public final class ServerNetworkPlatform {
    private static volatile Implementation implementation;

    public static void register(
            BiConsumer<ServerPlayer, PacketPayload> sender,
            BiPredicate<ServerPlayer, ResourceLocation> canSend
    ) {
        implementation = new Implementation(sender, canSend);
    }

    private static Implementation getImplementation() {
        return Objects.requireNonNull(implementation, "Server network platform is not registered");
    }

    public static void sendToPlayer(ServerPlayer player, PacketPayload payload) {
        getImplementation().sender().accept(player, payload);
    }

    public static boolean canSend(ServerPlayer player, ResourceLocation type) {
        return getImplementation().canSend().test(player, type);
    }

    private record Implementation(
            BiConsumer<ServerPlayer, PacketPayload> sender,
            BiPredicate<ServerPlayer, ResourceLocation> canSend
    ) {}
}
