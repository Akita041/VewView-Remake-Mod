package lk.vexview.core.protocol.v3;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Top-level V3 codec: encodes an {@link Envelope} into frames and decodes a raw
 * frame into a {@link FrameResult}.
 */
public final class V3Codec {
    private final ProtocolLimits limits;
    private final FrameCodec frameCodec;
    private final FrameIngress ingress;

    public V3Codec() {
        this(ProtocolLimits.defaults());
    }

    public V3Codec(ProtocolLimits limits) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.frameCodec = new FrameCodec(limits);
        this.ingress = new FrameIngress(limits);
    }

    public List<byte[]> encode(Channel channel, Envelope envelope, long messageId) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(envelope, "envelope");
        byte[] json = EnvelopeCodec.encode(envelope);
        byte[] compressed;
        try {
            compressed = GzipCodec.compress(json);
        } catch (IOException e) {
            throw new IllegalStateException("unable to compress V3 envelope", e);
        }
        List<byte[]> parts = this.frameCodec.encode(compressed, json.length, messageId);
        List<byte[]> out = new ArrayList<>(parts.size());
        for (byte[] part : parts) {
            out.add(part.clone());
        }
        return List.copyOf(out);
    }

    public FrameResult decode(Session session, Channel channel, byte[] raw, Instant now) {
        byte[] data = raw == null ? null : raw.clone();
        ReassemblyResult result = this.ingress.accept(session, channel, data, now);
        if (result instanceof ReassemblyResult.Error error) {
            return new FrameResult.Error(error.error());
        }
        Optional<byte[]> message = ((ReassemblyResult.Message) result).bytes();
        if (message.isEmpty()) {
            return new FrameResult.Incomplete();
        }
        int uncompressedLength;
        try {
            uncompressedLength = this.frameCodec.decode(raw).header().uncompressedTotal();
        } catch (FrameProtocolException e) {
            return new FrameResult.Error(e.error());
        } catch (IllegalArgumentException e) {
            return new FrameResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        byte[] decompressed;
        try {
            decompressed = GzipCodec.decompress(message.orElseThrow(), uncompressedLength, this.limits.uncompressedBytes());
        } catch (DecompressionLimitException e) {
            return new FrameResult.Error(DecompressionLimitException.error());
        } catch (IOException e) {
            return new FrameResult.Error(ProtocolError.INTEGRITY_ERROR);
        }
        try {
            return new FrameResult.Message(EnvelopeCodec.decode(decompressed));
        } catch (RuntimeException e) {
            return new FrameResult.Error(ProtocolError.INVALID_ENVELOPE);
        }
    }

    public void drop(Session session) {
        if (session != null) {
            this.ingress.drop(session);
        }
    }
}
