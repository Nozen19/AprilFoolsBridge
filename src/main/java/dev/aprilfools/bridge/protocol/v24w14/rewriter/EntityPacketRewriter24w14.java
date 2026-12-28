package dev.aprilfools.bridge.protocol.v24w14.rewriter;

import com.viaversion.viaversion.api.minecraft.GameMode;
import com.viaversion.viaversion.api.minecraft.entities.EntityType;
import dev.aprilfools.bridge.protocol.v24w14.EntityTypes24w14;
import com.viaversion.viaversion.api.minecraft.entitydata.types.EntityDataTypes1_20_5;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundPacket1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundPackets1_20_5;
import com.viaversion.viaversion.rewriter.EntityRewriter;
import dev.aprilfools.bridge.protocol.v24w14.Protocol24w14;

public final class EntityPacketRewriter24w14 extends EntityRewriter<ClientboundPacket1_20_5, Protocol24w14> {

    public EntityPacketRewriter24w14(final Protocol24w14 protocol) {
        super(protocol);
    }

    @Override
    public void registerPackets() {
        registerTrackerWithData1_19(ClientboundPackets1_20_5.ADD_ENTITY);
        registerSetEntityData(ClientboundPackets1_20_5.SET_ENTITY_DATA);
        registerRemoveEntities(ClientboundPackets1_20_5.REMOVE_ENTITIES);
        registerPlayerAbilities(ClientboundPackets1_20_5.PLAYER_ABILITIES);
        registerGameEvent(ClientboundPackets1_20_5.GAME_EVENT);

        protocol.registerClientbound(ClientboundPackets1_20_5.LOGIN, wrapper -> {
            final int entityId = wrapper.passthrough(Types.INT); // Entity id
            wrapper.passthrough(Types.BOOLEAN); // Hardcore
            wrapper.passthrough(Types.STRING_ARRAY); // World list
            wrapper.passthrough(Types.VAR_INT); // Max players
            wrapper.passthrough(Types.VAR_INT); // View distance
            wrapper.passthrough(Types.VAR_INT); // Simulation distance
            wrapper.passthrough(Types.BOOLEAN); // Reduced debug info
            wrapper.passthrough(Types.BOOLEAN); // Show death screen
            wrapper.passthrough(Types.BOOLEAN); // Limited crafting
            final int dimensionId = wrapper.passthrough(Types.VAR_INT);
            final String world = wrapper.passthrough(Types.STRING);
            trackWorldDataByKey1_20_5(wrapper.user(), dimensionId, world);
            wrapper.passthrough(Types.LONG); // Seed
            final byte gamemode = wrapper.passthrough(Types.BYTE);
            wrapper.passthrough(Types.BYTE); // Previous gamemode
            wrapper.passthrough(Types.BOOLEAN); // Debug
            wrapper.passthrough(Types.BOOLEAN); // Flat
            wrapper.passthrough(Types.OPTIONAL_GLOBAL_POSITION); // Last death location
            wrapper.passthrough(Types.VAR_INT); // Portal cooldown
            wrapper.write(Types.BOOLEAN, false); // 24w14 optional waitForGrid UUID (absent)
            wrapper.passthrough(Types.BOOLEAN); // Enforce secure chat
            tracker(wrapper.user()).setInstaBuild(gamemode == GameMode.CREATIVE.id());
            trackPlayer(wrapper.user(), entityId);
        });

        protocol.registerClientbound(ClientboundPackets1_20_5.RESPAWN, wrapper -> {
            final int dimensionId = wrapper.passthrough(Types.VAR_INT);
            final String world = wrapper.passthrough(Types.STRING);
            trackWorldDataByKey1_20_5(wrapper.user(), dimensionId, world);
            wrapper.passthrough(Types.LONG); // Seed
            final byte gamemode = wrapper.passthrough(Types.BYTE);
            wrapper.passthrough(Types.BYTE); // Previous gamemode
            wrapper.passthrough(Types.BOOLEAN); // Debug
            wrapper.passthrough(Types.BOOLEAN); // Flat
            wrapper.passthrough(Types.OPTIONAL_GLOBAL_POSITION); // Last death location
            wrapper.passthrough(Types.VAR_INT); // Portal cooldown
            wrapper.write(Types.BOOLEAN, false); // 24w14 optional waitForGrid UUID (absent)
            wrapper.passthrough(Types.BYTE); // Data to keep
            tracker(wrapper.user()).setInstaBuild(gamemode == GameMode.CREATIVE.id());
        });
    }

    @Override
    protected void registerRewrites() {
        final EntityDataTypes1_20_5 entityDataTypes = protocol.mappedTypes().entityDataTypes();
        filter().mapDataType(id -> entityDataTypes.byId(id));
        registerEntityDataTypeHandler(
            entityDataTypes.itemType,
            entityDataTypes.blockStateType,
            entityDataTypes.optionalBlockStateType,
            entityDataTypes.particleType,
            entityDataTypes.particlesType,
            entityDataTypes.componentType,
            entityDataTypes.optionalComponentType
        );
    }

    @Override
    public EntityType typeFromId(final int type) {
        return EntityTypes24w14.getTypeFromId(type);
    }
}
