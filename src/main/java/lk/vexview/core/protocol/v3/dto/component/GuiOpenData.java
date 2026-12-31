package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record GuiOpenData(UUID viewInstanceId, GuiMetadata metadata, List<ComponentDto> components) {
    private static final Gson GSON = new Gson();
    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");

    public GuiOpenData {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        metadata = Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(components, "components");
        ArrayList<ComponentDto> normalized = new ArrayList<>(components.size());
        HashSet<String> ids = new HashSet<>();
        for (ComponentDto component : components) {
            if (component == null) {
                throw new IllegalArgumentException("components must not contain null");
            }
            String id = ComponentDto.validateId(ComponentDto.of(component.kind(), component.id(), component.data()).id());
            if (!ids.add(id)) {
                throw new IllegalArgumentException("duplicate component id: " + id);
            }
            normalized.add(ComponentDto.of(component.kind(), component.id(), component.data()));
        }
        components = List.copyOf(normalized);
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("viewInstanceId", this.viewInstanceId.toString());
        jsonObject.add("metadata", this.metadata.toJson());
        JsonArray jsonArray = new JsonArray();
        for (ComponentDto component : this.components) {
            JsonObject componentObject = new JsonObject();
            componentObject.addProperty("kind", ComponentDto.validateKind(component.kind()));
            componentObject.addProperty("id", ComponentDto.validateId(component.id()));
            JsonElement data = component.data();
            if (data == null) {
                data = new JsonObject();
            }
            if (!data.isJsonObject()) {
                throw new IllegalArgumentException("component payload must be a JSON object");
            }
            componentObject.add("data", data.deepCopy());
            jsonArray.add(componentObject);
        }
        jsonObject.add("components", jsonArray);
        return jsonObject.deepCopy().getAsJsonObject();
    }

    public String toCanonicalJson() {
        JsonObject jsonObject = this.toJson();
        validateJson(jsonObject);
        StringBuilder sb = new StringBuilder(256);
        writeValue(sb, jsonObject);
        return sb.toString();
    }

    public static GuiOpenData fromJson(String json) {
        if (json == null || json.isEmpty() || json.charAt(0) == '﻿') {
            throw new IllegalArgumentException("GUI JSON is empty or contains a BOM");
        }
        JsonElement root;
        try {
            JsonReader reader = new JsonReader(new StringReader(json));
            reader.setLenient(false);
            root = GSON.getAdapter(JsonElement.class).read(reader);
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("trailing JSON tokens");
            }
        } catch (IOException | IllegalStateException | JsonParseException e) {
            throw new IllegalArgumentException("malformed GUI JSON; legacy delimiter payloads are not accepted", e);
        }
        validateJson(root);
        return fromJsonElement(root);
    }

    private static GuiOpenData fromJsonElement(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("GUI open data must be a JSON object; legacy delimiter payloads are not accepted");
        }
        validateJson(element);
        JsonObject jsonObject = element.getAsJsonObject();
        UUID viewInstanceId;
        try {
            viewInstanceId = UUID.fromString(requireString(jsonObject, "viewInstanceId"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("viewInstanceId must be a UUID", e);
        }
        JsonElement metadata = requireField(jsonObject, "metadata");
        JsonElement components = requireField(jsonObject, "components");
        if (!components.isJsonArray()) {
            throw new IllegalArgumentException("components must be a JSON array");
        }
        ArrayList<ComponentDto> componentList = new ArrayList<>();
        for (JsonElement component : components.getAsJsonArray()) {
            if (!component.isJsonObject()) {
                throw new IllegalArgumentException("component must be a JSON object");
            }
            JsonObject componentObject = component.getAsJsonObject();
            String kind = requireString(componentObject, "kind");
            String id = requireString(componentObject, "id");
            JsonElement data = componentObject.has("data") ? componentObject.get("data") : new JsonObject();
            componentList.add(ComponentDto.of(kind, id, data));
        }
        return new GuiOpenData(viewInstanceId, GuiMetadata.fromJson(metadata), componentList);
    }

    private static JsonElement requireField(JsonObject jsonObject, String field) {
        if (!jsonObject.has(field)) {
            throw new IllegalArgumentException("missing GUI field: " + field);
        }
        return jsonObject.get(field);
    }

    private static String requireString(JsonObject jsonObject, String field) {
        JsonElement element = requireField(jsonObject, field);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return element.getAsString();
    }

    private static void validateJson(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonObject()) {
            HashSet<String> seen = new HashSet<>();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                String key = validateSurrogates(entry.getKey(), "JSON object key");
                if (!seen.add(Normalizer.normalize(key, Normalizer.Form.NFC))) {
                    throw new IllegalArgumentException("duplicate NFC-normalized JSON key: " + key);
                }
                validateJson(entry.getValue());
            }
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                validateJson(item);
            }
            return;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isString()) {
            validateSurrogates(primitive.getAsString(), "JSON string");
            return;
        }
        if (primitive.isNumber()) {
            String text = primitive.getAsString();
            if (!NUMBER_PATTERN.matcher(text).matches()) {
                throw new IllegalArgumentException("JSON number must be finite and valid: " + text);
            }
            try {
                new BigDecimal(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("JSON number must be finite: " + text, e);
            }
        }
    }

    private static String validateSurrogates(String text, String label) {
        if (text == null) {
            throw new IllegalArgumentException(label + " must not be null");
        }
        for (int i = 0; i < text.length(); ++i) {
            char character = text.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= text.length() || !Character.isLowSurrogate(text.charAt(i + 1))) {
                    throw new IllegalArgumentException(label + " contains an unpaired high surrogate");
                }
                ++i;
                continue;
            }
            if (!Character.isLowSurrogate(character)) continue;
            throw new IllegalArgumentException(label + " contains an unpaired low surrogate");
        }
        return text;
    }

    private static void writeValue(StringBuilder sb, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            sb.append("null");
            return;
        }
        if (element.isJsonObject()) {
            ArrayList<String> keys = new ArrayList<>(element.getAsJsonObject().keySet());
            keys.sort(GuiOpenData::compareCodePoints);
            sb.append('{');
            for (int i = 0; i < keys.size(); ++i) {
                if (i > 0) {
                    sb.append(',');
                }
                writeString(sb, keys.get(i));
                sb.append(':');
                writeValue(sb, element.getAsJsonObject().get(keys.get(i)));
            }
            sb.append('}');
            return;
        }
        if (element.isJsonArray()) {
            sb.append('[');
            boolean first = true;
            for (JsonElement item : element.getAsJsonArray()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                writeValue(sb, item);
            }
            sb.append(']');
            return;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isBoolean()) {
            sb.append(primitive.getAsBoolean());
            return;
        }
        if (primitive.isNumber()) {
            sb.append(primitive.getAsString());
            return;
        }
        writeString(sb, primitive.getAsString());
    }

    private static int compareCodePoints(String left, String right) {
        int leftLength = left.length();
        int rightLength = right.length();
        for (int i = 0; i < leftLength && i < rightLength; i += Character.charCount(left.codePointAt(i))) {
            int leftCodePoint = left.codePointAt(i);
            int rightCodePoint = right.codePointAt(i);
            if (leftCodePoint != rightCodePoint) {
                return Integer.compare(leftCodePoint, rightCodePoint);
            }
        }
        return Integer.compare(leftLength, rightLength);
    }

    private static void writeString(StringBuilder sb, String text) {
        sb.append('"');
        for (int i = 0; i < text.length(); ++i) {
            char character = text.charAt(i);
            switch (character) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: {
                    if (character < ' ') {
                        sb.append("\\u");
                        sb.append(String.format("%04x", (int) character));
                    } else {
                        sb.append(character);
                    }
                }
            }
        }
        sb.append('"');
    }
}
