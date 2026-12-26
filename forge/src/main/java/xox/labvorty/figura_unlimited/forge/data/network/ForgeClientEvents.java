package xox.labvorty.figura_unlimited.forge.data.network;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDeletion;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDownload;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.forge.client.AvatarClientCommands;
import xox.labvorty.figura_unlimited.forge.client.ServerAvatarClient;

@EventBusSubscriber(modid = FiguraUnlimitedMod.MOD_ID, value = Dist.CLIENT)
public final class ForgeClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        ClientAvatarSync.tick();
        ClientAvatarDownload.tick();
        ClientAvatarDeletion.tick();
        ServerAvatarClient.tick();
    }

    @SubscribeEvent
    public static void onDisconnect(
            ClientPlayerNetworkEvent.LoggingOut event
    ) {
        ClientAvatarSync.onDisconnect();
        ClientAvatarDownload.reset();
        ClientAvatarDeletion.reset();
        ServerAvatarClient.reset();
        ClientConnection.reset();
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterClientCommandsEvent event) {
        AvatarClientCommands.register(event.getDispatcher());
    }
}