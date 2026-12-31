package lk.vexview.network.packet;

/**
 * Base class for the legacy (non-V3) string-based packet payloads.
 * Fields mirror the old VexPacket wire format: {@code type}/{@code data}/{@code sub_type}.
 */
public abstract class PacketPayload {
    public String type = "unknow";
    public String data = "";
    public String sub_type = "";

    public PacketPayload(String type, String data, String subType) {
        this.type = type;
        this.data = data;
        this.sub_type = subType;
    }

    public String getType() {
        return this.type;
    }
}
