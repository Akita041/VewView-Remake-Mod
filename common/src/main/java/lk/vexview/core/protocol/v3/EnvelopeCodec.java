package lk.vexview.core.protocol.v3;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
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
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Canonical JSON codec for the V3 {@link Envelope}. The canonical form is part
 * of the wire format (and is hashed for deduplication), so the ordering and
 * number/string normalization rules MUST NOT change.
 */
public final class EnvelopeCodec {
    private static final Pattern IDENTIFIER = Pattern.compile("^[a-z][a-z0-9_]*$");
    private static final Pattern INTEGER = Pattern.compile("0|[1-9][0-9]*");
    private static final Pattern NUMBER = Pattern.compile("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?");
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final Gson GSON = new Gson();
    private static final BigInteger EXP_LIMIT = BigInteger.valueOf(0x100000L);

    private EnvelopeCodec() {
    }

    public static byte[] encode(Envelope envelope) {
        if (envelope == null) {
            throw new IllegalArgumentException("envelope must not be null");
        }
        validateLimits(envelope.protocol());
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
        String json;
        try {
            json = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("JSON is not valid UTF-8", e);
        }
        return decode(json);
    }

    private static Envelope decode(String input) {
        if (input == null || input.isEmpty() || input.charAt(0) == '﻿') {
            throw new IllegalArgumentException("JSON is empty or contains a BOM");
        }
        JsonElement element;
        try {
            JsonReader reader = new JsonReader(new StringReader(input));
            reader.setLenient(false);
            element = GSON.getAdapter(JsonElement.class).read(reader);
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalArgumentException("trailing JSON tokens");
            }
        } catch (RuntimeException | IOException e) {
            throw new IllegalArgumentException("malformed JSON", e);
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("envelope must be a JSON object");
        }
        JsonObject obj = element.getAsJsonObject();
        HashSet<String> keys = new HashSet<>();
        for (String key : obj.keySet()) {
            String normalized = normalize(key);
            if (!keys.add(normalized)) {
                throw new IllegalArgumentException("duplicate NFC-normalized envelope key: " + normalized);
            }
            if ("protocol".equals(normalized) || "type".equals(normalized) || "subType".equals(normalized)
                    || "requestId".equals(normalized) || "data".equals(normalized)) {
                continue;
            }
            deepNormalize(obj.get(key));
        }
        JsonElement protocolEl = require(obj, "protocol");
        if (!protocolEl.isJsonObject()) {
            throw new IllegalArgumentException("protocol must be an object");
        }
        JsonObject protocolObj = protocolEl.getAsJsonObject();
        HashSet<String> protocolKeys = new HashSet<>();
        for (String key : protocolObj.keySet()) {
            if (!protocolKeys.add(normalize(key))) {
                throw new IllegalArgumentException("duplicate NFC-normalized protocol key: " + normalize(key));
            }
            if (!"major".equals(normalize(key)) && !"minor".equals(normalize(key))) {
                throw new IllegalArgumentException("unknown protocol field: " + normalize(key));
            }
        }
        int major = readInt(protocolObj, "major");
        int minor = readInt(protocolObj, "minor");
        ProtocolVersion version = new ProtocolVersion(major, minor);
        validateLimits(version);
        String type = readString(obj, "type");
        String subType = readString(obj, "subType");
        validateIdentifier(type, "type");
        validateIdentifier(subType, "subType");
        String requestId = readString(obj, "requestId");
        UUID uuid;
        try {
            uuid = UUID.fromString(requestId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("requestId must be a UUID", e);
        }
        JsonElement data = deepNormalize(require(obj, "data"));
        return new Envelope(version, type, subType, uuid, data);
    }

    private static JsonElement require(JsonObject obj, String field) {
        if (!obj.has(field)) {
            throw new IllegalArgumentException("missing required field: " + field);
        }
        return obj.get(field);
    }

