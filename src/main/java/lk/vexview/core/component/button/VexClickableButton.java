package lk.vexview.core.component.button;

public class VexClickableButton extends VexButton {
    private String disabledImageUrl;
    private boolean clickable;

    public VexClickableButton() {
    }

    public VexClickableButton(int id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height, String disabledUrl, boolean clickable) {
        super(String.valueOf(id), x, y, width, height);
        this.setText(text);
        this.setHoverText(normalUrl);
        this.setImageUrl(hoverUrl);
        this.disabledImageUrl = disabledUrl;
        this.clickable = clickable;
    }

    public String getUrl3() {
        return this.disabledImageUrl;
    }

    public void setUrl3(String disabledUrl) {
        this.disabledImageUrl = disabledUrl;
    }

    public boolean isClickable() {
        return this.clickable;
    }

    public void setClickable(boolean clickable) {
        this.clickable = clickable;
    }

    @Override
    public String getTypeTag() {
        return "clickable_button";
    }
}

