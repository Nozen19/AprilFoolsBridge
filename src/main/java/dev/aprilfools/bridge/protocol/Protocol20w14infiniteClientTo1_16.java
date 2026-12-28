package dev.aprilfools.bridge.protocol;

import com.viaversion.viaaprilfools.protocol.s20w14infinitetov1_16.Protocol20w14infiniteTo1_16;
import com.viaversion.viaaprilfools.protocol.s20w14infinitetov1_16.data.BiomeData20w14infinite;
import com.viaversion.viaaprilfools.protocol.s20w14infinitetov1_16.packet.ClientboundPackets20w14infinite;
import com.viaversion.viaaprilfools.protocol.s20w14infinitetov1_16.packet.ServerboundPackets20w14infinite;
import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.LongArrayTag;
import com.viaversion.nbt.tag.Tag;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.data.MappingData;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.minecraft.chunks.Chunk;
import com.viaversion.viaversion.api.minecraft.chunks.DataPalette;
import com.viaversion.viaversion.api.minecraft.chunks.PaletteType;
import com.viaversion.viaversion.api.minecraft.entities.EntityTypes1_16;
import com.viaversion.viaversion.api.protocol.AbstractProtocol;
import com.viaversion.viaversion.api.protocol.Protocol;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_15;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_16;
import com.viaversion.viaversion.data.entity.EntityTrackerBase;
import com.viaversion.viaversion.protocols.v1_15_2to1_16.data.AttributeMappings1_16;
import com.viaversion.viaversion.protocols.v1_15_2to1_16.packet.ClientboundPackets1_16;
import com.viaversion.viaversion.protocols.v1_15_2to1_16.packet.ServerboundPackets1_16;
import com.viaversion.viaversion.rewriter.BlockRewriter;
import com.viaversion.viaversion.rewriter.ItemRewriter;
import com.viaversion.viaversion.rewriter.ParticleRewriter;
import com.viaversion.viaversion.rewriter.RecipeRewriter;
import com.viaversion.viaversion.rewriter.SoundRewriter;
import com.viaversion.viaversion.rewriter.StatisticsRewriter;
import com.viaversion.viaversion.util.CompactArrayUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Adds the missing client direction for 20w14infinite: a 20w14infinite client
 * (protocol 709) connects to a 1.16 translation target, which ViaBackwards then
 * carries to the modern server. It is the inverse of ViaAprilFools'
 * Protocol20w14infiniteTo1_16 and reuses the mappings and packet tables that
 * ViaAprilFools ships.
 */
