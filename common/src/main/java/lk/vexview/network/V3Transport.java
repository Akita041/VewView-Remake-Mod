package lk.vexview.network;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.FrameResult;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolLimits;
import lk.vexview.core.protocol.v3.Session;
import lk.vexview.core.protocol.v3.V3Codec;
import lk.vexview.core.protocol.v3.negotiation.HandshakeMachine;
import lk.vexview.core.protocol.v3.negotiation.HandshakeState;

/**
 * Loader-agnostic client-side V3 transport: negotiates a session, frames
 * envelopes, and feeds received frames into the codec. The actual payload
 * sending is delegated to {@link #sendFrame(Channel, byte[])} which each
 * loader implements.
 */
public abstract class V3Transport {
    private static final UUID CLIENT_PEER = new UUID(0L, 0L);

    private static V3Transport active;

    private record Pending(Channel channel, Envelope envelope) {}
    private static final int MAX_PENDING = 64;
    private final java.util.ArrayDeque<Pending> pending = new java.util.ArrayDeque<>();
    private final ProtocolLimits limits;
    private V3Codec codec;
    private ThreadPoolExecutor decoder;
    private final Clock clock;
    private final LongSupplier messageIds;
    private final Consumer<ProtocolError> errorSink;
    private final Sink sink;
    private final Consumer<Runnable> mainThreadExecutor;
    private final Runnable beforeSinkHook;
    private final boolean handshakeEnabled;
    private final Object lock = new Object();
    private Session session;
    private HandshakeMachine handshake;
    private boolean registered;
    private long epoch;

    protected V3Transport(ProtocolLimits limits, Sink sink) {
        this(limits, sink, Runnable::run, Clock.systemUTC(), new AtomicLong()::incrementAndGet,
                error -> {
                }, () -> {
                }, true);
    }

    protected V3Transport(ProtocolLimits limits, Sink sink, Consumer<Runnable> mainThreadExecutor,
                          Consumer<ProtocolError> errorSink) {
        this(limits, sink, mainThreadExecutor, Clock.systemUTC(), new AtomicLong()::incrementAndGet,
                errorSink, () -> {
                }, true);
    }

    protected V3Transport(ProtocolLimits limits, Sink sink, Consumer<Runnable> mainThreadExecutor, Clock clock,
                          LongSupplier messageIds, Consumer<ProtocolError> errorSink, Runnable beforeSinkHook,
                          boolean handshakeEnabled) {
        this.limits = Objects.requireNonNull(limits, "limits");
        this.sink = Objects.requireNonNull(sink, "sink");
        this.mainThreadExecutor = Objects.requireNonNull(mainThreadExecutor, "mainThreadExecutor");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.messageIds = Objects.requireNonNull(messageIds, "messageIds");
        this.errorSink = Objects.requireNonNull(errorSink, "errorSink");
        this.beforeSinkHook = Objects.requireNonNull(beforeSinkHook, "beforeSinkHook");
        this.handshakeEnabled = handshakeEnabled;
    }

    /**
     * Sends a single encoded frame to the server. Implemented per loader.
     */
    protected abstract void sendFrame(Channel channel, byte[] frame);

