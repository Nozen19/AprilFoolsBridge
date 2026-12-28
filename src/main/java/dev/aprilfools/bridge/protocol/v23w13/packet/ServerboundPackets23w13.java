package dev.aprilfools.bridge.protocol.v23w13.packet;

import com.viaversion.viaversion.api.protocol.packet.ServerboundPacketType;

public enum ServerboundPackets23w13 implements ServerboundPacketType {

    ACCEPT_TELEPORTATION(0),
    BLOCK_ENTITY_TAG_QUERY(1),
    CHANGE_DIFFICULTY(2),
    CHAT_ACK(3),
    CHAT_COMMAND(4),
    CHAT(5),
    CHAT_SESSION_UPDATE(6),
    CLIENT_COMMAND(7),
    CLIENT_INFORMATION(8),
    COMMAND_SUGGESTION(9),
    CONTAINER_BUTTON_CLICK(10),
    CONTAINER_CLICK(11),
    CONTAINER_CLOSE(12),
    CUSTOM_PAYLOAD(13),
    EDIT_BOOK(14),
    ENTITY_TAG_QUERY(15),
    INTERACT(16),
    JIGSAW_GENERATE(17),
    KEEP_ALIVE(18),
    LOCK_DIFFICULTY(19),
    MOVE_PLAYER_POS(20),
    MOVE_PLAYER_POS_ROT(21),
    MOVE_PLAYER_ROT(22),
    MOVE_PLAYER_STATUS_ONLY(23),
    MOVE_VEHICLE(24),
    PADDLE_BOAT(25),
    PICK_ITEM(26),
    PLACE_RECIPE(27),
    PLAYER_ABILITIES(28),
    PLAYER_ACTION(29),
    PLAYER_COMMAND(30),
    PLAYER_INPUT(31),
    PONG(32),
    RECIPE_BOOK_CHANGE_SETTINGS(33),
    RECIPE_BOOK_SEEN_RECIPE(34),
    RENAME_ITEM(35),
    RESOURCE_PACK(36),
    SEEN_ADVANCEMENTS(37),
    SELECT_TRADE(38),
    SET_BEACON(39),
    SET_CARRIED_ITEM(40),
    SET_COMMAND_BLOCK(41),
    SET_COMMAND_MINECART(42),
    SET_CREATIVE_MODE_SLOT(43),
    SET_JIGSAW_BLOCK(44),
    SET_STRUCTURE_BLOCK(45),
    SIGN_UPDATE(46),
    SWING(47),
    TELEPORT_TO_ENTITY(48),
    USE_ITEM_ON(49),
    USE_ITEM(50),
    VOTE_CAST(51),
    CRASH_VEHICLE(52);

    private final int id;

    ServerboundPackets23w13(final int id) {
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
