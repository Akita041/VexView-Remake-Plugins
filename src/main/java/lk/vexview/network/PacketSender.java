package lk.vexview.network;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import lk.vexview.Main;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.Diagnostics;
import lk.vexview.core.protocol.v3.DiagnosticLog;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.ProtocolLimits;
import lk.vexview.core.protocol.v3.ProtocolVersion;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;
import lk.vexview.core.protocol.v3.dto.component.GuiOpenData;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdateData;
import lk.vexview.core.protocol.v3.dto.tag.HudTagDto;
import lk.vexview.core.protocol.v3.dto.inventory.InventoryUpdateDto;
import lk.vexview.event.DownloadFailedEvent;
import lk.vexview.network.packet.PacketPayload;
import lk.vexview.network.session.Transport;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * High-level facade for sending VexView protocol packets to clients.
 */
public final class PacketSender {
    private static String normalChannel;
    private static String base64Channel;
    private static String base64HudChannel;
    private static Transport transport;
    private static final DiagnosticLog diagnostics = new DiagnosticLog(256);

    private PacketSender() {
    }

    public static List<Diagnostics> getDiagnostics() {
        return diagnostics.snapshot();
    }

    public static void sendBase64Hud(Player player, String data) {
        sendBase64Hud(player, data == null ? new byte[]{} : data.getBytes(StandardCharsets.UTF_8));
    }

    public static void sendBase64Hud(Player player, byte[] data) {
        sendRaw(player, Channel.BASE64_HUD, data);
    }

    public static void sendBase64(Player player, String data) {
        sendBase64(player, data == null ? new byte[]{} : data.getBytes(StandardCharsets.UTF_8));
    }

    public static void sendBase64(Player player, byte[] data) {
        sendRaw(player, Channel.BASE64, data);
    }

    public static void sendGui(Player player, String guiJson) {
        sendGui(player, GuiOpenData.fromJson(guiJson));
    }

    public static void sendGui(Player player, GuiOpenData guiDto) {
        if (player == null || guiDto == null) {
            return;
        }
        sendTyped(player, Channel.NORMAL, "gui", "end", guiDto.toJson());
    }

    public static void sendGuiUpdate(Player player, GuiUpdateData guiUpdate) {
        if (player == null || guiUpdate == null) {
            return;
        }
        sendTyped(player, Channel.NORMAL, "gui_update", "patch", guiUpdate.toJson());
    }

    public static void sendExtra(Player player, String subtype, InventoryUpdateDto extraDto) {
        if (player == null || extraDto == null) {
            return;
        }
        if (!("open".equals(subtype) || "update".equals(subtype) || "close".equals(subtype))) {
            throw new IllegalArgumentException("unsupported InventoryExtra subtype: " + subtype);
        }
        sendTyped(player, Channel.NORMAL, "extra", subtype, extraDto.toJson());
    }

    public static void sendHud(Player player, HudTagDto hudDto) {
        if (hudDto == null) {
            throw new IllegalArgumentException("HUD data must not be null");
        }
        sendTyped(player, Channel.NORMAL, "hud", hudDto.component() == null ? "normal" : "super", hudDto.toJson());
    }

    public static void removeHud(Player player, String id) {
        JsonObject obj = new JsonObject();
        obj.addProperty("id", ComponentDto.validateId(id));
        HudButtons.remove(player, id);
        sendTyped(player, Channel.NORMAL, "hud", "remove", obj);
    }

    public static void removeAllHud(Player player) {
        HudButtons.clear(player.getUniqueId());
        sendTyped(player, Channel.NORMAL, "hud", "removeall", new JsonObject());
    }

    public static void setMinecraftHud(Player player, String name, boolean visible) {
        JsonObject obj = new JsonObject();
        obj.addProperty("name", ComponentDto.validateId(name));
        obj.addProperty("visible", visible);
        sendTyped(player, Channel.NORMAL, "hud", "minecraft", obj);
    }

    public static void sendTag(Player player, boolean worldTag, lk.vexview.core.protocol.v3.dto.tag.WorldTagDto tagDto) {
        if (tagDto == null) {
            throw new IllegalArgumentException("Tag data must not be null");
        }
        sendTyped(player, Channel.NORMAL, worldTag ? "worldtag" : "tag", "add", tagDto.toJson());
    }

    public static void removeTag(Player player, boolean worldTag, String scope, String id) {
        JsonObject obj = new JsonObject();
        obj.addProperty("scope", ComponentDto.validateId(scope));
        obj.addProperty("id", ComponentDto.validateId(id));
        sendTyped(player, Channel.NORMAL, worldTag ? "worldtag" : "tag", "remove", obj);
    }

