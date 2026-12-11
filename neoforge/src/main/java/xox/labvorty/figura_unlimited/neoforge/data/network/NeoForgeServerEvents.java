package xox.labvorty.figura_unlimited.neoforge.data.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import xox.labvorty.figura_unlimited.data.figura.AvatarAdminCommands;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;

@EventBusSubscriber(modid = FiguraUnlimitedMod.MOD_ID)
public final class NeoForgeServerEvents {
    @SubscribeEvent
    public static void onPlayerJoin(
            PlayerEvent.PlayerLoggedInEvent event
    ) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NeoForgeNetwork.getConnection().onJoin(
                    player, NeoForgeNetwork.getAvatarSync().getTuning().uploadCooldownMs()
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerDisconnect(
            PlayerEvent.PlayerLoggedOutEvent event
    ) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NeoForgeNetwork.getAvatarSync().onDisconnect(player);
            NeoForgeNetwork.getConnection().onDisconnect(player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        NeoForgeNetwork.getAvatarSync().tick();
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        NeoForgeNetwork.getConnection().clear();
        NeoForgeNetwork.getAvatarSync().initialize(
                event.getServer()
        );
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        NeoForgeNetwork.getAvatarSync().clear();
        NeoForgeNetwork.getConnection().clear();
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AvatarAdminCommands.register(event.getDispatcher(), NeoForgeNetwork.getAvatarSync());
    }
}