package xox.labvorty.figura_unlimited.forge.data.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.AvatarAdminCommands;

@EventBusSubscriber(modid = FiguraUnlimitedMod.MOD_ID)
public final class ForgeServerEvents {
    @SubscribeEvent
    public static void onPlayerJoin(
            PlayerEvent.PlayerLoggedInEvent event
    ) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ForgeNetwork.getConnection().onJoin(
                    player, ForgeNetwork.getAvatarSync().getTuning().uploadCooldownMs()
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerDisconnect(
            PlayerEvent.PlayerLoggedOutEvent event
    ) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ForgeNetwork.getAvatarSync().onDisconnect(player);
            ForgeNetwork.getConnection().onDisconnect(player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        ForgeNetwork.getAvatarSync().tick();
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        ForgeNetwork.getConnection().clear();
        ForgeNetwork.getAvatarSync().initialize(
                event.getServer()
        );
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ForgeNetwork.getAvatarSync().clear();
        ForgeNetwork.getConnection().clear();
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AvatarAdminCommands.register(event.getDispatcher(), ForgeNetwork.getAvatarSync());
    }
}