public final class Protocol20w14infiniteClientTo1_16
    extends AbstractProtocol<ClientboundPackets1_16, ClientboundPackets20w14infinite, ServerboundPackets1_16, ServerboundPackets20w14infinite> {

    private static final Map<String, String> REVERSE_ATTRIBUTES = new HashMap<>();

    static {
        for (final Map.Entry<String, String> entry : AttributeMappings1_16.attributeIdentifierMappings().entrySet()) {
            REVERSE_ATTRIBUTES.put(entry.getValue(), entry.getKey());
        }
    }

    private final Inverted20w14MappingData mappingData =
        new Inverted20w14MappingData(Protocol20w14infiniteTo1_16.MAPPINGS);
    private final EntityPacketRewriter20w14infiniteClient entityRewriter =
        new EntityPacketRewriter20w14infiniteClient(this);
    private final ItemRewriter<ClientboundPackets1_16, ServerboundPackets20w14infinite, Protocol20w14infiniteClientTo1_16> itemRewriter;
    private final ParticleRewriter<ClientboundPackets1_16> particleRewriter = new ParticleRewriter<>(this);

    public Protocol20w14infiniteClientTo1_16() {
        super(
            ClientboundPackets1_16.class,
            ClientboundPackets20w14infinite.class,
            ServerboundPackets1_16.class,
            ServerboundPackets20w14infinite.class
        );
        this.itemRewriter = new ItemRewriter<>(this, Types.ITEM1_13_2, Types.ITEM1_13_2_SHORT_ARRAY);
    }

    @Override
    public Class<? extends Protocol<?, ?, ?, ?>> dependsOn() {
        return Protocol20w14infiniteTo1_16.class;
    }

    @Override
    public MappingData getMappingData() {
        return this.mappingData;
    }

    @Override
    public ItemRewriter<ClientboundPackets1_16, ServerboundPackets20w14infinite, Protocol20w14infiniteClientTo1_16> getItemRewriter() {
        return this.itemRewriter;
    }

    @Override
    public EntityPacketRewriter20w14infiniteClient getEntityRewriter() {
        return this.entityRewriter;
    }

    @Override
    public ParticleRewriter<ClientboundPackets1_16> getParticleRewriter() {
        return this.particleRewriter;
    }

    @Override
    protected void registerPackets() {
        super.registerPackets();

        this.itemRewriter.registerCooldown(ClientboundPackets1_16.COOLDOWN);
        this.itemRewriter.registerSetContent(ClientboundPackets1_16.CONTAINER_SET_CONTENT);
        this.itemRewriter.registerSetSlot(ClientboundPackets1_16.CONTAINER_SET_SLOT);
        this.itemRewriter.registerMerchantOffers1_14_4(ClientboundPackets1_16.MERCHANT_OFFERS);
        this.itemRewriter.registerAdvancements(ClientboundPackets1_16.UPDATE_ADVANCEMENTS);
        this.itemRewriter.registerContainerClick(ServerboundPackets20w14infinite.CONTAINER_CLICK);
        this.itemRewriter.registerSetCreativeModeSlot(ServerboundPackets20w14infinite.SET_CREATIVE_MODE_SLOT);

        final BlockRewriter<ClientboundPackets1_16> blockRewriter = BlockRewriter.for1_14(this);
        blockRewriter.registerBlockEvent(ClientboundPackets1_16.BLOCK_EVENT);
        blockRewriter.registerBlockUpdate(ClientboundPackets1_16.BLOCK_UPDATE);
        blockRewriter.registerChunkBlocksUpdate(ClientboundPackets1_16.CHUNK_BLOCKS_UPDATE);
        blockRewriter.registerBlockBreakAck(ClientboundPackets1_16.BLOCK_BREAK_ACK);
        blockRewriter.registerLevelEvent1_13(ClientboundPackets1_16.LEVEL_EVENT);

        this.particleRewriter.registerLevelParticles1_13(ClientboundPackets1_16.LEVEL_PARTICLES, Types.DOUBLE);

        final SoundRewriter<ClientboundPackets1_16> soundRewriter = new SoundRewriter<>(this);
        soundRewriter.registerSound(ClientboundPackets1_16.SOUND);
        soundRewriter.registerSound(ClientboundPackets1_16.SOUND_ENTITY);
        soundRewriter.registerNamedSound(ClientboundPackets1_16.CUSTOM_SOUND);
        soundRewriter.registerStopSound(ClientboundPackets1_16.STOP_SOUND);

        new StatisticsRewriter<>(this).register(ClientboundPackets1_16.AWARD_STATS);
        new RecipeRewriter<>(this).register(ClientboundPackets1_16.UPDATE_RECIPES);

        this.registerClientbound(ClientboundPackets1_16.CHAT, wrapper -> {
            wrapper.passthrough(Types.COMPONENT);
            wrapper.passthrough(Types.BYTE);
            wrapper.read(Types.UUID); // 20w14infinite has no sender UUID
        });

        this.registerClientbound(ClientboundPackets1_16.LIGHT_UPDATE, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // chunk x
            wrapper.passthrough(Types.VAR_INT); // chunk z
            wrapper.read(Types.BOOLEAN); // trust edges, not present in 20w14infinite
        });

        this.registerClientbound(ClientboundPackets1_16.LEVEL_CHUNK, wrapper -> {
            final Chunk chunk = wrapper.read(ChunkType1_16.TYPE);
            for (int s = 0; s < chunk.getSections().length; s++) {
                if (chunk.getSections()[s] == null) {
                    continue;
                }
                final DataPalette palette = chunk.getSections()[s].palette(PaletteType.BLOCKS);
                palette.replaceIds(this.mappingData::getNewBlockStateId);
            }
            final int[] biomes = chunk.getBiomeData();
            if (biomes != null) {
                for (int i = 0; i < biomes.length; i++) {
                    if (!BiomeData20w14infinite.isValid(biomes[i])) {
                        biomes[i] = 1; // plains
                    }
                }
            }
            // 1.16 stores heightmaps with per-long padding; 1.15/20w14infinite does not.
            final CompoundTag heightMaps = chunk.getHeightMap();
            if (heightMaps != null) {
                for (final Map.Entry<String, Tag> entry : heightMaps) {
                    if (!(entry.getValue() instanceof final LongArrayTag heightMap)) {
                        continue;
                    }
                    final int[] values = new int[256];
                    CompactArrayUtil.iterateCompactArrayWithPadding(9, values.length, heightMap.getValue(), (i, value) -> values[i] = value);
                    heightMap.setValue(CompactArrayUtil.createCompactArray(9, values.length, i -> values[i]));
                }
            }
            wrapper.write(ChunkType1_15.TYPE, chunk);
        });

        this.registerClientbound(ClientboundPackets1_16.LOGIN, wrapper -> {
            final int entityId = wrapper.passthrough(Types.INT);
            wrapper.passthrough(Types.UNSIGNED_BYTE); // gamemode
            wrapper.read(Types.BYTE); // previous gamemode
            wrapper.read(Types.STRING_ARRAY); // world names
            wrapper.read(Types.NAMED_COMPOUND_TAG); // dimension registry
            final String dimensionType = wrapper.read(Types.STRING);
            final String dimensionName = wrapper.read(Types.STRING);
            wrapper.write(Types.INT, dimensionId(dimensionType));
            wrapper.passthrough(Types.LONG); // hashed seed
            wrapper.passthrough(Types.UNSIGNED_BYTE); // max players
            final int viewDistance = wrapper.read(Types.VAR_INT);
            final boolean reducedDebug = wrapper.read(Types.BOOLEAN);
            final boolean showDeathScreen = wrapper.read(Types.BOOLEAN);
            final boolean isDebug = wrapper.read(Types.BOOLEAN);
            final boolean isFlat = wrapper.read(Types.BOOLEAN);
            wrapper.write(Types.STRING, isFlat ? "flat" : "default");
            wrapper.write(Types.VAR_INT, viewDistance);
            wrapper.write(Types.BOOLEAN, reducedDebug);
            wrapper.write(Types.BOOLEAN, showDeathScreen);
            this.entityRewriter.trackPlayer(wrapper.user(), entityId);
            this.entityRewriter.trackWorld(wrapper.user(), dimensionName);
        });

        this.registerClientbound(ClientboundPackets1_16.RESPAWN, wrapper -> {
            final String dimensionType = wrapper.read(Types.STRING);
            final String dimensionName = wrapper.read(Types.STRING);
            wrapper.write(Types.INT, dimensionId(dimensionType));
            wrapper.passthrough(Types.LONG); // seed
            wrapper.passthrough(Types.UNSIGNED_BYTE); // gamemode
            wrapper.read(Types.BYTE); // previous gamemode
            wrapper.read(Types.BOOLEAN); // debug
            final boolean isFlat = wrapper.read(Types.BOOLEAN);
            wrapper.read(Types.BOOLEAN); // keep all playerdata
            wrapper.write(Types.STRING, isFlat ? "flat" : "default");
            this.entityRewriter.trackWorld(wrapper.user(), dimensionName);
        });

        this.registerClientbound(ClientboundPackets1_16.SET_EQUIPMENT, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // entity id
            // The 20w14infinite packet has one slot (as a VarInt). Keep the first
            // 1.16 equipment entry and consume any following entries.
            byte slot = wrapper.read(Types.BYTE);
            boolean first = true;
            do {
                final Item item = wrapper.read(Types.ITEM1_13_2);
                if (first) {
                    wrapper.write(Types.VAR_INT, slot & 0x7F);
                    wrapper.write(
                        Types.ITEM1_13_2,
                        this.itemRewriter.handleItemToClient(wrapper.user(), item)
                    );
                    first = false;
                }
                if ((slot & 0x80) == 0) {
                    break;
                }
                slot = wrapper.read(Types.BYTE);
            } while (true);
        });

        this.registerClientbound(ClientboundPackets1_16.UPDATE_ATTRIBUTES, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // entity id
            final int size = wrapper.passthrough(Types.INT);
            for (int i = 0; i < size; i++) {
                final String key = wrapper.read(Types.STRING);
                final String mapped = REVERSE_ATTRIBUTES.getOrDefault(
                    key,
                    key.startsWith("minecraft:") ? key.substring("minecraft:".length()) : key
                );
                wrapper.write(Types.STRING, mapped);
                wrapper.passthrough(Types.DOUBLE); // value
                final int modifierSize = wrapper.passthrough(Types.VAR_INT);
                for (int j = 0; j < modifierSize; j++) {
                    wrapper.passthrough(Types.UUID);
                    wrapper.passthrough(Types.DOUBLE);
                    wrapper.passthrough(Types.BYTE);
                }
            }
        });

        this.registerServerbound(ServerboundPackets20w14infinite.INTERACT, wrapper -> {
            wrapper.passthrough(Types.VAR_INT); // entity id
            final int action = wrapper.passthrough(Types.VAR_INT);
            if (action == 0 || action == 2) {
                if (action == 2) {
                    wrapper.passthrough(Types.FLOAT);
                    wrapper.passthrough(Types.FLOAT);
                    wrapper.passthrough(Types.FLOAT);
                }
                wrapper.passthrough(Types.VAR_INT); // hand
            }
            wrapper.write(Types.BOOLEAN, false); // sneaking flag expected by 1.16
        });

        this.registerServerbound(ServerboundPackets20w14infinite.PLAYER_ABILITIES, wrapper -> {
            wrapper.passthrough(Types.BYTE); // flags
            wrapper.read(Types.FLOAT); // flying speed, not sent in 1.16 client packet
            wrapper.read(Types.FLOAT); // walking speed
        });

        this.registerServerbound(ServerboundPackets20w14infinite.EDIT_BOOK, wrapper -> {
            wrapper.write(
                Types.ITEM1_13_2,
                this.itemRewriter.handleItemToServer(wrapper.user(), wrapper.read(Types.ITEM1_13_2))
            );
        });
    }

    private static int dimensionId(final String dimensionType) {
        if (dimensionType.endsWith("the_nether")) {
            return -1;
        }
        if (dimensionType.endsWith("the_end")) {
            return 1;
        }
        return 0;
    }

    @Override
    public void init(final UserConnection connection) {
        this.addEntityTracker(connection, new EntityTrackerBase(connection, EntityTypes1_16.PLAYER));
    }
}
