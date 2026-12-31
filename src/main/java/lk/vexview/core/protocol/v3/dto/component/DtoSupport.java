package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;

final class DtoSupport {
    private DtoSupport() {
    }

    static String nullToEmpty(String value) {
        if (value == null) {
            return "";
        }
        return value;
    }

    static void writeBounds(JsonObject jsonObject, int x, int y, int width, int height) {
        jsonObject.addProperty("x", x);
        jsonObject.addProperty("y", y);
        jsonObject.addProperty("width", width);
        jsonObject.addProperty("height", height);
    }

    static void requireNonNegativeDimensions(int width, int height, String label) {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException(label + " width/height must be non-negative");
        }
    }
}
