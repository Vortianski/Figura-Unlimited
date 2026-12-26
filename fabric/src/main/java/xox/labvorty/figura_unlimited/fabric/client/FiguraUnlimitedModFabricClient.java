package xox.labvorty.figura_unlimited.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import xox.labvorty.figura_unlimited.fabric.data.network.FabricClientNetwork;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;
import xox.labvorty.figura_unlimited.platform.FiguraPlatform;
import xox.labvorty.figura_unlimited.platform.fabric.ClientNetworkPlatformImpl;
import xox.labvorty.figura_unlimited.platform.fabric.FiguraPlatformImpl;

public final class FiguraUnlimitedModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientNetworkPlatform.register(
                ClientNetworkPlatformImpl::sendToServer,
                ClientNetworkPlatformImpl::canSend
        );
        FiguraPlatform.register(
                FiguraPlatformImpl::getLocalAvatar,
                FiguraPlatformImpl::loadAvatar,
                FiguraPlatformImpl::removeAvatar,
                FiguraPlatformImpl::setUploaded,
                FiguraPlatformImpl::runPing,
                FiguraPlatformImpl::getProfiler
        );

        FabricClientNetwork.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            AvatarClientCommands.register(dispatcher);
        });
    }
}
