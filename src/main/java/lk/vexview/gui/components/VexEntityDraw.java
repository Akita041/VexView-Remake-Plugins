package lk.vexview.gui.components;

import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;

public class VexEntityDraw extends VexComponents {
    private int drawX;
    private int drawY;
    private int drawScale = 30;
    private EntityType drawEntityType;
    private byte[] nbtData = new byte[0];
    private boolean followMouse = true;

    public VexEntityDraw(int x, int y, int scale, Entity entity) {
        this.drawX = x;
        this.drawY = y;
        this.drawScale = scale;
        this.drawEntityType = entity == null ? null : entity.getType();
    }

    public VexEntityDraw(int x, int y, int scale, EntityType entityType) {
        this.drawX = x;
        this.drawY = y;
        this.drawScale = scale;
        this.drawEntityType = entityType;
    }

    public void setSee(boolean see) {
        this.followMouse = see;
    }

    public byte[] getNbtArray() {
        return this.nbtData;
    }

    public boolean isSeeMouse() {
        return this.followMouse;
    }

    public EntityType getEntityType() {
        return this.drawEntityType;
    }

    @Override
    public String getType() {
        return "entitydraw";
    }

    @Override
    public String getTypeTag() {
        return "entitydraw";
    }

    @Override
    public int getX() {
        return this.drawX;
    }

    @Override
    public int getY() {
        return this.drawY;
    }

    @Override
    public int getWidth() {
        return 50;
    }

    @Override
    public int getHeight() {
        return 80;
    }

    public int getScale() {
        return this.drawScale;
    }
}

