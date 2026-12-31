package lk.vexview.builders;

import java.util.function.Consumer;

public class Slice9 extends Locator implements Consumer<GuiBuilder> {
    public int left;
    public int right;
    public int top;
    public int bottom;
    public int width;
    public int height;
    public String sudoku;
    public String center;
    public int sourceWidth;
    public int sourceHeight;
    public int centerWidth;
    public int centerHeight;

    protected Slice9() {
    }

    public static Slice9 slice9() {
        return new Slice9();
    }

    public Slice9 clone() {
        return this.copy(null);
    }

    @Override
    public Slice9 location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public Slice9 offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public Slice9 top(int top) {
        this.top = top;
        return this;
    }

    public Slice9 bottom(int bottom) {
        this.bottom = bottom;
        return this;
    }

    public Slice9 left(int left) {
        this.left = left;
        return this;
    }

    public Slice9 right(int right) {
        this.right = right;
        return this;
    }

    public Slice9 size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public Slice9 imageSize(int imageWidth, int imageHeight, int centerWidth, int centerHeight) {
        this.sourceWidth = imageWidth;
        this.sourceHeight = imageHeight;
        this.centerWidth = centerWidth;
        this.centerHeight = centerHeight;
        return this;
    }

    public Slice9 address(String borderUrl, String centerUrl) {
        this.sudoku = borderUrl;
        this.center = centerUrl;
        return this;
    }

    @Override
    public void accept(GuiBuilder guiBuilder) {
        this.accept(guiBuilder, true);
    }

    public void accept(GuiBuilder guiBuilder, boolean includeCenter) {
        if (this.sudoku == null) {
            throw new IllegalStateException("九宫格贴图地址未设置");
        }
        guiBuilder = guiBuilder.newContext().offset(this.xOffset, this.yOffset);
        int width = Math.max(0, this.width);
        int height = Math.max(0, this.height);
        int leftWidth = Math.min(Math.max(0, this.left), width / 2);
        int rightWidth = Math.min(Math.max(0, this.right), width - leftWidth);
        int topHeight = Math.min(Math.max(0, this.top), height / 2);
        int bottomHeight = Math.min(Math.max(0, this.bottom), height - topHeight);
        int centerWidth = Math.max(0, width - leftWidth - rightWidth);
        int centerHeight = Math.max(0, height - topHeight - bottomHeight);
        this.addSlice(guiBuilder, 0, 0, this.left, this.top, leftWidth, topHeight, 0, 0);
        this.addSlice(guiBuilder, this.sourceWidth - this.right, 0, this.right, this.top, rightWidth, topHeight, width - rightWidth, 0);
        this.addSlice(guiBuilder, 0, this.sourceHeight - this.bottom, this.left, this.bottom, leftWidth, bottomHeight, 0, height - bottomHeight);
        this.addSlice(guiBuilder, this.sourceWidth - this.right, this.sourceHeight - this.bottom, this.right, this.bottom, rightWidth, bottomHeight, width - rightWidth, height - bottomHeight);
        this.addSlice(guiBuilder, 0, this.top, this.left, this.sourceHeight - this.top - this.bottom, leftWidth, centerHeight, 0, topHeight);
        this.addSlice(guiBuilder, this.sourceWidth - this.right, this.top, this.right, this.sourceHeight - this.top - this.bottom, rightWidth, centerHeight, width - rightWidth, topHeight);
        this.addSlice(guiBuilder, this.left, 0, this.sourceWidth - this.left - this.right, this.top, centerWidth, topHeight, leftWidth, 0);
        this.addSlice(guiBuilder, this.left, this.sourceHeight - this.bottom, this.sourceWidth - this.left - this.right, this.bottom, centerWidth, bottomHeight, leftWidth, height - bottomHeight);
        if (includeCenter && this.center != null && centerWidth > 0 && centerHeight > 0) {
            guiBuilder.image(imageBuilder -> imageBuilder.offset(leftWidth, topHeight).size(centerWidth, centerHeight).imageSize(this.centerWidth, this.centerHeight).background(this.center));
        }
    }

    private void addSlice(GuiBuilder guiBuilder, int sourceX, int sourceY, int sourceWidth, int sourceHeight, int width, int height, int x, int y) {
        if (width <= 0 || height <= 0 || sourceWidth < 0 || sourceHeight < 0) {
            return;
        }
        guiBuilder.image(imageBuilder -> imageBuilder.split().background(this.sudoku).splitOffset(sourceX, sourceY).splitSize(sourceWidth, sourceHeight).size(width, height).imageSize(this.sourceWidth, this.sourceHeight).offset(x, y));
    }

    @Override
    public Slice9 copy(Locator locator) {
        Slice9 slice9 = new Slice9();
        this.copyLocationTo(slice9, locator);
        slice9.left = this.left;
        slice9.right = this.right;
        slice9.top = this.top;
        slice9.bottom = this.bottom;
        slice9.width = this.width;
        slice9.height = this.height;
        slice9.sudoku = this.sudoku;
        slice9.center = this.center;
        slice9.sourceWidth = this.sourceWidth;
        slice9.sourceHeight = this.sourceHeight;
        slice9.centerWidth = this.centerWidth;
        slice9.centerHeight = this.centerHeight;
        return slice9;
    }
}

