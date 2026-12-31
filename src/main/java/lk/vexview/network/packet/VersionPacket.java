package lk.vexview.network.packet;

public final class VersionPacket extends PacketPayload {
    public VersionPacket(String data, String subType) {
        super("ver", data, subType);
    }
}
