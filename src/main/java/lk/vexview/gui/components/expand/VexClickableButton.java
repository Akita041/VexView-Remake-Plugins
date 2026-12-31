package lk.vexview.gui.components.expand;

import lk.vexview.gui.components.VexButton;

public class VexClickableButton extends VexButton {
    private String disabledUrl;
    private boolean clickable;

    public VexClickableButton(Object id, String text, String normalUrl, String hoverUrl, String disabledUrl, int x, int y, int width, int height, boolean clickable) {
        super(id != null ? id.toString() : "", x, y, width, height);
        this.setText(text);
        this.setImageUrl(normalUrl);
        this.setUrl2(hoverUrl == null ? normalUrl : hoverUrl);
        this.disabledUrl = disabledUrl;
        this.clickable = clickable;
    }

    public boolean isClickable() {
        return this.clickable;
    }

    public void setClickable(boolean clickable) {
        this.clickable = clickable;
    }

    @Override
    public boolean isEnabled() {
        return super.isEnabled() && this.clickable;
    }

    public String getUrl3() {
        return this.disabledUrl;
    }
}

