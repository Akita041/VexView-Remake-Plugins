package lk.vexview.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Shared helpers for command tab completion (online player and world names).
 */
public abstract class CommandBase {
    protected static List<String> getOnlinePlayerNames(String... extra) {
        List<String> names = new ArrayList<>();
        for (var world : Bukkit.getWorlds()) {
            for (Player player : world.getPlayers()) {
                names.add(player.getName());
            }
        }
        names.addAll(Arrays.asList(extra));
        return names;
    }

    protected List<String> getWorldListString() {
        List<String> names = new ArrayList<>();
        Bukkit.getWorlds().forEach(world -> names.add(world.getName()));
        return names;
    }
}
