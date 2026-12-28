package dev.aprilfools.bridge.protocol;

import com.viaversion.viaversion.api.minecraft.entities.EntityType;
import com.viaversion.viaversion.api.minecraft.entities.EntityTypes1_16;
import com.viaversion.viaversion.api.type.types.version.Types1_14;
import com.viaversion.viaversion.protocols.v1_15_2to1_16.packet.ClientboundPackets1_16;
import com.viaversion.viaversion.rewriter.EntityRewriter;

/**
 * Tracks entities and rewrites entity data for a 20w14infinite client that is
 * connected to a 1.16 translation target.
 */
final class EntityPacketRewriter20w14infiniteClient
    extends EntityRewriter<ClientboundPackets1_16, Protocol20w14infiniteClientTo1_16> {

    EntityPacketRewriter20w14infiniteClient(final Protocol20w14infiniteClientTo1_16 protocol) {
        super(protocol);
    }

    @Override
    protected void registerPackets() {
        this.registerTrackerWithData(ClientboundPackets1_16.ADD_ENTITY);
        this.registerTracker(ClientboundPackets1_16.ADD_MOB);
        this.registerTracker(ClientboundPackets1_16.ADD_PLAYER, EntityTypes1_16.PLAYER);
        this.registerSetEntityData(ClientboundPackets1_16.SET_ENTITY_DATA, Types1_14.ENTITY_DATA_LIST);
        this.registerRemoveEntities(ClientboundPackets1_16.REMOVE_ENTITIES);
    }

    @Override
    protected void registerRewrites() {
        this.registerEntityDataTypeHandler(
            Types1_14.ENTITY_DATA_TYPES.itemType,
            Types1_14.ENTITY_DATA_TYPES.optionalBlockStateType,
            Types1_14.ENTITY_DATA_TYPES.particleType
        );
        this.registerBlockStateHandler(EntityTypes1_16.ABSTRACT_MINECART, 10);
    }

    @Override
    public EntityType typeFromId(final int type) {
        return EntityTypes1_16.getTypeFromId(type);
    }
}
