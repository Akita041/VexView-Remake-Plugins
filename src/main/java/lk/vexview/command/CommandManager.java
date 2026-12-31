package lk.vexview.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lk.vexview.api.VexViewAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class CommandManager {
    private static final OpenGuiCommand openGui = new OpenGuiCommand();
    private static final SendHudCommand sendHud = new SendHudCommand();
    private static final VexItemCommand vexItem = new VexItemCommand();
    private static final VexTagCommand vexTag = new VexTagCommand();
    private static final FlowViewCommand flowView = new FlowViewCommand();
    private static final ReloadCommand reload = new ReloadCommand();

    private CommandManager() {
    }

    public static List<String> tabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
            switch (command.getName()) {
                case "opengui":
                    return openGui.tabComplete(args);
                case "sendhud":
                    return sendHud.tabComplete(args);
                case "vexitem": {
                    switch (args.length) {
                        case 1:
                            return Arrays.asList("preview", "backimage", "tipheight");
                        case 2:
                            switch (args[0]) {
                                case "preview":
                                    return Arrays.asList("true", "false");
                                case "backimage":
                                    return Collections.singletonList("[local]");
                                case "tipheight":
                                    return Collections.singletonList("50");
                            }
                    }
                    return new ArrayList<>();
                }
                case "vextag":
                    return vexTag.tabComplete(player, args);
                case "flowview":
                    return flowView.tabComplete(args);
                case "removehud":
                    return sendHud.tabCompleteRemove(args);
            }
        }
        return Collections.emptyList();
    }

    public static void execute(Player player, Command command, String label, String[] args) {
        switch (label) {
            case "opengui": {
                Player target = Bukkit.getPlayer(args[0]);
                if (target != null) {
                    VexViewAPI.openGui(target, args[1]);
                }
                return;
            }
            case "flowview":
                FlowViewCommand.execute(player, args);
                return;
            case "vexreload":
                ReloadCommand.reload(player, true);
                return;
            case "sendhud":
                sendHud.execute(player, args);
                return;
            case "vexitem":
                VexItemCommand.execute(player, args);
                return;
            case "vextag":
                vexTag.execute(player, args);
                return;
            case "removehud":
                SendHudCommand.removeHud(args, player);
        }
    }

    public static void execute(CommandSender sender, Command command, String label, String[] args) {
        switch (label) {
            case "opengui": {
                Player target = Bukkit.getPlayer(args[0]);
                if (target != null) {
                    VexViewAPI.openGui(target, args[1]);
                }
                return;
            }
            case "flowview":
                FlowViewCommand.execute(null, args);
                return;
            case "vexreload":
                ReloadCommand.reload(null, false);
                return;
            case "sendhud":
                sendHud.executeConsole(args);
                return;
            case "vexitem": {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("§c该命令只能由玩家执行");
                    break;
                }
                VexItemCommand.execute((Player) sender, args);
                return;
            }
            case "vextag": {
                if (!(sender instanceof Player)) {
                    sender.sendMessage("§c该命令只能由玩家执行");
                    break;
                }
                vexTag.execute((Player) sender, args);
                return;
            }
            case "removehud":
                SendHudCommand.removeHud(args, null);
        }
    }
}
