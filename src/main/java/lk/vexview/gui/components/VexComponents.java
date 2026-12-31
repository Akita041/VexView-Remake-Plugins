package lk.vexview.gui.components;

import lk.vexview.core.component.VexComponent;

public abstract class VexComponents implements VexComponent {
    public abstract String getType();

    @Override
    public String getTypeTag() {
        return this.getType();
    }

    @Override
    public String getId() {
        return this.getType();
    }

    @Override
    public int getWidth() {
        return 0;
    }

    @Override
    public int getHeight() {
        return 0;
    }

    @Override
    public abstract int getX();

    @Override
    public abstract int getY();
}

