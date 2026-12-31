package lk.vexview.core.protocol.v3;

import java.util.Locale;
import java.util.UUID;

/**
 * A single protocol diagnostic event.
 */
public record Diagnostic(
        String code,
        String channel,
        UUID sessionId,
        long messageId,
        String phase,
        Severity severity) {

    public enum Severity { INFO, ERROR }

    public Diagnostic {
        String normalized;
        if (code == null || code.isBlank()) {
            normalized = "UNKNOWN";
        } else {
            String trimmed = code.trim().toUpperCase(Locale.ROOT);
            if (trimmed.length() > 64) {
                normalized = "UNKNOWN";
            } else {
                boolean valid = true;
                for (int i = 0; i < trimmed.length(); i++) {
                    char character = trimmed.charAt(i);
                    if (!(character >= 'A' && character <= 'Z' || character >= '0' && character <= '9' || character == '_')) {
                        valid = false;
                        break;
                    }
                }
                normalized = valid ? trimmed : "UNKNOWN";
            }
        }
        code = normalized;
        channel = sanitize(channel, "unknown");
        phase = sanitize(phase, "unknown");
        if (messageId < -1L) {
            messageId = -1L;
        }
        if (severity == null) {
            severity = Severity.INFO;
        }
    }

    public static Diagnostic of(ProtocolError error, Channel channel, UUID sessionId, long messageId, String phase) {
        ProtocolError code = error == null ? ProtocolError.MALFORMED_FRAME : error;
        Severity severity = code != ProtocolError.PROTOCOL_ERROR
                && code != ProtocolError.VERSION_MISMATCH
                && code != ProtocolError.INVALID_CAPABILITY
                ? Severity.ERROR : Severity.INFO;
        return new Diagnostic(code.name(), "unknown", null, -1L, phase, severity);
    }

    private static String sanitize(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        if (trimmed.length() > 64) {
            return fallback;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char character = trimmed.charAt(i);
            if (!(character >= 'a' && character <= 'z' || character >= '0' && character <= '9' || character == ':' || character == '_' || character == '-')) {
                return fallback;
            }
        }
        return trimmed;
    }
}
