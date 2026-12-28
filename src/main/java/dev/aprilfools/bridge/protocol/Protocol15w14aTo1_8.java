package dev.aprilfools.bridge.protocol;

import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.packet.ClientboundPacketType;
import com.viaversion.viaversion.api.protocol.packet.ServerboundPacketType;

/**
 * 15w14a (protocol 48) is a fork of 1.8.3 (protocol 47). Its only packet
 * addition is one new clientbound packet at id 0x4A, after the last 1.8 packet,
 * so the 1.8 packet table is still valid. This identity edge lets ViaRewind
 * handle the real 1.8 -> server translation after it.
 */
public final class Protocol15w14aTo1_8 extends AbstractProtocol<ClientboundPacketType, ClientboundPacketType, ServerboundPacketType, ServerboundPacketType> {

    public Protocol15w14aTo1_8() {
        super(null, null, null, null);
    }
}
