package lk.vexview.core.protocol.v3;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

public final class GzipCodec {
    private GzipCodec() {
    }

    public static byte[] compress(byte[] input) throws IOException {
        Objects.requireNonNull(input, "input");
        ByteArrayOutputStream output = new ByteArrayOutputStream(input.length + 10 + 8);
        output.write(31);
        output.write(139);
        output.write(8);
        output.write(0);
        writeIntLE(output, 0L);
        output.write(0);
        output.write(255);
        Deflater deflater = new Deflater(6, true);
        CRC32 crc32 = new CRC32();
        try {
            deflater.setStrategy(0);
            deflater.setInput(input);
            deflater.finish();
            byte[] buffer = new byte[8192];
            int stallCount = 0;
            while (!deflater.finished()) {
                int produced = deflater.deflate(buffer);
                if (produced > 0) {
                    output.write(buffer, 0, produced);
                    stallCount = 0;
                    continue;
                }
                if (++stallCount <= 16) continue;
                throw new IOException("deflater made no progress");
            }
            crc32.update(input);
            writeIntLE(output, crc32.getValue());
            writeIntLE(output, (long) input.length & 0xFFFFFFFFL);
            return output.toByteArray();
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
        if (compressed[4] != 0 || compressed[5] != 0 || compressed[6] != 0 || compressed[7] != 0 || compressed[8] != 0 || (compressed[9] & 0xFF) != 255) {
            throw new IOException("non-deterministic GZIP header fields");
        }
        int trailerOffset = compressed.length - 8;
        int deflateLength = trailerOffset - 10;
        Inflater inflater = new Inflater(true);
        CRC32 crc32 = new CRC32();
        BoundedOutput output = new BoundedOutput(hardLimit);
        int total = 0;
        try {
            inflater.setInput(compressed, 10, deflateLength);
            byte[] buffer = new byte[8192];
            while (!inflater.finished()) {
                int produced;
                try {
                    produced = inflater.inflate(buffer);
                } catch (DataFormatException e) {
                    throw new IOException("invalid DEFLATE stream", e);
                }
                if (produced > 0) {
                    if (produced > hardLimit - total) {
                        throw new DecompressionLimitException("decompressed payload exceeds hard limit");
                    }
                    total += produced;
                    if (total > declaredSize) {
                        throw new DecompressionLimitException("decompressed payload exceeds declared size");
                    }
                    output.write(buffer, 0, produced);
                    crc32.update(buffer, 0, produced);
                    continue;
                }
                if (inflater.finished()) break;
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
            if (total != declaredSize) {
                throw new DecompressionLimitException("decompressed size does not match declaration");
            }
            long crc = readIntLE(compressed, trailerOffset);
            long isize = readIntLE(compressed, trailerOffset + 4);
            if (crc32.getValue() != crc) {
                throw new IOException("GZIP CRC32 mismatch");
            }
            if (((long) total & 0xFFFFFFFFL) != isize) {
                throw new IOException("GZIP ISIZE mismatch");
            }
            return output.toByteArray();
        } finally {
            inflater.end();
        }
    }

    private static void writeIntLE(ByteArrayOutputStream output, long value) {
        output.write((int) (value & 0xFFL));
        output.write((int) (value >>> 8 & 0xFFL));
        output.write((int) (value >>> 16 & 0xFFL));
        output.write((int) (value >>> 24 & 0xFFL));
    }

    private static long readIntLE(byte[] bytes, int offset) {
        return (long) bytes[offset] & 0xFFL
                | ((long) bytes[offset + 1] & 0xFFL) << 8
                | ((long) bytes[offset + 2] & 0xFFL) << 16
                | ((long) bytes[offset + 3] & 0xFFL) << 24;
    }

    private static final class BoundedOutput {
        private byte[] buffer;
        private final int hardLimit;
        private int count;

        private BoundedOutput(int hardLimit) {
            this.buffer = new byte[Math.min(8192, hardLimit)];
            this.hardLimit = hardLimit;
        }

        private void write(byte[] bytes, int offset, int length) throws IOException {
            if (length < 0 || length > this.hardLimit - this.count) {
                throw new DecompressionLimitException("decompressed payload exceeds hard limit");
            }
            int newCount = this.count + length;
            if (newCount > this.buffer.length) {
                int newSize = this.buffer.length > this.hardLimit / 2 ? this.hardLimit : this.buffer.length << 1;
                newSize = Math.max(newCount, newSize);
                this.buffer = Arrays.copyOf(this.buffer, newSize);
            }
            System.arraycopy(bytes, offset, this.buffer, this.count, length);
            this.count = newCount;
        }

        private byte[] toByteArray() {
            if (this.count == this.buffer.length) {
                return this.buffer;
            }
            return Arrays.copyOf(this.buffer, this.count);
        }
    }
}
