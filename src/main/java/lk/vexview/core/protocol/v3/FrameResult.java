package lk.vexview.core.protocol.v3;

import java.util.Objects;
import java.util.Optional;

public sealed interface FrameResult {

    record Success(Optional<byte[]> message) implements FrameResult {
        public Success {
            message = copy(message);
        }

        @Override
        public Optional<byte[]> message() {
            return copy(this.message);
        }

        private static Optional<byte[]> copy(Optional<byte[]> message) {
            return message.map(bytes -> Objects.requireNonNull(bytes, "message bytes").clone());
        }
    }

    record Error(ProtocolError error) implements FrameResult {
        public Error {
            error = Objects.requireNonNull(error, "error");
        }
    }
}
