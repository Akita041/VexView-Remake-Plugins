package lk.vexview.core.perfuilder.util;

public record Color(int red, int green, int blue, int alpha) {
    public Color(int red, int green, int blue) {
        this(red, green, blue, 255);
    }

    public static Color fromHex(String hex) {
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        int rgb = Integer.parseInt(hex, 16);
        if (hex.length() == 6) {
            return new Color(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF);
        }
        return new Color(rgb >>> 24, rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF);
    }

    public final String toHex() {
        return String.format("#%02X%02X%02X", this.red, this.green, this.blue);
    }
}
