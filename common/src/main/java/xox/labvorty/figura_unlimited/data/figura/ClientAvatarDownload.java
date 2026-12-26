package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.network.AvatarDownloadChunkPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarDownloadEndPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarDownloadStartPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarRequestPayload;
import xox.labvorty.figura_unlimited.platform.ClientNetworkPlatform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class ClientAvatarDownload {
    private static final Map<UUID, Pending> DOWNLOADS = new LinkedHashMap<>();
    private static long pendingBytes;

    public static boolean request(UUID owner, Consumer<CompoundTag> callback) {
        return requestWithHash(owner, (hash, nbt) -> callback.accept(nbt));
    }

    public static boolean requestWithHash(UUID owner, BiConsumer<String, CompoundTag> callback) {
        if (!ClientConnection.isActive()
                || !ClientNetworkPlatform.canSend(AvatarRequestPayload.TYPE)
                || DOWNLOADS.size() >= FiguraUnlimitedMod.MAX_PENDING_DOWNLOADS
        ) return false;
        UUID id = UUID.randomUUID();
        Pending p = new Pending(owner, callback);
        DOWNLOADS.put(id, p);

        return send(id, p, true);
    }

    private static boolean send(UUID id, Pending p, boolean metadata) {
        try {
            ClientNetworkPlatform.sendToServer(new AvatarRequestPayload(id, p.owner, metadata));
            return true;
        } catch (Exception e) {
            cancel(id);
            return false;
        }
    }

    public static void onStart(AvatarDownloadStartPayload packet) {
        if (!ClientConnection.isActive()) return;
        UUID id = packet.requestId();
        Pending p = DOWNLOADS.get(id);
        if (p == null) return;
        if (!p.owner.equals(packet.owner()) || p.expired()) {
            cancel(id);
            return;
        }

        String hash = packet.hash();
        int size = packet.totalSize();
        if (p.phase != Phase.METADATA && (p.phase != Phase.BODY || p.transfer != null)) {
            cancel(id);
            return;
        }

        if (size == 0 && hash.isEmpty()) {
            complete(id, p, "", null);
            return;
        }

        if (!ClientAvatarCache.validHash(hash)) {
            cancel(id);
            return;
        }

        if (p.phase == Phase.METADATA) {
            if (size != 0) {
                cancel(id);
                return;
            }

            p.hash = hash; p.phase = Phase.CACHE;

            return;
        }

        if (size <= 0
                || size > FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE
                || pendingBytes + size > FiguraUnlimitedMod.MAX_PENDING_DOWNLOAD_BYTES
        ) {
            cancel(id);
            return;
        }

        p.hash = hash;
        p.transfer = new AvatarUpload(id, size);
        pendingBytes += size;
    }

    public static void onChunk(AvatarDownloadChunkPayload packet) {
        if (!ClientConnection.isActive()) return;
        Pending p = DOWNLOADS.get(packet.requestId());
        if (p == null) return;
        if (p.phase != Phase.BODY
                || p.transfer == null
                || p.expired()
                || !p.transfer.append(packet.index(), packet.data())
        ) cancel(packet.requestId());
    }

    public static void onEnd(AvatarDownloadEndPayload packet) {
        if (!ClientConnection.isActive()) return;
        Pending p = DOWNLOADS.get(packet.requestId());
        if (p == null) return;
        if (p.phase != Phase.BODY
                || p.transfer == null
                || p.expired()
                || !p.transfer.isComplete()
        ) {
            cancel(packet.requestId());
            return;
        }

        p.phase = Phase.VERIFY;
    }

    public static void tick() {
        if (!ClientConnection.isActive()) return;
        boolean workerBusy = DOWNLOADS.values().stream().anyMatch(p -> p.work != null);
        for (var entry : new ArrayList<>(DOWNLOADS.entrySet())) {
            UUID id = entry.getKey(); Pending p = entry.getValue();
            if (DOWNLOADS.get(id) != p) continue;
            if (p.expired()) {
                cancel(id);
                continue;
            }

            if (p.phase != Phase.CACHE && p.phase != Phase.VERIFY) continue;
            if (p.work == null) {
                if (workerBusy) continue;
                String hash = p.hash;
                if (p.phase == Phase.CACHE) p.work = ClientAvatarCache.submit(() -> ClientAvatarCache.read(hash));
                else {
                    byte[] bytes = p.transfer.getData();
                    p.work = ClientAvatarCache.submit(() -> {
                        CompoundTag tag = ClientAvatarCache.decode(hash, bytes);
                        ClientAvatarCache.store(hash, bytes);
                        return tag;
                    });
                }
                workerBusy = p.work != null;
                continue;
            }

            if (!p.work.isDone()) continue;
            CompoundTag tag = null;
            try {
                tag = p.work.get();
            } catch (Exception e) {
                FiguraUnlimitedMod.LOGGER.debug("Avatar cache or validation failed", e);
            }

            p.work = null; workerBusy = false;
            if (tag != null) {
                FiguraUnlimitedMod.LOGGER.debug("Avatar {}: {}", p.owner, p.phase == Phase.CACHE ? "cache hit" : "download verified");
                complete(id, p, p.hash, tag);
            } else if (p.phase == Phase.CACHE) {
                p.phase = Phase.BODY;
                send(id, p, false);
            } else {
                cancel(id);
            }
        }
    }

    private static void complete(UUID id, Pending p, String hash, CompoundTag tag) {
        cancel(id);
        try {
            p.callback.accept(hash, tag);
        } catch (Exception e) {
            FiguraUnlimitedMod.LOGGER.warn("Avatar callback failed", e);
        }
    }

    private static void cancel(UUID id) {
        Pending p = DOWNLOADS.remove(id);
        if (p == null) return;
        if (p.transfer != null) pendingBytes -= p.transfer.getTotalSize();
        if (p.work != null) {
            p.work.cancel(true);
            ClientAvatarCache.purge();
        }
    }

    public static void reset() {
        for (UUID id : new ArrayList<>(DOWNLOADS.keySet())) cancel(id);
    }

    private static final class Pending {
        final UUID owner; final BiConsumer<String, CompoundTag> callback;
        final long created = System.nanoTime();
        Phase phase = Phase.METADATA; String hash; AvatarUpload transfer; Future<CompoundTag> work;

        Pending(UUID owner, BiConsumer<String, CompoundTag> callback) {
            this.owner = owner;
            this.callback = callback;
        }

        boolean expired() {
            return System.nanoTime() - created >= FiguraUnlimitedMod.DOWNLOAD_TIMEOUT * 1_000_000L;
        }
    }

    private enum Phase {
        METADATA,
        CACHE,
        BODY,
        VERIFY
    }
}
