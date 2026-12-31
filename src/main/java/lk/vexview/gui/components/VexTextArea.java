package lk.vexview.gui.components;

import java.util.ArrayList;
import java.util.List;

public class VexTextArea extends lk.vexview.core.component.VexTextArea implements HoverTextComponent {
    public List<String> typedtext = new ArrayList<String>();
    protected int main_color = -16777216;
    protected int side_color = -6250336;

    public VexTextArea() {
    }

    public VexTextArea(int x, int y, int width, int height, int maxLength, int id) {
        this(x, y, width, height, maxLength, id, List.of());
    }

    public VexTextArea(int x, int y, int width, int height, int maxLength, int id, List<String> lines) {
        super(String.valueOf(id), x, y, width, height);
        this.setMaxLength(maxLength);
        ArrayList<String> inputLines = lines == null ? new ArrayList<String>() : new ArrayList<String>(lines);
        this.setValue(String.join("\n", inputLines));
        this.typedtext = inputLines;
    }

    @Override
    public void setValue(String value) {
        value = value == null ? "" : value;
        super.setValue(value);
        this.typedtext = value.isEmpty() ? new ArrayList<String>() : new ArrayList<String>(List.of(value.split("\\n", -1)));
    }

    public int getComponentId() {
        return Integer.parseInt(super.getId());
    }

    public int getIntId() {
        try {
            return Integer.parseInt(super.getId());
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }

    public int getIdAsInt() {
        return this.getIntId();
    }

    public int getMaxString() {
        return this.getMaxLength();
    }

    public List<String> getTypedText() {
        return this.typedtext;
    }

    @Override
    public void setHover(VexHoverText vexHoverText) {
        this.setHov(vexHoverText);
    }

    @Override
    public void setHover(List<String> hover) {
        this.setHover(new VexHoverText(hover == null ? List.of() : hover));
    }

    public int getMain_color() {
        return this.main_color;
    }

    public int getSide_color() {
        return this.side_color;
    }

    public VexHoverText getHover() {
        return this.getHov() instanceof VexHoverText hover ? hover : null;
    }
}

