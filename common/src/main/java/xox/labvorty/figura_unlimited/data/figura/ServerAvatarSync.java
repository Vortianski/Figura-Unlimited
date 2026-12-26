package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.network.*;
import xox.labvorty.figura_unlimited.platform.ServerConfig;
import xox.labvorty.figura_unlimited.platform.ServerNetworkPlatform;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

public final class ServerAvatarSync {
    private final ServerConnection connection;
    private final ServerAvatarStorage storage = new ServerAvatarStorage();
    private final ServerPingRelay pings;
    private final Map<UUID, AvatarUpload> uploads = new HashMap<>();
    private final Map<UUID, Long> lastUpload = new HashMap<>();
    private final Map<UUID, DownloadRate> downloadRates = new HashMap<>();
    private long pendingBytes;
    private final ArrayDeque<Download> downloads = new ArrayDeque<>();
    private long queuedBytes;
    private ServerTuning tuning = ServerTuning.DEFAULT;
    private static final int MAX_STORAGE_JOBS = 128;
    private ThreadPoolExecutor worker;
    private final ArrayDeque<Job<?>> jobs = new ArrayDeque<>();
    private final Set<UUID> committing = new HashSet<>();
    private final Set<UUID> deleting = new HashSet<>();
    private final ArrayList<Read> reads = new ArrayList<>();

    private <T> boolean submit(Callable<T> work, Consumer<T> completion) {
        if (worker == null || jobs.size() >= MAX_STORAGE_JOBS) return false;
        try {
            jobs.addLast(new Job<>(worker.submit(work), completion));
            return true;
        } catch (RejectedExecutionException e) {
            return false;
        }
    }

    private void finishJobs() {
        for (int i = 0; i < 32 && !jobs.isEmpty() && jobs.peekFirst().future().isDone(); i++) {
            Job<?> job = jobs.removeFirst();
            try {
                job.finish();
            } catch (Exception e) {
                FiguraUnlimitedMod.LOGGER.warn("Avatar storage completion failed", e);
            }
        }
    }
    private boolean current(ServerPlayer player) {
        return player.getServer() != null
                && player.getServer().getPlayerList().getPlayer(player.getUUID()) == player
                && connection.isActive(player);
    }
    private void invalidateDownloads(UUID owner) {
        for (Read read : reads) if (read.owner.equals(owner)) read.cancelled = true;
        downloads.removeIf(d -> {
            if (!d.avatar.owner().equals(owner)) return false;
            queuedBytes -= d.avatar.size(); return true;
        });
    }

    public ServerAvatarSync(ServerConnection connection) {
        this.connection = connection;
        this.pings = new ServerPingRelay(connection, storage);
    }

