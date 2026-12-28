package dev.aprilfools.bridge.protocol.v22w13.rewriter;

import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_18;
import com.viaversion.viaversion.protocols.v1_18_2to1_19.packet.ClientboundPackets1_19;
import com.viaversion.viaversion.rewriter.BlockRewriter;
import com.viaversion.viaversion.rewriter.ItemRewriter;
import com.viaversion.viaversion.rewriter.RecipeRewriter;
import dev.aprilfools.bridge.protocol.v22w13.Protocol22w13;
import dev.aprilfools.bridge.protocol.v22w13.packet.ServerboundPackets22w13;

public final class BlockItemPacketRewriter22w13 extends ItemRewriter<ClientboundPackets1_19, ServerboundPackets22w13, Protocol22w13> {

    public BlockItemPacketRewriter22w13(final Protocol22w13 protocol) {
        super(protocol, Types.ITEM1_13_2, Types.ITEM1_13_2_ARRAY);
    }

    @Override
    public void registerPackets() {
        final BlockRewriter<ClientboundPackets1_19> blockRewriter = BlockRewriter.for1_18(protocol, ChunkType1_18::new);
        blockRewriter.registerBlockEvent(ClientboundPackets1_19.BLOCK_EVENT);
        blockRewriter.registerBlockUpdate(ClientboundPackets1_19.BLOCK_UPDATE);
        blockRewriter.registerSectionBlocksUpdate(ClientboundPackets1_19.SECTION_BLOCKS_UPDATE);
        blockRewriter.registerBlockBreakAck(ClientboundPackets1_19.BLOCK_CHANGED_ACK);
        blockRewriter.registerLevelEvent1_13(ClientboundPackets1_19.LEVEL_EVENT);
        blockRewriter.registerBlockEntityData1_18(ClientboundPackets1_19.BLOCK_ENTITY_DATA);
        blockRewriter.registerLevelChunk1_18(ClientboundPackets1_19.LEVEL_CHUNK_WITH_LIGHT);

        registerCooldown(ClientboundPackets1_19.COOLDOWN);
        registerSetContent1_17_1(ClientboundPackets1_19.CONTAINER_SET_CONTENT);
        registerSetSlot1_17_1(ClientboundPackets1_19.CONTAINER_SET_SLOT);
        registerAdvancements(ClientboundPackets1_19.UPDATE_ADVANCEMENTS);
        registerSetEquipment(ClientboundPackets1_19.SET_EQUIPMENT);
        registerMerchantOffers1_19(ClientboundPackets1_19.MERCHANT_OFFERS);

        registerContainerClick1_17_1(ServerboundPackets22w13.CONTAINER_CLICK);
        registerSetCreativeModeSlot(ServerboundPackets22w13.SET_CREATIVE_MODE_SLOT);
        protocol.registerServerbound(ServerboundPackets22w13.EDIT_BOOK, wrapper -> {
            final Item item = handleItemToServer(wrapper.user(), wrapper.read(mappedItemType()));
            wrapper.write(itemType(), item);
            wrapper.passthrough(Types.VAR_INT); // Slot
        });

        new RecipeRewriter<>(protocol).register(ClientboundPackets1_19.UPDATE_RECIPES);
    }
}
