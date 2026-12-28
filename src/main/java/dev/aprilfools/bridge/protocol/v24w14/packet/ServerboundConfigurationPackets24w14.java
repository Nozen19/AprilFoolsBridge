package dev.aprilfools.bridge.protocol.v24w14.packet;

import com.viaversion.viaversion.api.protocol.packet.State;

public enum ServerboundConfigurationPackets24w14 implements ServerboundPacket24w14 {

    CLIENT_INFORMATION(0),
    COOKIE_RESPONSE(1),
    CUSTOM_PAYLOAD(2),
    FINISH_CONFIGURATION(3),
    KEEP_ALIVE(4),
    PONG(5),
    RESOURCE_PACK(6),
    SELECT_KNOWN_PACKS(7);

    private final int id;

    ServerboundConfigurationPackets24w14(final int id) {
        this.id = id;
    }

    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public State state() {
        return State.CONFIGURATION;
    }
}
