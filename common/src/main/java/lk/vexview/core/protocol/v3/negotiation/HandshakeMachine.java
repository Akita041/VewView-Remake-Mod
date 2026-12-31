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
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.FrameResult;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolVersion;

/**
 * Client-side V3 protocol negotiation state machine (hello/accept/reject).
 */
public final class HandshakeMachine {
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10L);

    private final Map<Integer, Integer> supportedMajors;
    private final Set<Capability> capabilities;
    private final Duration timeout;
    private final Clock clock;
    private HandshakeState state = HandshakeState.IDLE;
    private Instant helloSentAt;
    private int negotiatedMajor = -1;
    private int negotiatedMinor = -1;
    private Set<Capability> negotiatedCapabilities = Set.of();
    private Envelope hello;
    private Envelope reply;
    private ProtocolError error;

    public HandshakeMachine() {
        this(Map.of(3, 0), EnumSet.allOf(Capability.class), DEFAULT_TIMEOUT, Clock.systemUTC());
    }

    public HandshakeMachine(Clock clock) {
        this(Map.of(3, 0), EnumSet.allOf(Capability.class), DEFAULT_TIMEOUT, clock);
    }

    private HandshakeMachine(Map<Integer, Integer> supportedMajors, Set<Capability> capabilities,
                             Duration timeout, Clock clock) {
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

    public synchronized Envelope hello() {
        if (this.state == HandshakeState.CLOSED || this.state == HandshakeState.REJECTED
                || this.state == HandshakeState.ESTABLISHED) {
            return null;
        }
        if (this.hello != null) {
            return this.hello;
        }
        this.helloSentAt = this.clock.instant();
        this.state = HandshakeState.HELLO_SENT;
        JsonObject body = new JsonObject();
        if (this.supportedMajors.size() == 1) {
            Map.Entry<Integer, Integer> entry = this.supportedMajors.entrySet().iterator().next();
            body.addProperty("major", entry.getKey());
            body.addProperty("minor", entry.getValue());
        } else {
            JsonArray majors = new JsonArray();
            for (Map.Entry<Integer, Integer> entry : this.supportedMajors.entrySet()) {
                JsonObject payload = new JsonObject();
                payload.addProperty("major", entry.getKey());
                payload.addProperty("minor", entry.getValue());
                majors.add(payload);
            }
            body.add("majors", majors);
        }
        body.add("capabilities", capabilityArray(this.capabilities));
        this.hello = envelope("hello", body);
        return this.hello;
    }

    public synchronized Envelope accept(Envelope envelope) {
        if (envelope == null || this.state == HandshakeState.CLOSED || this.state == HandshakeState.REJECTED) {
            return null;
        }
        if (!isHandshake(envelope)) {
            if (this.state != HandshakeState.ESTABLISHED) {
                this.error = ProtocolError.PROTOCOL_ERROR;
                this.reply = reject(ProtocolError.PROTOCOL_ERROR);
                return this.reply;
            }
            return null;
        }
        try {
            Envelope response;
            switch (envelope.subType()) {
                case "hello" -> {
                    VersionInfo info = parseVersionInfo(envelope.data());
                    Set<Integer> common = new java.util.HashSet<>();
                    for (Integer major : this.supportedMajors.keySet()) {
                        if (info.majors().containsKey(major)) {
                            common.add(major);
                        }
                    }
                    if (common.isEmpty()) {
                        throw new HandshakeInputException(ProtocolError.VERSION_MISMATCH);
                    }
                    int major = common.stream().max(Integer::compareTo).orElseThrow();
                    int minor = Math.min(this.supportedMajors.get(major), info.minor(major));
                    this.negotiatedMajor = major;
                    this.negotiatedMinor = minor;
                    this.negotiatedCapabilities = intersect(this.capabilities, info.capabilities());
                    this.state = HandshakeState.ESTABLISHED;
                    JsonObject body = new JsonObject();
                    body.addProperty("major", this.negotiatedMajor);
                    body.addProperty("minor", this.negotiatedMinor);
                    body.add("capabilities", capabilityArray(this.negotiatedCapabilities));
                    response = this.reply = envelope("accept", body);
                }
                case "accept" -> {
                    VersionInfo info = parseVersionInfo(envelope.data());
                    if (this.state == HandshakeState.ESTABLISHED) {
                        if (info.majors().size() != 1) {
                            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
                        }
                        int major = info.maxMajor();
                        int minor = info.minor(major);
                        if (major != this.negotiatedMajor) {
                            throw new HandshakeInputException(ProtocolError.VERSION_MISMATCH);
                        }
                        if (minor != this.negotiatedMinor || !info.capabilities().equals(this.negotiatedCapabilities)) {
                            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
                        }
                        response = null;
                    } else {
                        if (this.state != HandshakeState.HELLO_SENT) {
                            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
                        }
                        int major = info.maxMajor();
                        Integer maxMinor = this.supportedMajors.get(major);
                        if (maxMinor == null || info.minor(major) > maxMinor) {
                            throw new HandshakeInputException(ProtocolError.VERSION_MISMATCH);
                        }
                        this.negotiatedMajor = major;
                        this.negotiatedMinor = info.minor(major);
                        this.negotiatedCapabilities = intersect(this.capabilities, info.capabilities());
                        this.state = HandshakeState.ESTABLISHED;
                        response = null;
                    }
                }
                case "reject" -> response = handleReject(envelope);
                default -> response = null;
            }
            if (response != null && "reject".equals(response.subType())) {
                this.error = response.data() == null || !response.data().isJsonObject()
                        ? ProtocolError.PROTOCOL_ERROR
                        : parseError(response.data().getAsJsonObject());
            } else if (!"reject".equals(envelope.subType())
                    && (response == null || "accept".equals(response.subType()))) {
                this.error = null;
            }
            return response;
        } catch (HandshakeInputException e) {
            this.state = HandshakeState.REJECTED;
            this.error = e.error();
            this.reply = reject(e.error());
            return this.reply;
        }
    }

    public synchronized Envelope tick(Instant now) {
        Objects.requireNonNull(now, "now");
        if (this.state == HandshakeState.HELLO_SENT && this.helloSentAt != null
                && !now.isBefore(this.helloSentAt)
                && Duration.between(this.helloSentAt, now).compareTo(this.timeout) >= 0) {
            this.state = HandshakeState.REJECTED;
            this.error = ProtocolError.PROTOCOL_ERROR;
            this.reply = reject(ProtocolError.PROTOCOL_ERROR, "TIMEOUT");
            return this.reply;
        }
        return null;
    }

    public synchronized void close() {
        this.state = HandshakeState.CLOSED;
    }

    public synchronized HandshakeState state() {
        return this.state;
    }

    public synchronized boolean shouldRoute(Envelope envelope) {
        if (envelope == null) {
            return false;
        }
        if (this.state == HandshakeState.CLOSED || this.state == HandshakeState.REJECTED) {
            return false;
        }
        if (isHandshake(envelope)) {
            return true;
        }
        return this.state == HandshakeState.ESTABLISHED;
    }

    public synchronized FrameResult route(Envelope envelope) {
        if (this.shouldRoute(envelope)) {
            return new FrameResult.Message(envelope);
        }
        return new FrameResult.Error(ProtocolError.PROTOCOL_ERROR);
    }

    public synchronized Optional<ProtocolError> error() {
        return Optional.ofNullable(this.error);
    }

    private Envelope handleReject(Envelope envelope) throws HandshakeInputException {
        if (this.state != HandshakeState.HELLO_SENT && this.state != HandshakeState.IDLE) {
            throw new HandshakeInputException(ProtocolError.PROTOCOL_ERROR);
        }
        JsonObject body = asObject(envelope.data());
        String errorField = firstString(body, "error", "reason");
        if (errorField != null) {
            try {
                ProtocolError.valueOf(errorField.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        this.state = HandshakeState.REJECTED;
        this.error = parseError(body);
        return null;
    }

    private Envelope reject(ProtocolError error) {
        return reject(error, error.name());
    }

    private static Envelope reject(ProtocolError error, String reason) {
        JsonObject body = new JsonObject();
        body.addProperty("error", error.name());
        body.addProperty("reason", reason);
        return envelope("reject", body);
    }

    private static Envelope envelope(String subType, JsonObject body) {
        return new Envelope(ProtocolVersion.V3_0, "protocol", subType, UUID.randomUUID(), body);
    }

    private static boolean isHandshake(Envelope envelope) {
        return "protocol".equals(envelope.type())
                && ("hello".equals(envelope.subType()) || "accept".equals(envelope.subType())
                || "reject".equals(envelope.subType()));
    }

    private static VersionInfo parseVersionInfo(JsonElement element) throws HandshakeInputException {
        JsonObject obj = asObject(element);
        LinkedHashMap<Integer, Integer> majors = new LinkedHashMap<>();
        JsonElement majorsEl = obj.get("majors");
        if (majorsEl != null) {
            if (!majorsEl.isJsonArray()) {
                throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
            }
            for (JsonElement child : majorsEl.getAsJsonArray()) {
                if (!child.isJsonObject()) {
                    throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
                }
                JsonObject payload = child.getAsJsonObject();
                majors.put(readInt(payload, "major"), readInt(payload, "minor"));
            }
        } else {
            majors.put(readInt(obj, "major"), readInt(obj, "minor"));
        }
        if (majors.isEmpty()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        EnumSet<Capability> caps = EnumSet.noneOf(Capability.class);
        JsonElement capsEl = obj.get("capabilities");
        if (capsEl == null || !capsEl.isJsonArray()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        for (JsonElement child : capsEl.getAsJsonArray()) {
            if (!child.isJsonPrimitive() || !child.getAsJsonPrimitive().isString()) {
                throw new HandshakeInputException(ProtocolError.INVALID_CAPABILITY);
            }
            String name = child.getAsString().trim().toUpperCase(Locale.ROOT);
            try {
                caps.add(Capability.valueOf(name));
            } catch (IllegalArgumentException e) {
                throw new HandshakeInputException(ProtocolError.INVALID_CAPABILITY);
            }
        }
        return new VersionInfo(majors, Set.copyOf(caps));
    }

    private static JsonObject asObject(JsonElement element) throws HandshakeInputException {
        if (element == null || !element.isJsonObject()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        return element.getAsJsonObject();
    }

    private static int readInt(JsonObject obj, String field) throws HandshakeInputException {
        JsonElement el = obj.get(field);
        if (el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
        try {
            int value = el.getAsInt();
            if (value < 0) {
                throw new NumberFormatException(field);
            }
            return value;
        } catch (RuntimeException e) {
            throw new HandshakeInputException(ProtocolError.INVALID_ENVELOPE);
        }
    }

    private static String firstString(JsonObject obj, String... fields) {
        for (String field : fields) {
            JsonElement el = obj.get(field);
            if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
                return el.getAsString();
            }
        }
        return null;
    }

    private static ProtocolError parseError(JsonObject obj) {
        String error = firstString(obj, "error", "reason");
        if (error == null) {
            return ProtocolError.PROTOCOL_ERROR;
        }
        try {
            return ProtocolError.valueOf(error.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return ProtocolError.PROTOCOL_ERROR;
        }
    }

    private static JsonArray capabilityArray(Set<Capability> set) {
        JsonArray array = new JsonArray();
        for (Capability capability : Capability.values()) {
            if (set.contains(capability)) {
                array.add(new JsonPrimitive(capability.name()));
            }
        }
        return array;
    }

    private static Set<Capability> intersect(Set<Capability> local, Set<Capability> remote) {
        EnumSet<Capability> result = EnumSet.noneOf(Capability.class);
        result.addAll(local);
        result.retainAll(remote);
        return Set.copyOf(result);
    }

    private static final class HandshakeInputException extends Exception {
        private final ProtocolError error;

        HandshakeInputException(ProtocolError error) {
            this.error = error;
        }

        ProtocolError error() {
            return this.error;
        }
    }

    private record VersionInfo(Map<Integer, Integer> majors, Set<Capability> capabilities) {
        int maxMajor() {
            return majors.keySet().stream().max(Integer::compareTo).orElseThrow();
        }

        int minor(int major) {
            return majors.getOrDefault(major, -1);
        }
    }
}
