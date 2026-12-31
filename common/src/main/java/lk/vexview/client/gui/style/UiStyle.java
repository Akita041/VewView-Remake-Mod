package lk.vexview.client.gui.style;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;

/**
 * Optional modern rendering style carried in GUI metadata. GUIs without a style keep the
 * legacy VexGui rendering; the login GUI opts in through login.yml's style section.
 */
public final class UiStyle {
    public static final UiStyle NONE = new UiStyle(null);

    public final boolean modern;
    public final boolean split;
    public final int scrim;
    public final int scrimBottom;
    public final boolean cardEnabled;
    public final int cardX;
    public final int cardY;
    public final int cardWidth;
    public final int cardHeight;
    public final int cardColor;
    public final int cardBorderColor;
    public final int cardRadius;
    public final int cardBorderWidth;
    public final boolean cardShadow;
    public final boolean cardBevel;
    public final int fieldRadius;
    public final boolean fieldBevel;
    public final boolean fieldTexture;
    public final int fieldBackground;
    public final int fieldFocusBackground;
    public final int fieldBorder;
    public final int fieldFocusBorder;
    public final int fieldText;
    public final int fieldPlaceholder;
    public final int buttonRadius;
    public final boolean buttonBevel;
    public final boolean buttonTexture;
    public final int buttonPrimary;
    public final int buttonPrimaryHover;
    public final int buttonPrimaryBorder;
    public final int buttonSecondary;
    public final int buttonSecondaryHover;
    public final int buttonSecondaryBorder;
    public final int buttonText;
    public final int buttonDisabled;
    public final int buttonDisabledText;
    public final Chat chat;

    private UiStyle(JsonObject obj) {
        JsonObject card = obj == null ? null : object(obj, "card");
        JsonObject field = obj == null ? null : object(obj, "field");
        JsonObject button = obj == null ? null : object(obj, "button");
        JsonObject chatObj = obj == null ? null : object(obj, "chat");

        this.modern = obj != null;
        this.split = obj != null && "split".equalsIgnoreCase(string(obj, "layout", "dock"));
        this.scrim = obj == null ? 0 : color(obj, "scrim", 0x33000000);
        this.scrimBottom = obj == null ? 0 : color(obj, "scrimBottom", this.scrim);

        this.cardEnabled = obj != null && bool(card, "enabled", true);
        this.cardX = obj == null ? 0 : integer(card, "x", 0, 0, 100000);
        this.cardY = obj == null ? 0 : integer(card, "y", 0, 0, 100000);
        this.cardWidth = obj == null ? 0 : integer(card, "width", 0, 0, 100000);
        this.cardHeight = obj == null ? 0 : integer(card, "height", 0, 0, 100000);
        this.cardColor = obj == null ? 0 : color(card, "color", 0xE61B2029);
        this.cardBorderColor = obj == null ? 0 : color(card, "borderColor", 0xFF343A46);
        this.cardRadius = obj == null ? 0 : integer(card, "radius", 0, 0, 40);
        this.cardBorderWidth = obj == null ? 0 : integer(card, "borderWidth", 1, 1, 4);
        this.cardShadow = obj != null && bool(card, "shadow", true);
        this.cardBevel = obj != null && bool(card, "bevel", true);

        this.fieldRadius = obj == null ? 0 : integer(field, "radius", 0, 0, 40);
        this.fieldBevel = obj != null && bool(field, "bevel", false);
        this.fieldTexture = obj != null && bool(field, "texture", true);
        this.fieldBackground = obj == null ? 0 : color(field, "background", 0xC0000000);
        this.fieldFocusBackground = obj == null ? 0 : color(field, "focusBackground", 0xD9000000);
        this.fieldBorder = obj == null ? 0 : color(field, "border", 0xFFA0A0A0);
        this.fieldFocusBorder = obj == null ? 0 : color(field, "focusBorder", 0xFFD7E6FF);
        this.fieldText = obj == null ? 0 : color(field, "text", 0xFFFFFFFF);
        this.fieldPlaceholder = obj == null ? 0 : color(field, "placeholder", 0xFF808080);

        this.buttonRadius = obj == null ? 0 : integer(button, "radius", 0, 0, 40);
        this.buttonBevel = obj != null && bool(button, "bevel", true);
        this.buttonTexture = obj != null && bool(button, "texture", true);
        this.buttonPrimary = obj == null ? 0 : color(button, "primary", 0xFF3B7D45);
        this.buttonPrimaryHover = obj == null ? 0 : color(button, "primaryHover", 0xFF4E9959);
        this.buttonPrimaryBorder = obj == null ? 0 : color(button, "primaryBorder", 0xFF12301A);
        this.buttonSecondary = obj == null ? 0 : color(button, "secondary", 0xFF6D6D6D);
        this.buttonSecondaryHover = obj == null ? 0 : color(button, "secondaryHover", 0xFF7A7A7A);
        this.buttonSecondaryBorder = obj == null ? 0 : color(button, "secondaryBorder", 0xFF1E1E1E);
        this.buttonText = obj == null ? 0 : color(button, "text", 0xFFF5F5F5);
        this.buttonDisabled = obj == null ? 0 : color(button, "disabled", 0xFF4A4A4A);
        this.buttonDisabledText = obj == null ? 0 : color(button, "disabledText", 0xFFA0A0A0);

        this.chat = obj == null ? Chat.LEGACY : new Chat(chatObj, true);
    }

