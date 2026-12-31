package lk.vexview.tag;

public class TagDirection {
    private float angleX;
    private float angleY;
    private float angleZ;
    private boolean forPlayer;
    private boolean playerCanSee;

    public TagDirection(float angleX, float angleY, float angleZ, boolean forPlayer, boolean playerCanSee) {
        this.angleX = angleX;
        this.angleY = angleY;
        this.angleZ = angleZ;
        this.forPlayer = forPlayer;
        this.playerCanSee = playerCanSee;
    }

    public float getAngleX() {
        return this.angleX;
    }

    public float getAngleY() {
        return this.angleY;
    }

    public float getAngleZ() {
        return this.angleZ;
    }

    public boolean isForPlayer() {
        return this.forPlayer;
    }

    public boolean isPlayerCanSee() {
        return this.playerCanSee;
    }
}

