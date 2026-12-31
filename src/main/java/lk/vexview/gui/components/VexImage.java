package lk.vexview.gui.components;

import java.util.List;

public class VexImage extends lk.vexview.core.component.image.VexImage implements DynamicComponent, ExtraComponent, HoverTextComponent, ScrollingListComponent {
    public VexImage() {
    }

    public VexImage(String url, int x, int y, int width, int height) {
        super("image", x, y, width, height);
        this.setUrl(url);
        this.setImageWidth(width);
        this.setImageHeight(height);
    }

    @Deprecated
    public VexImage(String url, int x, int y, int imageWidth, int imageHeight, int width, int height) {
        super("image", x, y, width, height);
        this.setUrl(url);
        this.setImageWidth(imageWidth);
        this.setImageHeight(imageHeight);
    }

    @Deprecated
    public VexImage(String url, int x, int y, int imageWidth, int imageHeight, int width, int height, VexHoverText vexHoverText) {
        this(url, x, y, imageWidth, imageHeight, width, height);
        this.setHover(vexHoverText);
    }

    public VexImage(String url, int x, int y, int width, int height, VexHoverText vexHoverText) {
        this(url, x, y, width, height);
        this.setHover(vexHoverText);
    }

    public VexImage(int id, String url, int x, int y, int imageWidth, int imageHeight, int width, int height) {
        super(String.valueOf(id), x, y, imageWidth, imageHeight);
        this.setUrl(url);
        this.setImageWidth(width);
        this.setImageHeight(height);
    }

    @Override
    public int getW() {
        return this.getWidth();
    }

    @Override
    public int getH() {
        return this.getHeight();
    }

    @Override
    public int getXs() {
        return this.getImageWidth();
    }

    @Override
    public int getYs() {
        return this.getImageHeight();
    }

    public VexHoverText getHover() {
        return super.getHov() instanceof VexHoverText hover ? hover : null;
    }

    @Override
    public void setHover(VexHoverText vexHoverText) {
        super.setHov(vexHoverText);
    }

    @Override
    public void setHover(List<String> hover) {
        this.setHover(new VexHoverText(hover == null ? List.of() : hover));
    }
}

