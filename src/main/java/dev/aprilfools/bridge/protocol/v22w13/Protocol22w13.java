package dev.aprilfools.bridge.protocol.v22w13;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.entitydata.EntityData;
import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.protocol.packet.State;
import com.viaversion.viaversion.api.type.Type;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.entitydata.EntityDataListType;
import com.viaversion.viaversion.api.type.types.entitydata.EntityDataType;
import com.viaversion.viaversion.api.type.types.misc.ParticleType;
import com.viaversion.viaversion.api.type.types.version.Types1_19;
import com.viaversion.viaversion.data.entity.EntityTrackerBase;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ClientboundPackets1_19;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ServerboundPackets1_19;
import com.viaversion.viaversion.rewriter.ParticleRewriter;
import com.viaversion.viaversion.rewriter.SoundRewriter;
import com.viaversion.viaversion.rewriter.StatisticsRewriter;
import com.viaversion.viaversion.rewriter.TagRewriter;
import dev.aprilfools.bridge.protocol.v22w13.packet.ClientboundPackets22w13;
import dev.aprilfools.bridge.protocol.v22w13.packet.ServerboundPackets22w13;
import dev.aprilfools.bridge.protocol.v22w13.rewriter.BlockItemPacketRewriter22w13;
import dev.aprilfools.bridge.protocol.v22w13.rewriter.EntityPacketRewriter22w13;
import java.util.List;

public final class Protocol22w13 extends AbstractProtocol<ClientboundPackets1_19, ClientboundPackets22w13, ServerboundPackets1_19, ServerboundPackets22w13> {

    public static final MappingData22w13 MAPPINGS = new MappingData22w13();
    public static final ParticleType SNAPSHOT_PARTICLE = new ParticleType();
    public static final EntityDataTypes22w13 SNAPSHOT_ENTITY_DATA_TYPES = new EntityDataTypes22w13(SNAPSHOT_PARTICLE);
    public static final Type<EntityData> SNAPSHOT_ENTITY_DATA = new EntityDataType(SNAPSHOT_ENTITY_DATA_TYPES);
    public static final Type<List<EntityData>> SNAPSHOT_ENTITY_DATA_LIST = new EntityDataListType(SNAPSHOT_ENTITY_DATA);

    private static final String[] ARGUMENT_TYPES = {
        "brigadier:bool", "brigadier:float", "brigadier:double", "brigadier:integer", "brigadier:long", "brigadier:string",
        "minecraft:entity", "minecraft:game_profile", "minecraft:block_pos", "minecraft:column_pos", "minecraft:vec3",
        "minecraft:vec2", "minecraft:block_state", "minecraft:block_predicate", "minecraft:item_stack", "minecraft:item_predicate",
        "minecraft:color", "minecraft:component", "minecraft:message", "minecraft:nbt_compound_tag", "minecraft:nbt_tag",
        "minecraft:nbt_path", "minecraft:objective", "minecraft:objective_criteria", "minecraft:operation", "minecraft:particle",
        "minecraft:angle", "minecraft:rotation", "minecraft:scoreboard_slot", "minecraft:score_holder", "minecraft:swizzle",
        "minecraft:team", "minecraft:item_slot", "minecraft:resource_location", "minecraft:mob_effect", "minecraft:function",
        "minecraft:entity_anchor", "minecraft:int_range", "minecraft:float_range", "minecraft:item_enchantment", "minecraft:entity_summon",
        "minecraft:dimension", "minecraft:time", "minecraft:resource_or_tag", "minecraft:resource", "minecraft:template_mirror",
        "minecraft:template_rotation", "minecraft:uuid"
    };

    private final EntityPacketRewriter22w13 entityRewriter = new EntityPacketRewriter22w13(this);
    private final BlockItemPacketRewriter22w13 itemRewriter = new BlockItemPacketRewriter22w13(this);
    private final ParticleRewriter<ClientboundPackets1_19> particleRewriter = new ParticleRewriter<>(this);
    private final TagRewriter<ClientboundPackets1_19> tagRewriter = new TagRewriter<>(this);

    public Protocol22w13() {
        super(ClientboundPackets1_19.class, ClientboundPackets22w13.class, ServerboundPackets1_19.class, ServerboundPackets22w13.class);
    }

