package lk.vexview.core.protocol.v3;

import java.util.Objects;

/**
 * The outcome of feeding a raw frame into {@link V3Codec}.
 */
public sealed interface FrameResult {

    /** A complete message was reassembled. */
    record Message(Envelope envelope) implements FrameResult {
        public Message {
            envelope = Objects.requireNonNull(envelope, "envelope");
        }
    }

    /** The frame is part of a larger message that is not yet complete. */
    record Incomplete() implements FrameResult {
    }

    /** The frame was rejected with a protocol error. */
    record Error(ProtocolError error) implements FrameResult {
        public Error {
            Objects.requireNonNull(error, "error");
        }
    }
}
