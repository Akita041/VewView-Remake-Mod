package lk.vexview.core.protocol.v3;

/**
 * V3 protocol version (major.minor). V3_0 is the singleton used by the current
 * wire protocol.
 */
public record ProtocolVersion(int major, int minor) {
    public static final ProtocolVersion V3_0 = new ProtocolVersion(3, 0);

    public ProtocolVersion {
        if (major < 0 || minor < 0) {
            throw new IllegalArgumentException("protocol major/minor must be non-negative");
        }
    }
}
