package lk.vexview.client.scoreboard;

import com.google.gson.JsonParser;
import lk.vexview.core.component.text.TextComponent;
import lk.vexview.core.protocol.VexPacket;
import lk.vexview.core.protocol.serializer.ComponentDeserializer;

public final class ScoreboardHandler {
    private ScoreboardHandler() {}

    public static void handle(VexPacket packet) {
        if (packet == null || packet.getPacketSubType() == null) return;
        String action = packet.getPacketSubType();
        if ("close".equals(action)) {
            ScoreboardRenderer.clear();
            return;
        }
        if (!"set".equals(action) && !"replace".equals(action)) return;
        String content = packet.getPacketData();
        if (content == null) return;
        String image = "set".equals(action) ? "" : null;
        if (content.stripLeading().startsWith("{")) {
            var data = JsonParser.parseString(content).getAsJsonObject();
            if (!data.has("pages") || !data.get("pages").isJsonPrimitive()) return;
            content = data.get("pages").getAsString();
            if (data.has("image") && data.get("image").isJsonPrimitive()) image = data.get("image").getAsString();
        }
        var entry = ComponentDeserializer.parseEntry(content);
        if (entry != null && ComponentDeserializer.parseComponent(entry.getKey(), entry.getValue()) instanceof TextComponent text) {
            ScoreboardRenderer.update(text, image);
        }
    }
}
