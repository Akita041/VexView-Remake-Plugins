package lk.vexview.core.protocol.v3;

public enum Channel {
    NORMAL("vexview:normal"),
    CHAT("vexview:chat"),
    BASE64("vexview:base64"),
    BASE64_HUD("vexview:base64hud");

    private final String channelId;

    Channel(String channelId) {
        this.channelId = channelId;
    }

    public final String channelId() {
        return this.channelId;
    }

    public static Channel fromChannelId(String channelId) {
        if (channelId == null) {
            throw new IllegalArgumentException("channel id must not be null");
        }
        for (Channel channel : Channel.values()) {
            if (!channel.channelId.equals(channelId)) continue;
            return channel;
        }
        throw new IllegalArgumentException("unknown V3 channel: " + channelId);
    }
}
