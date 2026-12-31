package lk.vexview.command;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.config.ResourceIndex;

public final class OpenGuiCommand extends CommandBase {
    protected OpenGuiCommand() {
    }

    public List<String> tabComplete(String[] args) {
        switch (args.length) {
            case 1:
                return getOnlinePlayerNames();
            case 2:
                return ResourceIndex.guiFiles;
        }
        return new ArrayList<>();
    }
}
