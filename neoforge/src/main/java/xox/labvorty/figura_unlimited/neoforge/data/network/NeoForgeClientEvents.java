package xox.labvorty.figura_unlimited.neoforge.data.network;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDeletion;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDownload;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.neoforge.client.AvatarClientCommands;
import xox.labvorty.figura_unlimited.neoforge.client.ServerAvatarClient;

@EventBusSubscriber(modid = FiguraUnlimitedMod.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEvents {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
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