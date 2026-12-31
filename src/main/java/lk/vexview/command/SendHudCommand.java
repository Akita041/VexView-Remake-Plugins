package lk.vexview.command;

import java.util.ArrayList;
import java.io.File;
import lk.vexview.Main;
import java.util.Collections;
import java.util.List;
import lk.vexview.api.VexViewAPI;
import lk.vexview.config.ButtonLoader;
import lk.vexview.config.ImageLoader;
import lk.vexview.config.ResourceIndex;
import lk.vexview.config.TextLoader;
import lk.vexview.lang.Lang;
import lk.vexview.manager.PlaceholderUtil;
import lk.vexview.hud.VexButtonShow;
import lk.vexview.hud.VexImageShow;
import lk.vexview.hud.VexShow;
import lk.vexview.hud.VexTextShow;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class SendHudCommand extends CommandBase {
    protected SendHudCommand() {
    }

    public List<String> tabComplete(String[] args) {
        switch (args.length) {
            case 1:
                return List.of("image", "text", "button");
            case 2:
                switch (args[0]) {
                    case "image":
                        return ResourceIndex.imageFiles;
                    case "text":
                        return ResourceIndex.textFiles;
                    case "button":
                        return ResourceIndex.buttonFiles;
                }
                return new ArrayList<>();
            case 3:
                return getOnlinePlayerNames("@all");
            case 5:
                return Collections.singletonList("1");
            case 4:
            case 6:
            case 7:
                return Collections.singletonList("0");
        }
        return new ArrayList<>();
    }

    public List<String> tabCompleteRemove(String[] args) {
        switch (args.length) {
            case 1:
                return getOnlinePlayerNames("@all");
            case 2:
                return Collections.singletonList("<id>");
        }
        return Collections.emptyList();
    }

    public static void removeHud(String[] args, Player sender) {
        if (args.length != 2) {
            (sender == null ? Bukkit.getConsoleSender() : sender).sendMessage("§c/removehud <玩家|@all> <id>");
            return;
        }
        try {
            if (!args[0].equals("@all")) {
                String targetName = sender == null ? args[0] : PlaceholderUtil.replacePlaceholders(args[0], sender);
                Player target = Bukkit.getPlayer(targetName);
                if (target == null) {
                    return;
                }
                VexViewAPI.removeHUD(target, args[1]);
                return;
            }
            Bukkit.getWorlds().forEach(world -> world.getPlayers().forEach(player -> VexViewAPI.removeHUD(player, args[1])));
        } catch (Exception e) {
            Bukkit.getLogger().warning("[VexView-Remake] 移除HUD时出现异常: " + e.getMessage());
        }
    }

    private static VexShow buildShow(String type, String file, String id, int ticks) {
        if (!List.of("image", "text", "button").contains(type)) {
            throw new IllegalArgumentException("HUD 类型应为 image、text 或 button");
        }
        var root = new File(Main.path, type).toPath().toAbsolutePath().normalize();
        var config = root.resolve(file + ".yml").normalize();
        if (!config.startsWith(root) || !config.toFile().isFile()) {
            throw new IllegalArgumentException("找不到 HUD 配置 " + file + ".yml");
        }
        return switch (type) {
            case "image" -> new VexImageShow(id, ImageLoader.loadImages(List.of(file)).get(0), ticks);
            case "text" -> {
                var texts = TextLoader.loadTexts(List.of(file));
                if (texts.isEmpty()) throw new IllegalArgumentException("HUD 文本不能为空");
                var text = texts.get(0);
                yield new VexTextShow(id, text.getX(), text.getY(), text.getText(), ticks, text.getScale());
            }
            case "button" -> new VexButtonShow(id, ButtonLoader.loadButtons(List.of(file)).get(0), ticks);
            default -> throw new IllegalArgumentException(type);
        };
    }

    private void send(String[] args, Player sender) {
        var output = sender == null ? Bukkit.getConsoleSender() : sender;
        if (args.length != 5 && args.length != 7) {
            output.sendMessage(Lang.COMMAND_SENDHUD_ARGS);
            return;
        }
        try {
            int ticks = Integer.parseInt(args[4]);
            boolean relative = args.length == 7;
            double x = relative ? Double.parseDouble(args[5]) : 0;
            double y = relative ? Double.parseDouble(args[6]) : 0;
            if (!(x >= 0 && x <= 1 && y >= 0 && y <= 1)) {
                throw new IllegalArgumentException("HUD 相对坐标必须在 0 到 1 之间");
            }
            var show = buildShow(args[0], args[1], args[3], ticks);
            java.util.function.Consumer<Player> deliver = target -> {
                if (relative) VexViewAPI.sendHUD(target, show, x, y);
                else VexViewAPI.sendHUD(target, show);
            };
            if ("@all".equals(args[2])) {
                Bukkit.getOnlinePlayers().forEach(deliver);
            } else {
                Player target = Bukkit.getPlayer(sender == null ? args[2] : PlaceholderUtil.replacePlaceholders(args[2], sender));
                if (target == null) throw new IllegalArgumentException("玩家不在线 " + args[2]);
                deliver.accept(target);
            }
        } catch (NumberFormatException ex) {
            output.sendMessage(Lang.COMMAND_SENDHUD_ARGS);
        } catch (IllegalArgumentException ex) {
            output.sendMessage("§c" + ex.getMessage());
        }
    }

    public void execute(Player player, String[] args) {
        send(args, player);
    }

    public void executeConsole(String[] args) {
        send(args, null);
    }
}
