package lk.vexview.builders;

import java.util.function.Consumer;

public class Locator {
    public int xOffset;
    public int yOffset;

    protected Locator() {
    }

    public static Locator locator() {
        return new Locator();
    }

    public Locator apply(Consumer<? super Locator> consumer) {
        consumer.accept(this);
        return this;
    }

    public Locator offset(int offsetX, int offsetY) {
        this.xOffset += offsetX;
        this.yOffset += offsetY;
        return this;
    }

    public Locator location(int x, int y) {
        this.xOffset = x;
        this.yOffset = y;
        return this;
    }

    public Locator copy(Locator locator) {
        Locator copy = new Locator();
        copy.xOffset = locator == null ? this.xOffset : locator.xOffset;
        copy.yOffset = locator == null ? this.yOffset : locator.yOffset;
        return copy;
    }

    protected final void copyLocationTo(Locator target, Locator source) {
        target.xOffset = source == null ? this.xOffset : source.xOffset;
        target.yOffset = source == null ? this.yOffset : source.yOffset;
    }

    public final <T> T buildComponent(ComponentBuildAction<T> componentBuildAction) {
        return componentBuildAction.build(this.xOffset, this.yOffset);
    }

    public static interface ComponentBuildAction<R> {
        public R build(int x, int y);
    }
}