    @Override
    protected void registerPackets() {
        super.registerPackets();

        registerClientbound(ClientboundPackets1_19.CHAT_PREVIEW, ClientboundPackets22w13.CHAT_PREVIEW, PacketWrapper::cancel);
        registerClientbound(ClientboundPackets1_19.SET_DISPLAY_CHAT_PREVIEW, ClientboundPackets22w13.SET_DISPLAY_CHAT_PREVIEW, PacketWrapper::cancel);
        registerClientbound(ClientboundPackets1_19.SERVER_DATA, ClientboundPackets22w13.SERVER_DATA, PacketWrapper::cancel);
        registerClientbound(ClientboundPackets1_19.UPDATE_TAGS, tagRewriter::handleGeneric);

        registerClientbound(ClientboundPackets1_19.SYSTEM_CHAT, ClientboundPackets22w13.CHAT, wrapper -> {
            wrapper.passthrough(Types.COMPONENT); // Message
            final int type = wrapper.read(Types.VAR_INT);
            wrapper.write(Types.BYTE, (byte) type);
            wrapper.write(Types.UUID, new java.util.UUID(0L, 0L)); // Sender
        });

        registerClientbound(ClientboundPackets1_19.PLAYER_CHAT, ClientboundPackets22w13.CHAT, wrapper -> {
            final com.viaversion.viaversion.libs.gson.JsonElement signedContent = wrapper.read(Types.COMPONENT);
            final com.viaversion.viaversion.libs.gson.JsonElement unsignedContent = wrapper.read(Types.OPTIONAL_COMPONENT);
            wrapper.read(Types.VAR_INT); // Chat type
            final java.util.UUID sender = wrapper.read(Types.UUID);
            wrapper.read(Types.COMPONENT); // Sender name
            wrapper.read(Types.OPTIONAL_COMPONENT); // Team name
            wrapper.read(Types.LONG); // Timestamp
            wrapper.read(Types.LONG); // Salt
            wrapper.read(Types.BYTE_ARRAY_PRIMITIVE); // Signature
            wrapper.write(Types.COMPONENT, unsignedContent != null ? unsignedContent : signedContent);
            wrapper.write(Types.BYTE, (byte) 1); // Chat
            wrapper.write(Types.UUID, sender);
        });

        registerClientbound(ClientboundPackets1_19.COMMANDS, ClientboundPackets22w13.COMMANDS, wrapper -> {
            final int nodeCount = wrapper.passthrough(Types.VAR_INT);
            for (int i = 0; i < nodeCount; i++) {
                final byte flags = wrapper.passthrough(Types.BYTE);
                wrapper.passthrough(Types.VAR_INT_ARRAY_PRIMITIVE); // Children indices
                if ((flags & 0x08) != 0) {
                    wrapper.passthrough(Types.VAR_INT);
                }
                final int nodeType = flags & 0x03;
                if (nodeType == 1 || nodeType == 2) {
                    wrapper.passthrough(Types.STRING); // Name
                }
                if (nodeType == 2) {
                    final int argumentId = wrapper.read(Types.VAR_INT);
                    final String targetType = argumentId >= 0 && argumentId < ARGUMENT_TYPES.length ? ARGUMENT_TYPES[argumentId] : null;
                    final boolean stringFallback = targetType == null || targetType.equals("minecraft:template_mirror") || targetType.equals("minecraft:template_rotation");
                    wrapper.write(Types.STRING, stringFallback ? "brigadier:string" : targetType);
                    if (stringFallback) {
                        wrapper.write(Types.VAR_INT, 1); // Single word
                    } else {
                        writeArgumentProperties(wrapper, targetType);
                    }
                    if ((flags & 0x10) != 0) {
                        wrapper.passthrough(Types.STRING); // Suggestion type
                    }
                }
            }
            wrapper.passthrough(Types.VAR_INT); // Root node index
        });

        registerServerbound(ServerboundPackets22w13.CHAT, wrapper -> {
            final String message = wrapper.read(Types.STRING);
            if (message.startsWith("/")) {
                wrapper.setPacketType(ServerboundPackets1_19.CHAT_COMMAND);
                wrapper.write(Types.STRING, message.substring(1));
                wrapper.write(Types.LONG, 0L); // Timestamp
                wrapper.write(Types.LONG, 0L); // Salt
                wrapper.write(Types.VAR_INT, 0); // Argument signatures
                wrapper.write(Types.BOOLEAN, false); // Signed preview
                wrapper.write(Types.VAR_INT, 0); // Last seen signatures
                wrapper.write(Types.BOOLEAN, false); // Last received signature
            } else {
                wrapper.setPacketType(ServerboundPackets1_19.CHAT);
                wrapper.write(Types.STRING, message);
                wrapper.write(Types.LONG, 0L); // Timestamp
                wrapper.write(Types.LONG, 0L); // Salt
                wrapper.write(Types.BYTE_ARRAY_PRIMITIVE, new byte[0]); // Signature
                wrapper.write(Types.BOOLEAN, false); // Signed preview
                wrapper.write(Types.VAR_INT, 0); // Last seen signatures
                wrapper.write(Types.BOOLEAN, false); // Last received signature
            }
        });
        // 22w13 has a throw packet (id 45) that 1.19 does not have.
        registerServerbound(State.PLAY, 45, 0, PacketWrapper::cancel, true);

        final SoundRewriter<ClientboundPackets1_19> soundRewriter = new SoundRewriter<>(this);
        soundRewriter.registerSound(ClientboundPackets1_19.SOUND_ENTITY);
        soundRewriter.registerSound(ClientboundPackets1_19.SOUND);
        soundRewriter.registerNamedSound(ClientboundPackets1_19.CUSTOM_SOUND);
        soundRewriter.registerStopSound(ClientboundPackets1_19.STOP_SOUND);
        new StatisticsRewriter<>(this).register(ClientboundPackets1_19.AWARD_STATS);
        particleRewriter.registerLevelParticles1_19(ClientboundPackets1_19.LEVEL_PARTICLES);
    }

