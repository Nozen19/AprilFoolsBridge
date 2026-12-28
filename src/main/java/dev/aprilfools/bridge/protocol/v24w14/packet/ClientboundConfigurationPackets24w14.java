package dev.aprilfools.bridge.protocol.v24w14.packet;

import com.viaversion.viaversion.api.protocol.packet.State;

public enum ClientboundConfigurationPackets24w14 implements ClientboundPacket24w14 {

    COOKIE_REQUEST(0),
    CUSTOM_PAYLOAD(1),
    DISCONNECT(2),
    FINISH_CONFIGURATION(3),
    KEEP_ALIVE(4),
    PING(5),
    REGISTRY_DATA(6),
    RESOURCE_PACK_POP(7),
    RESOURCE_PACK_PUSH(8),
    STORE_COOKIE(9),
    TRANSFER(10),
    UPDATE_ENABLED_FEATURES(11),
    UPDATE_TAGS(12),
    SELECT_KNOWN_PACKS(13),
    RESET_CHAT(1000);

    private final int id;

    ClientboundConfigurationPackets24w14(final int id) {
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
