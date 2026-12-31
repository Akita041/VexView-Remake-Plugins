package lk.vexview.core.protocol.v3;

import java.time.Duration;
import java.util.Objects;

public record ProtocolLimits(int frameBytes, int maxParts, int compressedBytes, int uncompressedBytes,
                             int inFlightPerChannel, Duration reassemblyTimeout, int framesPerWindow,
                             int bytesPerWindow, Duration rateWindow) {
    public ProtocolLimits {
        Objects.requireNonNull(reassemblyTimeout, "reassemblyTimeout");
        Objects.requireNonNull(rateWindow, "rateWindow");
        if (reassemblyTimeout.isZero() || reassemblyTimeout.isNegative() || rateWindow.isZero() || rateWindow.isNegative()) {
            throw new IllegalArgumentException("V3 protocol limits must be positive and include a 29-byte header");
        }
    }

    public static ProtocolLimits defaults() {
        return new ProtocolLimits(24576, 64, 0x100000, 0x400000, 8, Duration.ofSeconds(10L), 64, 0x200000, Duration.ofSeconds(10L));
    }
}
