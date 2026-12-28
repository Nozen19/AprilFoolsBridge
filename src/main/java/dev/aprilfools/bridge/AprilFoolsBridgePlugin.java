package dev.aprilfools.bridge;

import com.viaversion.viaaprilfools.api.AprilFoolsProtocolVersion;
import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.platform.ViaPlatform;
import com.viaversion.viaversion.api.protocol.ProtocolManager;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.protocol.version.VersionType;
import com.viaversion.viaversion.protocol.SpecialProtocolVersion;
import dev.aprilfools.bridge.protocol.Protocol15w14aTo1_8;
import dev.aprilfools.bridge.protocol.Protocol20w14infiniteClientTo1_16;
import dev.aprilfools.bridge.protocol.v22w13.Protocol22w13;
import dev.aprilfools.bridge.protocol.v23w13.Protocol23w13;
import dev.aprilfools.bridge.protocol.v24w14.Protocol24w14;
import dev.aprilfools.bridge.protocol.v26w14a.Protocol26w14a;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entry point. Protocol translation stays in ViaVersion, ViaBackwards and
 * ViaAprilFools; this plugin verifies and exposes the real support status.
 */
public final class AprilFoolsBridgePlugin extends JavaPlugin {

    private SupportService support;

    @Override
    public void onEnable() {
        this.saveDefaultConfig();
        this.registerProtocolBridges();

        try {
            this.support = new SupportService();
        } catch (final Throwable throwable) {
            this.getLogger().log(Level.SEVERE, "Could not read the ViaVersion protocol graph. Is ViaVersion enabled?", throwable);
            this.getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.getServer().getPluginManager().registerEvents(new JoinListener(this, this.support), this);

        final PluginCommand command = this.getCommand("aprilfoolsbridge");
        if (command == null) {
            this.getLogger().warning("Command aprilfoolsbridge is missing from plugin.yml.");
        } else {
            final AprilFoolsCommand executor = new AprilFoolsCommand(this, this.support);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        this.logSummary();
    }

    private void registerProtocolBridges() {
        final ProtocolManager protocolManager = Via.getManager().getProtocolManager();

        // 15w14a uses protocol 48, a fork of 1.8.3 (protocol 47).
        try {
            ProtocolVersion v15w14a = ProtocolVersion.getProtocol(VersionType.SPECIAL, 48);
            if (!v15w14a.isKnown()) {
                v15w14a = new SpecialProtocolVersion(48, "15w14a", ProtocolVersion.v1_8);
                ProtocolVersion.register(v15w14a);
            }
            if (protocolManager.getProtocol(v15w14a, ProtocolVersion.v1_8) == null) {
                protocolManager.registerProtocol(new Protocol15w14aTo1_8(), v15w14a, ProtocolVersion.v1_8);
                this.getLogger().info("Registered 15w14a client bridge: 15w14a -> 1.8.x (ViaRewind handles 1.8.x -> server).");
            }
        } catch (final Throwable throwable) {
            this.getLogger().log(Level.SEVERE, "Could not register the 15w14a client bridge.", throwable);
        }

        // 26w14a client -> 26.1 server, ported from the ViaAprilFools 26w14a branch.
        try {
            ProtocolVersion v26w14a = null;
            for (final ProtocolVersion candidate : ProtocolVersion.getProtocols()) {
                if (candidate.getVersionType() == VersionType.SPECIAL && candidate.getOriginalVersion() == 0x40000131) {
                    v26w14a = candidate;
                    break;
                }
            }
            if (v26w14a == null) {
                v26w14a = new SpecialProtocolVersion(775, 305, "26w14a", null, ProtocolVersion.v26_1);
                ProtocolVersion.register(v26w14a);
            }
            if (protocolManager.getProtocol(v26w14a, ProtocolVersion.v26_1) == null) {
                protocolManager.registerProtocol(new Protocol26w14a(), v26w14a, ProtocolVersion.v26_1);
                this.getLogger().info("Registered 26w14a client bridge: 26w14a -> 26.1.");
            }
        } catch (final Throwable throwable) {
            this.getLogger().log(Level.SEVERE, "Could not register the 26w14a client bridge.", throwable);
        }

        this.registerSpecialBridge(0x400000B7, 183, 766, "24w14potato", ProtocolVersion.v1_20_5, Protocol24w14::new);
        this.registerSpecialBridge(0x40000081, 129, 763, "23w13a_or_b", ProtocolVersion.v1_20, Protocol23w13::new);
        this.registerSpecialBridge(0x4000004D, 77, 759, "22w13oneBlockAtATime", ProtocolVersion.v1_19, Protocol22w13::new);

        // 20w14infinite client -> 1.16, the inverse of ViaAprilFools' server protocol.
        try {
            final ProtocolVersion s20w14infinite = AprilFoolsProtocolVersion.s20w14infinite;
            if (protocolManager.getProtocol(s20w14infinite, ProtocolVersion.v1_16) == null) {
                protocolManager.registerProtocol(new Protocol20w14infiniteClientTo1_16(), s20w14infinite, ProtocolVersion.v1_16);
                this.getLogger().info("Registered 20w14infinite client bridge: 20w14infinite -> 1.16.");
            }
        } catch (final Throwable throwable) {
            this.getLogger().log(Level.SEVERE, "Could not register the 20w14infinite client bridge.", throwable);
        }
    }

    private void registerSpecialBridge(
        final int originalVersion,
        final int snapshotVersion,
        final int releaseVersion,
        final String name,
        final ProtocolVersion target,
        final java.util.function.Supplier<com.viaversion.viaversion.api.protocol.Protocol> protocolFactory
    ) {
        try {
            final ProtocolManager protocolManager = Via.getManager().getProtocolManager();
            ProtocolVersion clientVersion = null;
            for (final ProtocolVersion candidate : ProtocolVersion.getProtocols()) {
                if (candidate.getVersionType() == VersionType.SPECIAL && candidate.getOriginalVersion() == originalVersion) {
                    clientVersion = candidate;
                    break;
                }
            }
            if (clientVersion == null) {
                clientVersion = new SpecialProtocolVersion(releaseVersion, snapshotVersion, name, null, target);
                ProtocolVersion.register(clientVersion);
            }
            if (protocolManager.getProtocol(clientVersion, target) == null) {
                protocolManager.registerProtocol(protocolFactory.get(), clientVersion, target);
                this.getLogger().info("Registered " + name + " client bridge: " + name + " -> " + target.getName() + ".");
            }
        } catch (final Throwable throwable) {
            this.getLogger().log(Level.SEVERE, "Could not register the " + name + " client bridge.", throwable);
        }
    }

    private void logSummary() {
        final ViaPlatform platform = Via.getPlatform();
        String viaVersion = "unknown";
        try {
            viaVersion = platform == null ? "unknown" : platform.getPluginVersion();
        } catch (final RuntimeException ignored) {
            // The status command still works without the version string.
        }

        final List<String> supported = new ArrayList<>();
        final List<String> missing = new ArrayList<>();
        for (final SupportEntry entry : this.support.statuses()) {
            if (entry.supported()) {
                supported.add(entry.version().id());
            } else {
                missing.add(entry.version().id());
            }
        }

        this.getLogger().info("Server protocol: " + this.support.serverProtocol().getName() + "; ViaVersion " + viaVersion);
        this.getLogger().info("April Fools clients that can join: " + (supported.isEmpty() ? "none" : String.join(", ", supported)));
        if (!missing.isEmpty()) {
            this.getLogger().warning("April Fools clients with no protocol path: " + String.join(", ", missing));
            this.getLogger().warning("Those clients cannot join until a translator adds a path for them. Run /afb status for details.");
        }
        if (this.getServer().getPluginManager().getPlugin("ViaAprilFools") == null) {
            this.getLogger().warning("ViaAprilFools is not installed. Install it in plugins/ to enable 3D Shareware and 25w14craftmine clients.");
        }
    }
}
