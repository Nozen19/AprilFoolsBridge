package dev.aprilfools.bridge;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;

/**
 * Every Java Edition April Fools build, newest first, with the protocol number
 * sent by its client and the name ViaAprilFools gives the special version.
 */
public enum AprilFoolsVersion {

    CRAFTMINE_26(
        "26w14a",
        "26w14a (Herdcraft)",
        "26w14a",
        0x40000131,
        "AprilFoolsBridge adds the 26w14a client -> 26.1 bridge, ported from the ViaAprilFools 26w14a branch."
    ),
    CRAFTMINE_25(
        "25w14craftmine",
        "25w14craftmine (Craftmine)",
        "25w14craftmine",
        0x400000F4,
        "Provided by ViaAprilFools 4.x."
    ),
    POTATO(
        "24w14potato",
        "24w14potato (Poisonous Potato)",
        "24w14potato",
        0x400000B7,
        "AprilFoolsBridge adds the 24w14potato client -> 1.20.5 bridge using bundled snapshot mappings."
    ),
    VOTE(
        "23w13a_or_b",
        "23w13a_or_b (The Vote Update)",
        "23w13a_or_b",
        0x40000081,
        "AprilFoolsBridge adds the 23w13a_or_b client -> 1.20 bridge using bundled snapshot mappings."
    ),
    ONE_BLOCK(
        "22w13oneBlockAtATime",
        "22w13oneBlockAtATime (One Block at a Time)",
        "22w13oneBlockAtATime",
        0x4000004D,
        "AprilFoolsBridge adds the 22w13oneBlockAtATime client -> 1.19 bridge using bundled snapshot mappings."
    ),
    INFINITE(
        "20w14infinite",
        "20w14infinite (Infinity Snapshot)",
        "20w14infinite",
        709,
        "AprilFoolsBridge adds the 20w14infinite client -> 1.16 bridge using ViaAprilFools mappings."
    ),
    SHAREWARE(
        "3D Shareware",
        "3D Shareware v1.34",
        "3D Shareware",
        1,
        "Provided by ViaAprilFools 4.x."
    ),
    TRENDY(
        "1.RV-Pre1",
        "1.RV-Pre1 (Trendy Update)",
        "1.RV-Pre1",
        108,
        "Uses protocol 108, the same as 1.9.1, so ViaBackwards accepts it as a 1.9.1 client."
    ),
    LOVE(
        "15w14a",
        "15w14a (Love and Hugs)",
        "15w14a",
        48,
        "Protocol 48 is mapped to 1.8.3 (47); ViaRewind is required for 1.8.x clients."
    ),
    TWO_POINT_ZERO(
        "2.0",
        "Java Edition 2.0 (Blue, Red, Purple)",
        "2.0",
        90,
"Handled separately by LegacyBridge; not part of the ViaVersion protocol graph."
    );

    private final String id;
    private final String displayName;
    private final String protocolName;
    private final int clientProtocol;
    private final String hint;

    AprilFoolsVersion(
        final String id,
        final String displayName,
        final String protocolName,
        final int clientProtocol,
        final String hint
    ) {
        this.id = id;
        this.displayName = displayName;
        this.protocolName = protocolName;
        this.clientProtocol = clientProtocol;
        this.hint = hint;
    }

    public String id() {
        return this.id;
    }

    public String displayName() {
        return this.displayName;
    }

    public String protocolName() {
        return this.protocolName;
    }

    public int clientProtocol() {
        return this.clientProtocol;
    }

    public String hint() {
        return this.hint;
    }

    /**
     * Finds this build from the version ViaVersion reports for a player or from
     * a registered special protocol version.
     */
    public boolean matches(final ProtocolVersion version) {
        if (version == null || !version.isKnown()) {
            return false;
        }
        if (version.getName().equalsIgnoreCase(this.protocolName)) {
            return true;
        }
        if (this == TWO_POINT_ZERO) {
            final int original = version.getOriginalVersion();
            return original == 90 || original == 91 || original == 92;
        }
        return version.getOriginalVersion() == this.clientProtocol;
    }
}
