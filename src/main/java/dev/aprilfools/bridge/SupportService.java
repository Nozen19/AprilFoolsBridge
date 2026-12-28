package dev.aprilfools.bridge;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.connection.ProtocolInfo;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.ProtocolManager;
import com.viaversion.viaversion.api.protocol.ProtocolPathEntry;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.api.protocol.version.ServerProtocolVersion;
import com.viaversion.viaversion.api.protocol.version.VersionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Reads the real protocol graph from ViaVersion. A client is supported only
 * when a registered path exists from that April Fools client protocol to the
 * server protocol. No translation is faked here.
 */
public final class SupportService {

    private final ProtocolManager protocolManager;
    private final ProtocolVersion serverProtocol;

    public SupportService() {
        this.protocolManager = Via.getManager().getProtocolManager();
        final ServerProtocolVersion serverVersion = Via.getAPI().getServerVersion();
        this.serverProtocol = serverVersion.lowestSupportedProtocolVersion();
        if (this.serverProtocol == null || !this.serverProtocol.isKnown()) {
            throw new IllegalStateException("ViaVersion has not identified the server protocol yet");
        }
    }

    public ProtocolVersion serverProtocol() {
        return this.serverProtocol;
    }

    public List<SupportEntry> statuses() {
        final List<SupportEntry> result = new ArrayList<>();
        for (final AprilFoolsVersion version : AprilFoolsVersion.values()) {
            result.add(this.status(version));
        }
        return Collections.unmodifiableList(result);
    }

    public SupportEntry status(final AprilFoolsVersion version) {
        final Optional<ProtocolVersion> client = this.findClientProtocol(version);
        if (client.isEmpty()) {
            return new SupportEntry(version, false, List.of(), "No protocol is registered for this client. " + version.hint());
        }

        final ProtocolVersion clientVersion = client.get();
        final List<ProtocolPathEntry> entries = this.protocolManager.getProtocolPath(clientVersion, this.serverProtocol);
        if (entries == null || entries.isEmpty()) {
            return new SupportEntry(
                version,
                false,
                List.of(),
                "No route from " + clientVersion.getName() + " to server " + this.serverProtocol.getName() + ". " + version.hint()
            );
        }

        final List<String> path = new ArrayList<>(entries.size() + 1);
        path.add(clientVersion.getName());
        for (final ProtocolPathEntry entry : entries) {
            path.add(entry.outputProtocolVersion().getName());
        }
        return new SupportEntry(version, true, List.copyOf(path), "");
    }

    /**
     * Returns the status for the exact client version a player connected with,
     * or null when that player is not using an April Fools client.
     */
    public SupportEntry statusFor(final UserConnection connection) {
        if (connection == null) {
            return null;
        }
        final ProtocolInfo info = connection.getProtocolInfo();
        ProtocolVersion clientVersion = info.protocolVersion();
        if (!clientVersion.isKnown()) {
            // ViaAprilFools stores the special version when its provider is active.
            clientVersion = ProtocolVersion.getProtocol(VersionType.SPECIAL, clientVersion.getOriginalVersion());
        }
        if (!clientVersion.isKnown()) {
            return null;
        }
        for (final AprilFoolsVersion version : AprilFoolsVersion.values()) {
            if (version.matches(clientVersion)) {
                return this.status(version);
            }
        }
        return null;
    }

    private Optional<ProtocolVersion> findClientProtocol(final AprilFoolsVersion version) {
        // Prefer a dedicated special protocol when one is registered.
        for (final ProtocolVersion candidate : ProtocolVersion.getProtocols()) {
            if (candidate.getVersionType() == VersionType.SPECIAL && version.matches(candidate)) {
                return Optional.of(candidate);
            }
        }
        // Some April Fools builds reuse the protocol number of a release, such as
        // 1.RV-Pre1 (108) matching 1.9.1 (108).
        for (final ProtocolVersion candidate : ProtocolVersion.getProtocols()) {
            if (candidate.getVersionType() == VersionType.RELEASE && version.matches(candidate)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }
}
