package lk.vexview.core.perfuilder;

import java.util.ArrayList;
import java.util.List;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.protocol.serializer.ComponentSerializer;

public class GuiBuilder {
    private final List<VexComponent> components = new ArrayList<VexComponent>();
    private int width = 240;
    private int height = 160;
    private String title = "";

    public GuiBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    public GuiBuilder title(String title) {
        this.title = title;
        return this;
    }

    public GuiBuilder add(VexComponent vexComponent) {
        this.components.add(vexComponent);
        return this;
    }

    public String build() {
        StringBuilder stringBuilder = new StringBuilder(2048);
        stringBuilder.append(this.width).append("_").append(this.height).append("_").append(this.title);
        for (VexComponent vexComponent : this.components) {
            if (!(vexComponent instanceof VexComponent)) continue;
            stringBuilder.append(ComponentSerializer.serialize(vexComponent));
        }
        return stringBuilder.toString();
    }

    public int getComponentCount() {
        return this.components.size();
    }
}
