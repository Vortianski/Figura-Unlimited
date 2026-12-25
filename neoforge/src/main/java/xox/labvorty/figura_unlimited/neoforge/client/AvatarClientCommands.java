package xox.labvorty.figura_unlimited.neoforge.client;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import xox.labvorty.figura_unlimited.platform.FiguraPlatform;

import java.util.Locale;

public final class AvatarClientCommands {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
                Commands.literal("figura_unlimited_client")
                        .then(
                                Commands.literal("profiler")
                                        .executes(context -> {
                                            Minecraft minecraft = Minecraft.getInstance();
                                            ClientPacketListener clientPacketListener = minecraft.getConnection();

                                            if (clientPacketListener == null || minecraft.player == null) {
                                                return 0;
                                            }

                                            minecraft.player.sendSystemMessage(Component.literal("Figura: Unlimited profiler:"));

                                            for (PlayerInfo playerInfo : clientPacketListener.getOnlinePlayers()) {
                                                double milliseconds = FiguraPlatform.getProfiler(playerInfo.getProfile().getId()) / 1_000_000.0;

                                                minecraft.player.sendSystemMessage(Component.literal(
                                                        playerInfo.getProfile().getName()
                                                                + " △ Processing time: "
                                                                + String.format(Locale.ROOT, "%.2f ms/s", milliseconds)
                                                ));
                                            }

                                            return 1;
                                        })
                        )
        );
    }
}