    private static String readString(JsonObject obj, String field) {
        JsonElement el = require(obj, field);
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(field + " must be a string");
        }
        return normalize(el.getAsString());
    }

    private static int readInt(JsonObject obj, String field) {
        JsonElement el = require(obj, field);
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(field + " must be an integer");
        }
        String text = el.getAsString();
        if (!INTEGER.matcher(text).matches()) {
            throw new IllegalArgumentException(field + " must use shortest decimal integer syntax");
        }
        try {
            BigInteger big = new BigInteger(text);
            if (big.compareTo(BigInteger.valueOf(Integer.MAX_VALUE)) > 0) {
                throw new IllegalArgumentException(field + " is outside int range");
            }
            return big.intValue();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " is not an integer", e);
        }
    }

    private static void validateLimits(ProtocolVersion version) {
        if (version.major() != 3) {
            throw new IllegalArgumentException("unsupported protocol major: " + version.major());
        }
        if (version.minor() < 0) {
            throw new IllegalArgumentException("protocol minor must be non-negative");
        }
    }

    private static String validateIdentifier(String value, String field) {
        if (!IDENTIFIER.matcher(normalize(value)).matches()) {
            throw new IllegalArgumentException(field + " must be lowercase ASCII identifier");
        }
        return normalize(value);
    }

    private static String normalize(String value) {
        if (value == null) {
            throw new IllegalArgumentException("string must not be null");
        }
        validateSurrogates(value);
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }

    private static void validateSurrogates(String value) {
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (Character.isHighSurrogate(character)) {
                if (i + 1 >= value.length() || !Character.isLowSurrogate(value.charAt(i + 1))) {
                    throw new IllegalArgumentException("unpaired high surrogate");
                }
                i++;
                continue;
            }
            if (Character.isLowSurrogate(character)) {
                throw new IllegalArgumentException("unpaired low surrogate");
            }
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
            for (JsonElement child : element.getAsJsonArray()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                writeValue(sb, child);
            }
            sb.append(']');
            return;
        }
        writePrimitive(sb, element.getAsJsonPrimitive());
    }

    private static void writeObject(StringBuilder sb, JsonObject obj) {
        ArrayList<String> keys = new ArrayList<>();
        for (String key : obj.keySet()) {
            String normalized = normalize(key);
            if (keys.contains(normalized)) {
                throw new IllegalArgumentException("duplicate NFC-normalized object key: " + normalized);
            }
            keys.add(normalized);
        }
        keys.sort(EnvelopeCodec::compareStrings);
        sb.append('{');
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            String normalized = keys.get(i);
            writeString(sb, normalized);
            sb.append(':');
            writeValue(sb, obj.get(originalKey(obj, normalized)));
        }
        sb.append('}');
    }

    private static String originalKey(JsonObject obj, String normalized) {
        for (String key : obj.keySet()) {
            if (normalize(key).equals(normalized)) {
                return key;
            }
        }
        throw new IllegalStateException("normalized key disappeared");
    }

    private static int compareStrings(String left, String right) {
        int ia = 0;
        int ib = 0;
        while (ia < left.length() && ib < right.length()) {
            int ca = left.codePointAt(ia);
            int cb = right.codePointAt(ib);
            if (ca != cb) {
                return Integer.compare(ca, cb);
            }
            ia += Character.charCount(ca);
            ib += Character.charCount(cb);
        }
        return Integer.compare(left.length() - ia, right.length() - ib);
    }

    private static void writePrimitive(StringBuilder sb, JsonPrimitive primitive) {
        if (primitive.isString()) {
            writeString(sb, normalize(primitive.getAsString()));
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
        if (!NUMBER.matcher(text).matches()) {
            throw new IllegalArgumentException("invalid JSON number: " + text);
        }
        if (text.length() > 0x100000) {
            throw new IllegalArgumentException("JSON number exceeds canonical length limit");
        }
        int eIdx = Math.max(text.indexOf('e'), text.indexOf('E'));
        if (eIdx >= 0) {
            BigInteger exponent;
            try {
                exponent = new BigInteger(text.substring(eIdx + 1));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("invalid JSON exponent: " + text, e);
            }
            if (exponent.abs().compareTo(EXP_LIMIT) > 0) {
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
        BigDecimal stripped = decimal.stripTrailingZeros();
        int precision = stripped.precision();
        int scale = stripped.scale();
        long plainLen = scale <= 0 ? (long) precision - (long) scale
                : (scale < precision ? (long) precision + 1L : (long) scale + 2L);
        long plainTotal = plainLen + (stripped.signum() < 0 ? 1L : 0L);
        String plain = null;
        if (plainTotal <= 0x100000L) {
            plain = stripped.toPlainString();
        }
        String unscaled = stripped.unscaledValue().abs().toString();
        long sciExp = (long) unscaled.length() - 1L - (long) stripped.scale();
        String scientific = null;
        if (sciExp <= EXP_LIMIT.longValue() && sciExp >= -EXP_LIMIT.longValue()) {
            StringBuilder sb = new StringBuilder(unscaled.length() + 24);
            if (stripped.signum() < 0) {
                sb.append('-');
            }
            sb.append(unscaled.charAt(0));
            if (unscaled.length() > 1) {
                sb.append('.').append(unscaled, 1, unscaled.length());
            }
            sb.append('e').append(sciExp);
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

    private static void writeString(StringBuilder sb, String value) {
        String normalized = normalize(value);
        sb.append('"');
        for (int i = 0; i < normalized.length(); i++) {
            char character = normalized.charAt(i);
            switch (character) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                default -> {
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

    private static JsonElement deepNormalize(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return JsonNull.INSTANCE;
        }
        if (element.isJsonObject()) {
            JsonObject out = new JsonObject();
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                String key = normalize(entry.getKey());
                if (out.has(key)) {
                    throw new IllegalArgumentException("duplicate NFC-normalized object key: " + key);
                }
                out.add(key, deepNormalize(entry.getValue()));
            }
            return out;
        }
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement child : element.getAsJsonArray()) {
                out.add(deepNormalize(child));
            }
            return out;
        }
        JsonPrimitive primitive = element.getAsJsonPrimitive();
        if (primitive.isString()) {
            return new JsonPrimitive(normalize(primitive.getAsString()));
        }
        if (primitive.isNumber()) {
            return new JsonPrimitive(new BigDecimal(canonicalNumber(primitive)));
        }
        if (primitive.isBoolean()) {
            return new JsonPrimitive(primitive.getAsBoolean());
        }
        throw new IllegalArgumentException("unsupported JSON primitive");
    }
}
