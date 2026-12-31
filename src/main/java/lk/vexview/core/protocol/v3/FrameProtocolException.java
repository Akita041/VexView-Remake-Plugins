package lk.vexview.core.protocol.v3;

import java.util.Objects;

final class FrameProtocolException extends IllegalArgumentException {
    private final ProtocolError error;

    FrameProtocolException(ProtocolError error, String message) {
        super(message);
        this.error = Objects.requireNonNull(error, "error");
    }

    final ProtocolError error() {
        return this.error;
    }
}
