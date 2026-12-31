package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public record ItemData(String itemId, int count, Map<String, JsonElement> dataComponents,
                       Map<String, JsonElement> persistentData) {
    private static final Pattern ITEM_ID_PATTERN = Pattern.compile("^[a-z0-9_.-]+:[a-z0-9_/.-]+$");

    public ItemData {
        itemId = validateItemId(itemId, "itemId");
        if (count <= 0 || count > 99) {
            throw new IllegalArgumentException("item count must be 1..99");
        }
        dataComponents = copyComponents(dataComponents, "dataComponents");
        persistentData = copyComponents(persistentData, "persistentData");
    }

    @Override
    public Map<String, JsonElement> dataComponents() {
        return copyComponents(this.dataComponents, "dataComponents");
    }

    @Override
    public Map<String, JsonElement> persistentData() {
        return copyComponents(this.persistentData, "persistentData");
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("itemId", this.itemId);
        jsonObject.addProperty("count", this.count);
        jsonObject.add("dataComponents", componentsToJson(this.dataComponents));
        jsonObject.add("persistentData", componentsToJson(this.persistentData));
        return jsonObject;
    }

    public String toCanonicalJson() {
        return InventoryJsonCodec.canonicalize(this.toJson());
    }

    public static ItemData fromCanonicalJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("item JSON must not be blank");
        }
        return ItemData.fromJson(JsonParser.parseString(json));
    }

    public static ItemData fromJson(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("item data must be an object");
        }
        JsonObject jsonObject = element.getAsJsonObject();
        requireFields(jsonObject, "itemId", "count", "dataComponents", "persistentData");
        String itemId = requireString(jsonObject, "itemId");
        JsonElement countElement = jsonObject.get("count");
        if (!(countElement != null && countElement.isJsonPrimitive() && countElement.getAsJsonPrimitive().isNumber()
                && countElement.getAsString().matches("[1-9][0-9]*"))) {
            throw new IllegalArgumentException("item count must be a positive integer");
        }
        return new ItemData(itemId, Integer.parseInt(countElement.getAsString()),
                requireComponentsObject(jsonObject, "dataComponents"),
                requireComponentsObject(jsonObject, "persistentData"));
    }

    public static byte persistentByte(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("persistent BYTE must be a typed object");
        }
        JsonObject jsonObject = element.getAsJsonObject();
        requireFields(jsonObject, "type", "value");
        if (!"byte".equals(requireString(jsonObject, "type"))) {
            throw new IllegalArgumentException("unsupported persistent data type");
        }
        int value = requireInteger(jsonObject.get("value"));
        if (value < -128 || value > 127) {
            throw new IllegalArgumentException("persistent BYTE is out of range");
        }
        return (byte) value;
    }

    private static int requireInteger(JsonElement element) {
        if (!(element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()
                && element.getAsString().matches("-?(0|[1-9][0-9]*)"))) {
            throw new IllegalArgumentException("persistent INTEGER must be an integer");
        }
        try {
            return Integer.parseInt(element.getAsString());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("persistent INTEGER is out of range", e);
        }
    }

    private static void validatePersistentValue(JsonElement element) {
        if (element != null && element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString() || primitive.isBoolean()) {
                return;
            }
            if (primitive.isNumber()) {
                requireInteger(element);
                return;
            }
        }
        persistentByte(element);
    }

    private static String validateItemId(String itemId, String label) {
        if (!ITEM_ID_PATTERN.matcher(itemId = InventoryJsonCodec.normalizeString(itemId)).matches()) {
            throw new IllegalArgumentException(label + " must be a lowercase namespaced ID");
        }
        return itemId;
    }

    private static Map<String, JsonElement> copyComponents(Map<String, JsonElement> components, String label) {
        if (components == null) {
            throw new IllegalArgumentException(label + " must not be null");
        }
        LinkedHashMap<String, JsonElement> componentCopies = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : components.entrySet()) {
            String key;
            if ("persistentData".equals(label)) {
                validatePersistentValue(entry.getValue());
            }
            key = validateItemId(entry.getKey(), label + " key");
            if (componentCopies.put(key, Objects.requireNonNull(entry.getValue(), label + " value").deepCopy()) != null) {
                throw new IllegalArgumentException("duplicate " + label + " key: " + key);
            }
        }
        return Map.copyOf(componentCopies);
    }

    private static JsonObject componentsToJson(Map<String, JsonElement> components) {
        JsonObject jsonObject = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : components.entrySet()) {
            jsonObject.add(entry.getKey(), entry.getValue().deepCopy());
        }
        return jsonObject;
    }

    private static Map<String, JsonElement> requireComponentsObject(JsonObject jsonObject, String field) {
        JsonElement element = jsonObject.get(field);
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException(field + " must be an object");
        }
        LinkedHashMap<String, JsonElement> components = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            components.put(entry.getKey(), entry.getValue());
        }
        return components;
    }

    private static String requireString(JsonObject jsonObject, String field) {
        JsonElement element = jsonObject.get(field);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return element.getAsString();
    }

    private static void requireFields(JsonObject jsonObject, String... fields) {
        for (String field : fields) {
            if (jsonObject.has(field)) continue;
            throw new IllegalArgumentException("missing item field: " + field);
        }
        for (String key : jsonObject.keySet()) {
            boolean known = false;
            for (String field : fields) {
                if (field.equals(key)) {
                    known = true;
                    break;
                }
            }
            if (!known) {
                throw new IllegalArgumentException("unknown item field: " + key);
            }
        }
    }
}
