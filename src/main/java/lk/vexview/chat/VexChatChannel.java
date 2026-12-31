package lk.vexview.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lk.vexview.network.ChatManager;
import org.bukkit.entity.Player;

public class VexChatChannel {
    private String name;
    private List<UUID> whiteList = null;
    private List<UUID> blackList = new ArrayList<UUID>();

    public VexChatChannel(String name) {
        this.name = name;
    }

    public void setWhiteList(boolean enabled) {
        if (enabled) {
            this.whiteList = new ArrayList<UUID>();
            return;
        }
        this.whiteList = null;
    }

    public void addWhitePlayer(Player player) {
        if (this.whiteList == null) {
            throw new UnsupportedOperationException("此聊天频道并未开启白名单机制！");
        }
        this.whiteList.add(player.getUniqueId());
    }

    public void removeWhitePlayer(Player player) {
        if (this.whiteList == null) {
            throw new UnsupportedOperationException("此聊天频道并未开启白名单机制！");
        }
        this.whiteList.remove(player.getUniqueId());
    }

    public List<UUID> getWhiteList() {
        return this.whiteList;
    }

    public boolean isWhiteEnable() {
        return this.whiteList != null;
    }

    public void addBlackPlayer(Player player) {
        this.blackList.add(player.getUniqueId());
    }

    public void removeBlackPlayer(Player player) {
        this.blackList.remove(player.getUniqueId());
    }

    public List<UUID> getBlackList() {
        return this.blackList;
    }

    public String getName() {
        return this.name;
    }

    public final void sendToChannel(String message) {
        ChatManager.sendToAll(message, this.name);
    }

    public boolean equals(Object candidate) {
        if (candidate instanceof VexChatChannel) {
            candidate = (VexChatChannel)candidate;
            return ((VexChatChannel)candidate).name.equals(this.name);
        }
        return false;
    }
}
