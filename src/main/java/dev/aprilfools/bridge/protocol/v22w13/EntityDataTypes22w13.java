package dev.aprilfools.bridge.protocol.v22w13;

import com.viaversion.viaversion.api.minecraft.entitydata.EntityDataType;
import com.viaversion.viaversion.api.minecraft.entitydata.types.AbstractEntityDataTypes;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.misc.ParticleType;

/** Entity data types of 22w13oneBlockAtATime (indices 0 to 19). */
public final class EntityDataTypes22w13 extends AbstractEntityDataTypes {

    public final EntityDataType byteType = add(0, Types.BYTE);
    public final EntityDataType varIntType = add(1, Types.VAR_INT);
    public final EntityDataType floatType = add(2, Types.FLOAT);
    public final EntityDataType stringType = add(3, Types.STRING);
    public final EntityDataType componentType = add(4, Types.COMPONENT);
    public final EntityDataType optionalComponentType = add(5, Types.OPTIONAL_COMPONENT);
    public final EntityDataType itemType = add(6, Types.ITEM1_13_2);
    public final EntityDataType booleanType = add(7, Types.BOOLEAN);
    public final EntityDataType rotationsType = add(8, Types.ROTATIONS);
    public final EntityDataType blockPositionType = add(9, Types.BLOCK_POSITION1_14);
    public final EntityDataType optionalBlockPositionType = add(10, Types.OPTIONAL_POSITION_1_14);
    public final EntityDataType directionType = add(11, Types.VAR_INT);
    public final EntityDataType optionalUUIDType = add(12, Types.OPTIONAL_UUID);
    public final EntityDataType optionalBlockStateType = add(13, Types.VAR_INT);
    public final EntityDataType blockStateType = add(14, Types.VAR_INT);
    public final EntityDataType particleType;
    public final EntityDataType villagerDataType = add(16, Types.VILLAGER_DATA);
    public final EntityDataType optionalVarIntType = add(17, Types.OPTIONAL_VAR_INT);
    public final EntityDataType poseType = add(18, Types.VAR_INT);
    public final EntityDataType optionalEntityType = add(19, Types.OPTIONAL_VAR_INT);

    public EntityDataTypes22w13(final ParticleType particleType) {
        super(20);
        this.particleType = add(15, particleType);
    }
}
