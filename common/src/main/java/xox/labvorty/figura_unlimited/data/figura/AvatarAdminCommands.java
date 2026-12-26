package xox.labvorty.figura_unlimited.data.figura;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.figura_unlimited.platform.ServerConfig;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class AvatarAdminCommands {
    private static final String ROOT = "/figura_unlimited";
    private static final int PAGE_SIZE = 8;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, ServerAvatarSync sync) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("figura_unlimited")
                .requires(source -> source.hasPermission(2))
                .executes(c -> help(c.getSource()));

        root.then(Commands.literal("help").executes(c -> help(c.getSource())));
        root.then(Commands.literal("status").executes(c -> status(c.getSource(), sync)));
        root.then(Commands.literal("config").executes(c -> config(c.getSource(), sync)));
        root.then(Commands.literal("list")
                .executes(c -> list(c.getSource(), sync, 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                        .executes(c -> list(c.getSource(), sync, IntegerArgumentType.getInteger(c, "page")))));
        root.then(Commands.literal("inspect").then(Commands.argument("player", EntityArgument.player())
                .executes(c -> {
                    var player = EntityArgument.getPlayer(c, "player");
                    return inspect(c.getSource(), sync, player.getUUID(), player.getGameProfile().getName());
                })));
        root.then(Commands.literal("inspect_uuid").then(Commands.argument("uuid", UuidArgument.uuid())
                .executes(c -> inspect(c.getSource(), sync, UuidArgument.getUuid(c, "uuid"), null))));
        root.then(Commands.literal("delete").then(Commands.argument("player", EntityArgument.player())
                .executes(c -> {
                    var player = EntityArgument.getPlayer(c, "player");
                    return delete(c.getSource(), sync, player.getUUID(), player.getGameProfile().getName());
                })));
        root.then(Commands.literal("delete_uuid").then(Commands.argument("uuid", UuidArgument.uuid())
                .executes(c -> delete(c.getSource(), sync, UuidArgument.getUuid(c, "uuid"), null))));
        dispatcher.register(root);
    }

    private static int help(CommandSourceStack source) {
        send(source, header("Commands"));
        helpLine(source, "status", "Storage and active transfers");
        helpLine(source, "config", "Effective server limits");
        helpLine(source, "list [page]", "Online players with stored avatars");
        helpLine(source, "inspect <player>", "Inspect an online player's avatar");
        helpLine(source, "inspect_uuid <uuid>", "Inspect any player's stored avatar");
        helpLine(source, "delete <player>", "Delete an online player's avatar");
        helpLine(source, "delete_uuid <uuid>", "Delete any player's stored avatar");

        return 1;
    }

    private static int status(CommandSourceStack source, ServerAvatarSync sync) {
        var storage = sync.getStorage();
        var tuning = sync.getTuning();
        send(source, header("Server status"));
        send(source, field("Storage", storage.isInitialized() ? "Ready" : "Unavailable"));
        send(source, field("Stored player avatars", storage.size()));
        send(source, budget("Disk usage", storage.getStoredBytes(), tuning.storageBytes()));
        send(source, section("Transfers"));
        send(source, field("Pending uploads", sync.getPendingUploads()));
        send(source, budget("Upload memory", sync.getPendingBytes(), tuning.pendingUploadBytes()));
        send(source, limitUsage("Queued downloads", sync.getQueuedDownloads(), tuning.queuedTransfers(),
                sync.getQueuedDownloads() + " / " + tuning.queuedTransfers()));
        send(source, budget("Download memory", sync.getQueuedBytes(), tuning.queuedDownloadBytes()));
        send(source, field("Storage jobs", sync.getPendingStorageJobs()));
        send(source, field("Upload / deletion cooldown", seconds(tuning.uploadCooldownMs())));

        return 1;
    }

    private static int config(CommandSourceStack source, ServerAvatarSync sync) {
        var tuning = sync.getTuning();
        send(source, header("Server configuration"));
        send(source, section("Storage and transfers"));
        send(source, field("Configured avatar size", bytes(ServerConfig.getMaxAvatarSize())));
        send(source, field("Storage budget", bytes(tuning.storageBytes())));
        send(source, field("Pending upload budget", bytes(tuning.pendingUploadBytes())));
        send(source, field("Queued download budget", bytes(tuning.queuedDownloadBytes())));
        send(source, field("Queued transfers", tuning.queuedTransfers()));
        send(source, field("Download speed", tuning.chunksPerTick() + " chunks/tick"));
        send(source, field("Upload / deletion cooldown", seconds(tuning.uploadCooldownMs())));
        send(source, section("Ping limits"));
        send(source, field("Rate per player", tuning.pingRate() + " pings/s"));
        send(source, field("Burst capacity", tuning.pingBurst() + " pings"));
        send(source, field("Global delivery budget", tuning.pingDeliveriesPerSecond() + " deliveries/s"));
        send(source, Component.literal("Edit the server configuration and restart to apply changes.")
                .withStyle(ChatFormatting.WHITE));

        return 1;
    }

    private static int list(CommandSourceStack source, ServerAvatarSync sync, int page) {
        if (!sync.getStorage().isInitialized()) {
            source.sendFailure(Component.literal("Avatar storage is unavailable.").withStyle(ChatFormatting.WHITE));
            return 0;
        }

        List<ServerPlayer> players = source.getServer().getPlayerList().getPlayers().stream()
                .filter(p -> sync.getStorage().contains(p.getUUID()))
                .sorted(Comparator.comparing((ServerPlayer p) -> p.getGameProfile().getName(),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();

        int pages = Math.max(1, (players.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page > pages) {
            source.sendFailure(Component.literal("Page " + page + " does not exist. Last page: " + pages).withStyle(ChatFormatting.WHITE));
            return 0;
        }

        send(source, header("Online avatars (" + page + "/" + pages + ")"));
        send(source, field("Online players with avatars", players.size()));
        int start = (page - 1) * PAGE_SIZE;
        for (int i = start; i < Math.min(start + PAGE_SIZE, players.size()); i++) {
            var player = players.get(i);
            send(source, field(player.getGameProfile().getName(), player.getUUID()));
        }
        if (page < pages) send(source, Component.literal("Next: " + ROOT + " list " + (page + 1))
                .withStyle(ChatFormatting.WHITE));

        return 1;
    }

    private static int inspect(CommandSourceStack source, ServerAvatarSync sync, UUID owner, String name) {
        String hash = sync.getStorage().getHash(owner);
        if (hash == null) {
            source.sendFailure(Component.literal("No stored avatar for " + display(owner, name)).withStyle(ChatFormatting.WHITE));
            return 0;
        }

        send(source, header("Avatar information"));
        if (name != null) send(source, field("Player", name));
        send(source, field("Owner UUID", owner));
        send(source, field("Connection", source.getServer().getPlayerList().getPlayer(owner) != null ? "Online" : "Offline"));
        send(source, field("Stored avatar", "Present"));
        send(source, section("SHA-256 revision"));
        send(source, Component.literal(hash).withStyle(ChatFormatting.WHITE));

        return 1;
    }

    private static int delete(CommandSourceStack source, ServerAvatarSync sync, UUID owner, String name) {
        String target = display(owner, name);
        if (!sync.adminDelete(source.getServer(), owner, success -> {
            if (success) source.sendSuccess(() -> header("Avatar deleted").append(Component.literal("\n" + target)
                    .withStyle(ChatFormatting.WHITE)), true);
            else source.sendFailure(Component.literal("Avatar deletion failed for " + target).withStyle(ChatFormatting.WHITE));
        })) {
            source.sendFailure(Component.literal("No avatar or storage queue unavailable for " + target).withStyle(ChatFormatting.WHITE));
            return 0;
        }

        send(source, header("Deletion queued").append(Component.literal("\n" + target).withStyle(ChatFormatting.WHITE)));

        return 1;
    }

    private static String display(UUID owner, String name) {
        return name == null ? owner.toString() : name;
    }

    private static MutableComponent header(String title) {
        return Component.literal("[Figura Unlimited] " + title).withStyle(ChatFormatting.WHITE);
    }

    private static MutableComponent section(String title) {
        return Component.literal(title).withStyle(ChatFormatting.WHITE);
    }

    private static MutableComponent field(String label, Object value) {
        return field(label, value, ChatFormatting.WHITE);
    }

    private static MutableComponent field(String label, Object value, ChatFormatting color) {
        return Component.literal(label + ": ").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(String.valueOf(value)).withStyle(color));
    }

    private static MutableComponent budget(String label, long used, long limit) {
        double percentage = limit > 0 ? 100.0 * used / limit : 0;
        return limitUsage(label, used, limit, bytes(used) + " / " + bytes(limit) + String.format(Locale.ROOT, " (%.1f%%)", percentage));
    }

    private static MutableComponent limitUsage(String label, long used, long limit, String value) {
        double percentage = limit > 0 ? 100.0 * used / limit : 0;
        ChatFormatting color = percentage >= 90 ? ChatFormatting.RED : percentage >= 70 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;

        return field(label, value, color);
    }

    private static String bytes(long value) {
        String[] units = {"B", "KiB", "MiB", "GiB", "TiB"};
        double amount = value;
        int unit = 0;
        while (amount >= 1024 && unit < units.length - 1) {
            amount /= 1024;
            unit++;
        }

        return unit == 0 ? value + " B" : String.format(Locale.ROOT, "%.2f %s", amount, units[unit]);
    }

    private static String seconds(int millis) {
        return millis == 0 ? "Disabled" : String.format(Locale.ROOT, "%.2f s", millis / 1000.0);
    }

    private static void helpLine(CommandSourceStack source, String command, String description) {
        send(source, Component.literal(ROOT + " " + command).withStyle(ChatFormatting.WHITE)
                .append(Component.literal(" - " + description).withStyle(ChatFormatting.WHITE)));
    }

    private static void send(CommandSourceStack source, Component message) {
        source.sendSuccess(() -> message, false);
    }
}