    public static void clearTags(Player player, boolean worldTag) {
        sendTyped(player, Channel.NORMAL, worldTag ? "worldtag" : "tag", "clear", new JsonObject());
    }

    public static void initChannels() {
        normalChannel = Channel.NORMAL.channelId();
        base64Channel = Channel.BASE64.channelId();
        base64HudChannel = Channel.BASE64_HUD.channelId();
        Channel.CHAT.channelId();
    }

    public static synchronized void enable(Main main) {
        if (transport != null) {
            return;
        }
        if (normalChannel == null) {
            initChannels();
        }
        ActionDispatcher dispatcher = new ActionDispatcher();
        transport = new Transport(ProtocolLimits.defaults(), dispatcher::handle, Clock.systemUTC(),
                new AtomicLong()::incrementAndGet, error -> {
                    Diagnostics diagnostic = Diagnostics.fromError(error, null, null, -1L, "paper-transport");
                    diagnostics.add(diagnostic);
                    main.getLogger().warning("[VexView-Remake] " + diagnostic.describe());
                });
        transport.start(main);
    }

    public static synchronized void disable() {
        if (transport != null) {
            transport.stop();
            transport = null;
        }
        initChannels();
    }

    public static void sendChat(Player player, PacketPayload packet) {
        sendLegacy(player, packet, Channel.CHAT);
    }

    public static void send(Player player, PacketPayload packet) {
        sendLegacy(player, packet, Channel.NORMAL);
    }

    private static void sendLegacy(Player player, PacketPayload packet, Channel channel) {
        if (packet == null) {
            throw new IllegalArgumentException("packet must not be null");
        }
        String type = normalizeName(packet.type);
        if ("hud".equals(type) || "tag".equals(type) || "worldtag".equals(type)) {
            throw new IllegalArgumentException("visual packets require typed V3 object data");
        }
        String subtype = normalizeName(packet.sub_type);
        String data = packet.data == null ? "" : packet.data;
        Envelope envelope = new Envelope(ProtocolVersion.CURRENT, type, subtype, UUID.randomUUID(), new JsonPrimitive(data));
        try {
            transport().send(player, channel, envelope);
        } catch (RuntimeException e) {
            reportSendFailure(player, packet, e);
        }
    }

    private static void sendTyped(Player player, Channel channel, String type, String subtype, JsonObject data) {
        if (player == null) {
            return;
        }
        if (channel == null) {
            throw new IllegalArgumentException("channel must not be null");
        }
        if (data == null) {
            throw new IllegalArgumentException("envelope data must not be null");
        }
        Envelope envelope = new Envelope(ProtocolVersion.CURRENT, type, subtype, UUID.randomUUID(), data);
        transport().send(player, channel, envelope);
    }

    private static void sendRaw(Player player, Channel channel, byte[] data) {
        data = data == null ? new byte[]{} : data.clone();
        JsonObject obj = new JsonObject();
        obj.addProperty("rawBytesBase64", Base64.getEncoder().encodeToString(data));
        sendTyped(player, channel, "raw_bytes", channel == Channel.BASE64_HUD ? "hud" : "normal", obj);
    }

    private static Transport transport() {
        Transport activeTransport = transport;
        if (activeTransport == null) {
            throw new IllegalStateException("VexView-Remake transport is not enabled");
        }
        return activeTransport;
    }

    private static String normalizeName(String value) {
        value = value == null ? "none" : value.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty()) {
            return "none";
        }
        StringBuilder sb = new StringBuilder(value.length() + 2);
        for (int i = 0; i < value.length(); i++) {
            int character = value.charAt(i);
            sb.append((char) (character >= 97 && character <= 122 || character >= 48 && character <= 57 || character == 95 ? character : 95));
        }
        if (sb.length() == 0 || sb.charAt(0) < 'a' || sb.charAt(0) > 'z') {
            sb.insert(0, "x_");
        }
        return sb.toString();
    }

    private static void reportSendFailure(Player player, PacketPayload packet, RuntimeException e) {
        DownloadFailedEvent.Type type = null;
        try {
            type = DownloadFailedEvent.Type.valueOf(packet.type.toUpperCase(Locale.ROOT));
        } catch (RuntimeException ignored) {
        }
        try {
            Bukkit.getPluginManager().callEvent(new DownloadFailedEvent(player, type));
        } catch (RuntimeException ignored) {
        }
        if (Main.main != null) {
            Main.main.getLogger().fine("[VexView-Remake] packet send failed: " + e.getMessage());
        }
    }
}
