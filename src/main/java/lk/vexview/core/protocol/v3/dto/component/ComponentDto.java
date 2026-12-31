package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.text.Normalizer;
import java.util.Objects;
import java.util.regex.Pattern;

public interface ComponentDto {
    Pattern KIND_PATTERN = Pattern.compile("^[a-z][a-z0-9_]*$");

    String kind();

    String id();

    default JsonElement data() {
        return new JsonObject();
    }

    static Generic of(String kind, String id, JsonElement data) {
        return new Generic(kind, id, data);
    }

    default ComponentDto withId(String id) {
        return ComponentDto.of(this.kind(), id, this.data());
    }

    static String validateKind(String kind) {
        if (!KIND_PATTERN.matcher(kind = validateIdentifier(kind, "component kind")).matches()) {
            throw new IllegalArgumentException("component kind must be lowercase ASCII identifier");
        }
        return kind;
    }

    static String validateId(String id) {
        if ((id = validateIdentifier(id, "component id")).isBlank()) {
            throw new IllegalArgumentException("component id must not be blank");
        }
        return id;
    }

    private static String validateIdentifier(String identifier, String label) {
        Objects.requireNonNull(identifier, label + " must not be null");
        for (int i = 0; i < identifier.length(); ++i) {
            char character = identifier.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= identifier.length() || !Character.isLowSurrogate(identifier.charAt(i + 1))) {
                    throw new IllegalArgumentException(label + " contains an unpaired high surrogate");
                }
                ++i;
                continue;
            }
            if (!Character.isLowSurrogate(character)) continue;
            throw new IllegalArgumentException(label + " contains an unpaired low surrogate");
        }
        return Normalizer.normalize(identifier, Normalizer.Form.NFC);
    }

    record Generic(String kind, String id, JsonElement payload) implements ComponentDto {
        public Generic {
            kind = ComponentDto.validateKind(kind);
            id = ComponentDto.validateId(id);
            payload = payload == null ? new JsonObject() : payload.deepCopy();
            if (!payload.isJsonObject()) {
                throw new IllegalArgumentException("component payload must be a JSON object");
            }
        }

        @Override
        public JsonElement data() {
            return this.payload.deepCopy();
        }
    }
}
