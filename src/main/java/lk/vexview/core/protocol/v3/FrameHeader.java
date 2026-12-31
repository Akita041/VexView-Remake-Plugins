package lk.vexview.core.protocol.v3;

public record FrameHeader(byte flags, long messageId, int partIndex, int partCount, int compressedTotal,
                          int uncompressedTotal, long crc32) {
    public FrameHeader {
        if ((flags & 0xFF) != 1) {
            throw new IllegalArgumentException("V3 frame flags must be 0x01");
        }
        if (partIndex < 0 || partIndex > 65535) {
            throw new IllegalArgumentException("partIndex must fit unsigned 16-bit range");
        }
        if (partCount <= 0 || partCount > 65535) {
            throw new IllegalArgumentException("partCount must fit unsigned 16-bit range");
        }
        if (partIndex >= partCount) {
            throw new IllegalArgumentException("partIndex must be less than partCount");
        }
        if (compressedTotal <= 0 || uncompressedTotal < 0) {
            throw new IllegalArgumentException("frame totals are outside protocol range");
        }
        if (crc32 < 0L || crc32 > 0xFFFFFFFFL) {
            throw new IllegalArgumentException("crc32 must fit unsigned 32-bit range");
        }
    }
}
