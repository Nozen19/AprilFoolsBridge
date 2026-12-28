package dev.aprilfools.bridge.protocol.v24w14;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.data.version.StructuredDataKeys1_20_5;
import com.viaversion.viaversion.api.minecraft.entitydata.types.EntityDataTypes1_20_5;
import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.packet.provider.PacketTypesProvider;
import com.viaversion.viaversion.api.protocol.packet.provider.SimplePacketTypesProvider;
import com.viaversion.viaversion.api.type.types.misc.ParticleType;
import com.viaversion.viaversion.api.type.types.version.Types1_20_5;
import com.viaversion.viaversion.api.type.types.version.VersionedTypes;
import com.viaversion.viaversion.data.entity.EntityTrackerBase;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundConfigurationPackets1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundPacket1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundPackets1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ServerboundConfigurationPackets1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ServerboundPacket1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ServerboundPackets1_20_5;
import com.viaversion.viaversion.rewriter.ParticleRewriter;
import com.viaversion.viaversion.rewriter.RegistryDataRewriter;
import com.viaversion.viaversion.rewriter.TagRewriter;
import dev.aprilfools.bridge.protocol.v24w14.packet.ClientboundConfigurationPackets24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ClientboundPacket24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ClientboundPackets24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ServerboundConfigurationPackets24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ServerboundPacket24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ServerboundPackets24w14;
import dev.aprilfools.bridge.protocol.v24w14.rewriter.BlockItemPacketRewriter24w14;
import dev.aprilfools.bridge.protocol.v24w14.rewriter.EntityPacketRewriter24w14;

import static com.viaversion.viaversion.util.ProtocolUtil.packetTypeMap;

public final class Protocol24w14 extends AbstractProtocol<ClientboundPacket1_20_5, ClientboundPacket24w14, ServerboundPacket1_20_5, ServerboundPacket24w14> {

    public static final MappingData24w14 MAPPINGS = new MappingData24w14();
    public static final Types1_20_5<StructuredDataKeys1_20_5, EntityDataTypes1_20_5> MAPPED_TYPES =
        new Types1_20_5<>(StructuredDataKeys1_20_5::new, EntityDataTypes1_20_5::new);

    private final EntityPacketRewriter24w14 entityRewriter = new EntityPacketRewriter24w14(this);
    private final BlockItemPacketRewriter24w14 itemRewriter = new BlockItemPacketRewriter24w14(this);
    private final ParticleRewriter<ClientboundPacket1_20_5> particleRewriter = new ParticleRewriter<>(this);
    private final TagRewriter<ClientboundPacket1_20_5> tagRewriter = new TagRewriter<>(this);
    private final RegistryDataRewriter registryDataRewriter = new RegistryDataRewriter(this);

    public Protocol24w14() {
        super(ClientboundPacket1_20_5.class, ClientboundPacket24w14.class, ServerboundPacket1_20_5.class, ServerboundPacket24w14.class);
    }

    @Override
    protected void registerPackets() {
        super.registerPackets();

        registerClientbound(ClientboundPackets1_20_5.BUNDLE_DELIMITER, ClientboundPackets24w14.BUNDLE_DELIMITER, wrapper -> wrapper.cancel());
        registerClientbound(ClientboundPackets1_20_5.PROJECTILE_POWER, ClientboundPackets24w14.PROJECTILE_POWER, wrapper -> wrapper.cancel());
        registerClientbound(ClientboundConfigurationPackets1_20_5.RESET_CHAT, ClientboundConfigurationPackets24w14.RESET_CHAT, wrapper -> wrapper.cancel());

        registerClientbound(ClientboundConfigurationPackets1_20_5.REGISTRY_DATA, ClientboundConfigurationPackets24w14.REGISTRY_DATA, registryDataRewriter::handle);
        registerClientbound(ClientboundPackets1_20_5.UPDATE_TAGS, tagRewriter::handleGeneric);
        registerClientbound(ClientboundConfigurationPackets1_20_5.UPDATE_TAGS, tagRewriter::handleGeneric);

        particleRewriter.registerLevelParticles1_20_5(ClientboundPackets1_20_5.LEVEL_PARTICLES);
        particleRewriter.registerExplode1_20_5(ClientboundPackets1_20_5.EXPLODE);
    }

    @Override
    protected void onMappingDataLoaded() {
        EntityTypes24w14.initialize(this);
        ParticleType.Fillers.fill1_20_5(this, MAPPED_TYPES.particle);
        MAPPED_TYPES.structuredData.filler(this);
        super.onMappingDataLoaded();
    }

    @Override
    public void init(final UserConnection connection) {
        addEntityTracker(connection, new EntityTrackerBase(connection, EntityTypes24w14.PLAYER));
        addItemHasher(connection);
    }

    @Override
    public MappingData24w14 getMappingData() {
        return MAPPINGS;
    }

    @Override
    public EntityPacketRewriter24w14 getEntityRewriter() {
        return entityRewriter;
    }

    @Override
    public BlockItemPacketRewriter24w14 getItemRewriter() {
        return itemRewriter;
    }

    @Override
    public ParticleRewriter<ClientboundPacket1_20_5> getParticleRewriter() {
        return particleRewriter;
    }

    @Override
    public TagRewriter<ClientboundPacket1_20_5> getTagRewriter() {
        return tagRewriter;
    }

    @Override
    public RegistryDataRewriter getRegistryDataRewriter() {
        return registryDataRewriter;
    }

    @Override
    public Types1_20_5<StructuredDataKeys1_20_5, EntityDataTypes1_20_5> types() {
        return VersionedTypes.V1_20_5;
    }

    @Override
    public Types1_20_5<StructuredDataKeys1_20_5, EntityDataTypes1_20_5> mappedTypes() {
        return MAPPED_TYPES;
    }

    @Override
    protected PacketTypesProvider<ClientboundPacket1_20_5, ClientboundPacket24w14, ServerboundPacket1_20_5, ServerboundPacket24w14> createPacketTypesProvider() {
        return new SimplePacketTypesProvider<>(
            packetTypeMap(unmappedClientboundPacketType, ClientboundPackets1_20_5.class, ClientboundConfigurationPackets1_20_5.class),
            packetTypeMap(mappedClientboundPacketType, ClientboundPackets24w14.class, ClientboundConfigurationPackets24w14.class),
            packetTypeMap(mappedServerboundPacketType, ServerboundPackets1_20_5.class, ServerboundConfigurationPackets1_20_5.class),
            packetTypeMap(unmappedServerboundPacketType, ServerboundPackets24w14.class, ServerboundConfigurationPackets24w14.class)
        );
    }
}
