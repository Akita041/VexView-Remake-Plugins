package lk.vexview.effects;

public abstract class VexEffect {
    public double x;
    public double y;
    public double z;

    public abstract String NetCode();

    public VexEffect local(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }
}

