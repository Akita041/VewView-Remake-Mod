package lk.vexview.network;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.Envelope;

/**
 * Stores base64 image fragments received over the BASE64/BASE64_HUD channels.
 */
public final class Base64ImageStore {
    private static final Map<Channel, String> PENDING_IDS = new ConcurrentHashMap<>();
    private static final Map<String, byte[]> FRAGMENTS = new ConcurrentHashMap<>();

    private Base64ImageStore() {
    }

    public static void store(Channel channel, Envelope envelope) {
        if (channel != Channel.BASE64 && channel != Channel.BASE64_HUD) {
            return;
        }
        if (envelope == null || !envelope.data().isJsonObject()) {
            return;
        }
        JsonElement raw = envelope.data().getAsJsonObject().get("rawBytesBase64");
        if (raw == null || !raw.isJsonPrimitive()) {
            return;
        }
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(raw.getAsString());
        } catch (IllegalArgumentException e) {
            System.err.println("[VexView-Remake] rejected Base64 raw payload: " + e.getMessage());
            return;
        }
        if (bytes == null || bytes.length == 0) {
            return;
        }
        String id = PENDING_IDS.get(channel);
        if (id == null) {
            String extracted = extractId(new String(bytes, StandardCharsets.UTF_8).trim());
            if (extracted != null && !extracted.isBlank()) {
                PENDING_IDS.put(channel, extracted);
            }
            return;
        }
        byte[] decoded = decode(bytes);
        if (decoded.length > 0) {
            FRAGMENTS.put(key(channel, id), decoded.clone());
        }
        PENDING_IDS.remove(channel, id);
    }

    private static String extractId(String value) {
        if (value.startsWith("~")) {
            value = value.substring(1);
        }
        if (value.startsWith("<Base64_image>")) {
            value = value.substring(14);
        }
        try {
            JsonElement element = JsonParser.parseString(value);
            if (element.isJsonObject() && element.getAsJsonObject().has("id")) {
                return element.getAsJsonObject().get("id").getAsString();
            }
        } catch (RuntimeException ignored) {
        }
        int idx = value.indexOf("\"id\"");
        if (idx < 0) {
            return null;
        }
        idx = value.indexOf(':', idx);
        int start = value.indexOf('"', idx + 1);
        int end = start < 0 ? -1 : value.indexOf('"', start + 1);
        if (start >= 0 && end > start) {
            return value.substring(start + 1, end);
        }
        return null;
    }

    private static byte[] decode(byte[] bytes) {
        String value = new String(bytes, StandardCharsets.UTF_8).trim();
        try {
            return Base64.getDecoder().decode(value);
        } catch (IllegalArgumentException e) {
            return bytes.clone();
        }
    }

    public static byte[] get(Channel channel, String id) {
        byte[] bytes = FRAGMENTS.get(key(channel, id));
        return bytes == null ? null : bytes.clone();
    }

    public static void remove(Channel channel, String id) {
        if (channel == null || id == null) {
            return;
        }
        FRAGMENTS.remove(key(channel, id));
        PENDING_IDS.remove(channel, id);
    }

    public static void removeAll(Channel channel) {
        PENDING_IDS.remove(channel);
        String prefix = channel.name() + "\0";
        FRAGMENTS.keySet().removeIf(key -> key.startsWith(prefix));
    }

    public static void clear() {
        PENDING_IDS.clear();
        FRAGMENTS.clear();
    }

    private static String key(Channel channel, String id) {
        return channel.name() + "\0" + (id == null ? "" : id);
    }
}
