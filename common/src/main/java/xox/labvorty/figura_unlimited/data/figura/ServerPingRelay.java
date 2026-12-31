package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.data.network.AvatarPingPayload;
import xox.labvorty.figura_unlimited.data.network.AvatarPingRequestPayload;
import xox.labvorty.figura_unlimited.platform.ServerNetworkPlatform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerPingRelay {
    private final ServerConnection connection;
    private final ServerAvatarStorage storage;
    private final Map<UUID, Bucket> rates = new HashMap<>();
    private ServerTuning tuning = ServerTuning.DEFAULT;
    private Bucket global = new Bucket(tuning.pingDeliveriesPerSecond(), tuning.pingDeliveriesPerSecond());

    public void configure(ServerTuning tuning) {
        this.tuning = tuning;
        rates.clear();
        global = new Bucket(tuning.pingDeliveriesPerSecond(), tuning.pingDeliveriesPerSecond());
    }

    public ServerPingRelay(ServerConnection connection, ServerAvatarStorage storage) {
        this.connection = connection;
        this.storage = storage;
    }

    public void onPing(ServerPlayer sender, AvatarPingRequestPayload payload) {
        if (!connection.isActive(sender)) return;
        UUID owner = sender.getUUID();
        String hash = FallbackAvatarRegistry.resolvePingHash(storage.getHash(owner), payload.hash());
        if (hash == null) return;
        Bucket rate = rates.computeIfAbsent(owner, ignored -> new Bucket(tuning.pingRate(), tuning.pingBurst()));
        if (!rate.consume(1) || !PingLimits.valid(payload.data())) return;
        MinecraftServer server = sender.getServer();
        if (server == null) return;
        ArrayList<ServerPlayer> recipients = new ArrayList<ServerPlayer>();
        for (ServerPlayer recipient : server.getPlayerList().getPlayers()) {
            if (!payload.sync() && owner.equals(recipient.getUUID())) continue;
            if (connection.isActive(recipient) && ServerNetworkPlatform.canSend(recipient, AvatarPingPayload.TYPE)) recipients.add(recipient);
        }

        if (recipients.isEmpty() || !global.consume(recipients.size())) return;
        AvatarPingPayload outgoing = new AvatarPingPayload(owner, hash, payload.id(), payload.data());
        for (ServerPlayer recipient : recipients) ServerNetworkPlatform.sendToPlayer(recipient, outgoing);
    }

    public void onDisconnect(UUID owner) {
        rates.remove(owner);
    }

    public void clear() {
        rates.clear();
        global.reset();
    }

    private static final class Bucket {
        private final double rate, capacity;
        private double tokens;
        private long updated;

        Bucket(double rate, double capacity) {
            this.rate = rate; this.capacity = capacity; reset();
        }

        void reset() {
            tokens = capacity; updated = System.nanoTime();
        }

        boolean consume(int amount) {
            long now = System.nanoTime();
            tokens = Math.min(capacity, tokens + Math.max(0, now - updated) / 1_000_000_000.0 * rate);
            updated = now;
            if (tokens < amount) return false;
            tokens -= amount;
            return true;
        }
    }
}
