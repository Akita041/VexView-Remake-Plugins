package lk.vexview.core.protocol.v3;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.zip.CRC32;

public final class FrameCodec {
    private static final byte[] MAGIC = new byte[]{86, 86, 51, 0};
    private final ProtocolLimits limits;
    private final int chunkCapacity;

    public FrameCodec() {
        this(ProtocolLimits.defaults());
    }

    public FrameCodec(ProtocolLimits limits) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.chunkCapacity = limits.frameBytes() - 29;
        if (this.chunkCapacity <= 0) {
            throw new IllegalArgumentException("frameBytes must leave room for a chunk");
        }
    }

    public final List<byte[]> encode(byte[] compressed, int uncompressedLength, long messageId) {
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
        long partCountLong = ((long) compressed.length + (long) this.chunkCapacity - 1L) / (long) this.chunkCapacity;
        if (partCountLong <= 0L || partCountLong > (long) this.limits.maxParts() || partCountLong > 65535L) {
            throw new IllegalArgumentException("payload requires too many parts");
        }
        int partCount = (int) partCountLong;
        CRC32 crc32 = new CRC32();
        crc32.update(compressed);
        long crc = crc32.getValue();
        ArrayList<byte[]> frames = new ArrayList<>(partCount);
        for (int i = 0; i < partCount; ++i) {
            int offset = i * this.chunkCapacity;
            int chunkLength = Math.min(this.chunkCapacity, compressed.length - offset);
            FrameHeader header = new FrameHeader((byte) 1, messageId, i, partCount, compressed.length, uncompressedLength, crc);
            ByteBuffer buffer = ByteBuffer.allocate(chunkLength + 29).order(ByteOrder.BIG_ENDIAN);
            buffer.put(MAGIC);
            buffer.put(header.flags());
            buffer.putLong(header.messageId());
            buffer.putShort((short) header.partIndex());
            buffer.putShort((short) header.partCount());
            buffer.putInt(header.compressedTotal());
            buffer.putInt(header.uncompressedTotal());
            buffer.putInt((int) header.crc32());
            buffer.put(compressed, offset, chunkLength);
            frames.add(buffer.array());
        }
        return List.copyOf(frames);
    }

    public final ParsedFrame decode(byte[] raw) {
        Objects.requireNonNull(raw, "raw");
        if (raw.length < 29 || raw.length > this.limits.frameBytes()) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "frame length is outside protocol bounds");
        }
        ByteBuffer buffer = ByteBuffer.wrap(raw).order(ByteOrder.BIG_ENDIAN);
        byte[] magic = new byte[MAGIC.length];
        buffer.get(magic);
        if (!Arrays.equals(MAGIC, magic)) {
            throw new FrameProtocolException(ProtocolError.INVALID_MAGIC, "invalid V3 frame magic");
        }
        byte flags = buffer.get();
        if (flags != 1) {
            throw new FrameProtocolException(ProtocolError.INVALID_FLAGS, "invalid V3 frame flags");
        }
        long messageId = buffer.getLong();
        int partIndex = Short.toUnsignedInt(buffer.getShort());
        int partCount = Short.toUnsignedInt(buffer.getShort());
        int compressedTotal = buffer.getInt();
        int uncompressedTotal = buffer.getInt();
        long crc32 = Integer.toUnsignedLong(buffer.getInt());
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
        int chunkLength = raw.length - 29;
        if (chunkLength > this.chunkCapacity || chunkLength > compressedTotal) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "chunk length is invalid");
        }
        if ((long) compressedTotal > (long) this.chunkCapacity * (long) partCount) {
            throw new FrameProtocolException(ProtocolError.MALFORMED_FRAME, "compressedTotal cannot fit partCount");
        }
        FrameHeader header = new FrameHeader(flags, messageId, partIndex, partCount, compressedTotal, uncompressedTotal, crc32);
        byte[] chunk = new byte[chunkLength];
        buffer.get(chunk);
        return new ParsedFrame(header, chunk);
    }
}
