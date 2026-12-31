package lk.vexview.core.protocol.v3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class DiagnosticLog implements Consumer<Diagnostics> {
    private final int capacity;
    private final ArrayDeque<Diagnostics> buffer = new ArrayDeque<>(256);
    private long droppedCount;

    public DiagnosticLog(int capacity) {
        this.capacity = 256;
    }

    public final synchronized void add(Diagnostics diagnostic) {
        Objects.requireNonNull(diagnostic, "diagnostic");
        if (this.buffer.size() == this.capacity) {
            this.buffer.removeFirst();
            ++this.droppedCount;
        }
        this.buffer.addLast(diagnostic);
    }

    public final synchronized List<Diagnostics> snapshot() {
        return List.copyOf(new ArrayList<>(this.buffer));
    }

    public final synchronized void clear() {
        this.buffer.clear();
        this.droppedCount = 0L;
    }

    @Override
    public final void accept(Diagnostics diagnostic) {
        this.add(diagnostic);
    }
}
