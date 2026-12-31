package lk.vexview.network.session;

import java.util.Objects;
import lk.vexview.core.protocol.v3.ProtocolError;

/**
 * Result of validating an incoming client action.
 */
public final class Decision {
    private final boolean allowed;
    private final ProtocolError error;

    public Decision(boolean allowed, ProtocolError error) {
        if (allowed && error != null) {
            throw new IllegalArgumentException("allowed decision must not contain an error");
        }
        if (!allowed) {
            Objects.requireNonNull(error, "rejected decision error");
        }
        this.allowed = allowed;
        this.error = error;
    }

    public static Decision allow() {
        return new Decision(true, null);
    }

    public static Decision reject(ProtocolError error) {
        return new Decision(false, Objects.requireNonNull(error, "error"));
    }

    public boolean isAllowed() {
        return this.allowed;
    }

    public ProtocolError error() {
        return this.error;
    }
}
