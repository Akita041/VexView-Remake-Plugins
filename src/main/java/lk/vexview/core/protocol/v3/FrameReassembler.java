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

public final class FrameReassembler {
    private final ProtocolLimits limits;
    private final int replayCapacity;
    private final FrameCodec frameCodec;
    private final Map<MessageKey, InFlight> inFlight = new HashMap<>();
    private final Map<MessageKey, Completed> completed = new LinkedHashMap<>();

    public FrameReassembler() {
        this(ProtocolLimits.defaults());
    }

    public FrameReassembler(ProtocolLimits limits) {
        int replayCapacity;
        this.limits = Objects.requireNonNull(limits, "limits");
        this.frameCodec = new FrameCodec(limits);
        Duration timeout = limits.reassemblyTimeout();
        Duration window = limits.rateWindow();
        if (timeout.dividedBy(1024L).compareTo(window) >= 0) {
            replayCapacity = 1024;
        } else {
            long windows = timeout.dividedBy(window);
            if (!window.multipliedBy(windows).equals(timeout)) {
                ++windows;
            }
            replayCapacity = (int) Math.min(1024L, windows * (long) limits.framesPerWindow());
        }
        this.replayCapacity = replayCapacity;
    }

    private synchronized Optional<byte[]> reassemble(Session session, Channel channel, byte[] raw, Instant now) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(raw, "raw");
        Objects.requireNonNull(now, "now");
        this.pruneExpired(now);
        ParsedFrame parsedFrame = this.frameCodec.decode(raw);
        FrameHeader header = parsedFrame.header();
        MessageKey key = new MessageKey(session, channel, header.messageId());
        Completed completed = this.completed.get(key);
        if (completed != null) {
            if (!completed.matches(header)) {
                throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "inconsistent completed frame metadata");
            }
            int partIndex = header.partIndex();
            if (completed.matchesPart(partIndex, parsedFrame.chunk())) {
                return Optional.empty();
            }
            throw new FrameProtocolException(ProtocolError.INTEGRITY_ERROR, "conflicting completed frame replay");
        }
        InFlight inFlight = this.inFlight.get(key);
        if (inFlight == null) {
            int count = 0;
            for (MessageKey existing : this.inFlight.keySet()) {
                if (!existing.session().equals(session) || existing.channel() != channel) continue;
                ++count;
            }
            if (count >= this.limits.inFlightPerChannel()) {
                throw new IllegalStateException("too many in-flight frame messages");
            }
            inFlight = new InFlight(header, now);
            this.inFlight.put(key, inFlight);
        } else if (!inFlight.matches(header)) {
            this.inFlight.remove(key);
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "inconsistent frame metadata");
        }
        int partIndex = header.partIndex();
        byte[] chunk = parsedFrame.chunk();
        if (inFlight.received[partIndex]) {
            if (Arrays.equals(inFlight.parts[partIndex], chunk)) {
                return Optional.empty();
            }
            this.inFlight.remove(key);
            throw new FrameProtocolException(ProtocolError.INTEGRITY_ERROR, "conflicting duplicate frame part");
        }
        if ((long) inFlight.receivedBytes + (long) chunk.length > (long) header.compressedTotal()) {
            this.inFlight.remove(key);
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "frame parts exceed compressedTotal");
        }
        inFlight.parts[partIndex] = chunk;
        inFlight.received[partIndex] = true;
        ++inFlight.receivedCount;
        inFlight.receivedBytes += chunk.length;
        if (inFlight.receivedCount != inFlight.partCount) {
            return Optional.empty();
        }
        if (inFlight.receivedBytes != inFlight.compressedTotal) {
            this.inFlight.remove(key);
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "frame parts do not cover compressedTotal");
        }
        byte[] payload = new byte[inFlight.compressedTotal];
        int offset = 0;
        for (byte[] part : inFlight.parts) {
            System.arraycopy(part, 0, payload, offset, part.length);
            offset += part.length;
        }
        CRC32 crc32 = new CRC32();
        crc32.update(payload);
        if (crc32.getValue() != inFlight.crc32) {
            this.inFlight.remove(key);
            throw new FrameProtocolException(ProtocolError.INTEGRITY_ERROR, "reassembled payload CRC32 mismatch");
        }
        this.inFlight.remove(key);
        int completedCount = 0;
        for (MessageKey existing : this.completed.keySet()) {
            if (!existing.session().equals(session) || existing.channel() != channel) continue;
            ++completedCount;
        }
        if (completedCount >= this.replayCapacity) {
            throw new FrameProtocolException(ProtocolError.RATE_LIMITED, "completed replay retention capacity reached for session/channel");
        }
        if (this.completed.size() >= 1024) {
            throw new FrameProtocolException(ProtocolError.RATE_LIMITED, "global completed replay retention capacity reached");
        }
        this.completed.put(key, new Completed(inFlight, now));
        return Optional.of(payload);
    }

    public final synchronized FrameResult handle(Session session, Channel channel, byte[] raw, Instant now) {
        if (session == null || channel == null || raw == null || now == null || raw.length == 0 || raw.length > this.limits.frameBytes()) {
            return new FrameResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        ParsedFrame parsedFrame;
        try {
            parsedFrame = this.frameCodec.decode(raw);
        } catch (FrameProtocolException e) {
            return new FrameResult.Error(e.error());
        } catch (IllegalArgumentException e) {
            return new FrameResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        MessageKey key = new MessageKey(session, channel, parsedFrame.header().messageId());
        InFlight inFlight = this.inFlight.get(key);
        if (inFlight != null && isExpired(inFlight.startedAt, now, this.limits.reassemblyTimeout())) {
            this.inFlight.remove(key);
            return new FrameResult.Error(ProtocolError.REASSEMBLY_TIMEOUT);
        }
        try {
            return new FrameResult.Success(this.reassemble(session, channel, raw, now));
        } catch (FrameProtocolException e) {
            return new FrameResult.Error(e.error());
        } catch (IllegalStateException e) {
            return new FrameResult.Error(ProtocolError.TOO_MANY_MESSAGES);
        } catch (IllegalArgumentException e) {
            return new FrameResult.Error(ProtocolError.MALFORMED_FRAME);
        }
    }

    private synchronized int pruneExpired(Instant now) {
        Objects.requireNonNull(now, "now");
        int removed = 0;
        var inFlightIterator = this.inFlight.entrySet().iterator();
        while (inFlightIterator.hasNext()) {
            InFlight inFlight = inFlightIterator.next().getValue();
            if (!isExpired(inFlight.startedAt, now, this.limits.reassemblyTimeout())) continue;
            inFlightIterator.remove();
            ++removed;
        }
        var completedIterator = this.completed.entrySet().iterator();
        while (completedIterator.hasNext()) {
            Completed completed = completedIterator.next().getValue();
            if (!isExpired(completed.completedAt, now, this.limits.reassemblyTimeout())) continue;
            completedIterator.remove();
        }
        return removed;
    }

    public final synchronized void clearSession(Session session) {
        Objects.requireNonNull(session, "session");
        this.inFlight.keySet().removeIf(key -> key.session().equals(session));
        this.completed.keySet().removeIf(key -> key.session().equals(session));
    }

    private static boolean isExpired(Instant startedAt, Instant now, Duration timeout) {
        return !now.isBefore(startedAt) && Duration.between(startedAt, now).compareTo(timeout) >= 0;
    }

    private record MessageKey(Session session, Channel channel, long messageId) {
    }

    private static final class Completed {
        private final int partCount;
        private final int compressedTotal;
        private final int uncompressedTotal;
        private final long crc32;
        private final Instant completedAt;
        private final int[] partLengths;
        private final byte[][] partHashes;

        private Completed(InFlight inFlight, Instant completedAt) {
            this.partCount = inFlight.partCount;
            this.compressedTotal = inFlight.compressedTotal;
            this.uncompressedTotal = inFlight.uncompressedTotal;
            this.crc32 = inFlight.crc32;
            this.completedAt = completedAt;
            this.partLengths = new int[inFlight.partCount];
            this.partHashes = new byte[inFlight.partCount][];
            for (int i = 0; i < inFlight.partCount; ++i) {
                byte[] part = inFlight.parts[i];
                this.partLengths[i] = part.length;
                this.partHashes[i] = sha256(part);
            }
        }

        private boolean matches(FrameHeader header) {
            return header.partCount() == this.partCount
                    && header.compressedTotal() == this.compressedTotal
                    && header.uncompressedTotal() == this.uncompressedTotal
                    && header.crc32() == this.crc32;
        }

        private boolean matchesPart(int partIndex, byte[] part) {
            return part.length == this.partLengths[partIndex]
                    && MessageDigest.isEqual(this.partHashes[partIndex], sha256(part));
        }

        private static byte[] sha256(byte[] bytes) {
            try {
                return MessageDigest.getInstance("SHA-256").digest(bytes);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("SHA-256 is unavailable", e);
            }
        }
    }

    private static final class InFlight {
        private final int partCount;
        private final int compressedTotal;
        private final int uncompressedTotal;
        private final long crc32;
        private final Instant startedAt;
        private final byte[][] parts;
        private final boolean[] received;
        private int receivedCount;
        private int receivedBytes;

        private InFlight(FrameHeader header, Instant startedAt) {
            this.partCount = header.partCount();
            this.compressedTotal = header.compressedTotal();
            this.uncompressedTotal = header.uncompressedTotal();
            this.crc32 = header.crc32();
            this.startedAt = startedAt;
            this.parts = new byte[this.partCount][];
            this.received = new boolean[this.partCount];
        }

        private boolean matches(FrameHeader header) {
            return header.partCount() == this.partCount
                    && header.compressedTotal() == this.compressedTotal
                    && header.uncompressedTotal() == this.uncompressedTotal
                    && header.crc32() == this.crc32;
        }
    }
}
