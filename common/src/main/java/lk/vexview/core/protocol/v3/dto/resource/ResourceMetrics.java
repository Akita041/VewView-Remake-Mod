package lk.vexview.core.protocol.v3.dto.resource;

import java.util.concurrent.atomic.LongAdder;

public final class ResourceMetrics {
    private final LongAdder hits = new LongAdder();
    private final LongAdder misses = new LongAdder();
    private final LongAdder bytes = new LongAdder();
    private final LongAdder decoded = new LongAdder();
    private final LongAdder failed = new LongAdder();
    private final LongAdder rejected = new LongAdder();
    private final LongAdder inFlight = new LongAdder();
    private final LongAdder totalMs = new LongAdder();

    void hit() {
        this.hits.increment();
    }

    void miss() {
        this.misses.increment();
    }

    void addBytes(long value) {
        this.bytes.add(value);
    }

    public void decoded() {
        this.decoded.increment();
    }

    public void failed() {
        this.failed.increment();
    }

    public void rejected() {
        this.rejected.increment();
    }

    void inFlight() {
        this.inFlight.increment();
    }

    void done(long elapsedMs) {
        this.inFlight.decrement();
        this.totalMs.add(Math.max(0L, elapsedMs));
    }
}
