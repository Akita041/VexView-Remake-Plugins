package lk.vexview.network.session;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.DecodeResult;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolLimits;
import lk.vexview.core.protocol.v3.Session;
import lk.vexview.core.protocol.v3.V3Protocol;
import lk.vexview.core.protocol.v3.negotiation.HandshakeMachine;
import lk.vexview.core.protocol.v3.negotiation.HandshakeState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.plugin.messaging.PluginMessageListener;

/**
 * Low-level plugin-message transport: registers the VexView channels, frames and
 * deframes envelopes, and drives the handshake state machine.
 */
public final class Transport implements Listener, PluginMessageListener {
    private record Pending(Channel channel, Envelope envelope) {}
    private static final int MAX_PENDING = 64;
    private final Map<UUID, java.util.ArrayDeque<Pending>> pending = new HashMap<>();
    private final V3Protocol protocol;
    private final Clock clock;
    private final LongSupplier messageIds;
    private final Consumer<ProtocolError> errorSink;
    private final Sink sink;
    private final Runnable beforeSinkHook;
    private final BiConsumer<Plugin, Transport> eventRegistrar;
    private final boolean handshakeEnabled;
    private final Object lock = new Object();
    private final Map<UUID, Session> sessions = new HashMap<>();
    private final Map<UUID, HandshakeMachine> handshakes = new HashMap<>();
    private Plugin plugin;
    private Messenger messenger;
    private boolean registered;
    private boolean eventsRegistered;
    private long generation;

    public Transport() {
        this(ProtocolLimits.defaults(), (player, channel, envelope) -> {});
    }

    public Transport(ProtocolLimits protocolLimits, Sink sink) {
        this(protocolLimits, sink, Clock.systemUTC(), new AtomicLong()::incrementAndGet, error -> {});
    }

    public Transport(ProtocolLimits protocolLimits, Sink sink, Clock clock, LongSupplier messageIds, Consumer<ProtocolError> errorSink) {
        this(protocolLimits, sink, clock, messageIds, errorSink, () -> {},
                (plugin, transport) -> Bukkit.getPluginManager().registerEvents(transport, plugin), true);
    }

    public Transport(ProtocolLimits protocolLimits, Sink sink, Clock clock, LongSupplier messageIds,
                      Consumer<ProtocolError> errorSink, boolean handshakeEnabled) {
        this(protocolLimits, sink, clock, messageIds, errorSink, () -> {},
                (plugin, transport) -> Bukkit.getPluginManager().registerEvents(transport, plugin), handshakeEnabled);
    }

    Transport(ProtocolLimits protocolLimits, Sink sink, Clock clock, LongSupplier messageIds,
              Consumer<ProtocolError> errorSink, Runnable beforeSinkHook) {
        this(protocolLimits, sink, clock, messageIds, errorSink, beforeSinkHook,
                (plugin, transport) -> Bukkit.getPluginManager().registerEvents(transport, plugin), false);
    }

    Transport(ProtocolLimits protocolLimits, Sink sink, Clock clock, LongSupplier messageIds,
              Consumer<ProtocolError> errorSink, Runnable beforeSinkHook,
              BiConsumer<Plugin, Transport> eventRegistrar, boolean handshakeEnabled) {
        this.protocol = new V3Protocol(protocolLimits);
        this.sink = Objects.requireNonNull(sink, "sink");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.messageIds = Objects.requireNonNull(messageIds, "messageIds");
        this.errorSink = Objects.requireNonNull(errorSink, "errorSink");
        this.beforeSinkHook = Objects.requireNonNull(beforeSinkHook, "beforeSinkHook");
        this.eventRegistrar = Objects.requireNonNull(eventRegistrar, "eventRegistrar");
        this.handshakeEnabled = handshakeEnabled;
    }

    public void start(JavaPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        this.startInternal(plugin, plugin.getServer().getMessenger(), true);
    }

    public void start(JavaPlugin plugin, Messenger messenger) {
        this.startInternal(plugin, messenger, false);
    }

    public void start(Plugin plugin, Messenger messenger) {
        this.startInternal(plugin, messenger, false);
    }

