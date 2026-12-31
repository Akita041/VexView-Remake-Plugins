package lk.vexview.gui.components;

import java.util.List;

public class VexCheckBox extends lk.vexview.core.component.VexCheckBox implements HoverTextComponent, ScrollingListComponent {
    public VexCheckBox() {
    }

    public VexCheckBox(int id, int x, int y, int width, int height) {
        super(String.valueOf(id), x, y, width, height);
    }

    public VexCheckBox(int id, String uncheckedUrl, String checkedUrl, int x, int y, int width, int height, boolean checked) {
        super(String.valueOf(id), x, y, width, height);
        this.setUncheckedUrl(uncheckedUrl);
        this.setCheckedUrl(checkedUrl);
        this.setChecked(checked);
    }

    public int getIdAsInt() {
        try {
            return Integer.parseInt(this.getId());
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }

    public String getUrl() {
        return this.getUncheckedUrl();
    }

    public String getUrl2() {
        return this.getCheckedUrl();
    }

    public void setUrl(String url) {
        this.setUncheckedUrl(url);
    }

    public void setUrl2(String hoverUrl) {
        this.setCheckedUrl(hoverUrl);
    }

    public VexHoverText getHover() {
        return this.getHov() instanceof VexHoverText hover ? hover : null;
    }

    @Override
    public void setHover(VexHoverText vexHoverText) {
        this.setHov(vexHoverText);
    }

    @Override
    public void setHover(List<String> hover) {
        this.setHover(new VexHoverText(hover == null ? List.of() : hover));
    }
}

