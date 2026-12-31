package lk.vexview.core.protocol.v3;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Guards the frame ingress path: enforces per-(session, channel) rate limits and
 * delegates to {@link FrameReassembler}.
 */
public final class FrameIngress {
    private final ProtocolLimits limits;
    private final FrameReassembler reassembler;
    private final Map<Key, Window> windows = new HashMap<>();

    public FrameIngress() {
        this(ProtocolLimits.defaults());
    }

    public FrameIngress(ProtocolLimits limits) {
        this(limits, new FrameReassembler(limits));
    }

    FrameIngress(ProtocolLimits limits, FrameReassembler reassembler) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.reassembler = Objects.requireNonNull(reassembler, "reassembler");
    }

    public synchronized ReassemblyResult accept(Session session, Channel channel, byte[] raw, Instant now) {
        if (session == null || channel == null || raw == null || now == null
                || raw.length == 0 || raw.length > this.limits.frameBytes()) {
            return new ReassemblyResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        Key key = new Key(session, channel);
        Window window = this.windows.computeIfAbsent(key, frameKey -> new Window());
        window.expire(now, this.limits.rateWindow());
        if (window.count >= this.limits.framesPerWindow()
                || window.bytes + (long) raw.length > (long) this.limits.bytesPerWindow()) {
            return new ReassemblyResult.Error(ProtocolError.RATE_LIMITED);
        }
        window.record(now, raw.length);
        return this.reassembler.accept(session, channel, raw.clone(), now);
    }

    public synchronized void drop(Session session) {
        if (session == null) {
            return;
        }
        this.windows.keySet().removeIf(frameKey -> frameKey.session.equals(session));
        this.reassembler.drop(session);
    }

    private record Key(Session session, Channel channel) {
    }

    private static final class Window {
        private final Deque<Sample> samples = new ArrayDeque<>();
        private int count;
        private long bytes;

        void record(Instant now, int length) {
            this.samples.addLast(new Sample(now, length));
            this.count++;
            this.bytes += length;
        }

        void expire(Instant now, Duration window) {
            while (!this.samples.isEmpty()) {
                Sample head = this.samples.peekFirst();
                if (now.isBefore(head.at) || Duration.between(head.at, now).compareTo(window) < 0) {
                    break;
                }
                this.samples.removeFirst();
                this.count--;
                this.bytes -= head.bytes;
            }
        }
    }

    private record Sample(Instant at, int bytes) {
    }
}
