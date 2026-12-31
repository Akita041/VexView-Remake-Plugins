package lk.vexview.builders;

import java.util.Collections;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import lk.vexview.gui.components.ButtonFunction;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexHoverText;
import lk.vexview.gui.components.expand.VexClickableButton;
import lk.vexview.hud.VexButtonShow;

public class ButtonBuilder extends Locator {
    protected String id;
    protected ButtonFunction callback;
    protected VexHoverText hover;
    protected String focus;
    protected String background;
    protected int height;
    protected int width;
    protected String text;

    protected ButtonBuilder() {
    }

    public static ButtonBuilder builder() {
        return new ButtonBuilder();
    }

    public ButtonBuilder id(String id) {
        this.id = id;
        return this;
    }

    public ButtonBuilder background(String backgroundUrl, String hoverUrl) {
        this.background = backgroundUrl;
        this.focus = hoverUrl == null ? backgroundUrl : hoverUrl;
        return this;
    }

    @Override
    public ButtonBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    public ButtonBuilder size(int width, int height) {
        this.width = width;
        this.height = height;
        return this;
    }

    @Override
    public ButtonBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public ButtonBuilder calculateSize(int leftPadding, int rightPadding, int topPadding, int bottomPadding) {
        if (this.text == null) {
            return this.size(leftPadding + rightPadding, topPadding + bottomPadding);
        }
        AtomicInteger textWidth = new AtomicInteger();
        AtomicInteger textHeight = new AtomicInteger();
        MinecraftFontSizeCalculation.calculatedSize(textWidth, textHeight, Collections.singletonList(this.text));
        return this.size(leftPadding + rightPadding + textWidth.get(), topPadding + bottomPadding + textHeight.get());
    }

    public ButtonBuilder click(ButtonFunction buttonFunction) {
        this.callback = buttonFunction;
        return this;
    }

    public ButtonBuilder text(String text) {
        this.text = text;
        return this;
    }

    public ButtonBuilder hover(VexHoverText vexHoverText) {
        this.hover = vexHoverText;
        return this;
    }

    public ButtonBuilder unClickable(String disabledUrl) {
        ClickableButtonBuilder clickableBuilder = new ClickableButtonBuilder();
        this.copyButtonStateTo(clickableBuilder, null);
        clickableBuilder.clickable = true;
        return clickableBuilder.unClickable(disabledUrl);
    }

    public ButtonBuilder clickable(boolean clickable) {
        ClickableButtonBuilder clickableBuilder = new ClickableButtonBuilder();
        this.copyButtonStateTo(clickableBuilder, null);
        return clickableBuilder.clickable(clickable);
    }

    public VexButton build() {
        this.checkup();
        VexButton vexButton = new VexButton(this.id, this.text, this.background, this.focus, this.xOffset, this.yOffset, this.width, this.height);
        if (this.callback != null) {
            vexButton.setFunction(this.callback);
        }
        if (this.hover != null) {
            vexButton.setHover(this.hover);
        }
        return vexButton;
    }

    protected void checkup() {
        Objects.requireNonNull(this.id, "Button id unset");
        Objects.requireNonNull(this.background, "Button background unset");
        Objects.requireNonNull(this.focus, "Button focus unset");
    }

    public VexButtonShow toHud(String id, int time, int z) {
        this.checkup();
        VexButton vexButton = new VexButton(this.id, this.text, this.background, this.focus, this.xOffset, this.yOffset, this.width, this.height);
        if (this.callback != null) {
            vexButton.setFunction(this.callback);
        }
        if (this.hover != null) {
            vexButton.setHover(this.hover);
        }
        return new VexButtonShow(id, vexButton, time, z);
    }

    @Override
    public ButtonBuilder copy(Locator locator) {
        ButtonBuilder buttonBuilder = new ButtonBuilder();
        this.copyButtonStateTo(buttonBuilder, locator);
        return buttonBuilder;
    }

    protected final void copyButtonStateTo(ButtonBuilder buttonBuilder, Locator locator) {
        this.copyLocationTo(buttonBuilder, locator);
        buttonBuilder.id = this.id;
        buttonBuilder.callback = this.callback;
        buttonBuilder.hover = this.hover;
        buttonBuilder.focus = this.focus;
        buttonBuilder.background = this.background;
        buttonBuilder.height = this.height;
        buttonBuilder.width = this.width;
        buttonBuilder.text = this.text;
    }

    static final class ClickableButtonBuilder extends ButtonBuilder {
        protected boolean clickable;
        private String disabledImage;

        ClickableButtonBuilder() {
        }

        @Override
        public final ButtonBuilder clickable(boolean clickable) {
            this.clickable = clickable;
            return this;
        }

        @Override
        public final VexButton build() {
            this.checkup();
            Objects.requireNonNull(this.disabledImage, "Unclickable Image unset");
            VexClickableButton vexClickableButton = new VexClickableButton(this.id, this.text, this.background, this.focus, this.disabledImage, this.xOffset, this.yOffset, this.width, this.height, this.clickable);
            if (this.callback != null) {
                vexClickableButton.setFunction(this.callback);
            }
            if (this.hover != null) {
                vexClickableButton.setHover(this.hover);
            }
            return vexClickableButton;
        }

        @Override
        public final ButtonBuilder unClickable(String disabledUrl) {
            this.disabledImage = disabledUrl;
            return this;
        }

        private ClickableButtonBuilder copyClickableState(Locator locator) {
            ClickableButtonBuilder copy = new ClickableButtonBuilder();
            this.copyButtonStateTo(copy, locator);
            copy.clickable = this.clickable;
            copy.disabledImage = this.disabledImage;
            return copy;
        }

        @Override
        public final ClickableButtonBuilder copy(Locator locator) {
            return this.copyClickableState(locator);
        }
    }
}
