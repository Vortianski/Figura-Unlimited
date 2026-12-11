package xox.labvorty.figura_unlimited.fabric;

import net.fabricmc.api.ModInitializer;

import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.fabric.data.network.FabricNetwork;

public final class FiguraUnlimitedModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FiguraUnlimitedMod.init();
        FabricNetwork.init();
    }
}
