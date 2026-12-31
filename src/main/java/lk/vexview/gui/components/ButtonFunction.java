package lk.vexview.gui.components;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface ButtonFunction {
    public void run(Player player);

    default public void execute(Player player) {
        this.run(player);
    }

    default public String getCommand() {
        return "";
    }
}

