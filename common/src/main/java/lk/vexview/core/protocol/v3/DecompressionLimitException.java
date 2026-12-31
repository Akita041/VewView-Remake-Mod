package lk.vexview.core.protocol.v3;

import java.util.Objects;

/**
 * Exception thrown when decompression exceeds the configured limits.
 */
public final class DecompressionLimitException extends java.io.IOException {
    DecompressionLimitException(String message) {
        super(message);
    }

    public static ProtocolError error() {
        return ProtocolError.DECOMPRESSION_LIMIT;
    }
}
