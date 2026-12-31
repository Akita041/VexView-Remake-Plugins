package lk.vexview.core.protocol.v3.dto.inventory;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.text.Normalizer;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;

public record InventoryUpdateDto(UUID viewInstanceId, long updateSeq, String style, int page,
                                 List<ComponentDto> components) {
    public InventoryUpdateDto {
        viewInstanceId = Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        if (updateSeq < 0L) {
            throw new IllegalArgumentException("updateSeq must be non-negative");
        }
        style = Normalizer.normalize(style == null ? "" : style, Normalizer.Form.NFC);
        if (style.isEmpty() || style.length() > 128) {
            throw new IllegalArgumentException("style is invalid");
        }
        if (page < 0) {
            throw new IllegalArgumentException("page must be non-negative");
        }
        components = List.copyOf(Objects.requireNonNull(components, "components"));
        for (ComponentDto component : components) {
            Objects.requireNonNull(component, "component");
        }
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("viewInstanceId", this.viewInstanceId.toString());
        jsonObject.addProperty("updateSeq", this.updateSeq);
        jsonObject.addProperty("style", this.style);
        jsonObject.addProperty("page", this.page);
        JsonArray jsonArray = new JsonArray();
        for (ComponentDto component : this.components) {
            JsonObject componentObject = new JsonObject();
            componentObject.addProperty("kind", component.kind());
            componentObject.addProperty("id", component.id());
            componentObject.add("data", component.data());
            jsonArray.add(componentObject);
        }
        jsonObject.add("components", jsonArray);
        return jsonObject;
    }
}
