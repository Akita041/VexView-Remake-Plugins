package lk.vexview.core.perfuilder;

import lk.vexview.core.component.image.VexMcImage;

public class McImageBuilder {
    private final VexMcImage component;

    public McImageBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexMcImage(id, x, y, width, height);
    }

    public McImageBuilder location(String textureLocation) {
        this.component.setTextureLocation(textureLocation);
        return this;
    }

    public VexMcImage build() {
        return this.component;
    }
}

