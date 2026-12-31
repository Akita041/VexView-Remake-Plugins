package lk.vexview.command;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lk.vexview.Main;
import lk.vexview.api.VexViewAPI;
import lk.vexview.config.ResourceIndex;
import lk.vexview.lang.Lang;
import lk.vexview.listener.SyncListener;
import lk.vexview.manager.TagLoader;
import lk.vexview.tag.components.VexTag;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public final class VexTagCommand extends CommandBase {
    protected VexTagCommand() {
    }

    public List<String> tabComplete(Player player, String[] args) {
        switch (args.length) {
            case 1:
                return Arrays.asList("add", "remove", "list");
            case 2:
                return Arrays.asList("world", "player");
            case 3:
                if ("list".equals(args[0])) {
                    switch (args[1]) {
                        case "world":
                            return this.getWorldListString();
                        case "player":
                            return getOnlinePlayerNames();
                    }
                    return Collections.emptyList();
                }
                return ResourceIndex.tagFiles;
            case 4:
                switch (args[1]) {
                    case "world":
                        return this.getWorldListString();
                    case "player":
                        return getOnlinePlayerNames();
                }
                return Collections.emptyList();
            case 5:
                if (args[0].equals("add")) {
                    return Collections.singletonList("" + player.getLocation().getX());
                }
            case 6:
                if (args[0].equals("add")) {
                    return Collections.singletonList("" + player.getLocation().getY());
                }
            case 7:
                if (args[0].equals("add")) {
                    return Collections.singletonList("" + player.getLocation().getZ());
                }
        }
        return Collections.emptyList();
    }

    public void execute(Player player, String[] args) {
        try {
            switch (args[0]) {
                case "add": {
                    if (args.length <= 6) return;
                    String tagName = args[2];
                    float x = Float.parseFloat(args[4]);
                    float y = Float.parseFloat(args[5]);
                    float z = Float.parseFloat(args[6]);
                    if (args[1].equals("player")) {
                        VexViewAPI.addPlayerTag(Bukkit.getPlayer(args[3]), TagLoader.loadTag(tagName, x, y, z));
                    } else if (args[1].equals("world")) {
                        VexViewAPI.addWorldTag(Bukkit.getWorld(args[3]), TagLoader.loadTag(tagName, x, y, z));
                    }
                    player.sendMessage("§a" + Lang.TAG_ADD);
                    return;
                }
                case "remove": {
                    if (args.length <= 3) return;
                    String tagName = args[2];
                    YamlConfiguration tagConfig = YamlConfiguration.loadConfiguration(new File(Main.path, "tag/" + tagName + ".yml"));
                    if (args[1].equals("player")) {
                        VexViewAPI.removePlayerTag(Bukkit.getPlayer(args[3]), tagConfig.getString("id"));
                    } else if (args[1].equals("world")) {
                        VexViewAPI.removeWorldTag(Bukkit.getWorld(args[3]), tagConfig.getString("id"));
                    }
                    player.sendMessage("§c" + Lang.TAG_REMOVE);
                    return;
                }
                case "list": {
                    if (args[1].equals("player")) {
                        Player target = Bukkit.getPlayer(args[2]);
                        if (!SyncListener.playerTags.containsKey(target.getUniqueId())) return;
                        player.sendMessage("=========== §b" + Lang.TAG_PLAYER_LIST + " : " + target.getName() + "§f ===========");
                        SyncListener.playerTags.get(target.getUniqueId()).forEach(tag -> printTag(player, tag));
                        player.sendMessage("==============================================");
                        return;
                    }
                    if (!args[1].equals("world") || !SyncListener.worldTags.containsKey(Bukkit.getWorld(args[2]))) return;
                    var world = Bukkit.getWorld(args[2]);
                    player.sendMessage("=========== §b" + Lang.TAG_WORLD_LIST + " : " + world.getName() + "§f ===========");
                    SyncListener.worldTags.get(world).forEach(tag -> printTag(player, tag));
                    player.sendMessage("==============================================");
                }
                default:
                    return;
            }
        } catch (Exception e) {
            player.sendMessage("§c" + Lang.TAG_ILLEGAL);
        }
    }

    private static void printTag(Player player, VexTag tag) {
        player.sendMessage("ID: §6" + tag.id + " §f" + Lang.TAG_LOCAL + "> x: " + tag.x + " y: " + tag.y + " z: " + tag.z);
    }
}
