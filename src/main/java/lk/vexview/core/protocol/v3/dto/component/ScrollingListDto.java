package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lk.vexview.core.component.VexScrollingList;

public record ScrollingListDto(String id, int x, int y, int width, int height, List<String> items, int scrollPosition,
                               int visibleItemCount, int itemHeight, String itemColor) implements ComponentDto {
    public ScrollingListDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "scrolling_list");
        ArrayList<String> normalized = new ArrayList<>();
        if (items != null) {
            for (Object item : items) {
                normalized.add(DtoSupport.nullToEmpty(String.valueOf(item)));
            }
        }
        items = List.copyOf(normalized);
        if (scrollPosition < 0 || visibleItemCount < 0 || itemHeight < 0) {
            throw new IllegalArgumentException("scrolling list bounds must be non-negative");
        }
        itemColor = DtoSupport.nullToEmpty(itemColor);
    }

    @Override
    public String kind() {
        return "scrolling_list";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        JsonArray jsonArray = new JsonArray();
        for (String item : this.items) {
            jsonArray.add(item);
        }
        jsonObject.add("items", jsonArray);
        jsonObject.addProperty("scrollPosition", this.scrollPosition);
        jsonObject.addProperty("visibleItemCount", this.visibleItemCount);
        jsonObject.addProperty("itemHeight", this.itemHeight);
        jsonObject.addProperty("itemColor", this.itemColor);
        return jsonObject;
    }

    public static ScrollingListDto from(VexScrollingList component) {
        Objects.requireNonNull(component, "component");
        return new ScrollingListDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getItems(), component.getScrollPosition(),
                component.getVisibleItemCount(), component.getItemHeight(), component.getItemColor());
    }
}
