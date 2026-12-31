package lk.vexview.gui.components;

import java.util.List;

public class VexTextField extends lk.vexview.core.component.VexTextField implements HoverTextComponent {
    public String typedtext;

    public VexTextField() {
    }

    public VexTextField(int x, int y, int width, int height, int maxLength, int id) {
        this(x, y, width, height, maxLength, id, "");
    }

    public VexTextField(int x, int y, int width, int height, int maxLength, int id, String value) {
        super(String.valueOf(id), x, y, width, height);
        this.setMaxLength(maxLength);
        this.setValue(value == null ? "" : value);
        this.typedtext = value == null ? "" : value;
    }

    @Override
    public void setValue(String value) {
        value = value == null ? "" : value;
        super.setValue(value);
        this.typedtext = value;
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

    public String getTypedText() {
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

    public VexHoverText getHover() {
        return this.getHov() instanceof VexHoverText hover ? hover : null;
    }
}

