package xox.labvorty.figura_unlimited.data.figura;

import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.network.AvatarDeleteRequestPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarDeleteResultPayload;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;

import java.util.UUID;

public final class ClientAvatarDeletion {
    private static UUID pending;
    private static long started;
    public static boolean isPending() { return pending != null; }
    public static boolean canDelete() {
        return ClientConnection.isActive()
                && !isPending()
                && !ClientAvatarSync.isUploading()
                && !ClientAvatarSync.isOnCooldown()
                && ClientNetworkPlatform.canSend(AvatarDeleteRequestPayload.TYPE);
    }

    public static void request() {
        if (!canDelete()) return;
        pending = UUID.randomUUID(); started = System.nanoTime();
        ClientAvatarSync.startCooldown();
        try {
            ClientNetworkPlatform.sendToServer(new AvatarDeleteRequestPayload(pending));
        } catch (Exception e) {
            reset();
            FiguraUnlimitedMod.LOGGER.error("Failed to request avatar deletion", e);
        }
    }

    public static void onResult(AvatarDeleteResultPayload payload) {
        if (!ClientConnection.isActive() || pending == null || !pending.equals(payload.requestId())) return;
        reset();

        if (payload.success()) {
            FiguraUnlimitedMod.LOGGER.info("Avatar deleted from server");
        } else {
            FiguraUnlimitedMod.LOGGER.warn("Avatar deletion failed: {}", payload.message());
        }
    }

    public static void tick() {
        if (pending != null && System.nanoTime() - started >= FiguraUnlimitedMod.UPLOAD_TIMEOUT * 1_000_000L) {
            reset();
            FiguraUnlimitedMod.LOGGER.warn("Avatar deletion timed out");
        }
    }

    public static void reset() {
        pending = null; started = 0;
    }
}
