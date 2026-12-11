package xox.labvorty.figura_unlimited.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import xox.labvorty.figura_unlimited.fabric.data.network.FabricClientNetwork;

public final class FiguraUnlimitedModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricClientNetwork.init();
    }
}
