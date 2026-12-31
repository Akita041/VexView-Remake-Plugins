package lk.vexview.thread;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import org.bukkit.Bukkit;

/**
 * Guards operations that must execute on the primary server thread.
 */
public final class MainThreadGuard {
    private final BooleanSupplier primaryThread;

    private MainThreadGuard(BooleanSupplier primaryThread) {
        this.primaryThread = Objects.requireNonNull(primaryThread, "primaryThread");
    }

    public static MainThreadGuard create() {
        return new MainThreadGuard(Bukkit::isPrimaryThread);
    }

    public boolean isMainThread() {
        return this.primaryThread.getAsBoolean();
    }

    public void assertMainThread(String operation) {
        operation = Objects.requireNonNull(operation, "operation");
        if (!this.isMainThread()) {
            throw new IllegalStateException(operation + " must run on the primary server thread");
        }
    }

    public void runOnMainThread(String operation, Runnable action) {
        this.assertMainThread(operation);
        Objects.requireNonNull(action, "action").run();
    }
}
