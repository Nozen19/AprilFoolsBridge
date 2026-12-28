package dev.aprilfools.bridge;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.UserConnection;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Announces translated April Fools joins. Players without a working protocol
 * path never reach this event, because ViaVersion disconnects them first.
 */
public final class JoinListener implements Listener {

    private final AprilFoolsBridgePlugin plugin;
    private final SupportService support;

    public JoinListener(final AprilFoolsBridgePlugin plugin, final SupportService support) {
        this.plugin = plugin;
        this.support = support;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(final PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final UserConnection connection = Via.getManager().getConnectionManager().getServerConnection(player.getUniqueId());
        final SupportEntry entry = this.support.statusFor(connection);
        if (entry == null || !entry.supported()) {
            return;
        }

        final String version = entry.version().displayName();
        final String protocol = Integer.toString(entry.version().clientProtocol());
        if (this.plugin.getConfig().getBoolean("logging.log-connections", true)) {
            this.plugin.getLogger().info(
                player.getName() + " joined with " + version + " (protocol " + protocol + ") via " + entry.pathText()
            );
        }

        if (this.plugin.getConfig().getBoolean("welcome.enabled", true)) {
            String message = this.plugin.getConfig().getString("welcome.message", "");
            if (message != null && !message.isEmpty()) {
                message = message.replace("%version%", version).replace("%protocol%", protocol);
                player.sendMessage(ChatColor.translateAlternateColorCodes('&', message));
            }
        }
    }
}
