package lk.vexview.core.protocol.v3;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.zip.CRC32;

/**
 * Reassembles multi-part frames per (session, channel, messageId), verifies the
 * CRC32 and deduplicates completed messages using SHA-256.
 */
public final class FrameReassembler {
    private final ProtocolLimits limits;
    private final int replayCapacity;
    private final FrameCodec codec;
    private final Map<Key, Pending> pending = new HashMap<>();
    private final Map<Key, Completed> completed = new LinkedHashMap<>();

    public FrameReassembler() {
        this(ProtocolLimits.defaults());
    }

    public FrameReassembler(ProtocolLimits limits) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.codec = new FrameCodec(limits);
        Duration timeout = limits.reassemblyTimeout();
        Duration window = limits.rateWindow();
        int capacity;
        if (timeout.dividedBy(1024L).compareTo(window) >= 0) {
            capacity = 1024;
        } else {
            long buckets = timeout.dividedBy(window);
            if (!window.multipliedBy(buckets).equals(timeout)) {
                buckets++;
            }
            capacity = (int) Math.min(1024L, buckets * (long) limits.framesPerWindow());
        }
        this.replayCapacity = capacity;
    }

    public synchronized ReassemblyResult accept(Session session, Channel channel, byte[] raw, Instant now) {
        if (session == null || channel == null || raw == null || now == null
                || raw.length == 0 || raw.length > this.limits.frameBytes()) {
            return new ReassemblyResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        try {
            ParsedFrame frame = this.codec.decode(raw);
            FrameHeader header = frame.header();
            Key key = new Key(session, channel, header.messageId());
            Completed done = this.completed.get(key);
            if (done != null) {
                if (!done.matches(header)) {
                    throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "inconsistent completed frame metadata");
                }
                int idx = header.partIndex();
                if (done.matches(idx, frame.chunk())) {
                    return new ReassemblyResult.Message(Optional.empty());
                }
                throw new FrameProtocolException(ProtocolError.INTEGRITY_ERROR, "conflicting completed frame replay");
            }
            Pending assembly = this.pending.get(key);
            if (assembly == null) {
                int inFlight = 0;
                for (Key frameKey : this.pending.keySet()) {
                    if (frameKey.session.equals(session) && frameKey.channel == channel) {
                        inFlight++;
                    }
                }
                if (inFlight >= this.limits.inFlightPerChannel()) {
                    throw new IllegalStateException("too many in-flight frame messages");
                }
                assembly = new Pending(header, now);
                this.pending.put(key, assembly);
            } else if (!assembly.matches(header)) {
                this.pending.remove(key);
                throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "inconsistent frame metadata");
            }
            int idx = header.partIndex();
            byte[] chunk = frame.chunk();
            if (assembly.hasPart[idx]) {
                if (Arrays.equals(assembly.parts[idx], chunk)) {
                    return new ReassemblyResult.Message(Optional.empty());
                }
                this.pending.remove(key);
                throw new FrameProtocolException(ProtocolError.INTEGRITY_ERROR, "conflicting duplicate frame part");
            }
            if ((long) assembly.received + (long) chunk.length > (long) header.compressedTotal()) {
                this.pending.remove(key);
                throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "frame parts exceed compressedTotal");
            }
            assembly.parts[idx] = chunk;
            assembly.hasPart[idx] = true;
            assembly.receivedCount++;
            assembly.received += chunk.length;
            if (assembly.receivedCount != assembly.partCount) {
                return new ReassemblyResult.Message(Optional.empty());
            }
            if (assembly.received != assembly.compressedTotal) {
                this.pending.remove(key);
                throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "frame parts do not cover compressedTotal");
            }
            byte[] reassembled = new byte[assembly.compressedTotal];
            int pos = 0;
            for (int i = 0; i < assembly.parts.length; i++) {
                byte[] part = assembly.parts[i];
                System.arraycopy(part, 0, reassembled, pos, part.length);
                pos += part.length;
            }
            CRC32 crc = new CRC32();
            crc.update(reassembled);
            if (crc.getValue() != assembly.crc32) {
                this.pending.remove(key);
                throw new FrameProtocolException(ProtocolError.INTEGRITY_ERROR, "reassembled payload CRC32 mismatch");
            }
            this.pending.remove(key);
            int replayCount = 0;
            for (Key frameKey : this.completed.keySet()) {
                if (frameKey.session.equals(session) && frameKey.channel == channel) {
                    replayCount++;
                }
            }
            if (replayCount >= this.replayCapacity) {
                throw new FrameProtocolException(ProtocolError.RATE_LIMITED,
                        "completed replay retention capacity reached for session/channel");
            }
            if (this.completed.size() >= 1024) {
                throw new FrameProtocolException(ProtocolError.RATE_LIMITED,
                        "global completed replay retention capacity reached");
            }
            this.completed.put(key, new Completed(assembly, now));
            return new ReassemblyResult.Message(Optional.of(reassembled));
        } catch (FrameProtocolException e) {
            return new ReassemblyResult.Error(e.error());
        } catch (IllegalStateException e) {
            return new ReassemblyResult.Error(ProtocolError.TOO_MANY_MESSAGES);
        } catch (IllegalArgumentException e) {
            return new ReassemblyResult.Error(ProtocolError.MALFORMED_FRAME);
        }
    }

    private synchronized int expire(Instant now) {
        int removed = 0;
        var pendingIterator = this.pending.entrySet().iterator();
        while (pendingIterator.hasNext()) {
            var entry = pendingIterator.next();
            if (expired(entry.getValue().startedAt, now, this.limits.reassemblyTimeout())) {
                pendingIterator.remove();
                removed++;
            }
        }
        var completedIterator = this.completed.entrySet().iterator();
        while (completedIterator.hasNext()) {
            var entry = completedIterator.next();
            if (expired(entry.getValue().completedAt, now, this.limits.reassemblyTimeout())) {
                completedIterator.remove();
            }
        }
        return removed;
    }

    public synchronized void drop(Session session) {
        Objects.requireNonNull(session, "session");
        this.pending.keySet().removeIf(frameKey -> frameKey.session.equals(session));
        this.completed.keySet().removeIf(frameKey -> frameKey.session.equals(session));
    }

    private static boolean expired(Instant start, Instant now, Duration timeout) {
        return !now.isBefore(start) && Duration.between(start, now).compareTo(timeout) >= 0;
    }

    private record Key(Session session, Channel channel, long messageId) {
    }

    private static final class Pending {
        final int partCount;
        final int compressedTotal;
        final int uncompressedTotal;
        final long crc32;
        final Instant startedAt;
        final byte[][] parts;
        final boolean[] hasPart;
        int receivedCount;
        int received;

        Pending(FrameHeader header, Instant now) {
            this.partCount = header.partCount();
            this.compressedTotal = header.compressedTotal();
            this.uncompressedTotal = header.uncompressedTotal();
            this.crc32 = header.crc32();
            this.startedAt = now;
            this.parts = new byte[this.partCount][];
            this.hasPart = new boolean[this.partCount];
        }

        boolean matches(FrameHeader header) {
            return header.partCount() == this.partCount
                    && header.compressedTotal() == this.compressedTotal
                    && header.uncompressedTotal() == this.uncompressedTotal
                    && header.crc32() == this.crc32;
        }
    }

    private static final class Completed {
        final int partCount;
        final int compressedTotal;
        final int uncompressedTotal;
        final long crc32;
        final Instant completedAt;
        final int[] partLengths;
        final byte[][] partHashes;

        Completed(Pending assembly, Instant now) {
            this.partCount = assembly.partCount;
            this.compressedTotal = assembly.compressedTotal;
            this.uncompressedTotal = assembly.uncompressedTotal;
            this.crc32 = assembly.crc32;
            this.completedAt = now;
            this.partLengths = new int[assembly.partCount];
            this.partHashes = new byte[assembly.partCount][];
            for (int i = 0; i < assembly.partCount; i++) {
                byte[] part = assembly.parts[i];
                this.partLengths[i] = part.length;
                this.partHashes[i] = sha256(part);
            }
        }

        boolean matches(FrameHeader header) {
            return header.partCount() == this.partCount
                    && header.compressedTotal() == this.compressedTotal
                    && header.uncompressedTotal() == this.uncompressedTotal
                    && header.crc32() == this.crc32;
        }

        boolean matches(int partIndex, byte[] chunk) {
            return chunk.length == this.partLengths[partIndex]
                    && MessageDigest.isEqual(this.partHashes[partIndex], sha256(chunk));
        }

        private static byte[] sha256(byte[] bytes) {
            try {
                return MessageDigest.getInstance("SHA-256").digest(bytes);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 is unavailable", e);
            }
        }
    }
}
