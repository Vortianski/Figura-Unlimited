package xox.labvorty.figura_unlimited.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.forge.data.network.ForgeNetwork;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;
import xox.labvorty.figura_unlimited.platform.FiguraPlatform;
import xox.labvorty.figura_unlimited.platform.ServerConfig;
import xox.labvorty.figura_unlimited.platform.ServerNetworkPlatform;
import xox.labvorty.figura_unlimited.platform.forge.ClientNetworkPlatformImpl;
import xox.labvorty.figura_unlimited.platform.forge.FiguraPlatformImpl;
import xox.labvorty.figura_unlimited.platform.forge.ServerConfigImpl;
import xox.labvorty.figura_unlimited.platform.forge.ServerNetworkPlatformImpl;

@Mod(FiguraUnlimitedMod.MOD_ID)
public final class FiguraUnlimitedModForge {
    public FiguraUnlimitedModForge() {
        ServerNetworkPlatform.register(
                ServerNetworkPlatformImpl::sendToPlayer,
                ServerNetworkPlatformImpl::canSend
        );
        ServerConfig.register(ServerConfigImpl::getMaxAvatarSize);

        FiguraUnlimitedMod.init();
        ForgeNetwork.init();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfigImpl.SPEC);
    }

    @Mod.EventBusSubscriber(modid = FiguraUnlimitedMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ClientSetup {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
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
        }
    }
}
