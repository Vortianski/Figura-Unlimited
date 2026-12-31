package xox.labvorty.figura_unlimited.data.figura;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class FallbackAvatarRegistry {
    public static final String MARKER = "figura_unlimited_fallback_hash";

    private static final Set<String> HASHES = ConcurrentHashMap.newKeySet();

    private FallbackAvatarRegistry() {}

    public static void register(String hash) {
        if (hash == null || !hash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Invalid fallback avatar hash");
        }

        HASHES.add(hash);
    }

    public static boolean isMarked(CompoundTag avatar) {
        return avatar != null && avatar.contains(MARKER, Tag.TAG_STRING);
    }

    public static String getHash(CompoundTag avatar) {
        if (!isMarked(avatar)) {
            return null;
        }

        String hash = avatar.getString(MARKER);
        return HASHES.contains(hash) ? hash : null;
    }

    public static String resolvePingHash(String storedHash, String requestedHash) {
        if (requestedHash == null) {
            return null;
        }

        if (storedHash != null) {
            return storedHash.equals(requestedHash) ? storedHash : null;
        }

        return HASHES.contains(requestedHash) ? requestedHash : null;
    }
}
