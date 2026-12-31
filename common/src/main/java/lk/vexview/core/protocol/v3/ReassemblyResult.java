package lk.vexview.core.protocol.v3;

import java.util.Objects;
import java.util.Optional;

/**
 * Result of the frame reassembler: either reassembled compressed bytes or an
 * error.
 */
public sealed interface ReassemblyResult {

    record Message(Optional<byte[]> bytes) implements ReassemblyResult {
        public Message {
            bytes = Optional.ofNullable(bytes).flatMap(result -> result)
                    .map(payloadBytes -> (byte[]) payloadBytes.clone());
        }

        @Override
        public Optional<byte[]> bytes() {
            return this.bytes.map(payloadBytes -> (byte[]) payloadBytes.clone());
        }
    }

    record Error(ProtocolError error) implements ReassemblyResult {
        public Error {
            Objects.requireNonNull(error, "error");
        }
    }
}
