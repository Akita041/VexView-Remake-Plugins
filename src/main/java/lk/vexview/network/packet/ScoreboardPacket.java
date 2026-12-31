package lk.vexview.network.packet;

public final class ScoreboardPacket extends PacketPayload {
    public ScoreboardPacket(String data, String subType) {
        super("scorebroad", data, subType);
    }
}
