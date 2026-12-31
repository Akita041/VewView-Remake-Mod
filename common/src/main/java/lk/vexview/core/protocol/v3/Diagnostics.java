package lk.vexview.core.protocol.v3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Bounded ring buffer of {@link Diagnostic} events.
 */
public final class Diagnostics implements Consumer<Diagnostic> {
    private final int capacity;
    private final ArrayDeque<Diagnostic> buffer = new ArrayDeque<>(256);
    private long dropped;

    public Diagnostics(int capacity) {
        this.capacity = 256;
    }

    public synchronized void record(Diagnostic diagnostic) {
        Objects.requireNonNull(diagnostic, "diagnostic");
        if (this.buffer.size() == this.capacity) {
            this.buffer.removeFirst();
            this.dropped++;
        }
        this.buffer.addLast(diagnostic);
    }

    public synchronized List<Diagnostic> snapshot() {
        return List.copyOf(new ArrayList<>(this.buffer));
    }

    public synchronized void reset() {
        this.buffer.clear();
        this.dropped = 0L;
    }

    @Override
    public void accept(Diagnostic diagnostic) {
        this.record(diagnostic);
    }
}
