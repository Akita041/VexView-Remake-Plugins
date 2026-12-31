package lk.vexview.storage;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.api.VexViewAPI;
import lk.vexview.listener.SyncListener;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexGifImageTag;
import lk.vexview.tag.components.VexImageTag;
import lk.vexview.tag.components.VexTag;
import lk.vexview.tag.components.VexTextTag;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.bukkit.entity.Player;

/**
 * Persists player tags to the database and maps tag ids to numeric indexes.
 */
public final class TagStore {
    private static final Map<String, Integer> tagIds = new ConcurrentHashMap<>();

    private TagStore() {
    }

    public static void registerTag(String id) {
        if (tagIds.containsKey(id)) {
            int value = tagIds.get(id);
            tagIds.put(id, value);
            return;
        }
        tagIds.put(id, tagIds.size());
    }

    public static int getTagId(Object id) {
        if (tagIds.containsKey(id)) {
            return tagIds.get(id);
        }
        return -1;
    }

    public static void saveTags(Player player) {
        JsonArray array = new JsonArray();
        if (SyncListener.playerTags.containsKey(player.getUniqueId())) {
            SyncListener.playerTags.get(player.getUniqueId()).forEach(tag ->
                    array.add(tag.getClass().getName() + "<&>" + tag.id + "<&>" + tag.type + "<&>" + tag.x + "<&>" + tag.y + "<&>" + tag.z));
            Database.insert("uuid", player.getUniqueId().toString(), "tags", array.toString(), "vexview_tags");
            SyncListener.playerTags.remove(player.getUniqueId());
        }
    }

    public static void loadTags(Player player) {
        String raw = Database.select("uuid", player.getUniqueId().toString(), "tags", "vexview_tags");
        if (raw == null) {
            return;
        }
        boolean ok = true;
        try {
            JsonArray array = JsonParser.parseString(raw).getAsJsonArray();
            for (JsonElement element : array) {
                if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                    ok = false;
                    break;
                }
                String[] parts = element.getAsString().split("<&>", -1);
                if (parts.length < 2) {
                    ok = false;
                    break;
                }
                String[] idParts = parts[1].split("<&&>", -1);
                if (idParts.length != 2) {
                    ok = false;
                    break;
                }
                VexTag tag = deserializeTag(parts, idParts[0]);
                if (tag == null) {
                    ok = false;
                    break;
                }
                tagIds.put(idParts[0], Integer.parseInt(idParts[1]));
                VexViewAPI.addPlayerTag(player, tag);
            }
        } catch (Exception e) {
            ok = false;
        }
        if (ok) {
            Database.delete("uuid", player.getUniqueId().toString(), "vexview_tags");
        }
    }

    private static VexTag deserializeTag(String[] parts, String id) {
        try {
            if (parts[0].contains("VexGifImageTag") && parts.length >= 14) {
                return new VexGifImageTag(id, Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), Double.parseDouble(parts[5]),
                        parts[2], Integer.parseInt(parts[6]), Integer.parseInt(parts[7]), Float.parseFloat(parts[8]), Float.parseFloat(parts[9]),
                        new TagDirection(Float.parseFloat(parts[10]), Float.parseFloat(parts[11]), Float.parseFloat(parts[12]),
                                Boolean.parseBoolean(parts[13]), Boolean.parseBoolean(parts.length > 14 ? parts[14] : "true")));
            }
            if (parts[0].contains("VexImageTag") && parts.length >= 14) {
                return new VexImageTag(id, Double.parseDouble(parts[3]), Double.parseDouble(parts[4]), Double.parseDouble(parts[5]),
                        parts[2], Integer.parseInt(parts[6]), Integer.parseInt(parts[7]), Float.parseFloat(parts[8]), Float.parseFloat(parts[9]),
                        new TagDirection(Float.parseFloat(parts[10]), Float.parseFloat(parts[11]), Float.parseFloat(parts[12]),
                                Boolean.parseBoolean(parts[13]), Boolean.parseBoolean(parts.length > 14 ? parts[14] : "true")));
            }
            if (parts[0].contains("VexTextTag") && parts.length >= 12) {
                return new VexTextTag(id, Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Double.parseDouble(parts[4]),
                        parts[5], Boolean.parseBoolean(parts[6]),
                        new TagDirection(Float.parseFloat(parts[7]), Float.parseFloat(parts[8]), Float.parseFloat(parts[9]),
                                Boolean.parseBoolean(parts[10]), Boolean.parseBoolean(parts[11])));
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }
}
