package dev.aprilfools.bridge.protocol.v24w14.rewriter;

import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.minecraft.item.StructuredItem;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Type;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.api.type.types.chunk.ChunkType1_20_2;
import com.viaversion.viaversion.protocols.v1_20_2to1_20_3.rewriter.RecipeRewriter1_20_3;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundPacket1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ClientboundPackets1_20_5;
import com.viaversion.viaversion.protocols.v1_20_3to1_20_5.packet.ServerboundPackets1_20_5;
import com.viaversion.viaversion.rewriter.BlockRewriter;
import com.viaversion.viaversion.rewriter.StructuredItemRewriter;
import dev.aprilfools.bridge.protocol.v24w14.Protocol24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ServerboundPacket24w14;
import dev.aprilfools.bridge.protocol.v24w14.packet.ServerboundPackets24w14;
import java.util.ArrayList;
import java.util.List;

public final class BlockItemPacketRewriter24w14 extends StructuredItemRewriter<ClientboundPacket1_20_5, ServerboundPacket24w14, Protocol24w14> {

    public BlockItemPacketRewriter24w14(final Protocol24w14 protocol) {
        super(protocol);
    }

    @Override
    public void registerPackets() {
        final BlockRewriter<ClientboundPacket1_20_5> blockRewriter = BlockRewriter.for1_20_2(protocol, ChunkType1_20_2::new);
        blockRewriter.registerBlockEvent(ClientboundPackets1_20_5.BLOCK_EVENT);
        blockRewriter.registerBlockUpdate(ClientboundPackets1_20_5.BLOCK_UPDATE);
        blockRewriter.registerSectionBlocksUpdate1_20(ClientboundPackets1_20_5.SECTION_BLOCKS_UPDATE);
        blockRewriter.registerLevelEvent1_13(ClientboundPackets1_20_5.LEVEL_EVENT);
        blockRewriter.registerBlockEntityData1_18(ClientboundPackets1_20_5.BLOCK_ENTITY_DATA);
        blockRewriter.registerLevelChunk1_18(ClientboundPackets1_20_5.LEVEL_CHUNK_WITH_LIGHT);

        registerCooldown(ClientboundPackets1_20_5.COOLDOWN);
        registerSetContent1_17_1(ClientboundPackets1_20_5.CONTAINER_SET_CONTENT);
        registerSetSlot1_17_1(ClientboundPackets1_20_5.CONTAINER_SET_SLOT);
        registerAdvancements1_20_3(ClientboundPackets1_20_5.UPDATE_ADVANCEMENTS);
        registerSetEquipment(ClientboundPackets1_20_5.SET_EQUIPMENT);
        registerMerchantOffers1_20_5(ClientboundPackets1_20_5.MERCHANT_OFFERS);

        registerContainerClick1_17_1(ServerboundPackets24w14.CONTAINER_CLICK);
        registerSetCreativeModeSlot1_20_5(ServerboundPackets24w14.SET_CREATIVE_MODE_SLOT);
        protocol.registerServerbound(ServerboundPackets24w14.EDIT_BOOK, wrapper -> {
            final Item item = handleItemToServer(wrapper.user(), wrapper.read(mappedItemType()));
            wrapper.write(itemType(), item);
            wrapper.passthrough(Types.VAR_INT); // Slot
        });

        final RecipeRewriter1_20_3<ClientboundPacket1_20_5> recipeRewriter = new RecipeRewriter1_20_3<>(protocol) {
            @Override
            protected Type<Item> itemType() {
                return protocol.getItemRewriter().itemType();
            }

            @Override
            protected Type<Item[]> itemArrayType() {
                return protocol.getItemRewriter().itemArrayType();
            }

            @Override
            protected Type<Item> mappedItemType() {
                return protocol.getItemRewriter().mappedItemType();
            }

            @Override
            protected Type<Item[]> mappedItemArrayType() {
                return protocol.getItemRewriter().mappedItemArrayType();
            }

            @Override
            protected void handleIngredient(final PacketWrapper wrapper) {
                final Item[] items = wrapper.read(itemArrayType());
                final List<Item> newItems = new ArrayList<>(items.length);
                for (final Item item : items) {
                    if (item == null || item.isEmpty()) {
                        continue;
                    }
                    newItems.add(rewrite(wrapper.user(), item));
                }
                wrapper.write(mappedItemArrayType(), newItems.toArray(new Item[0]));
            }

            @Override
            protected void handleResult(final PacketWrapper wrapper) {
                Item result = rewrite(wrapper.user(), wrapper.read(itemType()));
                if (result == null || result.isEmpty()) {
                    result = new StructuredItem(1, 1);
                }
                wrapper.write(mappedItemType(), result);
            }
        };
        recipeRewriter.register1_20_5(ClientboundPackets1_20_5.UPDATE_RECIPES);
    }
}
