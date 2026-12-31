package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public record PlayerProfile(UUID id, String name, Map<String, String> properties) {
    private static final Pattern PROPERTY_KEY_PATTERN = Pattern.compile("^[a-z][a-z0-9_.-]*$");

    public PlayerProfile {
        id = Objects.requireNonNull(id, "profile id");
        name = InventoryJsonCodec.normalizeString(name);
        if (name.isBlank() || name.length() > 16) {
            throw new IllegalArgumentException("profile name must be 1..16 characters");
        }
        if (properties == null) {
            throw new IllegalArgumentException("profile properties must not be null");
        }
        LinkedHashMap<String, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            String key = InventoryJsonCodec.normalizeString(entry.getKey());
            if (!PROPERTY_KEY_PATTERN.matcher(key).matches()) {
                throw new IllegalArgumentException("invalid profile property: " + key);
            }
            normalized.put(key, InventoryJsonCodec.normalizeString(Objects.requireNonNull(entry.getValue(), "profile property value")));
        }
        properties = Map.copyOf(normalized);
    }

    @Override
    public Map<String, String> properties() {
        return Map.copyOf(this.properties);
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", this.id.toString());
        jsonObject.addProperty("name", this.name);
        JsonObject propertiesObject = new JsonObject();
        for (Map.Entry<String, String> entry : this.properties.entrySet()) {
            propertiesObject.addProperty(entry.getKey(), entry.getValue());
        }
        jsonObject.add("properties", propertiesObject);
        return jsonObject;
    }

    public String toCanonicalJson() {
        return InventoryJsonCodec.canonicalize(this.toJson());
    }

    public static PlayerProfile fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("profile JSON must not be blank");
        }
        return PlayerProfile.fromJson(JsonParser.parseString(json));
    }

    public static PlayerProfile fromJson(JsonElement element) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("profile data must be an object");
        }
        JsonObject jsonObject = element.getAsJsonObject();
        String[] requiredFields = new String[]{"id", "name", "properties"};
        for (String field : requiredFields) {
            if (!jsonObject.has(field)) {
                throw new IllegalArgumentException("missing profile field: " + field);
            }
        }
        for (String key : jsonObject.keySet()) {
            boolean known = false;
            for (String field : requiredFields) {
                if (field.equals(key)) {
                    known = true;
                    break;
                }
            }
            if (!known) {
                throw new IllegalArgumentException("unknown profile field: " + key);
            }
        }
        JsonElement idElement = jsonObject.get("id");
        JsonElement nameElement = jsonObject.get("name");
        JsonElement propertiesElement = jsonObject.get("properties");
        if (!(idElement.isJsonPrimitive() && idElement.getAsJsonPrimitive().isString()
                && nameElement.isJsonPrimitive() && nameElement.getAsJsonPrimitive().isString()
                && propertiesElement.isJsonObject())) {
            throw new IllegalArgumentException("invalid profile fields");
        }
        UUID id;
        try {
            id = UUID.fromString(idElement.getAsString());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("profile id must be a UUID", e);
        }
        LinkedHashMap<String, String> properties = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : propertiesElement.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("profile property must be a string");
            }
            properties.put(entry.getKey(), value.getAsString());
        }
        return new PlayerProfile(id, nameElement.getAsString(), properties);
    }
}
