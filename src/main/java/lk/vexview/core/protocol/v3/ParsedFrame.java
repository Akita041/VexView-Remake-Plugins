package lk.vexview.core.protocol.v3;

import java.util.Objects;

public record ParsedFrame(FrameHeader header, byte[] chunk) {
    public ParsedFrame {
        header = Objects.requireNonNull(header, "header");
        chunk = Objects.requireNonNull(chunk, "chunk").clone();
    }

    @Override
    public byte[] chunk() {
        return this.chunk.clone();
    }
}
