package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.text.VexText;

public record TextDto(String id, int x, int y, int width, int height, String text, List<String> lines, String color,
                      double scale, boolean shadow, String align, List<String> hoverLines) implements ComponentDto {
    public TextDto {
        id = ComponentDto.validateId(id);
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("text width/height must be non-negative");
        }
        text = text == null ? "" : text;
        color = color == null ? "" : color;
        align = align == null || align.isBlank() ? "left" : align;
        if (!Double.isFinite(scale) || scale == 0.0) {
            throw new IllegalArgumentException("text scale must be finite and non-zero");
        }
        lines = normalizeLines(lines);
        hoverLines = normalizeLines(hoverLines);
    }

    @Override
    public String kind() {
        return "text";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("x", this.x);
        jsonObject.addProperty("y", this.y);
        jsonObject.addProperty("width", this.width);
        jsonObject.addProperty("height", this.height);
        jsonObject.addProperty("text", this.text);
        jsonObject.add("lines", toArray(this.lines));
        jsonObject.addProperty("color", this.color);
        jsonObject.addProperty("scale", BigDecimal.valueOf(this.scale));
        jsonObject.addProperty("shadow", this.shadow);
        jsonObject.addProperty("align", this.align);
        jsonObject.add("hover", toArray(this.hoverLines));
        return jsonObject;
    }

    public static TextDto from(VexText component) {
        Objects.requireNonNull(component, "component");
        return new TextDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getContent(), component.getLines(), component.getColor(),
                component.getScale(), component.isShadow(), component.getAlign(), component.getHoverLines());
    }

    private static List<String> normalizeLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        ArrayList<String> normalized = new ArrayList<>(lines.size());
        for (String line : lines) {
            normalized.add(line == null ? "" : line);
        }
        return List.copyOf(normalized);
    }

    private static JsonArray toArray(List<String> lines) {
        JsonArray jsonArray = new JsonArray();
        for (String line : lines) {
            jsonArray.add(line);
        }
        return jsonArray;
    }
}
