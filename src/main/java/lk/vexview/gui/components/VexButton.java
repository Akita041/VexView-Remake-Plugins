package lk.vexview.gui.components;

import java.util.List;
import org.bukkit.entity.Player;

public class VexButton extends lk.vexview.core.component.button.VexButton implements DynamicComponent, ExtraComponent, HoverTextComponent, ScrollingListComponent {
    private ButtonFunction buttonFunction;

    public VexButton() {
    }

    public VexButton(String id, int x, int y, int width, int height) {
        super(id, x, y, width, height);
    }

    public VexButton(Object id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height) {
        super(String.valueOf(id), x, y, width, height);
        this.setName(text);
        this.setNormalUrl(normalUrl);
        this.setHoverUrl(hoverUrl == null ? normalUrl : hoverUrl);
    }

    @Deprecated
    public VexButton(Object id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height, VexHoverText vexHoverText) {
        this(id, text, normalUrl, hoverUrl, x, y, width, height);
        this.setHover(vexHoverText);
    }

    public VexButton(Object id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height, ButtonFunction buttonFunction) {
        this(id, text, normalUrl, hoverUrl, x, y, width, height);
        this.setFunction(buttonFunction);
    }

    public VexButton(Object id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height, ButtonFunction buttonFunction, VexHoverText vexHoverText) {
        this(id, text, normalUrl, hoverUrl, x, y, width, height, buttonFunction);
        this.setHover(vexHoverText);
    }

    public VexButton(int id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height) {
        this((Object) id, text, normalUrl, hoverUrl, x, y, width, height);
        this.setText(text);
    }

    public VexButton(int id, String text, String normalUrl, String hoverUrl, int x, int y, int width, int height, String function) {
        this(id, text, normalUrl, hoverUrl, x, y, width, height);
        this.setFunction(function);
    }

    public void setFunction(ButtonFunction buttonFunction) {
        this.buttonFunction = buttonFunction;
        super.setFunction(buttonFunction != null ? buttonFunction.getCommand() : "");
    }

    public void run(Player player) {
        if (this.buttonFunction != null) {
            this.buttonFunction.run(player);
        }
    }

    public void setId(Object id) {
        super.setId(id == null ? null : String.valueOf(id));
    }

    @Override
    public void setName(String name) {
        super.setName(name);
    }

    @Override
    public String getName() {
        return super.getName();
    }

    public void setUrl(String url) {
        super.setNormalUrl(url);
    }

    public void setUrl2(String hoverUrl) {
        super.setHoverUrl(hoverUrl);
    }

    public String getUrl() {
        return super.getNormalUrl();
    }

    public String getUrl2() {
        return super.getHoverUrl();
    }

    @Override
    public void setX(int x) {
        super.setX(x);
    }

    @Override
    public void setY(int y) {
        super.setY(y);
    }

    public void setW(int w) {
        super.setWidth(w);
    }

    public void setH(int h) {
        super.setHeight(h);
    }

    public int getW() {
        return super.getWidth();
    }

    public int getH() {
        return super.getHeight();
    }

    public void setOpen_url(String openUrl) {
        super.setOpenUrl(openUrl);
    }

    public VexHoverText getHover() {
        return super.getHov() instanceof VexHoverText hover ? hover : null;
    }

    @Override
    public void setHover(VexHoverText vexHoverText) {
        super.setHov(vexHoverText);
        setHoverText(vexHoverText == null || vexHoverText.getLines() == null
                ? "" : String.join("\n", vexHoverText.getLines()));
    }

    @Override
    public void setHover(List<String> hover) {
        this.setHover(new VexHoverText(hover == null ? List.of() : hover));
    }

    public ButtonFunction getButtonFunction() {
        return this.buttonFunction;
    }

    @Override
    public void setWebUrl(String webUrl) {
        super.setWebUrl(webUrl);
    }
}