    public void initialize(MinecraftServer server) {
        clear();
        tuning = ServerTuning.load(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT));
        storage.setStorageBudget(tuning.storageBytes());
        pings.configure(tuning);
        storage.initialize(server);
        worker = new ThreadPoolExecutor(
                1,
                1,
                0,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(MAX_STORAGE_JOBS), task -> {
                    Thread thread = new Thread(task, "Figura Unlimited server storage");
                    thread.setDaemon(true);
                    return thread;
                }
        );
    }

    public ServerTuning getTuning() {
        return tuning;
    }

    public int getPendingStorageJobs() {
        return jobs.size();
    }

    public int getPendingUploads() {
        return uploads.size() + committing.size();
    }

    public int getQueuedDownloads() {
        return downloads.size() + reads.size();
    }

    public long getPendingBytes() {
        return pendingBytes;
    }

    public long getQueuedBytes() {
        return queuedBytes;
    }

    public boolean adminDelete(MinecraftServer server, UUID owner, Consumer<Boolean> completion) {
        if (!storage.isInitialized()
                || deleting.contains(owner)
                || (!storage.contains(owner)
                && !committing.contains(owner)
                && !uploads.containsKey(owner))
        ) return false;
        if (!queueDelete(server, owner, completion)) return false;
        AvatarUpload cancelled = uploads.get(owner);
        cancel(owner);
        ServerPlayer player = server.getPlayerList().getPlayer(owner);
        if (cancelled != null && player != null) result(player, cancelled.getTransferId(), false, "Upload cancelled by an administrator");

        return true;
    }

    private boolean queueDelete(MinecraftServer server, UUID owner, Consumer<Boolean> completion) {
        if (deleting.contains(owner)) return false;
        if (!submit(() -> storage.remove(owner), success -> {
            deleting.remove(owner);
            boolean removed = Boolean.TRUE.equals(success);
            if (removed) {
                invalidateDownloads(owner);
                broadcastUpdate(server, owner, "");
            }
            completion.accept(removed);
        })) return false;
        deleting.add(owner);

        return true;
    }

    public ServerAvatarStorage getStorage() {
        return storage;
    }

    private boolean takeMutationSlot(UUID owner) {
        long now = System.nanoTime();
        Long previous = lastUpload.get(owner);
        if (previous != null && now - previous < tuning.uploadCooldownMs() * 1_000_000L) return false;
        lastUpload.put(owner, now);

        return true;
    }

    public void onStart(ServerPlayer player, AvatarUploadStartPayload payload) {
        if (!connection.isActive(player)) return;
        UUID owner = player.getUUID(), id = payload.transferId();
        int size = payload.totalSize();
        if (!storage.isInitialized()) {
            result(player, id, false, "Avatar storage unavailable");
            return;
        }

        if (uploads.containsKey(owner)
                || committing.contains(owner)
                || deleting.contains(owner)
        ) {
            result(player, id, false, "Avatar operation already in progress");
            return;
        }

        if (!takeMutationSlot(owner)) {
            result(player, id, false, "Upload cooldown is active");
            return;
        }

        if (size <= 0
                || size > ServerConfig.getMaxAvatarSize()
                || size > FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE
        ) {
            result(player, id, false, "Invalid avatar size");
            return;
        }

        if (pendingBytes + size > tuning.pendingUploadBytes()) {
            result(player, id, false, "Server upload capacity reached");
            return;
        }

        uploads.put(owner, new AvatarUpload(id, size));
        pendingBytes += size;
    }

    public void onChunk(ServerPlayer player, AvatarUploadChunkPayload payload) {
        if (!connection.isActive(player)) return;
        AvatarUpload upload = uploads.get(player.getUUID());
        if (upload == null || !upload.getTransferId().equals(payload.transferId())) return;
        if (upload.hasExpired() || !upload.append(payload.index(), payload.data())) {
            cancel(player.getUUID());
            result(player, payload.transferId(), false, "Invalid or expired avatar transfer");
        }
    }

    public void onEnd(ServerPlayer player, AvatarUploadEndPayload payload) {
        if (!connection.isActive(player)) return;
        UUID owner = player.getUUID();
        AvatarUpload upload = uploads.get(owner);
        if (upload == null || !upload.getTransferId().equals(payload.transferId())) return;
        if (!upload.isComplete() || upload.hasExpired()) {
            cancel(owner); result(player, payload.transferId(), false, "Incomplete or expired transfer");
            return;
        }

        byte[] data = upload.getData();
        if (data.length > ServerConfig.getMaxAvatarSize()) {
            cancel(owner); result(player, payload.transferId(), false, "Avatar exceeds server limit");
            return;
        }

        UUID transferId = payload.transferId();
        MinecraftServer server = player.getServer();
        uploads.remove(owner);
        committing.add(owner);
        boolean accepted = submit(() -> {
            String hash;
            try {
                AvatarCompression.decompress(data); hash = AvatarHash.calculate(data);
            } catch (Exception e) {
                return new Commit(null, "Invalid avatar NBT");
            }
            if (!storage.put(new AvatarData(owner, hash, data))) return new Commit(null, "Storage full or unavailable");

            return new Commit(hash, null);
        }, commit -> {
            pendingBytes -= data.length;
            committing.remove(owner);
            boolean success = commit != null && commit.hash() != null;
            if (current(player)) result(player, transferId, success, success ? "Avatar uploaded successfully" : commit == null ? "Storage job failed" : commit.error());
            if (success && commit.hash().equals(storage.getHash(owner))) {
                broadcastUpdate(server, owner, commit.hash());
                FiguraUnlimitedMod.LOGGER.info("Stored avatar for {} ({} bytes, hash: {})", owner, data.length, commit.hash());
            }
        });

        if (!accepted) {
            committing.remove(owner); pendingBytes -= data.length;
            result(player, transferId, false, "Server storage queue full");
        }
    }

    public void onDelete(ServerPlayer player, AvatarDeleteRequestPayload payload) {
        if (!connection.isActive(player) || !ServerNetworkPlatform.canSend(player, AvatarDeleteResultPayload.TYPE)) return;
        UUID owner = player.getUUID();
        String error = null;
        if (uploads.containsKey(owner) || committing.contains(owner) || deleting.contains(owner)) {
            error = "Avatar operation in progress";
        } else if (!takeMutationSlot(owner)) {
            error = "Avatar cooldown is active";
        } else if (queueDelete(player.getServer(), owner, success -> {
            if (current(player) && ServerNetworkPlatform.canSend(player, AvatarDeleteResultPayload.TYPE)) {
                ServerNetworkPlatform.sendToPlayer(
                        player,
                        new AvatarDeleteResultPayload(
                                payload.requestId(),
                                success,
                                success ? "Avatar deleted" : "Avatar storage unavailable"
                        )
                );
            }
        })) {
            return;
        } else {
            error = "Server storage queue full";
        }

        ServerNetworkPlatform.sendToPlayer(
                player,
                new AvatarDeleteResultPayload(
                        payload.requestId(),
                        false,
                        error
                )
        );
    }

    public void onPlayerReady(ServerPlayer player) {
        if (!connection.isActive(player)) return;
        if (!storage.isInitialized()) return;
        String hash = storage.getHash(player.getUUID());
        broadcastUpdate(player, hash == null ? "" : hash);
    }

    private void broadcastUpdate(ServerPlayer owner, String hash) {
        broadcastUpdate(owner.getServer(), owner.getUUID(), hash);
    }

    private void broadcastUpdate(MinecraftServer server, UUID owner, String hash) {
        AvatarUpdatePayload update = new AvatarUpdatePayload(owner, hash);
        for (ServerPlayer recipient : server.getPlayerList().getPlayers()) {
            if (connection.isActive(recipient) && ServerNetworkPlatform.canSend(recipient, AvatarUpdatePayload.TYPE)) {
                try {
                    ServerNetworkPlatform.sendToPlayer(recipient, update);
                } catch (Exception e) {
                    FiguraUnlimitedMod.LOGGER.debug("Could not send avatar update", e);
                }
            }
        }
    }

    public void onPing(ServerPlayer player, AvatarPingRequestPayload payload) {
        pings.onPing(player, payload);
    }

    public void onRequest(ServerPlayer player, AvatarRequestPayload payload) {
        if (!connection.isActive(player) || !canDownload(player)) return;
        DownloadRate rate = downloadRates.computeIfAbsent(player.getUUID(), ignored -> new DownloadRate());
        rate.refresh();
        if (rate.requests++ >= 32) return;
        if (player.getServer().getPlayerList().getPlayer(payload.owner()) == null) return;
        if (payload.metadataOnly()) {
            String hash = storage.getHash(payload.owner());
            ServerNetworkPlatform.sendToPlayer(
                    player,
                    new AvatarDownloadStartPayload(
                            payload.requestId(),
                            payload.owner(),
                            hash == null ? "" : hash,
                            0
                    )
            );

            return;
        }

        if (downloads.size() + reads.size() >= tuning.queuedTransfers()
                || downloads.stream().filter(d -> d.player == player).count() + reads.stream().filter(r -> r.player == player).count() >= 16
                || downloads.stream().anyMatch(d -> d.player == player && d.id.equals(payload.requestId()))
                || reads.stream().anyMatch(r -> r.player == player && r.requestId.equals(payload.requestId()))
        ) return;

        ServerAvatarStorage.Entry entry = storage.getEntry(payload.owner());
        if (entry == null) {
            unavailable(player, payload);
            return;
        }

        String hash = entry.hash();
        long length = entry.size();
        if (length <= 0 || length > FiguraUnlimitedMod.MAX_DOWNLOAD_SIZE) { unavailable(player, payload); return; }
        int size = (int) length;
        if (rate.bytes > 0 && rate.bytes + size > 8L * 1024 * 1024) return;
        if (queuedBytes + size > tuning.queuedDownloadBytes()) return;
        Read read = new Read(player, payload.requestId(), payload.owner(), hash, size);
        if (!submit(() -> storage.get(read.owner, read.hash, read.size), avatar -> {
            reads.remove(read);
            if (read.cancelled || !current(player) || !canDownload(player)
                    || System.nanoTime() - read.created >= 25_000_000_000L
                    || player.getServer().getPlayerList().getPlayer(read.owner) == null
            ) {
                queuedBytes -= read.size; return;
            }

            String currentHash = storage.getHash(read.owner);
            if (!read.hash.equals(currentHash)) {
                queuedBytes -= read.size;
                if (currentHash == null) unavailable(player, payload);

                return;
            }

            if (avatar == null || avatar.size() > read.size) {
                queuedBytes -= read.size;
                unavailable(player, payload); return;
            }

            queuedBytes += avatar.size() - read.size;
            downloads.addLast(new Download(player, read.requestId, avatar, read.created));
        })) return;

        reads.add(read);
        queuedBytes += size;
        rate.bytes += size;
    }

    private void tickDownloads() {
        for (int i = 0; i < tuning.chunksPerTick() && !downloads.isEmpty(); i++) {
            Download d = downloads.removeFirst();
            boolean retain = false;

            try {
                if (!current(d.player) || !canDownload(d.player)
                        || System.nanoTime() - d.created >= 25_000_000_000L
                        || !d.avatar.hash().equals(storage.getHash(d.avatar.owner()))
                ) continue;

                byte[] data = d.avatar.data();
                if (d.offset == 0) ServerNetworkPlatform.sendToPlayer(
                        d.player,
                        new AvatarDownloadStartPayload(
                                d.id,
                                d.avatar.owner(),
                                d.avatar.hash(),
                                data.length
                        )
                );

                int length = Math.min(FiguraUnlimitedMod.MAX_CHUNK_SIZE, data.length - d.offset);
                ServerNetworkPlatform.sendToPlayer(
                        d.player,
                        new AvatarDownloadChunkPayload(
                                d.id,
                                d.index++,
                                Arrays.copyOfRange(
                                        data,
                                        d.offset,
                                        d.offset + length
                                )
                        )
                );

                d.offset += length;
                if (d.offset == data.length){
                    ServerNetworkPlatform.sendToPlayer(
                            d.player,
                            new AvatarDownloadEndPayload(d.id)
                    );
                } else {
                    downloads.addLast(d); retain = true;
                }
            } catch (Exception e) {
                FiguraUnlimitedMod.LOGGER.debug("Avatar transfer interrupted", e);
            } finally {
                if (!retain) queuedBytes -= d.avatar.size();
            }
        }
    }

    private boolean canDownload(ServerPlayer player) {
        return ServerNetworkPlatform.canSend(player, AvatarDownloadStartPayload.TYPE)
                && ServerNetworkPlatform.canSend(player, AvatarDownloadChunkPayload.TYPE)
                && ServerNetworkPlatform.canSend(player, AvatarDownloadEndPayload.TYPE);
    }

    private void unavailable(ServerPlayer player, AvatarRequestPayload payload) {
        ServerNetworkPlatform.sendToPlayer(
                player,
                new AvatarDownloadStartPayload(
                        payload.requestId(),
                        payload.owner(),
                        "",
                        0
                )
        );
    }

    private void result(ServerPlayer player, UUID id, boolean success, String message) {
        if (ServerNetworkPlatform.canSend(player, AvatarUploadResultPayload.TYPE)) {
            try {
                ServerNetworkPlatform.sendToPlayer(
                        player,
                        new AvatarUploadResultPayload(
                                id,
                                success,
                                message
                        )
                );
            } catch (Exception e) {
                FiguraUnlimitedMod.LOGGER.debug("Could not send upload result", e);
            }
        }
    }

    private void cancel(UUID owner) {
        AvatarUpload removed = uploads.remove(owner);
        if (removed != null) pendingBytes -= removed.getTotalSize();
    }

    public void tick() {
        finishJobs();
        tickDownloads();
        var iterator = uploads.entrySet().iterator();
        while (iterator.hasNext()) {
            AvatarUpload upload = iterator.next().getValue();
            if (upload.hasExpired()) {
                pendingBytes -= upload.getTotalSize(); iterator.remove();
            }
        }
    }

    public void onDisconnect(ServerPlayer player) {
        for (Read read : reads) if (read.player == player) read.cancelled = true;
        downloads.removeIf(d -> { if (d.player != player) return false;
            queuedBytes -= d.avatar.size();
            return true;
        });

        pings.onDisconnect(player.getUUID());
        cancel(player.getUUID());
        lastUpload.remove(player.getUUID());
        downloadRates.remove(player.getUUID());
    }

    public void clear() {
        if (worker != null) {
            worker.shutdown();
            boolean interrupted = false;

            while (!worker.isTerminated()) {
                try {
                    if (!worker.awaitTermination(10, TimeUnit.SECONDS))
                        FiguraUnlimitedMod.LOGGER.warn("Waiting for Figura Unlimited storage jobs to finish");
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }

            worker = null;
            if (interrupted) Thread.currentThread().interrupt();
        }

        jobs.clear();
        reads.clear();
        committing.clear();
        deleting.clear();
        downloads.clear();
        queuedBytes = 0;
        pings.clear();
        uploads.clear();
        lastUpload.clear();
        downloadRates.clear();
        pendingBytes = 0;
        storage.clear();
    }

    private static final class DownloadRate {
        long started = System.nanoTime(), bytes; int requests;
        void refresh() { long now = System.nanoTime(); if (now - started >= 1_000_000_000L) { started = now; requests = 0; bytes = 0; } }
    }

    private record Job<T>(Future<T> future, Consumer<T> completion) {
        void finish() {
            T value = null;
            try { value = future.get(); }
            catch (Exception e) { FiguraUnlimitedMod.LOGGER.warn("Avatar storage job failed", e); }
            completion.accept(value);
        }
    }

    private static final class Read {
        final ServerPlayer player; final UUID requestId, owner; final String hash; final int size;
        final long created = System.nanoTime(); boolean cancelled;
        Read(ServerPlayer player, UUID requestId, UUID owner, String hash, int size) {
            this.player = player; this.requestId = requestId; this.owner = owner; this.hash = hash; this.size = size;
        }
    }

    private record Commit(String hash, String error) {}

    private static final class Download {
        final ServerPlayer player; final UUID id; final AvatarData avatar;
        final long created; int offset, index;
        Download(ServerPlayer player, UUID id, AvatarData avatar, long created) {
            this.player = player; this.id = id; this.avatar = avatar; this.created = created;
        }
    }
}
