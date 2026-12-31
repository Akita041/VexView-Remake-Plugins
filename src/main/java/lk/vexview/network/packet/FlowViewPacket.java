package lk.vexview.network.packet;

public final class FlowViewPacket extends PacketPayload {
    public FlowViewPacket(String data) {
        super("flowview", data, "null");
    }
}
