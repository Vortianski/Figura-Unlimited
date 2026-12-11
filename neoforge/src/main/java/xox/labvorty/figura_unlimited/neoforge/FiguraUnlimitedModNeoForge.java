package xox.labvorty.figura_unlimited.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.platform.neoforge.ServerConfigImpl;

@Mod(FiguraUnlimitedMod.MOD_ID)
public final class FiguraUnlimitedModNeoForge {
    public FiguraUnlimitedModNeoForge(IEventBus modEventBus, ModContainer container) {
        FiguraUnlimitedMod.init();
        container.registerConfig(
                ModConfig.Type.SERVER,
                ServerConfigImpl.SPEC
        );
    }
}
