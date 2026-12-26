package xox.labvorty.figura_unlimited.platform;

import net.minecraft.nbt.CompoundTag;

import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

public final class FiguraPlatform {
    private static volatile Implementation implementation;

    public static void register(
            Supplier<CompoundTag> localAvatar,
            BiConsumer<UUID, CompoundTag> loadAvatar,
            Consumer<UUID> removeAvatar,
            Consumer<Boolean> setUploaded,
            PingHandler runPing,
            ToLongFunction<UUID> profiler
    ) {
        implementation = new Implementation(localAvatar, loadAvatar, removeAvatar, setUploaded, runPing, profiler);
    }

    private static Implementation getImplementation() {
        return Objects.requireNonNull(implementation, "Figura platform is not registered");
    }

    public static CompoundTag getLocalAvatar() {
        return getImplementation().localAvatar().get();
    }

    public static void loadAvatar(UUID uuid, CompoundTag compoundTag) {
        getImplementation().loadAvatar().accept(uuid, compoundTag);
    }

    public static void removeAvatar(UUID uuid) {
        getImplementation().removeAvatar().accept(uuid);
    }

    public static void setUploaded(boolean uploaded) {
        getImplementation().setUploaded().accept(uploaded);
    }

    public static void runPing(UUID owner, int id, byte[] data) {
        getImplementation().runPing().accept(owner, id, data);
    }

    public static long getProfiler(UUID owner) {
        return getImplementation().profiler().applyAsLong(owner);
    }

    @FunctionalInterface
    public interface PingHandler {
        void accept(UUID owner, int id, byte[] data);
    }

    private record Implementation(
            Supplier<CompoundTag> localAvatar,
            BiConsumer<UUID, CompoundTag> loadAvatar,
            Consumer<UUID> removeAvatar,
            Consumer<Boolean> setUploaded,
            PingHandler runPing,
            ToLongFunction<UUID> profiler
    ) {}
}
