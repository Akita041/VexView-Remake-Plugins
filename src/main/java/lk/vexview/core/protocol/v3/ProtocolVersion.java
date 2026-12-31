package lk.vexview.core.protocol.v3;

public record ProtocolVersion(int major, int minor) {
    public static final ProtocolVersion CURRENT = new ProtocolVersion(3, 0);

    public ProtocolVersion {
        if (major < 0 || minor < 0) {
            throw new IllegalArgumentException("protocol major/minor must be non-negative");
        }
    }
}
