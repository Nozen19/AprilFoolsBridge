package dev.aprilfools.bridge;

import com.viaversion.viaversion.api.Via;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;

/**
 * /afb status shows the real support result; /afb reload reads config.yml again.
 */
public final class AprilFoolsCommand implements CommandExecutor, TabCompleter {

    private static final String PREFIX = ChatColor.DARK_AQUA + "[AprilFoolsBridge] " + ChatColor.RESET;

    private final AprilFoolsBridgePlugin plugin;
    private final SupportService support;

    public AprilFoolsCommand(final AprilFoolsBridgePlugin plugin, final SupportService support) {
        this.plugin = plugin;
        this.support = support;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        final String sub = args.length == 0 ? "status" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "status" -> this.sendStatus(sender);
            case "reload" -> {
                this.plugin.reloadConfig();
                sender.sendMessage(PREFIX + ChatColor.GREEN + "config.yml reloaded.");
            }
            default -> sender.sendMessage(PREFIX + ChatColor.RED + "Usage: /" + label + " [status|reload]");
        }
        return true;
    }

    private void sendStatus(final CommandSender sender) {
        sender.sendMessage(PREFIX + ChatColor.GRAY + "Server version: " + ChatColor.WHITE
            + this.support.serverProtocol().getName() + ChatColor.DARK_GRAY + " (protocol "
            + this.support.serverProtocol().getVersion() + ")");
        sender.sendMessage(ChatColor.GRAY + "Translators: " + ChatColor.WHITE + this.describePlugin("ViaVersion")
            + ChatColor.GRAY + ", " + ChatColor.WHITE + this.describePlugin("ViaBackwards")
            + ChatColor.GRAY + ", " + ChatColor.WHITE + this.describePlugin("ViaAprilFools"));

        int supported = 0;
        final List<String> lines = new ArrayList<>();
        for (final SupportEntry entry : this.support.statuses()) {
            if (entry.supported()) {
                supported++;
            }
            final String mark = entry.supported()
                ? ChatColor.GREEN + "[supported]"
                : ChatColor.RED + "[not supported]";
            final String detail = entry.supported()
                ? ChatColor.GRAY + this.compactPath(entry)
                : ChatColor.GRAY + entry.detail();
            lines.add(mark + " " + ChatColor.WHITE + entry.version().displayName()
                + ChatColor.DARK_GRAY + " (" + entry.version().clientProtocol() + ") "
                + ChatColor.RESET + detail);
        }

        sender.sendMessage(ChatColor.GRAY + "April Fools clients: " + ChatColor.WHITE + supported + " of "
            + AprilFoolsVersion.values().length + ChatColor.GRAY + " can join this server right now.");
        for (final String line : lines) {
            sender.sendMessage(line);
        }
        if (supported < AprilFoolsVersion.values().length) {
            sender.sendMessage(ChatColor.YELLOW + "Only clients with a registered protocol path can join. "
                + "The others need translator support that is not installed or does not exist yet.");
        }
    }

    private String compactPath(final SupportEntry entry) {
        final List<String> path = entry.path();
        if (path.size() <= 4) {
            return String.join(" -> ", path);
        }
        return path.get(0) + " -> " + path.get(1) + " -> ... -> " + path.get(path.size() - 1);
    }

    private String describePlugin(final String name) {
        final Plugin installed = this.plugin.getServer().getPluginManager().getPlugin(name);
        if (installed == null || !installed.isEnabled()) {
            return "missing";
        }
        return installed.getDescription().getVersion();
    }

    @Override
    public List<String> onTabComplete(
        final CommandSender sender,
        final Command command,
        final String alias,
        final String[] args
    ) {
        if (args.length != 1) {
            return List.of();
        }
        final String prefix = args[0].toLowerCase(Locale.ROOT);
        final List<String> result = new ArrayList<>();
        for (final String option : List.of("status", "reload")) {
            if (option.startsWith(prefix)) {
                result.add(option);
            }
        }
        return result;
    }
}
