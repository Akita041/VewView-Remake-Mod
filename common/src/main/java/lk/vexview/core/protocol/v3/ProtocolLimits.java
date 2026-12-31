package lk.vexview.core.protocol.v3;

import java.time.Duration;
import java.util.Objects;

/**
 * V3 frame/reassembly/rate limits. The 29-byte frame header is hardcoded in
 * {@link FrameCodec}; these values are part of the wire contract.
 */
public record ProtocolLimits(
        int frameBytes,
        int maxParts,
        int compressedBytes,
        int uncompressedBytes,
        int inFlightPerChannel,
        Duration reassemblyTimeout,
        int framesPerWindow,
        int bytesPerWindow,
        Duration rateWindow) {

    public ProtocolLimits {
        Objects.requireNonNull(reassemblyTimeout, "reassemblyTimeout");
        Objects.requireNonNull(rateWindow, "rateWindow");
        if (reassemblyTimeout.isZero() || reassemblyTimeout.isNegative()
                || rateWindow.isZero() || rateWindow.isNegative()) {
            throw new IllegalArgumentException("V3 protocol limits must be positive and include a 29-byte header");
        }
        // 帧/重组/限流参数为 V3 wire 协议约定的固定值
        frameBytes = 24576;
        maxParts = 64;
        compressedBytes = 0x100000;
        uncompressedBytes = 0x400000;
        inFlightPerChannel = 8;
        framesPerWindow = 64;
        bytesPerWindow = 0x200000;
    }

    public static ProtocolLimits defaults() {
        return new ProtocolLimits(24576, 64, 0x100000, 0x400000, 8,
                Duration.ofSeconds(10L), 64, 0x200000, Duration.ofSeconds(10L));
    }
}
