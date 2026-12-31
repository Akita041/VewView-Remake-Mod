package lk.vexview.core.protocol.v3.dto.component;

public final class SeqGate {
    private long last;

    public synchronized boolean accept(long value) {
        if (value <= this.last) {
            return false;
        }
        this.last = value;
        return true;
    }
}
