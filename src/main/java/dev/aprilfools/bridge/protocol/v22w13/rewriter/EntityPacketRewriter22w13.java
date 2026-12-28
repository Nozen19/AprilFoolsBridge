package dev.aprilfools.bridge.protocol.v22w13.rewriter;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.GameMode;
import com.viaversion.viaversion.api.minecraft.entities.EntityType;
import com.viaversion.viaversion.api.minecraft.entities.EntityTypes1_19;
import dev.aprilfools.bridge.protocol.v22w13.EntityTypes22w13;
import com.viaversion.viaversion.api.minecraft.entitydata.EntityData;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.version.Types1_19;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ClientboundPackets1_19;
import com.viaversion.viaversion.rewriter.EntityRewriter;
import dev.aprilfools.bridge.protocol.v22w13.EntityDataTypes22w13;
import dev.aprilfools.bridge.protocol.v22w13.Protocol22w13;
import dev.aprilfools.bridge.protocol.v22w13.packet.ClientboundPackets22w13;
import java.util.UUID;

public final class EntityPacketRewriter22w13 extends EntityRewriter<ClientboundPackets1_19, Protocol22w13> {

    public EntityPacketRewriter22w13(final Protocol22w13 protocol) {
        super(protocol);
    }

    @Override
    public void registerPackets() {
        protocol.registerClientbound(ClientboundPackets1_19.ADD_ENTITY, ClientboundPackets22w13.ADD_ENTITY, this::handleAddEntity);
        registerTracker(ClientboundPackets1_19.ADD_PLAYER, EntityTypes22w13.PLAYER);
        registerSetEntityData(ClientboundPackets1_19.SET_ENTITY_DATA, Types1_19.ENTITY_DATA_LIST, Protocol22w13.SNAPSHOT_ENTITY_DATA_LIST);
        registerRemoveEntities(ClientboundPackets1_19.REMOVE_ENTITIES);
        registerPlayerAbilities(ClientboundPackets1_19.PLAYER_ABILITIES);
        registerGameEvent(ClientboundPackets1_19.GAME_EVENT);

        protocol.registerClientbound(ClientboundPackets1_19.LOGIN, wrapper -> {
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
            wrapper.read(Types.OPTIONAL_GLOBAL_POSITION); // 22w13 has no last death location
            tracker(wrapper.user()).setInstaBuild(gamemode == GameMode.CREATIVE.id());
            trackPlayer(wrapper.user(), entityId);
        });

        protocol.registerClientbound(ClientboundPackets1_19.RESPAWN, wrapper -> {
            final String dimensionKey = wrapper.passthrough(Types.STRING);
            final String world = wrapper.passthrough(Types.STRING);
            trackWorldDataByKey(wrapper.user(), dimensionKey, world);
            wrapper.passthrough(Types.LONG); // Seed
            final byte gamemode = wrapper.passthrough(Types.BYTE);
            wrapper.passthrough(Types.BYTE); // Previous gamemode
            wrapper.passthrough(Types.BOOLEAN); // Debug
            wrapper.passthrough(Types.BOOLEAN); // Flat
            wrapper.passthrough(Types.BOOLEAN); // Keep all player data
            wrapper.read(Types.OPTIONAL_GLOBAL_POSITION); // 22w13 has no last death location
            tracker(wrapper.user()).setInstaBuild(gamemode == GameMode.CREATIVE.id());
        });
    }

    private void handleAddEntity(final PacketWrapper wrapper) {
        final int entityId = wrapper.passthrough(Types.VAR_INT);
        final UUID uuid = wrapper.passthrough(Types.UUID);
        final int typeId = wrapper.read(Types.VAR_INT);
        final int mappedTypeId = protocol.getMappingData().getEntityMappings().getNewIdOrDefault(typeId, 0);
        final double x = wrapper.passthrough(Types.DOUBLE);
        final double y = wrapper.passthrough(Types.DOUBLE);
        final double z = wrapper.passthrough(Types.DOUBLE);
        final byte pitch = wrapper.read(Types.BYTE);
        final byte yaw = wrapper.read(Types.BYTE);
        final byte headYaw = wrapper.read(Types.BYTE);
        final int data = wrapper.read(Types.VAR_INT);
        final short velocityX = wrapper.read(Types.SHORT);
        final short velocityY = wrapper.read(Types.SHORT);
        final short velocityZ = wrapper.read(Types.SHORT);

        final EntityType targetType = EntityTypes1_19.getTypeFromId(typeId);
        tracker(wrapper.user()).addEntity(entityId, EntityTypes22w13.getTypeFromId(mappedTypeId));

        // A modded 22w13 client may not accept a vanilla entity id it does not know.
        final int safeTypeId = mappedTypeId;
        if (targetType == EntityTypes1_19.PAINTING) {
            wrapper.setPacketType(ClientboundPackets22w13.ADD_PAINTING);
            wrapper.write(Types.VAR_INT, entityId);
            wrapper.write(Types.UUID, uuid);
            wrapper.write(Types.VAR_INT, 0); // Painting variant
            wrapper.write(Types.BLOCK_POSITION1_14, new BlockPosition((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)));
            wrapper.write(Types.BYTE, (byte) data);
        } else if (targetType.isOrHasParent(EntityTypes1_19.LIVING_ENTITY)) {
            wrapper.setPacketType(ClientboundPackets22w13.ADD_MOB);
            wrapper.write(Types.VAR_INT, entityId);
            wrapper.write(Types.UUID, uuid);
            wrapper.write(Types.VAR_INT, safeTypeId);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.BYTE, yaw);
            wrapper.write(Types.BYTE, pitch);
            wrapper.write(Types.BYTE, headYaw);
            wrapper.write(Types.SHORT, velocityX);
            wrapper.write(Types.SHORT, velocityY);
            wrapper.write(Types.SHORT, velocityZ);
        } else {
            wrapper.setPacketType(ClientboundPackets22w13.ADD_ENTITY);
            wrapper.write(Types.VAR_INT, entityId);
            wrapper.write(Types.UUID, uuid);
            wrapper.write(Types.VAR_INT, safeTypeId);
            wrapper.write(Types.DOUBLE, x);
            wrapper.write(Types.DOUBLE, y);
            wrapper.write(Types.DOUBLE, z);
            wrapper.write(Types.BYTE, pitch);
            wrapper.write(Types.BYTE, yaw);
            wrapper.write(Types.INT, data);
            wrapper.write(Types.SHORT, velocityX);
            wrapper.write(Types.SHORT, velocityY);
            wrapper.write(Types.SHORT, velocityZ);
        }
    }

    @Override
    protected void registerRewrites() {
        final EntityDataTypes22w13 types = Protocol22w13.SNAPSHOT_ENTITY_DATA_TYPES;
        filter().handler((event, data) -> {
            final int id = data.dataType().typeId();
            if (id == 14 || id >= 19) {
                event.cancel();
                return;
            }
            data.setDataType(types.byId(id));
        });
        registerEntityDataTypeHandler(types.itemType, types.blockStateType, types.optionalBlockStateType, types.particleType, null);
    }

    @Override
    public EntityType typeFromId(final int type) {
        return EntityTypes22w13.getTypeFromId(type);
    }
}
