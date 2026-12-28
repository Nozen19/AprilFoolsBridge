package dev.aprilfools.bridge;

import java.util.List;

/**
 * Result of asking ViaVersion whether a client version has a protocol path to
 * the server version.
 */
public record SupportEntry(AprilFoolsVersion version, boolean supported, List<String> path, String detail) {

    public String pathText() {
        return String.join(" -> ", this.path);
    }
}
