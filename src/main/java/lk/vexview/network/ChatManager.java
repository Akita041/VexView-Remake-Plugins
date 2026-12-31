package lk.vexview.network;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lk.vexview.chat.VexChatChannel;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.event.VexChannelChatEvent;
import lk.vexview.network.packet.ChatPacket;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Registry and dispatcher for VexView chat channels.
 */
public final class ChatManager {
    private static final Map<String, VexChatChannel> channels = new HashMap<>();

    private ChatManager() {
    }

    public static void handleChat(Player player, Envelope envelope) {
        if (player == null || envelope == null || !"chat".equals(envelope.type())) {
            return;
        }
        if (!envelope.data().isJsonPrimitive() || !envelope.data().getAsJsonPrimitive().isString()) {
            return;
        }
        String channelName = envelope.subType();
        VexChatChannel channel = channels.get(channelName);
        if (channel == null) {
            return;
        }
        String message = envelope.data().getAsString();
        VexChannelChatEvent event = new VexChannelChatEvent(channel, player, message);
        if (channel.isWhiteEnable() && !channel.getWhiteList().contains(player.getUniqueId())) {
            return;
        }
        if (channel.getBlackList().contains(player.getUniqueId())) {
            return;
        }
        Bukkit.getPluginManager().callEvent(event);
        if (!event.isCancelled()) {
            for (var world : Bukkit.getWorlds()) {
                for (Player recipient : world.getPlayers()) {
                    PacketSender.sendChat(recipient, new ChatPacket(event.getChatMessage(), channelName));
                }
            }
        }
    }

    public static void sendToAll(String message, String channelName) {
        for (var world : Bukkit.getWorlds()) {
            for (Player player : world.getPlayers()) {
                PacketSender.sendChat(player, new ChatPacket(message, channelName));
            }
        }
    }

    public static void registerChannel(VexChatChannel channel) {
        if (!channels.containsKey(channel.getName())) {
            channels.put(channel.getName(), channel);
            for (var world : Bukkit.getWorlds()) {
                for (Player player : world.getPlayers()) {
                    if (channel.isWhiteEnable() && !channel.getWhiteList().contains(player.getUniqueId())
                            || channel.getBlackList().contains(player.getUniqueId())) continue;
                    PacketSender.sendChat(player, new ChatPacket(channel.getName(), "register_channel"));
                }
            }
        }
    }

    public static Set<String> getChannels() {
        return channels.keySet();
    }

    public static Collection<VexChatChannel> getChannelEntitys() {
        return channels.values();
    }
}
