package lk.vexview.core.protocol.v3;

import java.util.Objects;
import java.util.UUID;

/**
 * V3 transport session identity (peer id + session id).
 */
public record Session(UUID peerId, UUID sessionId) {
    public Session {
        peerId = Objects.requireNonNull(peerId, "peerId");
        sessionId = Objects.requireNonNull(sessionId, "sessionId");
    }
}
