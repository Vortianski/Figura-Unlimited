package xox.labvorty.figura_unlimited.fabric.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.avatar.local.LocalAvatarLoader;
import org.figuramc.figura.gui.widgets.lists.AvatarList;
import xox.labvorty.figura_unlimited.FiguraUnlimitedMod;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarDownload;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarCache;
import xox.labvorty.figura_unlimited.data.figura.ClientConnection;
import xox.labvorty.figura_unlimited.data.figura.ClientAvatarSync;
import xox.labvorty.figura_unlimited.data.figura.FallbackAvatarRegistry;
import xox.labvorty.figura_unlimited.data.network.AvatarUpdatePayload;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ServerAvatarClient {
    private static final long SECOND = 1_000_000_000L;
    private static final int MAX_REQUEST_ATTEMPTS = 2;
    private static final int MAX_APPLY_ATTEMPTS = 3;
    private static final int LOGIN_SETTLE_TICKS = 10;
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final Set<UUID> ONLINE = new HashSet<>();
    private static ClientLevel level;
    private static ClientPacketListener sessionConnection;
    private static ClientPacketListener localSelectionConnection;
    private static UUID sessionOwner;
    private static Boolean ownStored;
    private static int worldTicks;
    private static boolean ready;

    private static UUID localId() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? null : player.getUUID();
    }

    public static boolean isOwnStatusKnown() {
        return ownStored != null;
    }

    public static boolean hasOwnAvatar() {
        return Boolean.TRUE.equals(ownStored);
    }

    public static void onLocalSelection(boolean selected) {
        localSelectionConnection = selected ? Minecraft.getInstance().getConnection() : null;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!ClientConnection.isActive() || mc.level == null || mc.player == null || mc.getConnection() == null) {
            ready = false;
            worldTicks = 0;
            return;
        }

        UUID own = mc.player.getUUID();
        if (sessionConnection != mc.getConnection() || level != mc.level || !own.equals(sessionOwner)) {
            ClientAvatarCache.configure(mc.gameDirectory.toPath());
            STATES.clear();
            ONLINE.clear();
            ownStored = null;
            level = mc.level;
            sessionConnection = mc.getConnection();
            sessionOwner = own;
            worldTicks = 0;
            ready = false;
        }

        if (!ready) {
            if (++worldTicks < LOGIN_SETTLE_TICKS) return;
            ready = true;
            FiguraUnlimitedMod.LOGGER.info("Avatar synchronization ready for {}", own);
        }

        Set<UUID> onlineNow = new HashSet<>();
        mc.getConnection().getOnlinePlayers().forEach(info -> onlineNow.add(info.getProfile().getId()));
        onlineNow.add(own);
        for (UUID id : ONLINE) {
            if (!onlineNow.contains(id)) {
                STATES.remove(id);
                AvatarManager.clearAvatars(id);
            }
        }

        ONLINE.clear();
        ONLINE.addAll(onlineNow);
        if (AvatarManager.panic) return;
        requestAvatar(own);
        long now = System.nanoTime();
        for (var entry : new ArrayList<>(STATES.entrySet())) {
            UUID owner = entry.getKey();
            State state = entry.getValue();
            if (STATES.get(owner) != state || !ONLINE.contains(owner)) continue;
            advance(owner, state, now);
        }
    }

    public static void requestAvatar(UUID owner) {
        if (!ready || !ClientConnection.isActive() || AvatarManager.panic
                || owner == null || Minecraft.getInstance().level != level
                || !ONLINE.contains(owner)
        ) return;

        STATES.computeIfAbsent(owner, ignored -> new State());
    }

    private static void advance(UUID owner, State state, long now) {
        if (state.failed) return;
        if (!state.downloaded) {
            if (state.inFlight) {
                if (now - state.requestStarted < (FiguraUnlimitedMod.DOWNLOAD_TIMEOUT + 1000L) * 1_000_000L) return;
                state.inFlight = false;
                state.nextAction = now + SECOND;
            }

            if (now < state.nextAction) return;
            if (state.requestAttempts >= MAX_REQUEST_ATTEMPTS) {
                fail(owner, state, "download did not complete");
                return;
            }

            startRequest(owner, state, now);

            return;
        }
        if (!state.hasAvatar) {
            if (!state.absenceHandled) {
                state.absenceHandled = true;
                if (!owner.equals(localId()) || !isSelectedLocal()) {
                    AvatarManager.clearAvatars(owner);
                }
            }

            return;
        }

        boolean local = owner.equals(localId());
        Avatar current = AvatarManager.getLoadedAvatar(owner);
        if (local && isSelectedLocal()) return;

        if (state.deferred) {
            state.deferred = false;
            state.downloaded = false;
            state.nextAction = now;

            return;
        }

        if (state.applied != null && current == state.applied) {
            if (!current.loaded) {
                if (now - state.appliedAt > 30 * SECOND) fail(owner, state, "Figura model loading timed out");
                return;
            }
            if (current.nbt != null) {
                if (!state.confirmed) {
                    state.confirmed = true;
                    FiguraUnlimitedMod.LOGGER.debug(
                            "Stored avatar loaded for {} (renderer: {}, host: {})",
                            owner,
                            current.renderer != null,
                            current.isHost
                    );

                    if (!local) state.nbt = null;
                }

                return;
            }

            if (now - state.appliedAt < 5 * SECOND) return;
            fail(owner, state, "Figura finished loading with null NBT; inspect the preceding Figura error");

            return;
        }

        if (state.nbt == null) {
            if (!local && state.confirmed && !state.refetchedAfterClear) {
                state.refetchedAfterClear = true;
                state.downloaded = false;
                state.confirmed = false;
                state.applied = null;
                state.requestAttempts = 0;
                state.nextAction = now + SECOND;
            } else if (!local && state.confirmed) {
                fail(owner, state, "previously loaded remote avatar was removed again");
            }

            return;
        }
        if (now < state.nextAction) return;
        if (state.applyAttempts >= MAX_APPLY_ATTEMPTS) {
            fail(owner, state, "Figura repeatedly removed the applied avatar");

            return;
        }

        state.applyAttempts++;
        state.confirmed = false;
        state.appliedAt = now;
        state.nextAction = now + SECOND;
        FiguraUnlimitedMod.LOGGER.debug("Applying stored avatar for {} (attempt {})", owner, state.applyAttempts);
        try {
            if (local && localSelectionConnection != sessionConnection && LocalAvatarLoader.getLastLoadedPath() != null) {
                LocalAvatarLoader.loadAvatar(null, null);
                AvatarList.selectedEntry = null;
            }

            AvatarManager.setAvatar(owner, state.nbt.copy());
            Avatar after = AvatarManager.getLoadedAvatar(owner);
            state.applied = after != current ? after : null;
            if (state.applied == null) {
                FiguraUnlimitedMod.LOGGER.warn("Figura returned no new avatar after applying {}", owner);
            }
        } catch (Exception e) {
            fail(owner, state, "exception during avatar application");
            FiguraUnlimitedMod.LOGGER.error("Failed to apply stored avatar for {}", owner, e);
        }
    }

    private static void startRequest(UUID owner, State state, long now) {
        state.inFlight = true;
        state.requestStarted = now;
        state.requestAttempts++;
        int attempt = state.requestAttempts;
        FiguraUnlimitedMod.LOGGER.debug("Requesting stored avatar for {} (attempt {})", owner, attempt);
        boolean sent = ClientAvatarDownload.requestWithHash(owner, (hash, nbt) -> {
            if (!ready
                    || !ClientConnection.isActive()
                    || STATES.get(owner) != state
                    || !state.inFlight
                    || state.requestAttempts != attempt
            ) return;
            state.inFlight = false;
            state.downloaded = true;
            state.hasAvatar = nbt != null;
            state.nbt = nbt;
            state.hash = hash;
            state.nextAction = System.nanoTime();
            if (owner.equals(localId())) ownStored = state.hasAvatar;
            FiguraUnlimitedMod.LOGGER.debug(
                    "Stored avatar response for {}: {}",
                    owner,
                    nbt == null ? "not present" : "NBT received"
            );
        });

        if (!sent) {
            state.inFlight = false;
            state.nextAction = now + SECOND;
            FiguraUnlimitedMod.LOGGER.warn("Could not send avatar request for {}", owner);
        }
    }

    private static boolean isSelectedLocal() {
        return localSelectionConnection != null
                && localSelectionConnection == Minecraft.getInstance().getConnection()
                && LocalAvatarLoader.getLastLoadedPath() != null
                && LocalAvatarLoader.getLoadError() == null;
    }

    public static void onUpdate(AvatarUpdatePayload payload) {
        if (!ClientConnection.isActive() || !ready) return;
        String hash = payload.hash();
        if (!hash.isEmpty() && !hash.matches("[0-9a-f]{64}")) return;
        UUID owner = payload.owner();
        boolean local = owner.equals(localId());
        State previous = STATES.get(owner);
        if (!local && previous == null) return;
        boolean selected = local && isSelectedLocal();
        State next = new State();
        STATES.put(owner, next);
        if (local) {
            ownStored = !hash.isEmpty();
            if (hash.isEmpty()) ClientAvatarSync.clearUploadedRevision();
        }

        if (hash.isEmpty()) {
            next.downloaded = true;
            next.absenceHandled = true;
            if (!selected) AvatarManager.clearAvatars(owner);
        } else if (selected) {
            next.downloaded = true;
            next.hasAvatar = true;
            next.deferred = true;
        }
    }

    public static boolean isFallbackAllowed(UUID owner) {
        if (!ClientConnection.isActive()) {
            return true;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (owner == null || !ready || minecraft.getConnection() != sessionConnection
                || minecraft.level != level || !ONLINE.contains(owner)
                || (owner.equals(localId()) && isSelectedLocal())) {
            return false;
        }

        State state = STATES.get(owner);
        return state != null && state.downloaded && !state.hasAvatar
                && state.absenceHandled && !state.failed;
    }

    public static String getPingHash(Avatar avatar) {
        if (avatar == null
                || !avatar.loaded
                || avatar.nbt == null
                || !ready
                || !ClientConnection.isActive()
        ) return null;

        UUID owner = avatar.owner;
        String fallbackHash = FallbackAvatarRegistry.getHash(avatar.nbt);

        if (fallbackHash != null && isFallbackAllowed(owner)) {
            return fallbackHash;
        }

        if (owner.equals(localId())) {
            if (!hasOwnAvatar()) return null;
            if (isSelectedLocal()) return ClientAvatarSync.getUploadedHash(avatar.nbt);
        }

        State state = STATES.get(owner);
        if (state == null || !state.hasAvatar || !state.confirmed || state.failed || state.applied != avatar) return null;

        return state.hash;
    }

    private static void fail(UUID owner, State state, String reason) {
        state.failed = true;
        state.inFlight = false;
        state.nbt = null;
        FiguraUnlimitedMod.LOGGER.warn("Stopped automatic avatar restoration for {}: {}", owner, reason);
    }

    public static void reloadOwnAvatar() {
        if (!ClientConnection.isActive()) return;
        UUID owner = localId();
        if (owner == null) return;
        onLocalSelection(false);
        LocalAvatarLoader.loadAvatar(null, null);
        AvatarList.selectedEntry = null;
        AvatarManager.localUploaded = true;
        AvatarManager.clearAvatars(owner);
        State state = STATES.get(owner);
        if (state != null && state.inFlight && !state.failed) return;
        invalidate(owner);
        requestAvatar(owner);
    }

    public static void invalidate(UUID owner) {
        STATES.remove(owner);
    }

    public static void reset() {
        STATES.clear();
        ONLINE.clear();
        ownStored = null;
        sessionOwner = null;
        sessionConnection = null;
        localSelectionConnection = null;
        level = null;
        worldTicks = 0;
        ready = false;
    }

    private static final class State {
        boolean inFlight, downloaded, hasAvatar, deferred, confirmed, failed, refetchedAfterClear, absenceHandled;
        int requestAttempts, applyAttempts;
        long requestStarted, nextAction, appliedAt;
        CompoundTag nbt;
        String hash;
        Avatar applied;
    }
}
