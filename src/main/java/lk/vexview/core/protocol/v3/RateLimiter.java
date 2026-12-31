package lk.vexview.core.protocol.v3;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class RateLimiter {
    private final ProtocolLimits limits;
    private final FrameReassembler reassembler;
    private final Map<SessionKey, Window> windows = new HashMap<>();

    public RateLimiter() {
        this(ProtocolLimits.defaults());
    }

    public RateLimiter(ProtocolLimits limits) {
        this(limits, new FrameReassembler(limits));
    }

    private RateLimiter(ProtocolLimits limits, FrameReassembler reassembler) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.reassembler = Objects.requireNonNull(reassembler, "reassembler");
    }

    public final synchronized FrameResult handle(Session session, Channel channel, byte[] raw, Instant now) {
        if (session == null || channel == null || raw == null || now == null || raw.length == 0 || raw.length > this.limits.frameBytes()) {
            return new FrameResult.Error(ProtocolError.MALFORMED_FRAME);
        }
        SessionKey key = new SessionKey(session, channel);
        Window window = this.windows.computeIfAbsent(key, unusedKey -> new Window());
        window.prune(now, this.limits.rateWindow());
        if (window.count >= this.limits.framesPerWindow() || window.bytes + (long) raw.length > (long) this.limits.bytesPerWindow()) {
            return new FrameResult.Error(ProtocolError.RATE_LIMITED);
        }
        window.record(now, raw.length);
        return this.reassembler.handle(session, channel, raw.clone(), now);
    }

    public final synchronized void clearSession(Session session) {
        if (session == null) {
            return;
        }
        this.windows.keySet().removeIf(key -> key.session().equals(session));
        this.reassembler.clearSession(session);
    }

    private record SessionKey(Session session, Channel channel) {
    }

    private static final class Window {
        private final Deque<Event> events = new ArrayDeque<>();
        private int count;
        private long bytes;

        private void record(Instant at, int length) {
            this.events.addLast(new Event(at, length));
            ++this.count;
            this.bytes += (long) length;
        }

        private void prune(Instant now, Duration window) {
            while (!this.events.isEmpty()) {
                Event oldest = this.events.peekFirst();
                if (now.isBefore(oldest.at()) || Duration.between(oldest.at(), now).compareTo(window) < 0) break;
                this.events.removeFirst();
                --this.count;
                this.bytes -= (long) oldest.bytes();
            }
        }
    }

    private record Event(Instant at, int bytes) {
    }
}
