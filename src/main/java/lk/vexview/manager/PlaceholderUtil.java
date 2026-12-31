package lk.vexview.manager;

import java.lang.reflect.Method;
import java.util.List;
import org.bukkit.entity.Player;

/**
 * Soft hook into PlaceholderAPI ({@code me.clip.placeholderapi.PlaceholderAPI}).
 */
public final class PlaceholderUtil {
    public static boolean enabled = false;
    private static Method setPlaceholders;

    private PlaceholderUtil() {
    }

    static {
        try {
            Class<?> clazz = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            setPlaceholders = clazz.getMethod("setPlaceholders", Player.class, String.class);
            clazz.getMethod("setPlaceholders", Player.class, List.class);
        } catch (Exception ignored) {
        }
    }

    public static String replacePlaceholders(String text, Player player) {
        if (player == null) {
            return text;
        }
        try {
            if (enabled && setPlaceholders != null) {
                String replaced = text.replace("%player%", player.getDisplayName());
                return ((String) setPlaceholders.invoke(null, player, replaced)).replace("&", "§").replace("<§>", "<&>");
            }
            return text;
        } catch (Exception e) {
            return text;
        }
    }
}
