package lk.vexview.core.protocol.v3;

/**
 * V3 plugin-message channel identifiers. The string values are the wire-format
 * channel names and MUST NOT change.
 */
public enum Channel {
    NORMAL("vexview:normal"),
    CHAT("vexview:chat"),
    BASE64("vexview:base64"),
    BASE64_HUD("vexview:base64hud");

    private final String id;

    Channel(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }
}
