package lk.vexview.core.protocol;

public class VexPacket {
    private final String packetType;
    private final String packetSubType;
    private final String packetData;

    public VexPacket(String type, String subType, String data) {
        this.packetType = type != null ? type : "";
        this.packetSubType = subType != null ? subType : "";
        this.packetData = data != null ? data : "";
    }

    public VexPacket(PacketType type, String subType, String data) {
        this(type.getType(), subType, data);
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
        if (!(candidate instanceof VexPacket other)) {
            return false;
        }
        return this.packetType.equals(other.packetType)
                && this.packetSubType.equals(other.packetSubType)
                && this.packetData.equals(other.packetData);
    }

    @Override
    public int hashCode() {
        return this.packetType.hashCode() * 31 + this.packetSubType.hashCode();
    }
}
