package xox.labvorty.figura_unlimited.neoforge.client;

import net.minecraft.client.Minecraft;
import org.figuramc.figura.FiguraMod;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.backend2.NetworkStuff;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.data.figura.PingLimits;
import xox.labvorty.figura_unlimited.data.network.AvatarPingPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarPingRequestPayload;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;

public final class ClientPingSync {
    public static void send(int id, boolean sync, byte[] data) {
        if (!ClientConnection.isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || AvatarManager.panic) return;
        Avatar avatar = AvatarManager.getLoadedAvatar(mc.player.getUUID());
        if (avatar == null || !avatar.loaded || !avatar.isHost || avatar.nbt == null) return;
        String hash = ServerAvatarClient.getPingHash(avatar);
        if (hash == null || !PingLimits.valid(data) || !ClientNetworkPlatform.canSend(AvatarPingRequestPayload.TYPE)) {
            if (sync && PingLimits.valid(data)) avatar.runPing(id, data);

            return;
        }
        try {
            ClientNetworkPlatform.sendToServer(new AvatarPingRequestPayload(hash, id, sync, data));
            NetworkStuff.pingsSent++;
            if (NetworkStuff.lastPing == 0) NetworkStuff.lastPing = FiguraMod.ticks;
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.debug("Failed to send Figura ping", e);
        }
    }

    public static void receive(AvatarPingPayload payload) {
        if (!ClientConnection.isActive() || AvatarManager.panic || !PingLimits.valid(payload.data())) return;
        Avatar avatar = AvatarManager.getLoadedAvatar(payload.owner());
        String hash = ServerAvatarClient.getPingHash(avatar);
        if (hash == null || !hash.equals(payload.hash())) return;
        avatar.runPing(payload.id(), payload.data());
        NetworkStuff.pingsReceived++;
        if (NetworkStuff.lastPing == 0) NetworkStuff.lastPing = FiguraMod.ticks;
    }
}