    public void start() {
        synchronized (this.lock) {
            if (this.registered) {
                return;
            }
            this.epoch++;
            // A new connection must never reuse a previous worker's fragment state.
            this.codec = new V3Codec(limits);
            this.decoder = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
                    new ArrayBlockingQueue<>(limits.framesPerWindow() * Channel.values().length),
                    Thread.ofPlatform().daemon().name("VexView-Remake-payload").factory());
            this.session = new Session(CLIENT_PEER, UUID.randomUUID());
            this.handshake = this.handshakeEnabled ? new HandshakeMachine(this.clock) : null;
            try {
                active = this;
                this.registered = true;
            } catch (RuntimeException e) {
                this.decoder.shutdownNow();
                if (this.handshake != null) {
                    this.handshake.close();
                }
                this.handshake = null;
                this.session = null;
                pending.clear();
                this.registered = false;
                active = null;
                throw e;
            }
        }
    }

    public void send(Channel channel, Envelope envelope) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(envelope, "envelope");
        ProtocolError error = null;
        synchronized (this.lock) {
            if (!this.registered) {
                throw new IllegalStateException("transport is not registered");
            }
            if (this.handshakeEnabled) {
                Envelope tick = this.handshake.tick(this.clock.instant());
                if (tick != null) {
                    doSend(channel, tick);
                    error = this.handshake.error().orElse(ProtocolError.PROTOCOL_ERROR);
                } else if (this.handshake.state() == HandshakeState.IDLE) {
                    doSend(Channel.NORMAL, this.handshake.hello());
                }
                // Preserve the first business message until negotiation completes.
                if (error == null && this.handshake.state() == HandshakeState.HELLO_SENT && !isHandshakeEnvelope(envelope)) {
                    var queue = pending;
                    if (queue.size() < MAX_PENDING) {
                        queue.addLast(new Pending(channel, envelope));
                        return;
                    }
                    error = ProtocolError.TOO_MANY_MESSAGES;
                }
                if (this.handshake.state() == HandshakeState.REJECTED) pending.clear();
                if (error == null && !this.handshake.shouldRoute(envelope)) {
                    error = this.handshake.error().orElse(ProtocolError.PROTOCOL_ERROR);
                }
            }
            if (error == null) {
                doSend(channel, envelope);
            }
        }
        if (error != null) {
            report(error);
        }
    }

    public void onPayload(Channel channel, byte[] bytes) {
        if (channel == null || bytes == null || bytes.length == 0 || bytes.length > limits.frameBytes()) {
            report(ProtocolError.MALFORMED_FRAME);
            return;
        }
        synchronized (lock) {
            if (!registered) return;
            Session owner = session;
            long generation = epoch;
            V3Codec receiver = codec;
            java.time.Instant receivedAt = clock.instant();
            byte[] raw = bytes.clone();
            try {
                // One FIFO for all channels preserves hello, acceptance and business packet order.
                decoder.execute(() -> {
                    FrameResult result = receiver.decode(owner, channel, raw, receivedAt);
                    if (!(result instanceof FrameResult.Incomplete)) {
                        mainThreadExecutor.accept(() -> acceptDecoded(generation, owner, channel, result));
                    }
                });
            } catch (java.util.concurrent.RejectedExecutionException full) {
                report(ProtocolError.RATE_LIMITED);
            }
        }
    }

    private void acceptDecoded(long epoch, Session session, Channel channel, FrameResult result) {
        ProtocolError error = null;
        Envelope envelope;
        synchronized (lock) {
            if (!registered || epoch != this.epoch || session != this.session) return;
            if (result instanceof FrameResult.Error errorResult) {
                report(errorResult.error());
                return;
            }
            envelope = ((FrameResult.Message) result).envelope();
            if (this.handshakeEnabled) {
                Envelope reply = this.handshake.accept(envelope);
                if (reply != null) {
                    doSend(channel, reply);
                }
                error = this.handshake.error().orElse(null);
                if (handshake.state() == HandshakeState.ESTABLISHED) {
                    while (!pending.isEmpty()) {
                        Pending item = pending.removeFirst();
                        doSend(item.channel(), item.envelope());
                    }
                } else {
                    if (handshake.state() == HandshakeState.REJECTED) pending.clear();
                    envelope = null;
                }
            }
        }
        if (error != null) {
            report(error);
        }
        if (envelope != null && !isHandshakeEnvelope(envelope)) {
            deliver(epoch, session, channel, envelope);
        }
    }

    private static boolean isHandshakeEnvelope(Envelope envelope) {
        return "protocol".equals(envelope.type())
                && ("hello".equals(envelope.subType()) || "accept".equals(envelope.subType())
                || "reject".equals(envelope.subType()));
    }

    public void disconnect() {
        synchronized (this.lock) {
            this.epoch++;
            pending.clear();
            this.registered = false;
            if (decoder != null) decoder.shutdownNow();
            decoder = null;
            codec = null;
            if (this.handshake != null) {
                this.handshake.close();
                this.handshake = null;
            }
            this.session = null;
        }
    }

    public void shutdown() {
        this.disconnect();
        if (active == this) {
            active = null;
        }
    }

    public boolean isRegistered() {
        synchronized (this.lock) {
            return this.registered;
        }
    }

    private void doSend(Channel channel, Envelope envelope) {
        long messageId = this.messageIds.getAsLong();
        for (byte[] frame : this.codec.encode(channel, envelope, messageId)) {
            sendFrame(channel, frame);
        }
    }

    private void deliver(long epoch, Session session, Channel channel, Envelope envelope) {
        this.beforeSinkHook.run();
        synchronized (this.lock) {
            if (!this.registered || epoch != this.epoch || !session.equals(this.session)) {
                return;
            }
            this.sink.accept(channel, envelope);
        }
    }

    private void report(ProtocolError error) {
        try {
            this.errorSink.accept(error);
        } catch (RuntimeException ignored) {
        }
    }

    public static V3Transport current() {
        return active;
    }

    @FunctionalInterface
    public interface Sink {
        void accept(Channel channel, Envelope envelope);
    }
}
