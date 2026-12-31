package lk.vexview.core.protocol.v3;

import java.util.Objects;

public sealed interface DecodeResult {

    record Success(Envelope envelope) implements DecodeResult {
        public Success {
            envelope = Objects.requireNonNull(envelope, "envelope");
        }
    }

    record Empty() implements DecodeResult {
    }

    record Error(ProtocolError error) implements DecodeResult {
        public Error {
            error = Objects.requireNonNull(error, "error");
        }
    }
}
