package lk.vexview.core.protocol.v3;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.Objects;
import java.util.UUID;

/**
 * A decoded V3 application message: protocol version, type, subType, requestId
 * and the JSON data payload.
 */
public record Envelope(
        ProtocolVersion protocol,
        String type,
        String subType,
        UUID requestId,
        JsonElement data) {

    public Envelope {
        protocol = Objects.requireNonNull(protocol, "protocol");
        type = Objects.requireNonNull(type, "type");
        subType = Objects.requireNonNull(subType, "subType");
        requestId = Objects.requireNonNull(requestId, "requestId");
        data = data == null ? JsonNull.INSTANCE : data.deepCopy();
    }

    /** Returns a defensive copy of the data payload. */
    @Override
    public JsonElement data() {
        return this.data.deepCopy();
    }

    /** Returns the data payload as a JSON object, throwing if it is not one. */
    public JsonObject dataObject() {
        JsonElement copy = this.data.deepCopy();
        if (!copy.isJsonObject()) {
            throw new IllegalArgumentException("envelope data must be a JSON object");
        }
        return copy.getAsJsonObject();
    }
}
