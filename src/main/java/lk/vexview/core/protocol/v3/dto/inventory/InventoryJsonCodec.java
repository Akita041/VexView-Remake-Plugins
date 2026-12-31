package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;

final class InventoryJsonCodec {
    private InventoryJsonCodec() {
    }

    static String canonicalize(JsonObject jsonObject) {
        StringBuilder sb = new StringBuilder(256);
        writeValue(sb, jsonObject);
        return sb.toString();
    }

    private static void writeValue(StringBuilder sb, JsonElement element) {
        if (element == null || element.isJsonNull()) {
            sb.append("null");
            return;
        }
        if (element.isJsonObject()) {
            writeObject(sb, element.getAsJsonObject());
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
        if (primitive.isString()) {
            sb.append(new Gson().toJson(normalizeString(primitive.getAsString())));
            return;
        }
        if (primitive.isBoolean()) {
            sb.append(primitive.getAsBoolean());
            return;
        }
        if (primitive.isNumber()) {
            sb.append(canonicalNumber(primitive.getAsString()));
            return;
        }
        throw new IllegalArgumentException("unsupported inventory JSON primitive");
    }

    private static void writeObject(StringBuilder sb, JsonObject jsonObject) {
        ArrayList<String> keys = new ArrayList<>();
        for (String key : jsonObject.keySet()) {
            key = normalizeString(key);
            if (keys.contains(key)) {
                throw new IllegalArgumentException("duplicate JSON key: " + key);
            }
            keys.add(key);
        }
        keys.sort(InventoryJsonCodec::compareCodePoints);
        sb.append('{');
        for (int i = 0; i < keys.size(); ++i) {
            if (i > 0) {
                sb.append(',');
            }
            String key = keys.get(i);
            sb.append(new Gson().toJson(key)).append(':');
            writeValue(sb, jsonObject.get(findOriginalKey(jsonObject, key)));
        }
        sb.append('}');
    }

    private static String findOriginalKey(JsonObject jsonObject, String normalizedKey) {
        for (String key : jsonObject.keySet()) {
            if (!normalizeString(key).equals(normalizedKey)) continue;
            return key;
        }
        throw new IllegalStateException("JSON key disappeared");
    }

    private static String canonicalNumber(String number) {
        if (number == null || number.length() > 0x100000) {
            throw new IllegalArgumentException("inventory number is invalid");
        }
        try {
            BigDecimal bigDecimal = new BigDecimal(number);
            if (bigDecimal.signum() == 0 && number.startsWith("-")) {
                throw new IllegalArgumentException("negative zero is not canonical");
            }
            return bigDecimal.stripTrailingZeros().toPlainString();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("inventory number is invalid", e);
        }
    }

    static String normalizeString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("inventory string must not be null");
        }
        for (int i = 0; i < value.length(); ++i) {
            char character = value.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    throw new IllegalArgumentException("unpaired high surrogate");
                }
                ++i;
                continue;
            }
            if (!Character.isLowSurrogate(character)) continue;
            throw new IllegalArgumentException("unpaired low surrogate");
        }
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }

    private static int compareCodePoints(String left, String right) {
        int leftIndex = 0;
        int rightIndex = 0;
        while (leftIndex < left.length() && rightIndex < right.length()) {
            int leftCodePoint = left.codePointAt(leftIndex);
            int rightCodePoint = right.codePointAt(rightIndex);
            if (leftCodePoint != rightCodePoint) {
                return Integer.compare(leftCodePoint, rightCodePoint);
            }
            leftIndex += Character.charCount(leftCodePoint);
            rightIndex += Character.charCount(rightCodePoint);
        }
        return Integer.compare(left.length() - leftIndex, right.length() - rightIndex);
    }
}
