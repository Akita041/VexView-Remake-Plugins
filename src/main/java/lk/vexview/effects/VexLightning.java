package lk.vexview.effects;

public class VexLightning extends VexEffect {
    public float r;
    public float g;
    public float b;

    public VexLightning(float red, float green, float blue) {
        this.r = red;
        this.g = green;
        this.b = blue;
    }

    @Override
    public String NetCode() {
        return this.x + "<&>" + this.y + "<&>" + this.z + "<&>" + this.r + "<&>" + this.g + "<&>" + this.b;
    }
}

