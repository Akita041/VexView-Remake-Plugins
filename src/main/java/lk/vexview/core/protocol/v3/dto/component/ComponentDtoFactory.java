package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.util.Objects;
import lk.vexview.core.component.VexCheckBox;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.VexHoverText;
import lk.vexview.core.component.VexScrollingList;
import lk.vexview.core.component.VexSlot;
import lk.vexview.core.component.VexTextArea;
import lk.vexview.core.component.VexTextField;
import lk.vexview.core.component.button.VexButton;
import lk.vexview.core.component.button.VexClickableButton;
import lk.vexview.core.component.entity.VexEntityDraw;
import lk.vexview.core.component.entity.VexPlayerDraw;
import lk.vexview.core.component.image.VexBase64Image;
import lk.vexview.core.component.image.VexGifImage;
import lk.vexview.core.component.image.VexImage;
import lk.vexview.core.component.image.VexMcImage;
import lk.vexview.core.component.misc.VexList;
import lk.vexview.core.component.misc.VexSplitImage;
import lk.vexview.core.component.text.VexText;

public final class ComponentDtoFactory {
    private ComponentDtoFactory() {
    }

    public static ComponentDto toDto(VexComponent component) {
        Objects.requireNonNull(component, "component must not be null");
        if (component instanceof VexClickableButton clickableButton) {
            return ClickableButtonDto.from(clickableButton);
        }
        if (component instanceof VexButton button) {
            return ButtonDto.from(button);
        }
        if (component instanceof VexText text) {
            return TextDto.from(text);
        }
        if (component instanceof VexCheckBox checkBox) {
            return CheckBoxDto.from(checkBox);
        }
        if (component instanceof VexTextField textField) {
            return TextFieldDto.from(textField);
        }
        if (component instanceof VexTextArea textArea) {
            return TextAreaDto.from(textArea);
        }
        // The public legacy image wrappers all derive from VexImage.
        if (component instanceof lk.vexview.gui.components.expand.VexGifImage gif) {
            return new GifImageDto(gif.getId(), gif.getX(), gif.getY(), gif.getWidth(), gif.getHeight(),
                    gif.getUrl(), 0, Math.max(0, gif.interval), gif.getImageWidth(), gif.getImageHeight());
        }
        if (component instanceof lk.vexview.gui.components.expand.VexMcImage mc) {
            return new McImageDto(mc.getId(), mc.getX(), mc.getY(), mc.getWidth(), mc.getHeight(),
                    mc.getUrl(), mc.w, mc.h, mc.u, mc.v, mc.uWidth, mc.vHeight);
        }
        if (component instanceof lk.vexview.gui.components.expand.VexSplitImage crop) {
            return new SplitImageDto(crop.getId(), crop.getX(), crop.getY(), crop.getWidth(), crop.getHeight(),
                    crop.getUrl(), crop.u, crop.v, crop.uWidth, crop.vHeight, crop.w, crop.h, true);
        }
        if (component instanceof VexImage image) {
            return ImageDto.from(image);
        }
        if (component instanceof VexBase64Image base64Image) {
            return Base64ImageDto.from(base64Image);
        }
        if (component instanceof VexGifImage gifImage) {
            return GifImageDto.from(gifImage);
        }
        if (component instanceof VexMcImage mcImage) {
            return McImageDto.from(mcImage);
        }
        if (component instanceof VexSplitImage splitImage) {
            return SplitImageDto.from(splitImage);
        }
        if (component instanceof VexSlot slot) {
            return SlotDto.from(slot);
        }
        if (component instanceof VexScrollingList scrollingList) {
            return ScrollingListDto.from(scrollingList);
        }
        if (component instanceof VexHoverText hoverText) {
            return HoverTextDto.from(hoverText);
        }
        if (component instanceof VexPlayerDraw playerDraw) {
            return PlayerDrawDto.from(playerDraw);
        }
        if (component instanceof VexEntityDraw entityDraw) {
            return EntityDrawDto.from(entityDraw);
        }
        if (component instanceof VexList list) {
            return ListDto.from(list);
        }
        JsonObject data = new JsonObject();
        if (component instanceof lk.vexview.gui.components.VexScrollingList list) {
            data.addProperty("contentHeight", Math.max(list.getHeight(), list.getFullHeight()));
        }
        DtoSupport.writeBounds(data, component.getX(), component.getY(), component.getWidth(), component.getHeight());
        return ComponentDto.of(component.getTypeTag(), component.getId(), data);
    }
}
