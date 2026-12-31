package lk.vexview.command;

import lk.vexview.item.VexItemStack;
import org.bukkit.entity.Player;

public final class VexItemCommand extends CommandBase {
    protected VexItemCommand() {
    }

    public static void execute(Player player, String[] args) {
        if (player.getInventory().getItemInMainHand() == null) {
            return;
        }
        switch (args[0]) {
            case "preview": {
                if (args.length <= 1 || !Boolean.parseBoolean(args[1])) break;
                var item = player.getInventory().getItemInMainHand();
                player.getInventory().setItemInMainHand(VexItemStack.of(item).previewItem().build());
                return;
            }
            case "backimage": {
                if (args.length <= 1 || !args[1].contains("[local]")) break;
                var item = player.getInventory().getItemInMainHand();
                player.getInventory().setItemInMainHand(VexItemStack.of(item).setBack(args[1]).build());
                return;
            }
            case "tipheight": {
                if (args.length <= 1 || !args[1].matches("[0-9]+")) break;
                int height = Integer.parseInt(args[1]);
                var item = player.getInventory().getItemInMainHand();
                player.getInventory().setItemInMainHand(VexItemStack.of(item).setHeight(height).build());
            }
        }
    }
}
