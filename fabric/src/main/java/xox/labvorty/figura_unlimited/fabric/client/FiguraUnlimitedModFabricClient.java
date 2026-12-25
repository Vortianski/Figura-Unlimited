package xox.labvorty.figura_unlimited.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import xox.labvorty.figura_unlimited.fabric.data.network.FabricClientNetwork;

public final class FiguraUnlimitedModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricClientNetwork.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            AvatarClientCommands.register(dispatcher);
        });
    }
}
