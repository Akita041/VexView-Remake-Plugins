package lk.vexview.hud;

public abstract class VexShow {
    String id;
    int time;
    int x;
    int y;
    int z = 0;

    public String getID() {
        return this.id;
    }

    public abstract String getType();

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public int getTime() {
        return this.time;
    }
}

