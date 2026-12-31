package lk.vexview.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lk.vexview.api.VexViewAPI;
import lk.vexview.lang.Lang;
import lk.vexview.manager.PlaceholderUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class FlowViewCommand extends CommandBase {
    protected FlowViewCommand() {
    }

    public List<String> tabComplete(String[] args) {
        switch (args.length) {
            case 1:
                return getOnlinePlayerNames("@all");
            case 2:
                return Collections.singletonList("10");
            case 4:
                return Arrays.asList("true", "false");
        }
        return Collections.emptyList();
    }

    public static void execute(Player sender, String[] args) {
        try {
            int time = Integer.parseInt(args[1]);
            String content = args[2].replace("_/", " ").replace("&", "§");
            boolean keepOpen = args.length > 3 && Boolean.parseBoolean(args[3]);
            if (!args[0].equals("@all")) {
                Player target = Bukkit.getPlayer(args[0]);
                if (target == null) {
                    return;
                }
                VexViewAPI.sendFlowView(target, PlaceholderUtil.replacePlaceholders(content, target), time, keepOpen);
                return;
            }
            Bukkit.getWorlds().forEach(world -> world.getPlayers().forEach(player ->
                    VexViewAPI.sendFlowView(player, PlaceholderUtil.replacePlaceholders(content, player), time, keepOpen)));
        } catch (Exception e) {
            if (sender == null) {
                Bukkit.getConsoleSender().sendMessage("§c" + Lang.COMMAND_ILLEGAL_ARGS_FLOWVIEW);
                return;
            }
            sender.sendMessage("§c" + Lang.COMMAND_ILLEGAL_ARGS_FLOWVIEW);
        }
    }
}
