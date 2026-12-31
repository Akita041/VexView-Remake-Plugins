package lk.vexview.network.packet;

public final class EffectPacket extends PacketPayload {
    public EffectPacket(String data, String subType) {
        super("effects", data, subType);
    }
}
