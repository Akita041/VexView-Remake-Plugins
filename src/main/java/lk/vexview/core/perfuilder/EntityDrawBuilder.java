package lk.vexview.core.perfuilder;

import lk.vexview.core.component.entity.VexEntityDraw;

public class EntityDrawBuilder {
    private final VexEntityDraw component;

    public EntityDrawBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexEntityDraw(id, x, y, width, height);
    }

    public EntityDrawBuilder entity(String entityType) {
        this.component.setEntityType(entityType);
        return this;
    }

    public EntityDrawBuilder scale(double scale) {
        this.component.setScale(scale);
        return this;
    }

    public EntityDrawBuilder yaw(int yaw) {
        this.component.setRotationYaw(yaw);
        return this;
    }

    public EntityDrawBuilder pitch(int pitch) {
        this.component.setRotationPitch(pitch);
        return this;
    }

    public VexEntityDraw build() {
        return this.component;
    }
}

