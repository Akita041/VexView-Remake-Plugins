package lk.vexview.core.protocol.v3;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class V3Protocol {
    private final ProtocolLimits limits;
    private final FrameCodec frameCodec;
    private final RateLimiter rateLimiter;

    public V3Protocol() {
        this(ProtocolLimits.defaults());
    }

    public V3Protocol(ProtocolLimits limits) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.frameCodec = new FrameCodec(limits);
        this.rateLimiter = new RateLimiter(limits);
    }

    public final List<byte[]> encode(Channel channel, Envelope envelope, long messageId) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(envelope, "envelope");
        byte[] json = EnvelopeCodec.encode(envelope);
        byte[] compressed;
        try {
            compressed = GzipCodec.compress(json);
        } catch (IOException e) {
            throw new IllegalStateException("unable to compress V3 envelope", e);
        }
        List<byte[]> frames = this.frameCodec.encode(compressed, json.length, messageId);
        ArrayList<byte[]> result = new ArrayList<>(frames.size());
        for (byte[] frame : frames) {
            result.add(frame.clone());
        }
        return List.copyOf(result);
    }

    public final DecodeResult decode(Session session, Channel channel, byte[] raw, Instant now) {
        byte[] clonedRaw = raw == null ? null : raw.clone();
        FrameResult result = this.rateLimiter.handle(session, channel, clonedRaw, now);
        if (result instanceof FrameResult.Error error) {
            return new DecodeResult.Error(error.error());
        }
        Optional<byte[]> message = ((FrameResult.Success) result).message();
        if (message.isEmpty()) {
            return new DecodeResult.Empty();
        }
        int uncompressedLength;
        try {
            uncompressedLength = this.frameCodec.decode(clonedRaw).header().uncompressedTotal();
        } catch (FrameProtocolException e) {
            return new DecodeResult.Error(e.error());
        } catch (IllegalArgumentException e) {
            return new DecodeResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        byte[] decompressed;
        try {
            decompressed = GzipCodec.decompress(message.orElseThrow(), uncompressedLength, this.limits.uncompressedBytes());
        } catch (DecompressionLimitException e) {
            return new DecodeResult.Error(DecompressionLimitException.toError());
        } catch (IOException e) {
            return new DecodeResult.Error(ProtocolError.INTEGRITY_ERROR);
        }
        try {
            return new DecodeResult.Success(EnvelopeCodec.decode(decompressed));
        } catch (RuntimeException e) {
            return new DecodeResult.Error(ProtocolError.INVALID_ENVELOPE);
        }
    }

    public final void clearSession(Session session) {
        if (session != null) {
            this.rateLimiter.clearSession(session);
        }
    }
}