    private void startInternal(Plugin plugin, Messenger messenger, boolean registerEvents) {
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(messenger, "messenger");
        synchronized (this.lock) {
            if (this.registered) {
                if (this.plugin == plugin && this.messenger == messenger) {
                    return;
                }
                this.shutdown();
            }
            this.plugin = plugin;
            this.messenger = messenger;
            ++this.generation;
            EnumSet<Channel> incoming = EnumSet.noneOf(Channel.class);
            EnumSet<Channel> outgoing = EnumSet.noneOf(Channel.class);
            try {
                for (Channel channel : Channel.values()) {
                    messenger.registerIncomingPluginChannel(plugin, channel.channelId(), this);
                    incoming.add(channel);
                    messenger.registerOutgoingPluginChannel(plugin, channel.channelId());
                    outgoing.add(channel);
                }
                if (registerEvents) {
                    this.eventRegistrar.accept(plugin, this);
                    this.eventsRegistered = true;
                }
                this.registered = true;
            } catch (RuntimeException e) {
                for (Channel channel : outgoing) {
                    messenger.unregisterOutgoingPluginChannel(plugin, channel.channelId());
                }
                for (Channel channel : incoming) {
                    messenger.unregisterIncomingPluginChannel(plugin, channel.channelId(), this);
                }
                this.plugin = null;
                this.messenger = null;
                this.registered = false;
                this.reset();
                throw e;
            }
        }
    }

    public void stop() {
        synchronized (this.lock) {
            this.shutdown();
        }
    }

