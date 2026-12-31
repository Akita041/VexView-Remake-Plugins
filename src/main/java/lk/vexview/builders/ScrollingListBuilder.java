package lk.vexview.builders;

import java.util.Collection;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import lk.vexview.gui.components.ScrollingListComponent;
import lk.vexview.gui.components.VexScrollingList;

public class ScrollingListBuilder extends Locator {
    public int width;
    public int height;
    public int fullHeight;
    public int rightOffset;
    public int bottomOffset;
    public int topOffset;
    public int leftOffset;
    private ScrollingListBuilder delegate;
    protected Collection<ScrollingListComponent> components = new ConcurrentLinkedQueue<ScrollingListComponent>();

    protected ScrollingListBuilder() {
    }

    public static ScrollingListBuilder builder() {
        return new ScrollingListBuilder();
    }

    public ScrollingListBuilder componentLocation(int x, int y) {
        this.leftOffset = x;
        this.topOffset = y;
        return this;
    }

    public ScrollingListBuilder componentOffset(int offsetX, int offsetY) {
        this.leftOffset += offsetX;
        this.topOffset += offsetY;
        return this;
    }

    public ScrollingListBuilder border(int horizontal, int vertical) {
        if (this.delegate != null) {
            this.delegate.border(horizontal, vertical);
            return this;
        }
        this.rightOffset = horizontal;
        this.bottomOffset = vertical;
        return this;
    }

    public Collection<ScrollingListComponent> getComponents() {
        return this.components;
    }

    public void setComponents(Collection<ScrollingListComponent> collection) {
        this.components = collection;
    }

    @Override
    public ScrollingListBuilder location(int x, int y) {
        if (this.delegate != null) {
            return this.componentLocation(x, y);
        }
        super.location(x, y);
        return this;
    }

    @Override
    public ScrollingListBuilder offset(int offsetX, int offsetY) {
        if (this.delegate != null) {
            return this.componentOffset(offsetX, offsetY);
        }
        super.offset(offsetX, offsetY);
        return this;
    }

    public ScrollingListBuilder size(int width, int height) {
        if (this.delegate != null) {
            this.delegate.size(width, height);
            return this;
        }
        this.width = width;
        this.fullHeight = height;
        return this;
    }

    public ScrollingListBuilder visitHeight(int visibleHeight) {
        if (this.delegate != null) {
            this.delegate.visitHeight(visibleHeight);
            return this;
        }
        this.height = visibleHeight;
        return this;
    }

    public VexScrollingList build() {
        if (this.delegate != null) {
            return this.delegate.build();
        }
        VexScrollingList vexScrollingList = new VexScrollingList(this.xOffset, this.yOffset, this.width, this.height, this.fullHeight);
        for (ScrollingListComponent scrollingListComponent : this.components) {
            vexScrollingList.addComponent(scrollingListComponent);
        }
        return vexScrollingList;
    }

    public ScrollingListBuilder image(Function<ImageBuilder, ImageBuilder> function) {
        ImageBuilder imageBuilder = ImageBuilder.builder().location(this.leftOffset, this.topOffset);
        return this.addComponent(function.apply(imageBuilder).build());
    }

    public ScrollingListBuilder addComponent(ScrollingListComponent scrollingListComponent) {
        this.components.add(scrollingListComponent);
        return this;
    }

    public ScrollingListBuilder slot(Function<SlotBuilder, SlotBuilder> function) {
        return this.addComponent(function.apply(SlotBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public ScrollingListBuilder text(Function<TextBuilder, TextBuilder> function) {
        TextBuilder textBuilder = TextBuilder.builder().location(this.leftOffset, this.topOffset);
        return this.addComponent(function.apply(textBuilder).build());
    }

    public ScrollingListBuilder button(Function<ButtonBuilder, ButtonBuilder> function) {
        ButtonBuilder buttonBuilder = ButtonBuilder.builder().location(this.leftOffset, this.topOffset);
        return this.addComponent(function.apply(buttonBuilder).build());
    }

    public ScrollingListBuilder newContext(Consumer<ScrollingListBuilder> consumer) {
        this.newContext().accept(consumer);
        return this;
    }

    public ScrollingListBuilder accept(Consumer<? super ScrollingListBuilder> consumer) {
        consumer.accept(this);
        return this;
    }

    public ScrollingListBuilder newContext() {
        ScrollingListBuilder scrollingListBuilder = new ScrollingListBuilder();
        scrollingListBuilder.components = this.components;
        scrollingListBuilder.height = this.height;
        scrollingListBuilder.width = this.width;
        scrollingListBuilder.xOffset = this.xOffset;
        scrollingListBuilder.yOffset = this.yOffset;
        scrollingListBuilder.bottomOffset = this.bottomOffset;
        scrollingListBuilder.rightOffset = this.rightOffset;
        scrollingListBuilder.fullHeight = this.fullHeight;
        scrollingListBuilder.leftOffset = this.leftOffset;
        scrollingListBuilder.topOffset = this.topOffset;
        scrollingListBuilder.delegate = this;
        return scrollingListBuilder;
    }

    public ScrollingListBuilder calculateSize() {
        if (this.delegate != null) {
            this.delegate.calculateSize();
            return this;
        }
        AtomicInteger maxWidth = new AtomicInteger();
        AtomicInteger maxHeight = new AtomicInteger();
        GuiBuilder.measureComponents(this.components, maxWidth, maxHeight);
        this.width = maxWidth.get() + this.rightOffset;
        this.fullHeight = maxHeight.get() + this.bottomOffset;
        return this;
    }

    @Override
    public ScrollingListBuilder copy(Locator locator) {
        ScrollingListBuilder scrollingListBuilder = new ScrollingListBuilder();
        this.copyLocationTo(scrollingListBuilder, locator);
        scrollingListBuilder.width = this.width;
        scrollingListBuilder.height = this.height;
        scrollingListBuilder.fullHeight = this.fullHeight;
        scrollingListBuilder.rightOffset = this.rightOffset;
        scrollingListBuilder.bottomOffset = this.bottomOffset;
        scrollingListBuilder.leftOffset = this.leftOffset;
        scrollingListBuilder.topOffset = this.topOffset;
        scrollingListBuilder.components = this.components;
        return scrollingListBuilder;
    }

    public static ScrollingListBuilder of(VexScrollingList vexScrollingList) {
        ScrollingListBuilder scrollingListBuilder = new ScrollingListBuilder();
        scrollingListBuilder.components = new ConcurrentLinkedQueue<ScrollingListComponent>(vexScrollingList.getComponents());
        scrollingListBuilder.height = vexScrollingList.getHeight();
        scrollingListBuilder.width = vexScrollingList.getWidth();
        scrollingListBuilder.xOffset = vexScrollingList.getX();
        scrollingListBuilder.yOffset = vexScrollingList.getY();
        scrollingListBuilder.fullHeight = vexScrollingList.getFullHeight();
        return scrollingListBuilder;
    }
}