    public static UiStyle parse(JsonElement element) {
        if (element == null || element.isJsonNull() || !element.isJsonObject()) {
            return NONE;
        }
        return new UiStyle(element.getAsJsonObject());
    }

    public static final class Chat {
        public static final Chat LEGACY = new Chat(null, false);

        public final boolean enabled;
        public final String position;
        public final int offsetX;
        public final int offsetY;
        public final int width;
        public final boolean fillWidth;
        public final boolean fillHeight;
        public final int topMargin;
        public final int maxMessages;
        public final int maxLines;
        public final int maxAgeSeconds;
        public final int padding;
        public final int lineHeight;
        public final int radius;
        public final boolean bevel;
        public final int background;
        public final int border;
        public final boolean shadow;
        public final boolean textShadow;
        public final String title;
        public final int titleColor;
        public final boolean titleBold;

        private Chat(JsonObject obj, boolean modern) {
            if (!modern) {
                this.enabled = true;
                this.position = "top-left";
                this.offsetX = 6;
                this.offsetY = 6;
                this.width = 360;
                this.fillWidth = false;
                this.fillHeight = false;
                this.topMargin = 10;
                this.maxMessages = 8;
                this.maxLines = 12;
                this.maxAgeSeconds = 15;
                this.padding = 4;
                this.lineHeight = 10;
                this.radius = 0;
                this.bevel = false;
                this.background = 0x99000000;
                this.border = 0;
                this.shadow = false;
                this.textShadow = true;
                this.title = "";
                this.titleColor = 0xFFFFFFFF;
                this.titleBold = false;
                return;
            }
            JsonObject settings = obj == null ? new JsonObject() : obj;
            this.enabled = bool(settings, "enabled", true);
            String positionValue = string(settings, "position", "bottom-center");
            this.position = positionValue == null ? "bottom-center" : positionValue.trim().toLowerCase(Locale.ROOT);
            this.offsetX = integer(settings, "offsetX", 10, 0, 2000);
            this.offsetY = integer(settings, "offsetY", 20, 0, 2000);
            this.width = integer(settings, "width", 180, 120, 1200);
            this.fillWidth = bool(settings, "fillWidth", false);
            this.fillHeight = bool(settings, "fillHeight", false);
            this.topMargin = integer(settings, "topMargin", 10, 0, 2000);
            this.maxMessages = integer(settings, "maxMessages", 8, 1, 32);
            this.maxLines = integer(settings, "maxLines", 16, 1, 60);
            this.maxAgeSeconds = integer(settings, "maxAgeSeconds", 60, 1, 300);
            this.padding = integer(settings, "padding", 4, 0, 32);
            this.lineHeight = integer(settings, "lineHeight", 9, 9, 24);
            this.radius = integer(settings, "radius", 0, 0, 40);
            this.bevel = bool(settings, "bevel", false);
            this.background = color(settings, "background", 0xD90E1014);
            this.border = color(settings, "border", 0xFF3A404A);
            this.shadow = bool(settings, "shadow", false);
            this.textShadow = bool(settings, "textShadow", true);
            String titleValue = string(settings, "title", "服务器消息");
            this.title = titleValue == null ? "" : titleValue;
            this.titleColor = color(settings, "titleColor", 0xFFE6C877);
            this.titleBold = bool(settings, "titleBold", true);
        }
    }

    private static JsonObject object(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || !obj.get(key).isJsonObject()) {
            return null;
        }
        return obj.getAsJsonObject(key);
    }

    private static boolean bool(JsonObject obj, String key, boolean fallback) {
        if (obj == null || !obj.has(key)) {
            return fallback;
        }
        JsonElement element = obj.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            return fallback;
        }
        try {
            return element.getAsBoolean();
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static int integer(JsonObject obj, String key, int fallback, int min, int max) {
        if (obj == null || !obj.has(key)) {
            return fallback;
        }
        JsonElement element = obj.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            return fallback;
        }
        try {
            int value = element.getAsInt();
            return Math.max(min, Math.min(max, value));
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static String string(JsonObject obj, String key, String fallback) {
        if (obj == null || !obj.has(key)) {
            return fallback;
        }
        JsonElement element = obj.get(key);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            return fallback;
        }
        try {
            return element.getAsString();
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static int color(JsonObject obj, String key, int fallback) {
        if (obj == null || !obj.has(key)) {
            return fallback;
        }
        JsonElement element = obj.get(key);
        if (!element.isJsonPrimitive()) {
            return fallback;
        }
        String text;
        try {
            text = element.getAsString().trim();
        } catch (RuntimeException e) {
            return fallback;
        }
        if (text.isEmpty() || "none".equalsIgnoreCase(text) || "transparent".equalsIgnoreCase(text)) {
            return 0;
        }
        if (text.startsWith("#")) {
            text = text.substring(1);
        } else if (text.startsWith("0x") || text.startsWith("0X")) {
            text = text.substring(2);
        }
        try {
            if (text.length() == 3) {
                StringBuilder expanded = new StringBuilder(6);
                for (int i = 0; i < text.length(); i++) {
                    expanded.append(text.charAt(i)).append(text.charAt(i));
                }
                text = expanded.toString();
            }
            if (text.length() == 6) {
                return 0xFF000000 | Integer.parseInt(text, 16);
            }
            if (text.length() == 8) {
                return (int) Long.parseLong(text, 16);
            }
        } catch (RuntimeException e) {
            return fallback;
        }
        return fallback;
    }
}
