package lk.vexview.builders;

import java.util.Locale;

public class Color {
    public int code = -16777216;

    protected Color() {
    }

    public static Color create() {
        return new Color();
    }

    public static Color create(int argb) {
        return new Color().code(argb);
    }

    public int code() {
        return this.code;
    }

    public Color code(int argb) {
        this.code = argb;
        return this;
    }

    public Color code(int red, int green, int blue) {
        Color color = this;
        return color.code(color.alpha(), red, green, blue);
    }

    public Color code(int alpha, int red, int green, int blue) {
        return this.alpha(alpha).red(red).green(green).blue(blue);
    }

    public int alpha() {
        return this.getChannel(24);
    }

    public Color alpha(int alpha) {
        return this.setChannel(alpha, 24);
    }

    public int red() {
        return this.getChannel(16);
    }

    public Color red(int red) {
        return this.setChannel(red, 16);
    }

    public int green() {
        return this.getChannel(8);
    }

    public Color green(int green) {
        return this.setChannel(green, 8);
    }

    public int blue() {
        return this.getChannel(0);
    }

    public Color blue(int blue) {
        return this.setChannel(blue, 0);
    }

    private int getChannel(int shift) {
        return this.code >>> shift & 0xFF;
    }

    private Color setChannel(int value, int shift) {
        this.code = this.code & ~(255 << shift) | (value & 0xFF) << shift;
        return this;
    }

    public String toString() {
        String hex = Integer.toHexString(this.code).toUpperCase(Locale.ROOT);
        return "Color{r=" + this.red() + ", g=" + this.green() + ", b=" + this.blue() + ", a=" + this.alpha() + ", 0x" + "FFFFFFFF".substring(hex.length()) + hex + "}";
    }
}

