package lk.vexview.network.packet;

public final class ChatPacket extends PacketPayload {
    public ChatPacket(String channel, String message) {
        super("chat", channel, message);
    }
}
