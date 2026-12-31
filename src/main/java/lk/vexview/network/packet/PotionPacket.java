package lk.vexview.network.packet;

public final class PotionPacket extends PacketPayload {
    public PotionPacket(String data, String subType) {
        super("potion", data, subType);
    }
}
