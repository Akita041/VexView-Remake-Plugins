package lk.vexview.core.component;

import lk.vexview.gui.components.VexComponents;

public class VexCheckBox extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private boolean checked;
    private String checkColor;
    private String checkedUrl;
    private String uncheckedUrl;
    private Object hoverData;

    public VexCheckBox() {
    }

    public VexCheckBox(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public int getY() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public String getType() {
        return this.getTypeTag();
    }

    @Override
    public String getTypeTag() {
        return "checkbox";
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getText() {
        return this.text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isChecked() {
        return this.checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public String getCheckColor() {
        return this.checkColor;
    }

    public void setCheckColor(String checkColor) {
        this.checkColor = checkColor;
    }

    public String getCheckedUrl() {
        return this.checkedUrl;
    }

    public void setCheckedUrl(String checkedUrl) {
        this.checkedUrl = checkedUrl;
    }

    public String getUncheckedUrl() {
        return this.uncheckedUrl;
    }

    public void setUncheckedUrl(String uncheckedUrl) {
        this.uncheckedUrl = uncheckedUrl;
    }

    @Deprecated
    public Object getHov() {
        return this.hoverData;
    }

    @Deprecated
    public void setHov(Object hoverData) {
        this.hoverData = hoverData;
    }
}

