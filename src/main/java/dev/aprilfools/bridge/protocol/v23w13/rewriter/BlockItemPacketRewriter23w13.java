package dev.aprilfools.bridge.protocol.v23w13.rewriter;

import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_18;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.packet.ClientboundPackets1_19_4;
import com.viaversion.viaversion.protocols.v1_19_3to1_19_4.rewriter.RecipeRewriter1_19_4;
import com.viaversion.viaversion.rewriter.BlockRewriter;
import com.viaversion.viaversion.rewriter.ItemRewriter;
import dev.aprilfools.bridge.protocol.v23w13.Protocol23w13;
import dev.aprilfools.bridge.protocol.v23w13.packet.ServerboundPackets23w13;

public final class BlockItemPacketRewriter23w13 extends ItemRewriter<ClientboundPackets1_19_4, ServerboundPackets23w13, Protocol23w13> {

    public BlockItemPacketRewriter23w13(final Protocol23w13 protocol) {
        super(protocol, Types.ITEM1_13_2, Types.ITEM1_13_2_ARRAY);
    }

    @Override
    public void registerPackets() {
        final BlockRewriter<ClientboundPackets1_19_4> blockRewriter = BlockRewriter.for1_18(protocol, ChunkType1_18::new);
        blockRewriter.registerBlockEvent(ClientboundPackets1_19_4.BLOCK_EVENT);
        blockRewriter.registerBlockUpdate(ClientboundPackets1_19_4.BLOCK_UPDATE);
        blockRewriter.registerSectionBlocksUpdate1_20(ClientboundPackets1_19_4.SECTION_BLOCKS_UPDATE);
        blockRewriter.registerLevelEvent1_13(ClientboundPackets1_19_4.LEVEL_EVENT);
        blockRewriter.registerBlockEntityData1_18(ClientboundPackets1_19_4.BLOCK_ENTITY_DATA);
        blockRewriter.registerLevelChunk1_18(ClientboundPackets1_19_4.LEVEL_CHUNK_WITH_LIGHT);

        registerCooldown(ClientboundPackets1_19_4.COOLDOWN);
        registerSetContent1_17_1(ClientboundPackets1_19_4.CONTAINER_SET_CONTENT);
        registerSetSlot1_17_1(ClientboundPackets1_19_4.CONTAINER_SET_SLOT);
        protocol.registerClientbound(ClientboundPackets1_19_4.UPDATE_ADVANCEMENTS, wrapper -> {
            wrapper.passthrough(Types.BOOLEAN); // Reset/clear
            final int size = wrapper.passthrough(Types.VAR_INT);
            for (int i = 0; i < size; i++) {
                wrapper.passthrough(Types.STRING); // Identifier
                wrapper.passthrough(Types.OPTIONAL_STRING); // Parent
                if (wrapper.passthrough(Types.BOOLEAN)) {
                    wrapper.passthrough(Types.COMPONENT); // Title
                    wrapper.passthrough(Types.COMPONENT); // Description
                    final Item icon = handleItemToClient(wrapper.user(), wrapper.read(itemType()));
                    wrapper.write(mappedItemType(), icon);
                    wrapper.passthrough(Types.VAR_INT); // Frame type
                    final int flags = wrapper.passthrough(Types.INT);
                    if ((flags & 1) != 0) {
                        wrapper.passthrough(Types.STRING); // Background texture
                    }
                    wrapper.passthrough(Types.FLOAT); // X
                    wrapper.passthrough(Types.FLOAT); // Y
                }
                wrapper.passthrough(Types.STRING_ARRAY); // Criteria
                final int requirements = wrapper.passthrough(Types.VAR_INT);
                for (int j = 0; j < requirements; j++) {
                    wrapper.passthrough(Types.STRING_ARRAY);
                }
                wrapper.passthrough(Types.BOOLEAN); // Send telemetry
            }
        });
        registerSetEquipment(ClientboundPackets1_19_4.SET_EQUIPMENT);
        registerMerchantOffers1_19(ClientboundPackets1_19_4.MERCHANT_OFFERS);

        registerContainerClick1_17_1(ServerboundPackets23w13.CONTAINER_CLICK);
        registerSetCreativeModeSlot(ServerboundPackets23w13.SET_CREATIVE_MODE_SLOT);
        protocol.registerServerbound(ServerboundPackets23w13.EDIT_BOOK, wrapper -> {
            final Item item = handleItemToServer(wrapper.user(), wrapper.read(mappedItemType()));
            wrapper.write(itemType(), item);
            wrapper.passthrough(Types.VAR_INT); // Slot
        });

        new RecipeRewriter1_19_4<>(protocol).register(ClientboundPackets1_19_4.UPDATE_RECIPES);
    }
}
