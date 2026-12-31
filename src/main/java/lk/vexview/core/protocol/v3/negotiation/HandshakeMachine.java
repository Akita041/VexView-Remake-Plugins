package lk.vexview.core.protocol.v3.negotiation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lk.vexview.core.protocol.v3.DecodeResult;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolVersion;

public final class HandshakeMachine {
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10L);
    private final Map<Integer, Integer> supportedMajors;
    private final Set<Capability> capabilities;
    private final Duration timeout;
    private final Clock clock;
    private HandshakeState state = HandshakeState.INITIAL;
    private Instant helloSentAt;
    private int agreedMajor = -1;
    private int agreedMinor = -1;
    private Set<Capability> agreedCapabilities = Set.of();
    private Envelope lastHello;
    private Envelope lastResponse;
    private ProtocolError lastError;

    public HandshakeMachine() {
        this(Map.of(3, 0), EnumSet.allOf(Capability.class), DEFAULT_TIMEOUT, Clock.systemUTC());
    }

    public HandshakeMachine(Clock clock) {
        this(Map.of(3, 0), EnumSet.allOf(Capability.class), DEFAULT_TIMEOUT, clock);
    }

    private HandshakeMachine(Map<Integer, Integer> supportedMajors, Set<Capability> capabilities, Duration timeout, Clock clock) {
        Objects.requireNonNull(supportedMajors, "supportedMajors");
        if (supportedMajors.isEmpty()) {
            throw new IllegalArgumentException("supportedMajors must not be empty");
        }
        LinkedHashMap<Integer, Integer> majors = new LinkedHashMap<>();
        supportedMajors.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            Integer major = Objects.requireNonNull(entry.getKey(), "major");
            Integer minor = Objects.requireNonNull(entry.getValue(), "minor");
            if (major < 0 || minor < 0) {
                throw new IllegalArgumentException("version must be non-negative");
            }
            majors.put(major, minor);
        });
        this.supportedMajors = Collections.unmodifiableMap(majors);
        Objects.requireNonNull(capabilities, "capabilities");
        EnumSet<Capability> caps = EnumSet.noneOf(Capability.class);
        for (Capability capability : capabilities) {
            caps.add(Objects.requireNonNull(capability, "capability"));
        }
        this.capabilities = Set.copyOf(caps);
        Objects.requireNonNull(timeout, "timeout");
        if (timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("timeout must be positive");
        }
        this.timeout = timeout;
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public final synchronized Envelope createHello() {
        if (this.state == HandshakeState.CLOSED || this.state == HandshakeState.REJECTED || this.state == HandshakeState.ESTABLISHED) {
            return null;
        }
        if (this.lastHello != null) {
            return this.lastHello;
        }
        this.helloSentAt = this.clock.instant();
        this.state = HandshakeState.HELLO_SENT;
        JsonObject data = new JsonObject();
        if (this.supportedMajors.size() == 1) {
            Map.Entry<Integer, Integer> entry = this.supportedMajors.entrySet().iterator().next();
            data.addProperty("major", entry.getKey());
            data.addProperty("minor", entry.getValue());
        } else {
            JsonArray versions = new JsonArray();
            for (Map.Entry<Integer, Integer> entry : this.supportedMajors.entrySet()) {
                JsonObject version = new JsonObject();
                version.addProperty("major", entry.getKey());
                version.addProperty("minor", entry.getValue());
                versions.add(version);
            }
            data.add("majors", versions);
        }
        data.add("capabilities", writeCapabilities(this.capabilities));
        this.lastHello = createEnvelope("hello", data);
        return this.lastHello;
    }

    public final synchronized Envelope handleMessage(Envelope envelope) {
        if (envelope == null || this.state == HandshakeState.CLOSED || this.state == HandshakeState.REJECTED) {
            return null;
        }
        if (!isHandshakeEnvelope(envelope)) {
            if (this.state != HandshakeState.ESTABLISHED) {
                this.lastError = ProtocolError.PROTOCOL_ERROR;
                this.lastResponse = this.createReject(ProtocolError.PROTOCOL_ERROR);
                return this.lastResponse;
            }
            return null;
        }
        try {
            Envelope response = switch (envelope.subType()) {
                case "hello" -> {
                    HelloData data = parseHelloData(envelope.data());
                    Set<Integer> commonMajors = new HashSet<>();
                    for (Integer major : this.supportedMajors.keySet()) {
                        if (!data.majors().containsKey(major)) continue;
                        commonMajors.add(major);
                    }
                    if (commonMajors.isEmpty()) {
                        throw new HandshakeInputException(ProtocolError.VERSION_MISMATCH);
                    }
                    int major = commonMajors.stream().max(Integer::compareTo).orElseThrow();
                    int minor = Math.min(this.supportedMajors.get(major), data.majorOf(major));
                    this.agreedMajor = major;
                    this.agreedMinor = minor;
                    this.agreedCapabilities = intersectCapabilities(this.capabilities, data.capabilities());
                    this.state = HandshakeState.ESTABLISHED;
                    JsonObject acceptData = new JsonObject();
                    acceptData.addProperty("major", this.agreedMajor);
                    acceptData.addProperty("minor", this.agreedMinor);
                    acceptData.add("capabilities", writeCapabilities(this.agreedCapabilities));
                    this.lastResponse = createEnvelope("accept", acceptData);
                    yield this.lastResponse;
                }
                case "accept" -> {
                    HelloData data = parseHelloData(envelope.data());
                    if (this.state == HandshakeState.ESTABLISHED) {
                        if (data.majors().size() != 1) {
                            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
                        }
                        int major = data.maxMajor();
                        int minor = data.majorOf(major);
                        if (major != this.agreedMajor) {
                            throw new HandshakeInputException(ProtocolError.VERSION_MISMATCH);
                        }
                        if (minor != this.agreedMinor || !data.capabilities().equals(this.agreedCapabilities)) {
                            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
                        }
                        yield null;
                    }
                    if (this.state != HandshakeState.HELLO_SENT) {
                        throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
                    }
                    int major = data.maxMajor();
                    Integer supportedMinor = this.supportedMajors.get(major);
                    if (supportedMinor == null || data.majorOf(major) > supportedMinor) {
                        throw new HandshakeInputException(ProtocolError.VERSION_MISMATCH);
                    }
                    this.agreedMajor = major;
                    this.agreedMinor = data.majorOf(major);
                    this.agreedCapabilities = intersectCapabilities(this.capabilities, data.capabilities());
                    this.state = HandshakeState.ESTABLISHED;
                    yield null;
                }
                case "reject" -> this.handleReject(envelope);
                default -> null;
            };
            if (response != null && "reject".equals(response.subType())) {
                this.lastError = response.data() == null || !response.data().isJsonObject()
                        ? ProtocolError.PROTOCOL_ERROR
                        : parseError(response.data().getAsJsonObject());
            } else if (!"reject".equals(envelope.subType()) && (response == null || "accept".equals(response.subType()))) {
                this.lastError = null;
            }
            return response;
        } catch (HandshakeInputException e) {
            this.state = HandshakeState.REJECTED;
            this.lastError = e.error();
            this.lastResponse = this.createReject(e.error());
            return this.lastResponse;
        }
    }

    public final synchronized Envelope handleTimeout(Instant now) {
        Objects.requireNonNull(now, "now");
        if (this.state == HandshakeState.HELLO_SENT && this.helloSentAt != null
                && !now.isBefore(this.helloSentAt)
                && Duration.between(this.helloSentAt, now).compareTo(this.timeout) >= 0) {
            this.state = HandshakeState.REJECTED;
            this.lastError = ProtocolError.PROTOCOL_ERROR;
            this.lastResponse = createRejectEnvelope(ProtocolError.PROTOCOL_ERROR, "TIMEOUT");
            return this.lastResponse;
        }
        return null;
    }

    public final synchronized void abort() {
        this.state = HandshakeState.CLOSED;
    }

    public final synchronized HandshakeState state() {
        return this.state;
    }

    public final synchronized boolean acceptsMessage(Envelope envelope) {
        if (envelope == null) {
            return false;
        }
        if (this.state == HandshakeState.CLOSED || this.state == HandshakeState.REJECTED) {
            return false;
        }
        if (isHandshakeEnvelope(envelope)) {
            return true;
        }
        return this.state == HandshakeState.ESTABLISHED;
    }

    public final synchronized DecodeResult classify(Envelope envelope) {
        if (this.acceptsMessage(envelope)) {
            return new DecodeResult.Success(envelope);
        }
        return new DecodeResult.Error(ProtocolError.PROTOCOL_ERROR);
    }

    public final synchronized Optional<ProtocolError> lastError() {
        return Optional.ofNullable(this.lastError);
    }

    private Envelope handleReject(Envelope envelope) throws HandshakeInputException {
        if (this.state != HandshakeState.HELLO_SENT && this.state != HandshakeState.INITIAL) {
            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
        }
        JsonObject data = requireObject(envelope.data());
        String errorName = findFirstString(data, "error", "reason");
        if (errorName != null) {
            try {
                ProtocolError.valueOf(errorName.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        this.state = HandshakeState.REJECTED;
        this.lastError = parseError(data);
        return null;
    }

    private Envelope createReject(ProtocolError error) {
        return createRejectEnvelope(error, error.name());
    }

    private static Envelope createRejectEnvelope(ProtocolError error, String reason) {
        JsonObject data = new JsonObject();
        data.addProperty("error", error.name());
        data.addProperty("reason", reason);
        return createEnvelope("reject", data);
    }

    private static Envelope createEnvelope(String subType, JsonObject data) {
        return new Envelope(ProtocolVersion.CURRENT, "protocol", subType, UUID.randomUUID(), data);
    }

    private static boolean isHandshakeEnvelope(Envelope envelope) {
        return "protocol".equals(envelope.type())
                && ("hello".equals(envelope.subType()) || "accept".equals(envelope.subType()) || "reject".equals(envelope.subType()));
    }

    private static HelloData parseHelloData(JsonElement element) throws HandshakeInputException {
        JsonObject obj = requireObject(element);
        LinkedHashMap<Integer, Integer> majors = new LinkedHashMap<>();
        JsonElement majorsElement = obj.get("majors");
        if (majorsElement != null) {
            if (!majorsElement.isJsonArray()) {
                throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
            }
            for (JsonElement versionElement : majorsElement.getAsJsonArray()) {
                if (!versionElement.isJsonObject()) {
                    throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
                }
                JsonObject versionObj = versionElement.getAsJsonObject();
                majors.put(requireInt(versionObj, "major"), requireInt(versionObj, "minor"));
            }
        } else {
            majors.put(requireInt(obj, "major"), requireInt(obj, "minor"));
        }
        if (majors.isEmpty()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        EnumSet<Capability> capabilities = EnumSet.noneOf(Capability.class);
        JsonElement capabilitiesElement = obj.get("capabilities");
        if (capabilitiesElement == null || !capabilitiesElement.isJsonArray()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        for (JsonElement capabilityElement : capabilitiesElement.getAsJsonArray()) {
            if (!capabilityElement.isJsonPrimitive() || !capabilityElement.getAsJsonPrimitive().isString()) {
                throw new HandshakeInputException(ProtocolError.INVALID_CAPABILITY);
            }
            String name = capabilityElement.getAsString().trim().toUpperCase(Locale.ROOT);
            try {
                capabilities.add(Capability.valueOf(name));
            } catch (IllegalArgumentException e) {
                throw new HandshakeInputException(ProtocolError.INVALID_CAPABILITY);
            }
        }
        return new HelloData(majors, capabilities);
    }

    private static JsonObject requireObject(JsonElement element) throws HandshakeInputException {
        if (element == null || !element.isJsonObject()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        return element.getAsJsonObject();
    }

    private static int requireInt(JsonObject jsonObject, String field) throws HandshakeInputException {
        JsonElement element = jsonObject.get(field);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        try {
            int value = element.getAsInt();
            if (value < 0) {
                throw new NumberFormatException(field);
            }
            return value;
        } catch (RuntimeException e) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
    }

    private static String findFirstString(JsonObject jsonObject, String... keys) {
        for (int i = 0; i < keys.length; ++i) {
            JsonElement element = jsonObject.get(keys[i]);
            if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) continue;
            return element.getAsString();
        }
        return null;
    }

    private static ProtocolError parseError(JsonObject jsonObject) {
        String errorName = findFirstString(jsonObject, "error", "reason");
        if (errorName == null) {
            return ProtocolError.PROTOCOL_ERROR;
        }
        try {
            return ProtocolError.valueOf(errorName.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return ProtocolError.PROTOCOL_ERROR;
        }
    }

    private static JsonArray writeCapabilities(Set<Capability> set) {
        JsonArray jsonArray = new JsonArray();
        for (Capability capability : Capability.values()) {
            if (!set.contains(capability)) continue;
            jsonArray.add(new JsonPrimitive(capability.name()));
        }
        return jsonArray;
    }

    private static Set<Capability> intersectCapabilities(Set<Capability> local, Set<Capability> remote) {
        EnumSet<Capability> result = EnumSet.noneOf(Capability.class);
        result.addAll(local);
        result.retainAll(remote);
        return Set.copyOf(result);
    }

    private static final class HandshakeInputException extends Exception {
        private final ProtocolError error;

        private HandshakeInputException(ProtocolError error) {
            this.error = error;
        }

        private ProtocolError error() {
            return this.error;
        }
    }

    private record HelloData(Map<Integer, Integer> majors, Set<Capability> capabilities) {
        private int maxMajor() {
            return this.majors.keySet().stream().max(Integer::compareTo).orElseThrow();
        }

        private int majorOf(int major) {
            return this.majors.getOrDefault(major, -1);
        }
    }
}
