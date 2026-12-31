package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.text.Normalizer;
import java.util.regex.Pattern;

public record GuiMetadata(int width, int height, int offsetX, int offsetY, boolean closable, boolean inventory,
                          String background, boolean chatOverlay, JsonObject style) {
    private static final Pattern INTEGER_PATTERN = Pattern.compile("-?(?:0|[1-9][0-9]*)");

    public GuiMetadata {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("GUI width/height must be non-negative");
        }
        if (background != null) {
            background = normalizeBackground(background);
        }
        style = style == null ? null : style.deepCopy();
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("width", this.width);
        jsonObject.addProperty("height", this.height);
        jsonObject.addProperty("offsetX", this.offsetX);
        jsonObject.addProperty("offsetY", this.offsetY);
        jsonObject.addProperty("closable", this.closable);
        jsonObject.addProperty("inventory", this.inventory);
        jsonObject.addProperty("chatOverlay", this.chatOverlay);
        if (this.background == null) {
            jsonObject.add("background", JsonNull.INSTANCE);
        } else {
            jsonObject.addProperty("background", this.background);
        }
        if (this.style != null) {
            jsonObject.add("style", this.style.deepCopy());
        }
        return jsonObject;
    }

    public static GuiMetadata fromJson(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI metadata must be a JSON object");
        }
        JsonObject jsonObject = element.getAsJsonObject();
        int width = requireInt(jsonObject, "width");
        int height = requireInt(jsonObject, "height");
        int offsetX = requireInt(jsonObject, "offsetX");
        int offsetY = requireInt(jsonObject, "offsetY");
        boolean closable = requireBoolean(jsonObject, "closable");
        boolean inventory = requireBoolean(jsonObject, "inventory");
        boolean chatOverlay = optionalBoolean(jsonObject, "chatOverlay", false);
        JsonObject style = null;
        if (jsonObject.has("style") && !jsonObject.get("style").isJsonNull()) {
            if (!jsonObject.get("style").isJsonObject()) {
                throw new IllegalArgumentException("metadata style must be a JSON object");
            }
            style = jsonObject.getAsJsonObject("style");
        }
        String background;
        if (!jsonObject.has("background")) {
            throw new IllegalArgumentException("metadata background is required");
        }
        if (jsonObject.get("background").isJsonNull()) {
            background = null;
        } else {
            if (!jsonObject.get("background").isJsonPrimitive() || !jsonObject.getAsJsonPrimitive("background").isString()) {
                throw new IllegalArgumentException("metadata background must be a string or null");
            }
            background = jsonObject.get("background").getAsString();
        }
        return new GuiMetadata(width, height, offsetX, offsetY, closable, inventory, background, chatOverlay, style);
    }

    private static int requireInt(JsonObject jsonObject, String field) {
        if (!(jsonObject.has(field) && jsonObject.get(field).isJsonPrimitive() && jsonObject.getAsJsonPrimitive(field).isNumber())) {
            throw new IllegalArgumentException("metadata " + field + " must be an integer");
        }
        String text = jsonObject.get(field).getAsString();
        if (!INTEGER_PATTERN.matcher(text).matches()) {
            throw new IllegalArgumentException("metadata " + field + " must be an integer");
        }
        try {
            return Integer.parseInt(text);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("metadata " + field + " must be an integer", e);
        }
    }

    private static boolean requireBoolean(JsonObject jsonObject, String field) {
        if (!(jsonObject.has(field) && jsonObject.get(field).isJsonPrimitive() && jsonObject.getAsJsonPrimitive(field).isBoolean())) {
            throw new IllegalArgumentException("metadata " + field + " must be a boolean");
        }
        return jsonObject.get(field).getAsBoolean();
    }

    private static boolean optionalBoolean(JsonObject jsonObject, String field, boolean fallback) {
        if (!jsonObject.has(field) || jsonObject.get(field).isJsonNull()) {
            return fallback;
        }
        JsonElement value = jsonObject.get(field);
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException("metadata " + field + " must be a boolean");
        }
        return value.getAsBoolean();
    }

    private static String normalizeBackground(String background) {
        for (int i = 0; i < background.length(); ++i) {
            char character = background.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= background.length() || !Character.isLowSurrogate(background.charAt(i + 1))) {
                    throw new IllegalArgumentException("background contains an unpaired high surrogate");
                }
                ++i;
                continue;
            }
            if (!Character.isLowSurrogate(character)) continue;
            throw new IllegalArgumentException("background contains an unpaired low surrogate");
        }
        return Normalizer.normalize(background, Normalizer.Form.NFC);
    }
}
