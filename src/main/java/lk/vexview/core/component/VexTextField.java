package lk.vexview.core.component;

import lk.vexview.gui.components.VexComponents;

public class VexTextField extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String placeholder;
    private int maxLength;
    private String value;
    private boolean focused;
    private boolean masked;
    private String mainColor;
    private String sideColor;
    private String typedtext;
    private Object hoverData;

    public VexTextField() {
    }

    public VexTextField(String id, int x, int y, int width, int height) {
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
        return "text_field";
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

    public String getPlaceholder() {
        return this.placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
    }

    public int getMaxLength() {
        return this.maxLength;
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isFocused() {
        return this.focused;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public boolean isMasked() {
        return this.masked;
    }

    public void setMasked(boolean masked) {
        this.masked = masked;
    }

    public String getMainColor() {
        return this.mainColor;
    }

    public void setMainColor(String mainColor) {
        this.mainColor = mainColor;
    }

    public String getSideColor() {
        return this.sideColor;
    }

    public void setSideColor(String sideColor) {
        this.sideColor = sideColor;
    }

    public String getTypedtext() {
        return this.typedtext;
    }

    public void setTypedtext(String typedText) {
        this.typedtext = typedText;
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
