package lk.vexview.scoreboard;

import java.util.function.BiFunction;
import lk.vexview.gui.components.VexText;
import org.bukkit.entity.Player;

public class VexScoreBoard {
    public String name;
    private BiFunction<String, Player, VexText> lineFormatter;

    public VexScoreBoard(String name, BiFunction<String, Player, VexText> biFunction) {
        this.name = name;
        this.lineFormatter = biFunction;
    }

    public final VexText refursh(String line, Player player) {
        return this.lineFormatter.apply(line, player);
    }
}

