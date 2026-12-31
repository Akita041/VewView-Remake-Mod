package lk.vexview.core.protocol.v3;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.zip.CRC32;

/**
 * Encodes/decodes V3 frames: a 4-byte magic ("VV3\0"), a 1-byte flags field, an
 * 8-byte message id, 2x 2-byte part index/count, 3x 4-byte totals/crc, then the
 * chunk. 29-byte header total — this layout is the wire format.
 */
public final class FrameCodec {
    private static final byte[] MAGIC = new byte[]{86, 86, 51, 0};
    private final ProtocolLimits limits;
    private final int chunkSize;

    public FrameCodec() {
        this(ProtocolLimits.defaults());
    }

    public FrameCodec(ProtocolLimits limits) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.chunkSize = limits.frameBytes() - 29;
        if (this.chunkSize <= 0) {
            throw new IllegalArgumentException("frameBytes must leave room for a chunk");
        }
    }

    public List<byte[]> encode(byte[] compressed, int uncompressedLength, long messageId) {
        Objects.requireNonNull(compressed, "compressed");
        if (compressed.length == 0) {
            throw new IllegalArgumentException("compressed payload must not be empty");
        }
        if (compressed.length > this.limits.compressedBytes()) {
            throw new IllegalArgumentException("compressed payload exceeds protocol limit");
        }
        if (uncompressedLength < 0 || uncompressedLength > this.limits.uncompressedBytes()) {
            throw new IllegalArgumentException("uncompressed length exceeds protocol limit");
        }
        long parts = ((long) compressed.length + (long) this.chunkSize - 1L) / (long) this.chunkSize;
        if (parts <= 0L || parts > (long) this.limits.maxParts() || parts > 65535L) {
            throw new IllegalArgumentException("payload requires too many parts");
        }
        int partCount = (int) parts;
        CRC32 crc = new CRC32();
        crc.update(compressed);
        long crcValue = crc.getValue();
        List<byte[]> frames = new ArrayList<>(partCount);
        for (int i = 0; i < partCount; i++) {
            int off = i * this.chunkSize;
            int len = Math.min(this.chunkSize, compressed.length - off);
            FrameHeader header = new FrameHeader((byte) 1, messageId, i, partCount,
                    compressed.length, uncompressedLength, crcValue);
            ByteBuffer buf = ByteBuffer.allocate(len + 29).order(ByteOrder.BIG_ENDIAN);
            buf.put(MAGIC);
            buf.put(header.flags());
            buf.putLong(header.messageId());
            buf.putShort((short) header.partIndex());
            buf.putShort((short) header.partCount());
            buf.putInt(header.compressedTotal());
            buf.putInt(header.uncompressedTotal());
            buf.putInt((int) header.crc32());
            buf.put(compressed, off, len);
            frames.add(buf.array());
        }
        return List.copyOf(frames);
    }

    public ParsedFrame decode(byte[] raw) {
        Objects.requireNonNull(raw, "raw");
        if (raw.length < 29 || raw.length > this.limits.frameBytes()) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "frame length is outside protocol bounds");
        }
        ByteBuffer buf = ByteBuffer.wrap(raw).order(ByteOrder.BIG_ENDIAN);
        byte[] magic = new byte[MAGIC.length];
        buf.get(magic);
        if (!Arrays.equals(MAGIC, magic)) {
            throw new FrameProtocolException(ProtocolError.INVALID_MAGIC, "invalid V3 frame magic");
        }
        byte flags = buf.get();
        if (flags != 1) {
            throw new FrameProtocolException(ProtocolError.INVALID_FLAGS, "invalid V3 frame flags");
        }
        long messageId = buf.getLong();
        int partIndex = Short.toUnsignedInt(buf.getShort());
        int partCount = Short.toUnsignedInt(buf.getShort());
        int compressedTotal = buf.getInt();
        int uncompressedTotal = buf.getInt();
        long crc = Integer.toUnsignedLong(buf.getInt());
        if (partCount <= 0 || partCount > this.limits.maxParts()) {
            throw new FrameProtocolException(ProtocolError.PART_COUNT_EXCEEDED, "partCount exceeds protocol limit");
        }
        if (partIndex >= partCount) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "partIndex must be less than partCount");
        }
        if (compressedTotal <= 0 || compressedTotal > this.limits.compressedBytes()) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "compressedTotal exceeds protocol limit");
        }
        if (uncompressedTotal < 0 || uncompressedTotal > this.limits.uncompressedBytes()) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "uncompressedTotal exceeds protocol limit");
        }
        int chunkLen = raw.length - 29;
        if (chunkLen > this.chunkSize || chunkLen > compressedTotal) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "chunk length is invalid");
        }
        if ((long) compressedTotal > (long) this.chunkSize * (long) partCount) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "compressedTotal cannot fit partCount");
        }
        FrameHeader header = new FrameHeader(flags, messageId, partIndex, partCount,
                compressedTotal, uncompressedTotal, crc);
        byte[] chunk = new byte[chunkLen];
        buf.get(chunk);
        return new ParsedFrame(header, chunk);
    }
}