    public void send(Player player, Channel channel, Envelope envelope) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(envelope, "envelope");
        UUID playerId = Objects.requireNonNull(player.getUniqueId(), "player UUID");
        ProtocolError error = null;
        synchronized (this.lock) {
            if (!this.registered || this.plugin == null) {
                throw new IllegalStateException("VexView-Remake transport is not registered");
            }
            if (this.handshakeEnabled) {
                HandshakeMachine handshake = this.getOrCreateHandshake(playerId);
                Envelope timeout = handshake.handleTimeout(this.clock.instant());
                if (timeout != null) {
                    this.sendRaw(player, channel, timeout);
                    error = handshake.lastError().orElse(ProtocolError.PROTOCOL_ERROR);
                } else if (handshake.state() == HandshakeState.INITIAL) {
                    this.sendRaw(player, channel, handshake.createHello());
                }
                // Preserve the first business message until negotiation completes.
                if (error == null && handshake.state() == HandshakeState.HELLO_SENT && !isHandshakeEnvelope(envelope)) {
                    var queue = pending.computeIfAbsent(playerId, id -> new java.util.ArrayDeque<>());
                    if (queue.size() < MAX_PENDING) {
                        queue.addLast(new Pending(channel, envelope));
                        return;
                    }
                    error = ProtocolError.TOO_MANY_MESSAGES;
                }
                if (handshake.state() == HandshakeState.REJECTED) pending.remove(playerId);
                if (error == null && !handshake.acceptsMessage(envelope)) {
                    error = handshake.lastError().orElse(ProtocolError.PROTOCOL_ERROR);
                }
            }
            if (error == null) {
                this.sendRaw(player, channel, envelope);
            }
        }
        if (error != null) {
            this.reportError(error);
        }
    }

    @Override
    public void onPluginMessageReceived(String channelName, Player player, byte[] message) {
        Channel channel;
        try {
            channel = Channel.fromChannelId(channelName);
        } catch (RuntimeException e) {
            this.reportError(ProtocolError.INVALID_MAGIC);
            return;
        }
        if (player == null || message == null) {
            this.reportError(ProtocolError.MALFORMED_FRAME);
            return;
        }
        UUID playerId;
        try {
            playerId = Objects.requireNonNull(player.getUniqueId(), "player UUID");
        } catch (RuntimeException e) {
            this.reportError(ProtocolError.MALFORMED_FRAME);
            return;
        }
        Instant now = this.clock.instant();
        Envelope replyEnvelope = null;
        ProtocolError error = null;
        boolean deliver = true;
        DecodeResult frameResult;
        long gen;
        Session session;
        synchronized (this.lock) {
            if (!this.registered) {
                return;
            }
            gen = this.generation;
            session = this.getOrCreateSession(playerId);
            try {
                frameResult = this.protocol.decode(session, channel, message, now);
            } catch (RuntimeException e) {
                this.reportError(ProtocolError.MALFORMED_FRAME);
                return;
            }
            if (frameResult instanceof DecodeResult.Success parsed) {
                if (this.handshakeEnabled) {
                    HandshakeMachine handshake = this.getOrCreateHandshake(playerId);
                    Envelope envelope = parsed.envelope();
                    if ((replyEnvelope = handshake.handleTimeout(now)) != null) {
                        error = handshake.lastError().orElse(ProtocolError.PROTOCOL_ERROR);
                        deliver = false;
                    } else if (isHandshakeEnvelope(envelope)) {
                        replyEnvelope = handshake.handleMessage(envelope);
                        error = handshake.lastError().orElse(null);
                        deliver = false;
                    } else if (handshake.classify(envelope) instanceof DecodeResult.Error) {
                        replyEnvelope = handshake.handleMessage(envelope);
                        error = handshake.lastError().orElse(ProtocolError.PROTOCOL_ERROR);
                        deliver = false;
                    }
                    if (replyEnvelope != null) {
                        this.sendRaw(player, channel, replyEnvelope);
                    }
                    if (handshake.state() == HandshakeState.ESTABLISHED) {
                        var queue = pending.remove(playerId);
                        if (queue != null) {
                            for (Pending item : queue) sendRaw(player, item.channel(), item.envelope());
                        }
                    } else if (handshake.state() == HandshakeState.REJECTED) {
                        pending.remove(playerId);
                    }
                }
            }
        }
        if (frameResult instanceof DecodeResult.Error errorResult) {
            this.reportError(errorResult.error());
            return;
        }
        if (frameResult instanceof DecodeResult.Empty) {
            return;
        }
        Envelope envelope = ((DecodeResult.Success) frameResult).envelope();
        if (error != null) {
            this.reportError(error);
        }
        if (!deliver) {
            return;
        }
        this.beforeSinkHook.run();
        synchronized (this.lock) {
            if (!this.registered || gen != this.generation || !session.equals(this.sessions.get(playerId))) {
                return;
            }
            this.sink.accept(player, channel, envelope);
        }
    }

    public void removePlayer(UUID playerId) {
        if (playerId == null) {
            return;
        }
        synchronized (this.lock) {
            Session session = this.sessions.remove(playerId);
            if (session != null) {
                this.protocol.clearSession(session);
            }
            pending.remove(playerId);
            HandshakeMachine handshake = this.handshakes.remove(playerId);
            if (handshake != null) {
                handshake.abort();
            }
        }
    }

    public int sessionCount() {
        synchronized (this.lock) {
            return this.sessions.size();
        }
    }

    HandshakeState getHandshakeState(UUID playerId) {
        synchronized (this.lock) {
            HandshakeMachine handshake = this.handshakes.get(playerId);
            return handshake == null ? null : handshake.state();
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (event != null && event.getPlayer() != null) {
            this.removePlayer(event.getPlayer().getUniqueId());
        }
    }

    private Session getOrCreateSession(UUID playerId) {
        synchronized (this.lock) {
            return this.sessions.computeIfAbsent(playerId, sessionPlayerId -> new Session(sessionPlayerId, UUID.randomUUID()));
        }
    }

    private HandshakeMachine getOrCreateHandshake(UUID playerId) {
        return this.handshakes.computeIfAbsent(playerId, ignored -> new HandshakeMachine(this.clock));
    }

    private void sendRaw(Player player, Channel channel, Envelope envelope) {
        long messageId = this.messageIds.getAsLong();
        for (byte[] frame : this.protocol.encode(channel, envelope, messageId)) {
            player.sendPluginMessage(this.plugin, channel.channelId(), frame.clone());
        }
    }

    private static boolean isHandshakeEnvelope(Envelope envelope) {
        return envelope != null && "protocol".equals(envelope.type())
                && ("hello".equals(envelope.subType()) || "accept".equals(envelope.subType()) || "reject".equals(envelope.subType()));
    }

    private void reportError(ProtocolError error) {
        try {
            this.errorSink.accept(error);
        } catch (RuntimeException ignored) {
        }
    }

    private void shutdown() {
        boolean wasRegistered = this.registered;
        ++this.generation;
        this.registered = false;
        if (this.eventsRegistered) {
            HandlerList.unregisterAll(this);
            this.eventsRegistered = false;
        }
        if (wasRegistered && this.plugin != null && this.messenger != null) {
            for (Channel channel : Channel.values()) {
                this.messenger.unregisterIncomingPluginChannel(this.plugin, channel.channelId(), this);
                this.messenger.unregisterOutgoingPluginChannel(this.plugin, channel.channelId());
            }
        }
        this.plugin = null;
        this.messenger = null;
        this.reset();
    }

    private void reset() {
        for (Session session : this.sessions.values()) {
            this.protocol.clearSession(session);
        }
        this.sessions.clear();
        for (HandshakeMachine handshake : this.handshakes.values()) {
            handshake.abort();
        }
        this.pending.clear();
        this.handshakes.clear();
    }

    @FunctionalInterface
    public interface Sink {
        void accept(Player player, Channel channel, Envelope envelope);
    }
}
