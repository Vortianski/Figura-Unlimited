package xox.labvorty.figura_unlimited.fabric;

import net.fabricmc.api.ModInitializer;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.fabric.data.network.FabricNetwork;
import xox.labvorty.figura_unlimited.platform.ServerConfig;
import xox.labvorty.figura_unlimited.platform.ServerNetworkPlatform;
import xox.labvorty.figura_unlimited.platform.fabric.ServerConfigImpl;
import xox.labvorty.figura_unlimited.platform.fabric.ServerNetworkPlatformImpl;

public final class FiguraUnlimitedModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerNetworkPlatform.register(
                ServerNetworkPlatformImpl::sendToPlayer,
                ServerNetworkPlatformImpl::canSend
        );
        ServerConfig.register(ServerConfigImpl::getMaxAvatarSize);

        FiguraUnlimitedMod.init();
        FabricNetwork.init();
    }
}
