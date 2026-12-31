package lk.vexview.core.protocol.v3;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import java.util.Objects;
import java.util.UUID;

public record Envelope(ProtocolVersion protocol, String type, String subType, UUID requestId, JsonElement data) {
    public Envelope {
        protocol = Objects.requireNonNull(protocol, "protocol");
        type = Objects.requireNonNull(type, "type");
        subType = Objects.requireNonNull(subType, "subType");
        requestId = Objects.requireNonNull(requestId, "requestId");
        data = data == null ? JsonNull.INSTANCE : data.deepCopy();
    }

    @Override
    public JsonElement data() {
        return this.data.deepCopy();
    }
}
