package xox.labvorty.figura_unlimited.data.figura;

import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.network.ClientHelloPayload;
import xox.labvorty.figura_unlimited.data.network.ServerHelloPayload;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;

public final class ClientConnection {
    private static boolean active = false;
    private static int maxAvatarSize = 0;
    private static int uploadCooldownMs = (int) FiguraUnlimitedMod.UPLOAD_COOLDOWN;

    public static void onHello(ServerHelloPayload payload) {
        reset();

        if (payload.protocolVersion() != FiguraUnlimitedMod.VERSION) {
            FiguraUnlimitedMod.LOGGER.warn(
                    "Incompatible server protocol: {}. Expected: {}",
                    payload.protocolVersion(),
                    FiguraUnlimitedMod.VERSION
            );

            return;
        }

        if (payload.maxAvatarSize() <= 0) {
            FiguraUnlimitedMod.LOGGER.warn(
                    "Server provided an invalid avatar size limit"
            );

            return;
        }

        if (!ClientNetworkPlatform.canSend(ClientHelloPayload.TYPE)) {
            FiguraUnlimitedMod.LOGGER.warn(
                    "Server does not accept Figura Unlimited packets"
            );

            return;
        }

        int cooldown = payload.uploadCooldownMs();
        if (cooldown < 0 || cooldown > ServerTuning.MAX_COOLDOWN_MS) {
            FiguraUnlimitedMod.LOGGER.warn("Invalid server upload cooldown: {}", cooldown);
            return;
        }

        maxAvatarSize = payload.maxAvatarSize();
        uploadCooldownMs = cooldown;
        active = true;
        try {
            ClientNetworkPlatform.sendToServer(new ClientHelloPayload(FiguraUnlimitedMod.VERSION));
        } catch (RuntimeException e) {
            reset();
            FiguraUnlimitedMod.LOGGER.warn("Could not send Figura Unlimited handshake", e);
            return;
        }

        FiguraUnlimitedMod.LOGGER.info(
                "Figura Unlimited server detected. Avatar limit: {} bytes, upload cooldown: {} ms",
                maxAvatarSize, uploadCooldownMs
        );
    }

    public static int getUploadCooldownMs() {
        return uploadCooldownMs;
    }

    public static boolean isActive() {
        return active;
    }

    public static int getMaxAvatarSize() {
        return maxAvatarSize;
    }

    public static void reset() {
        active = false;
        maxAvatarSize = 0;
        uploadCooldownMs = (int) FiguraUnlimitedMod.UPLOAD_COOLDOWN;
    }
}