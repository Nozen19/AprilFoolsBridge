package dev.aprilfools.bridge.protocol.v23w13.rewriter;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.viaversion.api.minecraft.GameMode;
import com.viaversion.viaversion.api.minecraft.entities.EntityType;
import dev.aprilfools.bridge.protocol.v23w13.EntityTypes23w13;
import com.viaversion.viaversion.api.minecraft.entitydata.types.EntityDataTypes1_19_4;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.version.Types1_19_4;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.packet.ClientboundPackets1_19_4;
import com.viaversion.viaversion.rewriter.EntityRewriter;
import dev.aprilfools.bridge.protocol.v23w13.Protocol23w13;

public final class EntityPacketRewriter23w13 extends EntityRewriter<ClientboundPackets1_19_4, Protocol23w13> {

    public EntityPacketRewriter23w13(final Protocol23w13 protocol) {
        super(protocol);
    }

    @Override
    public void registerPackets() {
        registerTrackerWithData1_19(ClientboundPackets1_19_4.ADD_ENTITY);
        registerTracker(ClientboundPackets1_19_4.ADD_PLAYER, EntityTypes23w13.PLAYER);
        registerSetEntityData(ClientboundPackets1_19_4.SET_ENTITY_DATA, Types1_19_4.ENTITY_DATA_LIST, Types1_19_4.ENTITY_DATA_LIST);
        registerRemoveEntities(ClientboundPackets1_19_4.REMOVE_ENTITIES);
        registerPlayerAbilities(ClientboundPackets1_19_4.PLAYER_ABILITIES);
        registerGameEvent(ClientboundPackets1_19_4.GAME_EVENT);

        protocol.registerClientbound(ClientboundPackets1_19_4.LOGIN, wrapper -> {
            final int entityId = wrapper.passthrough(Types.INT);
            wrapper.passthrough(Types.BOOLEAN); // Hardcore
            final byte gamemode = wrapper.passthrough(Types.BYTE);
            wrapper.passthrough(Types.BYTE); // Previous gamemode
            wrapper.passthrough(Types.STRING_ARRAY); // World list
            final CompoundTag registry = wrapper.passthrough(Types.NAMED_COMPOUND_TAG);
            final String dimensionKey = wrapper.passthrough(Types.STRING);
            final String world = wrapper.passthrough(Types.STRING);
            cacheDimensionData(wrapper.user(), registry);
            trackBiomeSize(wrapper.user(), registry);
            trackWorldDataByKey(wrapper.user(), dimensionKey, world);
            wrapper.passthrough(Types.LONG); // Seed
            wrapper.passthrough(Types.VAR_INT); // Max players
            wrapper.passthrough(Types.VAR_INT); // View distance
            wrapper.passthrough(Types.VAR_INT); // Simulation distance
            wrapper.passthrough(Types.BOOLEAN); // Reduced debug info
            wrapper.passthrough(Types.BOOLEAN); // Show death screen
            wrapper.passthrough(Types.BOOLEAN); // Debug
            wrapper.passthrough(Types.BOOLEAN); // Flat
            wrapper.passthrough(Types.OPTIONAL_GLOBAL_POSITION); // Last death location
            wrapper.read(Types.VAR_INT); // 23w13 has no portal cooldown
            tracker(wrapper.user()).setInstaBuild(gamemode == GameMode.CREATIVE.id());
            trackPlayer(wrapper.user(), entityId);
        });

        protocol.registerClientbound(ClientboundPackets1_19_4.RESPAWN, wrapper -> {
            final String dimensionKey = wrapper.passthrough(Types.STRING);
            final String world = wrapper.passthrough(Types.STRING);
            trackWorldDataByKey(wrapper.user(), dimensionKey, world);
            wrapper.passthrough(Types.LONG); // Seed
            final byte gamemode = wrapper.passthrough(Types.BYTE);
            wrapper.passthrough(Types.BYTE); // Previous gamemode
            wrapper.passthrough(Types.BOOLEAN); // Debug
            wrapper.passthrough(Types.BOOLEAN); // Flat
            wrapper.passthrough(Types.BYTE); // Data to keep
            wrapper.passthrough(Types.OPTIONAL_GLOBAL_POSITION); // Last death location
            wrapper.read(Types.VAR_INT); // 23w13 has no portal cooldown
            tracker(wrapper.user()).setInstaBuild(gamemode == GameMode.CREATIVE.id());
        });
    }

    @Override
    protected void registerRewrites() {
        final EntityDataTypes1_19_4 types = Types1_19_4.ENTITY_DATA_TYPES;
        filter().mapDataType(types::byId);
        registerEntityDataTypeHandler(types.itemType, types.blockStateType, types.optionalBlockStateType, types.particleType, null);
    }

    @Override
    public EntityType typeFromId(final int type) {
        return EntityTypes23w13.getTypeFromId(type);
    }
}
