package lk.vexview.core.perfuilder;

import lk.vexview.core.component.image.VexBase64Image;

public class Base64ImageBuilder {
    private final VexBase64Image component;

    public Base64ImageBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexBase64Image(id, x, y, width, height);
    }

    public Base64ImageBuilder data(String data) {
        this.component.setBase64Data(data);
        return this;
    }

    public VexBase64Image build() {
        return this.component;
    }
}

