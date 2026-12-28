package dev.aprilfools.bridge.protocol.v23w13;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.types.misc.ParticleType;
import com.viaversion.viaversion.api.type.types.version.Types1_19_4;
import com.viaversion.viaversion.data.entity.EntityTrackerBase;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.packet.ClientboundPackets1_19_4;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.packet.ServerboundPackets1_19_4;
import com.viaversion.viaversion.rewriter.ParticleRewriter;
import com.viaversion.viaversion.rewriter.TagRewriter;
import dev.aprilfools.bridge.protocol.v23w13.packet.ClientboundPackets23w13;
import dev.aprilfools.bridge.protocol.v23w13.packet.ServerboundPackets23w13;
import dev.aprilfools.bridge.protocol.v23w13.rewriter.BlockItemPacketRewriter23w13;
import dev.aprilfools.bridge.protocol.v23w13.rewriter.EntityPacketRewriter23w13;

public final class Protocol23w13 extends AbstractProtocol<ClientboundPackets1_19_4, ClientboundPackets23w13, ServerboundPackets1_19_4, ServerboundPackets23w13> {

    public static final MappingData23w13 MAPPINGS = new MappingData23w13();

    private final EntityPacketRewriter23w13 entityRewriter = new EntityPacketRewriter23w13(this);
    private final BlockItemPacketRewriter23w13 itemRewriter = new BlockItemPacketRewriter23w13(this);
    private final ParticleRewriter<ClientboundPackets1_19_4> particleRewriter = new ParticleRewriter<>(this);
    private final TagRewriter<ClientboundPackets1_19_4> tagRewriter = new TagRewriter<>(this);

    public Protocol23w13() {
        super(ClientboundPackets1_19_4.class, ClientboundPackets23w13.class, ServerboundPackets1_19_4.class, ServerboundPackets23w13.class);
    }

    @Override
    protected void registerPackets() {
        super.registerPackets();

        registerClientbound(ClientboundPackets1_19_4.BUNDLE_DELIMITER, ClientboundPackets23w13.BUNDLE_DELIMITER, PacketWrapper::cancel);
        registerClientbound(ClientboundPackets1_19_4.UPDATE_TAGS, tagRewriter::handleGeneric);

        // The snapshot has custom serverbound packets that do not exist in 1.20.
        registerServerbound(State.PLAY, 51, 0, PacketWrapper::cancel, true); // vote_cast
        registerServerbound(State.PLAY, 52, 0, PacketWrapper::cancel, true); // crash_vehicle

        particleRewriter.registerLevelParticles1_19(ClientboundPackets1_19_4.LEVEL_PARTICLES);
    }

    @Override
    protected void onMappingDataLoaded() {
        EntityTypes23w13.initialize(this);
        ParticleType.Fillers.fill1_19(this, Types1_19_4.PARTICLE);
        super.onMappingDataLoaded();
    }

    @Override
    public void init(final UserConnection connection) {
        addEntityTracker(connection, new EntityTrackerBase(connection, EntityTypes23w13.PLAYER));
    }

    @Override
    public MappingData23w13 getMappingData() {
        return MAPPINGS;
    }

    @Override
    public EntityPacketRewriter23w13 getEntityRewriter() {
        return entityRewriter;
    }

    @Override
    public BlockItemPacketRewriter23w13 getItemRewriter() {
        return itemRewriter;
    }

    @Override
    public ParticleRewriter<ClientboundPackets1_19_4> getParticleRewriter() {
        return particleRewriter;
    }

    @Override
    public TagRewriter<ClientboundPackets1_19_4> getTagRewriter() {
        return tagRewriter;
    }
}
