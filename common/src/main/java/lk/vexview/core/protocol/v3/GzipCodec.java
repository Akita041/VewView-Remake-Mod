package lk.vexview.core.protocol.v3;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * Deterministic GZIP codec used by the V3 protocol. The output layout is part
 * of the wire format and MUST NOT change.
 */
public final class GzipCodec {
    private GzipCodec() {
    }

    public static byte[] compress(byte[] input) throws IOException {
        Objects.requireNonNull(input, "input");
        ByteArrayOutputStream out = new ByteArrayOutputStream(input.length + 10 + 8);
        out.write(31);
        out.write(139);
        out.write(8);
        out.write(0);
        writeLe(out, 0L);
        out.write(0);
        out.write(255);
        Deflater deflater = new Deflater(6, true);
        CRC32 crc = new CRC32();
        try {
            deflater.setStrategy(0);
            deflater.setInput(input);
            deflater.finish();
            byte[] buf = new byte[8192];
            int stall = 0;
            while (!deflater.finished()) {
                int count = deflater.deflate(buf);
                if (count > 0) {
                    out.write(buf, 0, count);
                    stall = 0;
                    continue;
                }
                if (++stall > 16) {
                    throw new IOException("deflater made no progress");
                }
            }
            crc.update(input);
            writeLe(out, crc.getValue());
            writeLe(out, (long) input.length & 0xFFFFFFFFL);
            return out.toByteArray();
        } finally {
            deflater.end();
        }
    }

    public static byte[] decompress(byte[] compressed, int declaredSize, int hardLimit) throws IOException {
        Objects.requireNonNull(compressed, "compressed");
        if (declaredSize < 0) {
            throw new IOException("declared size must be non-negative");
        }
        if (hardLimit < 0) {
            throw new IOException("hard limit must be non-negative");
        }
        if (declaredSize > hardLimit) {
            throw new DecompressionLimitException("declared size exceeds hard limit");
        }
        if (compressed.length < 18) {
            throw new IOException("truncated GZIP member");
        }
        if ((compressed[0] & 0xFF) != 31 || (compressed[1] & 0xFF) != 139) {
            throw new IOException("invalid GZIP magic");
        }
        if ((compressed[2] & 0xFF) != 8 || (compressed[3] & 0xFF) != 0) {
            throw new IOException("unsupported GZIP header");
        }
        if (compressed[4] != 0 || compressed[5] != 0 || compressed[6] != 0 || compressed[7] != 0
                || compressed[8] != 0 || (compressed[9] & 0xFF) != 255) {
            throw new IOException("non-deterministic GZIP header fields");
        }
        int trailer = compressed.length - 8;
        int deflateLen = trailer - 10;
        Inflater inflater = new Inflater(true);
        CRC32 crc = new CRC32();
        ByteAccumulator acc = new ByteAccumulator(hardLimit);
        int produced = 0;
        try {
            inflater.setInput(compressed, 10, deflateLen);
            byte[] buf = new byte[8192];
            while (!inflater.finished()) {
                int count;
                try {
                    count = inflater.inflate(buf);
                } catch (DataFormatException e) {
                    throw new IOException("invalid DEFLATE stream", e);
                }
                if (count > 0) {
                    if (count > hardLimit - produced) {
                        throw new DecompressionLimitException("decompressed payload exceeds hard limit");
                    }
                    produced += count;
                    if (produced > declaredSize) {
                        throw new DecompressionLimitException("decompressed payload exceeds declared size");
                    }
                    acc.write(buf, 0, count);
                    crc.update(buf, 0, count);
                    continue;
                }
                if (inflater.finished()) {
                    break;
                }
                if (inflater.needsDictionary()) {
                    throw new IOException("DEFLATE dictionary is not allowed");
                }
                if (inflater.needsInput()) {
                    throw new IOException("truncated DEFLATE stream");
                }
                throw new IOException("invalid DEFLATE stream (no progress)");
            }
            if (inflater.getRemaining() != 0) {
                throw new IOException("trailing compressed bytes before GZIP trailer");
            }
            if (produced != declaredSize) {
                throw new DecompressionLimitException("decompressed size does not match declaration");
            }
            long crcValue = readLe(compressed, trailer);
            long isize = readLe(compressed, trailer + 4);
            if (crc.getValue() != crcValue) {
                throw new IOException("GZIP CRC32 mismatch");
            }
            if (((long) produced & 0xFFFFFFFFL) != isize) {
                throw new IOException("GZIP ISIZE mismatch");
            }
            return acc.toByteArray();
        } finally {
            inflater.end();
        }
    }

    private static void writeLe(ByteArrayOutputStream out, long value) {
        out.write((int) (value & 0xFFL));
        out.write((int) (value >>> 8 & 0xFFL));
        out.write((int) (value >>> 16 & 0xFFL));
        out.write((int) (value >>> 24 & 0xFFL));
    }

    private static long readLe(byte[] bytes, int off) {
        return (long) bytes[off] & 0xFFL
                | ((long) bytes[off + 1] & 0xFFL) << 8
                | ((long) bytes[off + 2] & 0xFFL) << 16
                | ((long) bytes[off + 3] & 0xFFL) << 24;
    }

    private static final class ByteAccumulator {
        private byte[] buf;
        private final int limit;
        private int size;

        ByteAccumulator(int limit) {
            this.buf = new byte[Math.min(8192, limit)];
            this.limit = limit;
        }

        void write(byte[] src, int off, int len) throws IOException {
            if (len < 0 || len > this.limit - this.size) {
                throw new DecompressionLimitException("decompressed payload exceeds hard limit");
            }
            int newSize = this.size + len;
            if (newSize > this.buf.length) {
                int next = this.buf.length > this.limit / 2 ? this.limit : this.buf.length << 1;
                next = Math.max(newSize, next);
                this.buf = Arrays.copyOf(this.buf, next);
            }
            System.arraycopy(src, off, this.buf, this.size, len);
            this.size = newSize;
        }

        byte[] toByteArray() {
            if (this.size == this.buf.length) {
                return this.buf;
            }
            return Arrays.copyOf(this.buf, this.size);
        }
    }
}
