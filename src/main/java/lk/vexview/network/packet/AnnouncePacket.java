package lk.vexview.network.packet;

import lk.vexview.announce.AnnounceType;

public final class AnnouncePacket extends PacketPayload {
    public AnnouncePacket(String text, AnnounceType announceType) {
        super("announce", text, announceType.toString());
    }
}
