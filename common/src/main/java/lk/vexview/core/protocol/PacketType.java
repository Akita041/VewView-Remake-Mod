package lk.vexview.core.protocol;

public enum PacketType {
    GUI("gui"),
    HUD("hud"),
    TAG("tag"),
    WORLD_TAG("worldtag"),
    SCORE_BOARD("scorebroad"),
    FLOW_VIEW("flowview"),
    GUIDE("guide"),
    GAME_MENU("gamemenu"),
    DYNAMIC("dynamic"),
    VER("ver"),
    POTION("potion"),
    EFFECTS("effects"),
    ANNOUNCE("announce"),
    ITEM_ACTION("itemaction"),
    EXTRA("extra"),
    BUTTON("button"),
    CHECKBOX("checkbox"),
    SLOT_CLICK("slot_click"),
    FIELD_TEXT("fieldtext"),
    AREA_TEXT("areatext"),
    GUI_CLOSE("gui_close"),
    GUI_OPEN("gui_open"),
    HUD_BUTTON("hud_button"),
    KEY_PRESS("key_press"),
    CHANNEL_CHAT("channel_chat");

    private final String type;

    PacketType(String type) {
        this.type = type;
    }

    public String getType() {
        return this.type;
    }

    public static PacketType fromString(String value) {
        if (value == null) {
            return null;
        }
        for (PacketType type : values()) {
            if (type.type.equals(value)) {
                return type;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return this.type;
    }
}
