package lk.vexview.core.component.button;

import lk.vexview.gui.components.VexComponents;

public class VexButton extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String text;
    private String hoverText;
    private String imageUrl;
    private String function;
    private String name;
    private String openUrl;
    private String hoverUrl;
    private String disabledUrl;
    private Object hoverData;
    private boolean disabled;

    public VexButton() {
    }

    public VexButton(String id, int x, int y, int width, int height) {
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
        return "button";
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

    public String getHoverText() {
        return this.hoverText;
    }

    public void setHoverText(String hoverText) {
        this.hoverText = hoverText;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getNormalUrl() {
        return this.imageUrl;
    }

    public void setNormalUrl(String normalUrl) {
        this.imageUrl = normalUrl;
    }

    public String getHoverUrl() {
        return this.hoverUrl;
    }

    public void setHoverUrl(String hoverUrl) {
        this.hoverUrl = hoverUrl;
    }

    public String getDisabledUrl() {
        return this.disabledUrl;
    }

    public void setDisabledUrl(String disabledUrl) {
        this.disabledUrl = disabledUrl;
    }

    public String getFunction() {
        return this.function;
    }

    public void setFunction(String function) {
        this.function = function;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOpenUrl() {
        return this.openUrl;
    }

    public void setOpenUrl(String openUrl) {
        this.openUrl = openUrl;
    }

    public String getWebUrl() {
        return this.openUrl;
    }

    public void setWebUrl(String webUrl) {
        this.openUrl = webUrl;
    }

    public boolean isDisabled() {
        return this.disabled;
    }

    public boolean isEnabled() {
        return !this.disabled;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    public void setEnabled(boolean enabled) {
        this.disabled = !enabled;
    }

    @Deprecated
    public Object getHov() {
        return this.hoverData;
    }

    @Deprecated
    public void setHov(Object hoverData) {
        this.hoverData = hoverData;
    }

    @Deprecated
    public void setHover(Object hover) {
    }
}

