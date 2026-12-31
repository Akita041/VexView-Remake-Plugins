package lk.vexview.core.protocol.v3;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public final class EnvelopeCodec {
    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile("^[a-z][a-z0-9_]*$");
    private static final Pattern INTEGER_PATTERN = Pattern.compile("0|[1-9][0-9]*");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final Gson GSON = new Gson();
    private static final BigInteger EXPONENT_LIMIT = BigInteger.valueOf(0x100000L);

    private EnvelopeCodec() {
    }

    public static byte[] encode(Envelope envelope) {
        if (envelope == null) {
            throw new IllegalArgumentException("envelope must not be null");
        }
        validateProtocolVersion(envelope.protocol());
        String type = validateIdentifier(envelope.type(), "type");
        String subType = validateIdentifier(envelope.subType(), "subType");
        StringBuilder sb = new StringBuilder(256);
        sb.append('{');
        writeString(sb, "protocol");
        sb.append(':').append('{');
        writeString(sb, "major");
        sb.append(':').append(envelope.protocol().major());
        sb.append(',');
        writeString(sb, "minor");
        sb.append(':').append(envelope.protocol().minor());
        sb.append('}');
        sb.append(',');
        writeString(sb, "type");
        sb.append(':');
        writeString(sb, type);
        sb.append(',');
        writeString(sb, "subType");
        sb.append(':');
        writeString(sb, subType);
        sb.append(',');
        writeString(sb, "requestId");
        sb.append(':');
        writeString(sb, envelope.requestId().toString());
        sb.append(',');
        writeString(sb, "data");
        sb.append(':');
        writeValue(sb, envelope.data());
        sb.append('}');
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public static Envelope decode(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("JSON bytes must not be null");
        }
        try {
            String json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
            return decode(json);
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("JSON is not valid UTF-8", e);
        }
    }

    private static Envelope decode(String json) {
        if (json == null || json.isEmpty() || json.charAt(0) == '﻿') {
            throw new IllegalArgumentException("JSON is empty or contains a BOM");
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
            throw new IllegalArgumentException("malformed JSON", e);
        }
        if (!root.isJsonObject()) {
            throw new IllegalArgumentException("envelope must be a JSON object");
        }
        JsonObject obj = root.getAsJsonObject();
        Set<String> seenKeys = new HashSet<>();
        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            String key = normalizeNfc(entry.getKey());
            if (!seenKeys.add(key)) {
                throw new IllegalArgumentException("duplicate NFC-normalized envelope key: " + key);
            }
            if ("protocol".equals(key) || "type".equals(key) || "subType".equals(key) || "requestId".equals(key) || "data".equals(key)) continue;
            normalizeValue(entry.getValue());
        }
        JsonElement protocolElement = requireField(obj, "protocol");
        if (!protocolElement.isJsonObject()) {
            throw new IllegalArgumentException("protocol must be an object");
        }
        JsonObject protocolObj = protocolElement.getAsJsonObject();
        Set<String> seenProtocolKeys = new HashSet<>();
        for (String key : protocolObj.keySet()) {
            String normalized = normalizeNfc(key);
            if (!seenProtocolKeys.add(normalized)) {
                throw new IllegalArgumentException("duplicate NFC-normalized protocol key: " + normalized);
            }
            if ("major".equals(normalized) || "minor".equals(normalized)) continue;
            throw new IllegalArgumentException("unknown protocol field: " + normalized);
        }
        int major = requireInt(protocolObj, "major");
        int minor = requireInt(protocolObj, "minor");
        ProtocolVersion protocol = new ProtocolVersion(major, minor);
        validateProtocolVersion(protocol);
        String type = requireString(obj, "type");
        String subType = requireString(obj, "subType");
        validateIdentifier(type, "type");
        validateIdentifier(subType, "subType");
        String requestIdString = requireString(obj, "requestId");
        UUID requestId;
        try {
            requestId = UUID.fromString(requestIdString);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("requestId must be a UUID", e);
        }
        JsonElement data = requireField(obj, "data");
        return new Envelope(protocol, type, subType, requestId, normalizeValue(data));
    }

    private static JsonElement requireField(JsonObject jsonObject, String field) {
        if (!jsonObject.has(field)) {
            throw new IllegalArgumentException("missing required field: " + field);
        }
        return jsonObject.get(field);
    }

    private static String requireString(JsonObject jsonObject, String field) {
        JsonElement element = requireField(jsonObject, field);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return normalizeNfc(element.getAsString());
    }

    private static int requireInt(JsonObject jsonObject, String field) {
        JsonElement element = requireField(jsonObject, field);
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(field + " must be an integer");
        }
        String text = element.getAsString();
        if (!INTEGER_PATTERN.matcher(text).matches()) {
            throw new IllegalArgumentException(field + " must use shortest decimal integer syntax");
        }
        try {
            BigInteger value = new BigInteger(text);
            if (value.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0) {
                throw new IllegalArgumentException(field + " is outside int range");
            }
            return value.intValue();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " is not an integer", e);
        }
    }

    private static void validateProtocolVersion(ProtocolVersion version) {
        if (version.major() != 3) {
            throw new IllegalArgumentException("unsupported protocol major: " + version.major());
        }
        if (version.minor() < 0) {
            throw new IllegalArgumentException("protocol minor must be non-negative");
        }
    }

    private static String validateIdentifier(String identifier, String label) {
        if (!IDENTIFIER_PATTERN.matcher(identifier = normalizeNfc(identifier)).matches()) {
            throw new IllegalArgumentException(label + " must be lowercase ASCII identifier");
        }
        return identifier;
    }

    private static String normalizeNfc(String value) {
        if (value == null) {
            throw new IllegalArgumentException("string must not be null");
        }
        validateSurrogates(value);
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }

    private static void validateSurrogates(String text) {
        for (int i = 0; i < text.length(); ++i) {
            char character = text.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= text.length() || !Character.isLowSurrogate(text.charAt(i + 1))) {
                    throw new IllegalArgumentException("unpaired high surrogate");
                }
                ++i;
                continue;
            }
            if (!Character.isLowSurrogate(character)) continue;
            throw new IllegalArgumentException("unpaired low surrogate");
        }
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
        writePrimitive(sb, element.getAsJsonPrimitive());
    }

    private static void writeObject(StringBuilder sb, JsonObject jsonObject) {
        ArrayList<String> keys = new ArrayList<>();
        for (String key : jsonObject.keySet()) {
            String normalized = normalizeNfc(key);
            if (keys.contains(normalized)) {
                throw new IllegalArgumentException("duplicate NFC-normalized object key: " + normalized);
            }
            keys.add(normalized);
        }
        keys.sort(EnvelopeCodec::compareCodePoints);
        sb.append('{');
        for (int i = 0; i < keys.size(); ++i) {
            if (i > 0) {
                sb.append(',');
            }
            String key = keys.get(i);
            writeString(sb, key);
            sb.append(':');
            String originalKey = findOriginalKey(jsonObject, key);
            writeValue(sb, jsonObject.get(originalKey));
        }
        sb.append('}');
    }

    private static String findOriginalKey(JsonObject jsonObject, String normalizedKey) {
        for (String key : jsonObject.keySet()) {
            if (!normalizeNfc(key).equals(normalizedKey)) continue;
            return key;
        }
        throw new IllegalStateException("normalized key disappeared");
    }

    private static int compareCodePoints(String left, String right) {
        int ai = 0;
        int bi = 0;
        while (ai < left.length() && bi < right.length()) {
            int ca = left.codePointAt(ai);
            int cb = right.codePointAt(bi);
            if (ca != cb) {
                return Integer.compare(ca, cb);
            }
            ai += Character.charCount(ca);
            bi += Character.charCount(cb);
        }
        return Integer.compare(left.length() - ai, right.length() - bi);
    }

    private static void writePrimitive(StringBuilder sb, JsonPrimitive primitive) {
        if (primitive.isString()) {
            writeString(sb, normalizeNfc(primitive.getAsString()));
            return;
        }
        if (primitive.isBoolean()) {
            sb.append(primitive.getAsBoolean());
            return;
        }
        if (primitive.isNumber()) {
            sb.append(canonicalNumber(primitive));
            return;
        }
        throw new IllegalArgumentException("unsupported JSON primitive");
    }

    private static String canonicalNumber(JsonPrimitive primitive) {
        Number number = primitive.getAsNumber();
        if (number instanceof Double || number instanceof Float) {
            throw new IllegalArgumentException("binary floating-point JSON values are not allowed");
        }
        String text = primitive.getAsString();
        if (!NUMBER_PATTERN.matcher(text).matches()) {
            throw new IllegalArgumentException("invalid JSON number: " + text);
        }
        if (text.length() > 0x100000) {
            throw new IllegalArgumentException("JSON number exceeds canonical length limit");
        }
        int expIndex = Math.max(text.indexOf('e'), text.indexOf('E'));
        if (expIndex >= 0) {
            BigInteger exponent;
            try {
                exponent = new BigInteger(text.substring(expIndex + 1));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("invalid JSON exponent: " + text, e);
            }
            if (exponent.abs().compareTo(EXPONENT_LIMIT) > 0) {
                throw new IllegalArgumentException("JSON exponent exceeds canonical expansion limit");
            }
        }
        BigDecimal decimal;
        try {
            decimal = new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("invalid JSON number: " + text, e);
        }
        if (text.startsWith("-") && decimal.signum() == 0) {
            throw new IllegalArgumentException("-0 is not canonical");
        }
        decimal = decimal.stripTrailingZeros();
        int precision = decimal.precision();
        int scale = decimal.scale();
        long plainLength = scale <= 0 ? (long) precision - (long) scale : (scale < precision ? (long) precision + 1L : (long) scale + 2L);
        long signedPlainLength = plainLength + (decimal.signum() < 0 ? 1L : 0L);
        String plain = null;
        if (signedPlainLength <= 0x100000L) {
            plain = decimal.toPlainString();
        }
        String digits = decimal.unscaledValue().abs().toString();
        long exponentValue = (long) digits.length() - 1L - (long) decimal.scale();
        String scientific;
        if (exponentValue > EXPONENT_LIMIT.longValue() || exponentValue < -EXPONENT_LIMIT.longValue()) {
            scientific = null;
        } else {
            StringBuilder sb = new StringBuilder(digits.length() + 24);
            if (decimal.signum() < 0) {
                sb.append('-');
            }
            sb.append(digits.charAt(0));
            if (digits.length() > 1) {
                sb.append('.').append(digits, 1, digits.length());
            }
            sb.append('e').append(exponentValue);
            scientific = sb.toString();
        }
        if (scientific != null && scientific.length() > 0x100000) {
            scientific = null;
        }
        if (plain == null && scientific == null) {
            throw new IllegalArgumentException("canonical JSON number expansion is too large");
        }
        if (plain == null) {
            return scientific;
        }
        if (scientific == null || plain.length() <= scientific.length()) {
            return plain;
        }
        return scientific;
    }

    private static void writeString(StringBuilder sb, String text) {
        text = normalizeNfc(text);
        sb.append('"');
        for (int i = 0; i < text.length(); ++i) {
            char character = text.charAt(i);
            switch (character) {
                case '"': {
                    sb.append("\\\"");
                    break;
                }
                case '\\': {
                    sb.append("\\\\");
                    break;
                }
                default: {
                    if (character < 0x20) {
                        sb.append("\\u00");
                        sb.append(HEX[character >>> 4 & 0xF]);
                        sb.append(HEX[character & 0xF]);
                    } else {
                        sb.append(character);
                    }
                }
            }
        }
        sb.append('"');
    }

    private static JsonElement normalizeValue(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return JsonNull.INSTANCE;
        }
        if (element.isJsonObject()) {
            JsonObject jsonObject = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                String key = normalizeNfc(entry.getKey());
                if (jsonObject.has(key)) {
                    throw new IllegalArgumentException("duplicate NFC-normalized object key: " + key);
                }
                jsonObject.add(key, normalizeValue(entry.getValue()));
            }
            return jsonObject;
        }
        if (element.isJsonArray()) {
            JsonArray jsonArray = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                jsonArray.add(normalizeValue(item));
            }
            return jsonArray;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isString()) {
            return new JsonPrimitive(normalizeNfc(primitive.getAsString()));
        }
        if (primitive.isNumber()) {
            String canonical = canonicalNumber(primitive);
            return new JsonPrimitive(new BigDecimal(canonical));
        }
        if (primitive.isBoolean()) {
            return new JsonPrimitive(primitive.getAsBoolean());
        }
        throw new IllegalArgumentException("unsupported JSON primitive");
    }
}
