package lk.vexview.builders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import lk.vexview.api.VexViewAPI;
import lk.vexview.chat.VexChatChannel;
import lk.vexview.event.VexChannelChatEvent;
import org.bukkit.Bukkit;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

public class ChannelBuilder implements Listener {
    protected List<UUID> whites = new ArrayList<UUID>();
    protected List<UUID> blacks = new ArrayList<UUID>();
    protected boolean whiteEnable;
    protected String name;
    protected VexChatChannel channel;
    private final Collection<Consumer<VexChannelChatEvent>> listeners = new ConcurrentLinkedQueue<Consumer<VexChannelChatEvent>>();
    private boolean listenerRegistered;

    protected ChannelBuilder() {
    }

    public static ChannelBuilder builder() {
        return new ChannelBuilder();
    }

    public ChannelBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ChannelBuilder black(UUID playerId) {
        this.blacks.add(playerId);
        return this;
    }

    public ChannelBuilder enableWhiteList() {
        this.whiteEnable = true;
        if (this.channel != null) {
            List<UUID> playerIds;
            if (!this.channel.isWhiteEnable()) {
                this.channel.setWhiteList(true);
            }
            if ((playerIds = this.channel.getWhiteList()) != this.whites) {
                playerIds.addAll(this.whites);
                this.whites = playerIds;
            }
        }
        return this;
    }

    public ChannelBuilder white(UUID playerId) {
        this.whites.add(playerId);
        return this.enableWhiteList();
    }

    public synchronized ChannelBuilder register() {
        if (this.channel != null) {
            return this;
        }
        Objects.requireNonNull(this.name, "Channel name not set");
        this.channel = new VexChatChannel(this.name);
        if (this.whiteEnable) {
            this.channel.setWhiteList(true);
            this.channel.getWhiteList().addAll(this.whites);
        }
        List<UUID> playerIds = this.channel.getBlackList();
        playerIds.addAll(this.blacks);
        this.blacks = playerIds;
        VexViewAPI.addChatChannel(this.channel);
        this.registerListener();
        return this;
    }

    public ChannelBuilder onPlayerChat(Consumer<VexChannelChatEvent> consumer) {
        if (consumer != null) {
            this.listeners.add(consumer);
            this.registerListener();
        }
        return this;
    }

    private synchronized void registerListener() {
        if (this.listenerRegistered || this.channel == null || this.listeners.isEmpty()) {
            return;
        }
        Plugin plugin = Bukkit.getPluginManager().getPlugin("VexView-Remake");
        if (plugin == null) {
            return;
        }
        ChannelBuilder channelBuilder = this;
        VexChannelChatEvent.getHandlerList().register(new RegisteredListener((Listener)channelBuilder, (listener, event) -> {
            if (!(event instanceof VexChannelChatEvent)) {
                return;
            }
            VexChannelChatEvent chatEvent = (VexChannelChatEvent)event;
            if (chatEvent.getChannel() != this.channel) {
                return;
            }
            for (Consumer<VexChannelChatEvent> consumer : this.listeners) {
                consumer.accept(chatEvent);
            }
        }, EventPriority.MONITOR, plugin, false));
        this.listenerRegistered = true;
    }

    public VexChatChannel getChannel() {
        if (this.channel == null) {
            this.register();
        }
        return this.channel;
    }
}
