package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.misc.VexList;

public record ListDto(String id, int x, int y, int width, int height, List<ComponentDto> children,
                      int contentHeight) implements ComponentDto {
    public ListDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "list");
        ArrayList<ComponentDto.Generic> normalized = new ArrayList<>();
        for (ComponentDto child : children) {
            if (child == null) {
                throw new IllegalArgumentException("list child must not be null");
            }
            normalized.add(ComponentDto.of(child.kind(), child.id(), child.data()));
        }
        children = List.copyOf(normalized);
        if (contentHeight < 0) {
            throw new IllegalArgumentException("list content height must not be negative");
        }
    }

    @Override
    public String kind() {
        return "list";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        JsonArray jsonArray = new JsonArray();
        for (ComponentDto child : this.children) {
            JsonObject childObject = new JsonObject();
            childObject.addProperty("kind", child.kind());
            childObject.addProperty("id", child.id());
            childObject.add("data", child.data());
            jsonArray.add(childObject);
        }
        jsonObject.add("children", jsonArray);
        if (this.contentHeight != this.height) {
            jsonObject.addProperty("contentHeight", this.contentHeight);
        }
        return jsonObject;
    }

    public static ListDto from(VexList component) {
        Objects.requireNonNull(component, "component");
        ArrayList<ComponentDto> children = new ArrayList<>();
        if (component.getChildren() != null) {
            for (Object child : component.getChildren()) {
                if (!(child instanceof VexComponent vexComponent)) continue;
                children.add(ComponentDtoFactory.toDto(vexComponent));
            }
        }
        return new ListDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), children, component.getContentHeight());
    }
}