    private static void writeArgumentProperties(final PacketWrapper wrapper, final String argumentType) {
        switch (argumentType) {
            case "brigadier:double" -> {
                final byte flags = wrapper.passthrough(Types.BYTE);
                if ((flags & 0x01) != 0) wrapper.passthrough(Types.DOUBLE);
                if ((flags & 0x02) != 0) wrapper.passthrough(Types.DOUBLE);
            }
            case "brigadier:float" -> {
                final byte flags = wrapper.passthrough(Types.BYTE);
                if ((flags & 0x01) != 0) wrapper.passthrough(Types.FLOAT);
                if ((flags & 0x02) != 0) wrapper.passthrough(Types.FLOAT);
            }
            case "brigadier:integer" -> {
                final byte flags = wrapper.passthrough(Types.BYTE);
                if ((flags & 0x01) != 0) wrapper.passthrough(Types.INT);
                if ((flags & 0x02) != 0) wrapper.passthrough(Types.INT);
            }
            case "brigadier:long" -> {
                final byte flags = wrapper.passthrough(Types.BYTE);
                if ((flags & 0x01) != 0) wrapper.passthrough(Types.LONG);
                if ((flags & 0x02) != 0) wrapper.passthrough(Types.LONG);
            }
            case "brigadier:string" -> wrapper.passthrough(Types.VAR_INT);
            case "minecraft:entity", "minecraft:score_holder" -> wrapper.passthrough(Types.BYTE);
            case "minecraft:resource", "minecraft:resource_or_tag" -> wrapper.passthrough(Types.STRING);
            default -> {
            }
        }
    }

    @Override
    protected void onMappingDataLoaded() {
        EntityTypes22w13.initialize(this);
        ParticleType.Fillers.fill1_19(this, SNAPSHOT_PARTICLE);
        super.onMappingDataLoaded();
    }

    @Override
    public void init(final UserConnection connection) {
        addEntityTracker(connection, new EntityTrackerBase(connection, EntityTypes22w13.PLAYER));
    }

    @Override
    public MappingData22w13 getMappingData() {
        return MAPPINGS;
    }

    @Override
    public EntityPacketRewriter22w13 getEntityRewriter() {
        return entityRewriter;
    }

    @Override
    public BlockItemPacketRewriter22w13 getItemRewriter() {
        return itemRewriter;
    }

    @Override
    public ParticleRewriter<ClientboundPackets1_19> getParticleRewriter() {
        return particleRewriter;
    }

    @Override
    public TagRewriter<ClientboundPackets1_19> getTagRewriter() {
        return tagRewriter;
    }
}
