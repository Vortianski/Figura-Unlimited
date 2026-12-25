package xox.labvorty.figura_unlimited.fabric.client;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import xox.labvorty.figura_unlimited.platform.FiguraPlatform;

import java.util.Locale;

public final class AvatarClientCommands {
    public static void register(CommandDispatcher<FabricClientCommandSource> commandDispatcher) {
        commandDispatcher.register(
                ClientCommandManager.literal("figura_unlimited_client")
                        .then(
                                ClientCommandManager.literal("profiler")
                                        .executes(context -> {
                                            Minecraft minecraft = Minecraft.getInstance();
                                            ClientPacketListener clientPacketListener = minecraft.getConnection();

                                            if (clientPacketListener == null) {
                                                return 0;
                                            }

                                            FabricClientCommandSource source = context.getSource();

                                            source.sendFeedback(Component.literal("Figura: Unlimited profiler:"));

                                            for (PlayerInfo playerInfo : clientPacketListener.getOnlinePlayers()) {
                                                double milliseconds = FiguraPlatform.getProfiler(
                                                        playerInfo.getProfile().getId()
                                                ) / 1_000_000.0;
                                                source.sendFeedback(Component.literal(
                                                        playerInfo.getProfile().getName()
                                                                + " Processing time: "
                                                                + String.format(Locale.ROOT, "%.2f ms/s", milliseconds)
                                                ));
                                            }

                                            return 1;
                                        })
                        )
        );
    }

}