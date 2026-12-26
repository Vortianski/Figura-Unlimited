package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.network.ClientHelloPayload;
import xox.labvorty.figura_unlimited.data.network.ServerHelloPayload;
import xox.labvorty.figura_unlimited.platform.ServerConfig;
import xox.labvorty.figura_unlimited.platform.ServerNetworkPlatform;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class ServerConnection {
    private final Set<UUID> connectedPlayers = new HashSet<>();

    public void onJoin(ServerPlayer player, int uploadCooldownMs) {
        connectedPlayers.remove(player.getUUID());

        if (!ServerNetworkPlatform.canSend(
                player,
                ServerHelloPayload.TYPE
        )) {
            return;
        }

        ServerNetworkPlatform.sendToPlayer(
                player,
                new ServerHelloPayload(
                        FiguraUnlimitedMod.VERSION,
                        ServerConfig.getMaxAvatarSize(),
                        uploadCooldownMs
                )
        );

        FiguraUnlimitedMod.LOGGER.debug(
                "Sent handshake to {}",
                player.getGameProfile().getName()
        );
    }

    public void onHello(
            ServerPlayer player,
            ClientHelloPayload payload
    ) {
        if (payload.protocolVersion() != FiguraUnlimitedMod.VERSION) {
            connectedPlayers.remove(player.getUUID());

            FiguraUnlimitedMod.LOGGER.warn(
                    "Player {} uses an incompatible protocol: {}",
                    player.getGameProfile().getName(),
                    payload.protocolVersion()
            );

            return;
        }

        if (!ServerNetworkPlatform.canSend(
                player,
                ServerHelloPayload.TYPE
        )) {
            return;
        }

        if (connectedPlayers.add(player.getUUID())) {
            FiguraUnlimitedMod.LOGGER.info(
                    "{} supports Figura Unlimited",
                    player.getGameProfile().getName()
            );
        }
    }

    public void onDisconnect(ServerPlayer player) {
        connectedPlayers.remove(player.getUUID());
    }

    public boolean isActive(ServerPlayer player) {
        return connectedPlayers.contains(player.getUUID());
    }

    public void clear() {
        connectedPlayers.clear();
    }
}