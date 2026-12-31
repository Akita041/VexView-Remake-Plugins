package lk.vexview.core.protocol.v3;

import java.util.Locale;
import java.util.UUID;

public record Diagnostics(String code, String channel, UUID sessionId, long messageId, String phase, Severity severity) {
    public Diagnostics {
        code = sanitizeCode(code);
        channel = normalizeLower(channel, "unknown");
        phase = normalizeLower(phase, "unknown");
        if (messageId < -1L) {
            messageId = -1L;
        }
        if (severity == null) {
            severity = Severity.INFO;
        }
    }

    public static Diagnostics fromError(ProtocolError error, Channel channel, UUID sessionId, long messageId, String phase) {
        error = error == null ? ProtocolError.MALFORMED_FRAME : error;
        String code = error.name();
        return new Diagnostics(code, "unknown", null, -1L, phase,
                error != ProtocolError.PROTOCOL_ERROR
                        && error != ProtocolError.VERSION_MISMATCH
                        && error != ProtocolError.INVALID_CAPABILITY
                        ? Severity.ERROR : Severity.INFO);
    }

    public String describe() {
        return "code=" + this.code + " channel=" + this.channel + " session="
                + (this.sessionId == null ? "unknown" : this.sessionId)
                + " messageId=" + this.messageId + " phase=" + this.phase + " severity=" + this.severity;
    }

    private static String sanitizeCode(String code) {
        if (code == null || code.isBlank()) {
            return "UNKNOWN";
        }
        code = code.trim().toUpperCase(Locale.ROOT);
        if (code.length() > 64) {
            return "UNKNOWN";
        }
        for (int i = 0; i < code.length(); i++) {
            char character = code.charAt(i);
            if (!((character >= 'A' && character <= 'Z') || (character >= '0' && character <= '9') || character == '_')) {
                return "UNKNOWN";
            }
        }
        return code;
    }

    private static String normalizeLower(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.length() > 64) {
            return fallback;
        }
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (!((character >= 'a' && character <= 'z') || (character >= '0' && character <= '9') || character == ':' || character == '_' || character == '-')) {
                return fallback;
            }
        }
        return value;
    }

    public enum Severity {
        INFO,
        ERROR
    }
}
