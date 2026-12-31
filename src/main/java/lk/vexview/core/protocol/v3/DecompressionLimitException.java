package lk.vexview.core.protocol.v3;

import java.io.IOException;

public final class DecompressionLimitException extends IOException {
    DecompressionLimitException(String message) {
        super(message);
    }

    public static ProtocolError toError() {
        return ProtocolError.DECOMPRESSION_LIMIT;
    }
}
