package lk.vexview.core.perfuilder.util;

public record Locator(int x, int y) {
    public final String toCode() {
        return this.x + ":" + this.y;
    }

    public static Locator of(int x, int y) {
        return new Locator(x, y);
    }
}
