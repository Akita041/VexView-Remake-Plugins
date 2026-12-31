package lk.vexview.core.protocol;

public class VexPacket {
    private final String packetType;
    private final String packetSubType;
    private final String packetData;

    public VexPacket(String packetType, String packetSubType, String packetData) {
        this.packetType = packetType != null ? packetType : "";
        this.packetSubType = packetSubType != null ? packetSubType : "";
        this.packetData = packetData != null ? packetData : "";
    }

    public VexPacket(PacketType packetType, String packetSubType, String packetData) {
        this(packetType.getType(), packetSubType, packetData);
    }

    public String getPacketType() {
        return this.packetType;
    }

    public String getPacketSubType() {
        return this.packetSubType;
    }

    public String getPacketData() {
        return this.packetData;
    }

    @Override
    public String toString() {
        return "VexPacket{type=" + this.packetType + ", sub=" + this.packetSubType + "}";
    }

    @Override
    public boolean equals(Object candidate) {
        if (this == candidate) {
            return true;
        }
        if (!(candidate instanceof VexPacket)) {
            return false;
        }
        VexPacket other = (VexPacket) candidate;
        return this.packetType.equals(other.packetType)
                && this.packetSubType.equals(other.packetSubType)
                && this.packetData.equals(other.packetData);
    }

    @Override
    public int hashCode() {
        return this.packetType.hashCode() * 31 + this.packetSubType.hashCode();
    }
}
