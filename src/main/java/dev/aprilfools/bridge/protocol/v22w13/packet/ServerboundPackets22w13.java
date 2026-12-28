package dev.aprilfools.bridge.protocol.v22w13.packet;

import com.viaversion.viaversion.api.protocol.packet.ServerboundPacketType;

public enum ServerboundPackets22w13 implements ServerboundPacketType {

    ACCEPT_TELEPORTATION(0),
    BLOCK_ENTITY_TAG_QUERY(1),
    CHANGE_DIFFICULTY(2),
    CHAT(3),
    CLIENT_COMMAND(4),
    CLIENT_INFORMATION(5),
    COMMAND_SUGGESTION(6),
    CONTAINER_BUTTON_CLICK(7),
    CONTAINER_CLICK(8),
    CONTAINER_CLOSE(9),
    CUSTOM_PAYLOAD(10),
    EDIT_BOOK(11),
    ENTITY_TAG_QUERY(12),
    INTERACT(13),
    JIGSAW_GENERATE(14),
    KEEP_ALIVE(15),
    LOCK_DIFFICULTY(16),
    MOVE_PLAYER_POS(17),
    MOVE_PLAYER_POS_ROT(18),
    MOVE_PLAYER_ROT(19),
    MOVE_PLAYER_STATUS_ONLY(20),
    MOVE_VEHICLE(21),
    PADDLE_BOAT(22),
    PICK_ITEM(23),
    PLACE_RECIPE(24),
    PLAYER_ABILITIES(25),
    PLAYER_ACTION(26),
    PLAYER_COMMAND(27),
    PLAYER_INPUT(28),
    PONG(29),
    RECIPE_BOOK_CHANGE_SETTINGS(30),
    RECIPE_BOOK_SEEN_RECIPE(31),
    RENAME_ITEM(32),
    RESOURCE_PACK(33),
    SEEN_ADVANCEMENTS(34),
    SELECT_TRADE(35),
    SET_BEACON(36),
    SET_CARRIED_ITEM(37),
    SET_COMMAND_BLOCK(38),
    SET_COMMAND_MINECART(39),
    SET_CREATIVE_MODE_SLOT(40),
    SET_JIGSAW_BLOCK(41),
    SET_STRUCTURE_BLOCK(42),
    SIGN_UPDATE(43),
    SWING(44),
    THROW(45),
    TELEPORT_TO_ENTITY(46),
    USE_ITEM_ON(47),
    USE_ITEM(48);

    private final int id;

    ServerboundPackets22w13(final int id) {
        this.id = id;
    }

    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public String getName() {
        return name();
    }
}
