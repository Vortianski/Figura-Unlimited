package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.network.AvatarUploadChunkPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarUploadEndPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarUploadResultPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarUploadStartPayload;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;
import xox.labvorty.figura_unlimited.platform.FiguraPlatform;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class ClientAvatarSync {
    private static final int CHUNKS_PER_TICK = 8;
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(
            1,
            1,
            30,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(1),
            task -> {
                Thread t = new Thread(task,"Figura Unlimited upload");
                t.setDaemon(true);
                return t;
            }
    );
    private record Prepared(byte[] bytes, String hash) {}
    private static UUID activeUpload;
    private static long uploadStarted, cooldownUntil;
    private static CompoundTag pendingNbt, uploadedNbt;
    private static String pendingHash, uploadedHash;
    private static Future<Prepared> preparation;
    private static byte[] sending;
    private static int offset, index;
    private static boolean waitingResult;

    static {
        WORKER.allowCoreThreadTimeOut(true);
    }

    public static void uploadAvatar() {
        if (canUpload()) uploadAvatar(FiguraPlatform.getLocalAvatar());
    }

    public static void uploadAvatar(CompoundTag nbt) {
        if (!canUpload() || nbt == null) return;
        try {
            CompoundTag snapshot = nbt.copy();
            int limit = Math.min(ClientConnection.getMaxAvatarSize(), FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE);
            activeUpload = UUID.randomUUID(); uploadStarted = System.nanoTime(); pendingNbt = snapshot;
            preparation = WORKER.submit(() -> {
                byte[] data = AvatarCompression.compress(snapshot);
                if (data.length == 0 || data.length > limit) throw new IllegalArgumentException("Avatar exceeds server limit");
                return new Prepared(data, AvatarHash.calculate(data));
            });
        } catch (Exception e) {
            reset();
            FiguraUnlimitedMod.LOGGER.warn("Failed to prepare avatar upload", e);
        }
    }

    public static boolean canUpload() {
        return ClientConnection.isActive()
                && !isUploading()
                && !ClientAvatarDeletion.isPending()
                && !isOnCooldown()
                && channelsAvailable();
    }

    private static boolean channelsAvailable() {
        return ClientNetworkPlatform.canSend(AvatarUploadStartPayload.TYPE)
                && ClientNetworkPlatform.canSend(AvatarUploadChunkPayload.TYPE)
                && ClientNetworkPlatform.canSend(AvatarUploadEndPayload.TYPE);
    }
    public static void tick() {
        if (activeUpload == null) return;
        if (!ClientConnection.isActive()) {
            reset();
            return;
        }

        if (System.nanoTime() - uploadStarted >= FiguraUnlimitedMod.UPLOAD_TIMEOUT * 1_000_000L) {
            reset(); FiguraUnlimitedMod.LOGGER.warn("Avatar upload timed out"); return;
        }

        if (waitingResult) return;
        try {
            if (!channelsAvailable()) throw new IllegalStateException("Upload channels unavailable");
            if (preparation != null) {
                if (!preparation.isDone()) return;
                Prepared prepared = preparation.get();
                preparation = null;
                sending = prepared.bytes(); pendingHash = prepared.hash();
                if (sending.length > Math.min(ClientConnection.getMaxAvatarSize(), FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE)) throw new IllegalArgumentException("Avatar exceeds server limit");
                uploadStarted = System.nanoTime(); startCooldown();
                ClientNetworkPlatform.sendToServer(new AvatarUploadStartPayload(activeUpload, sending.length));
            }

            if (sending == null) return;
            for (int i = 0; i < CHUNKS_PER_TICK && offset < sending.length; i++) {
                int length = Math.min(FiguraUnlimitedMod.MAX_CHUNK_SIZE, sending.length - offset);
                ClientNetworkPlatform.sendToServer(new AvatarUploadChunkPayload(activeUpload, index++, Arrays.copyOfRange(sending, offset, offset + length)));
                offset += length;
            }

            if (offset == sending.length) {
                int size = sending.length; sending = null; waitingResult = true;
                uploadStarted = System.nanoTime();
                ClientNetworkPlatform.sendToServer(new AvatarUploadEndPayload(activeUpload));
                FiguraUnlimitedMod.LOGGER.info("Sent avatar upload: {} bytes, {} chunks", size, index);
            }
        } catch (Exception e) {
            reset();
            FiguraUnlimitedMod.LOGGER.error("Failed to upload avatar", e);
        }
    }

    public static void onUploadResult(AvatarUploadResultPayload payload) {
        if (!ClientConnection.isActive()
                || activeUpload == null
                || !activeUpload.equals(payload.transferId())
        ) return;

        if (payload.success() && waitingResult) {
            uploadedHash = pendingHash;
            uploadedNbt = pendingNbt;
        }

        reset();
        if (payload.success()) {
            FiguraUnlimitedMod.LOGGER.info("Avatar uploaded successfully");
        } else {
            FiguraUnlimitedMod.LOGGER.warn("Avatar upload failed: {}", payload.message());
        }
    }

    public static boolean isUploading() {
        return activeUpload != null;
    }

    public static int getUploadProgress() {
        if (waitingResult) return 101;
        if (sending == null) return -1;

        return (int)(100L * offset / sending.length);
    }

    public static void startCooldown() {
        cooldownUntil = System.nanoTime() + ClientConnection.getUploadCooldownMs() * 1_000_000L;
    }

    public static long getRemainingCooldown() {
        if (cooldownUntil == 0) return 0;
        long remaining = cooldownUntil - System.nanoTime();
        return remaining <= 0 ? 0 : (remaining + 999_999L) / 1_000_000L;
    }

    public static boolean isOnCooldown() {
        return getRemainingCooldown() > 0;
    }

    public static void onDisconnect() {
        reset();
        cooldownUntil = 0;
        clearUploadedRevision();
    }

    public static String getUploadedHash(CompoundTag nbt) {
        if (nbt == null || uploadedNbt == null || uploadedHash == null) return null;
        if (nbt == uploadedNbt) return uploadedHash;
        if (!nbt.equals(uploadedNbt)) return null;
        uploadedNbt = nbt;
        return uploadedHash;
    }

    public static void clearUploadedRevision() {
        uploadedNbt = null;
        uploadedHash = null;
    }

    public static void reset() {
        if (preparation != null) preparation.cancel(true);
        WORKER.purge();
        preparation = null;
        sending = null;
        offset = index = 0;
        waitingResult = false;
        activeUpload = null;
        uploadStarted = 0;
        pendingNbt = null;
        pendingHash = null;
    }
}
