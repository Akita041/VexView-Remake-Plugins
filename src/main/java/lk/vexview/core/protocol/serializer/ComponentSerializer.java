package lk.vexview.core.protocol.serializer;

import lk.vexview.core.component.VexCheckBox;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.VexHoverText;
import lk.vexview.core.component.VexScrollingList;
import lk.vexview.core.component.VexSlot;
import lk.vexview.core.component.VexTextArea;
import lk.vexview.core.component.VexTextField;
import lk.vexview.core.component.button.VexButton;
import lk.vexview.core.component.entity.VexEntityDraw;
import lk.vexview.core.component.entity.VexPlayerDraw;
import lk.vexview.core.component.image.VexBase64Image;
import lk.vexview.core.component.image.VexGifImage;
import lk.vexview.core.component.image.VexImage;
import lk.vexview.core.component.image.VexMcImage;
import lk.vexview.core.component.misc.VexList;
import lk.vexview.core.component.misc.VexSplitImage;
import lk.vexview.core.component.text.VexText;

public final class ComponentSerializer {
    private ComponentSerializer() {
    }

    public static String serialize(VexComponent component) {
        if (component == null) {
            return "";
        }
        return switch (component.getTypeTag()) {
            case "button" -> {
                VexButton button = (VexButton) component;
                StringBuilder sb = new StringBuilder();
                sb.append("[but]id:").append(component.getId())
                        .append(",x:").append(component.getX())
                        .append(",y:").append(component.getY())
                        .append(",width:").append(component.getWidth())
                        .append(",height:").append(component.getHeight())
                        .append(",name:").append(nullToEmpty(button.getName()))
                        .append(",text:").append(nullToEmpty(button.getText()))
                        .append(",image:").append(nullToEmpty(button.getNormalUrl()))
                        .append(",normalUrl:").append(nullToEmpty(button.getNormalUrl()))
                        .append(",hoverUrl:").append(nullToEmpty(button.getHoverUrl()))
                        .append(",disabledUrl:").append(nullToEmpty(button.getDisabledUrl()))
                        .append(",enabled:").append(button.isEnabled())
                        .append(",webUrl:").append(nullToEmpty(button.getWebUrl()));
                if (!isEmpty(button.getHoverText())) {
                    sb.append(",hover:").append(button.getHoverText());
                }
                if (!isEmpty(button.getFunction())) {
                    sb.append(",function:").append(button.getFunction());
                }
                yield sb.toString();
            }
            case "text" -> {
                VexText text = (VexText) component;
                StringBuilder sb = new StringBuilder("[txt]id:").append(component.getId())
                        .append(",x:").append(component.getX())
                        .append(",y:").append(component.getY())
                        .append(",text:").append(nullToEmpty(text.getContent()))
                        .append(",scale:").append(text.getScale())
                        .append(",shadow:").append(text.isShadow())
                        .append(",color:").append(nullToEmpty(text.getColor()))
                        .append(",align:").append(nullToEmpty(text.getAlign()));
                if (text.getLines() != null && !text.getLines().isEmpty()) {
                    sb.append(",lines:");
                    for (int i = 0; i < text.getLines().size(); ++i) {
                        if (i > 0) {
                            sb.append("\\n");
                        }
                        sb.append(nullToEmpty(text.getLines().get(i)));
                    }
                }
                if (text.getHoverLines() != null && !text.getHoverLines().isEmpty()) {
                    sb.append(",hover:");
                    for (int i = 0; i < text.getHoverLines().size(); ++i) {
                        if (i > 0) {
                            sb.append("\\n");
                        }
                        sb.append(nullToEmpty(text.getHoverLines().get(i)));
                    }
                }
                yield sb.toString();
            }
            case "image" -> {
                VexImage image = (VexImage) component;
                yield "[img]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",url:" + nullToEmpty(image.getUrl());
            }
            case "gif_image" -> {
                VexGifImage image = (VexGifImage) component;
                yield "[gif]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",url:" + nullToEmpty(image.getUrl()) + ",frames:" + image.getFrames() + ",delay:" + image.getDelay();
            }
            case "mc_image" -> {
                VexMcImage image = (VexMcImage) component;
                yield "[mcimg]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",location:" + nullToEmpty(image.getTextureLocation());
            }
            case "base64_image" -> {
                VexBase64Image image = (VexBase64Image) component;
                StringBuilder sb = new StringBuilder();
                sb.append("[bimg]id:").append(component.getId())
                        .append(",x:").append(component.getX())
                        .append(",y:").append(component.getY())
                        .append(",width:").append(component.getWidth())
                        .append(",height:").append(component.getHeight());
                if (!isEmpty(image.getBase64Data())) {
                    sb.append(",data:").append(image.getBase64Data());
                }
                yield sb.toString();
            }
            case "slot" -> {
                VexSlot slot = (VexSlot) component;
                StringBuilder sb = new StringBuilder();
                sb.append("[slot]id:").append(component.getId())
                        .append(",x:").append(component.getX())
                        .append(",y:").append(component.getY())
                        .append(",index:").append(slot.getSlotIndex())
                        .append(",dragIn:").append(slot.isDragIn())
                        .append(",dragOut:").append(slot.isDragOut())
                        .append(",takeBack:").append(slot.isTakeBackOnClose());
                if (!isEmpty(slot.getItemId())) {
                    sb.append(",itemId:").append(slot.getItemId());
                }
                yield sb.toString();
            }
            case "checkbox" -> {
                VexCheckBox checkbox = (VexCheckBox) component;
                yield "[cbx]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",text:" + nullToEmpty(checkbox.getText()) + ",checked:" + checkbox.isChecked();
            }
            case "text_field" -> {
                VexTextField textField = (VexTextField) component;
                yield "[ftx]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",placeholder:" + nullToEmpty(textField.getPlaceholder()) + ",max:" + textField.getMaxLength();
            }
            case "text_area" -> {
                VexTextArea textArea = (VexTextArea) component;
                yield "[atx]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",max:" + textArea.getMaxLength() + ",rows:" + textArea.getRows();
            }
            case "scrolling_list" -> {
                VexScrollingList scrollingList = (VexScrollingList) component;
                StringBuilder sb = new StringBuilder("[slt]id:" + component.getId() + ",x:" + component.getX()
                        + ",y:" + component.getY() + ",width:" + component.getWidth() + ",height:" + component.getHeight() + ",items:");
                if (scrollingList.getItems() != null) {
                    for (Object item : scrollingList.getItems()) {
                        sb.append(item).append("\n");
                    }
                }
                yield sb.toString();
            }
            case "hover_text" -> {
                VexHoverText hoverText = (VexHoverText) component;
                StringBuilder sb = new StringBuilder("[hvt]id:" + component.getId() + ",x:" + component.getX()
                        + ",y:" + component.getY() + ",lines:");
                if (hoverText.getLines() != null) {
                    for (Object line : hoverText.getLines()) {
                        sb.append(line).append("\n");
                    }
                }
                yield sb.toString();
            }
            case "player_draw" -> {
                VexPlayerDraw playerDraw = (VexPlayerDraw) component;
                yield "[pdr]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",player:" + nullToEmpty(playerDraw.getPlayerName()) + ",scale:" + playerDraw.getScale();
            }
            case "entity_draw" -> {
                VexEntityDraw entityDraw = (VexEntityDraw) component;
                yield "[edr]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",entity:" + nullToEmpty(entityDraw.getEntityType()) + ",scale:" + entityDraw.getScale();
            }
            case "split_image" -> {
                VexSplitImage splitImage = (VexSplitImage) component;
                yield "[spi]id:" + component.getId() + ",x:" + component.getX() + ",y:" + component.getY()
                        + ",width:" + component.getWidth() + ",height:" + component.getHeight()
                        + ",url:" + nullToEmpty(splitImage.getUrl())
                        + ",slice:" + splitImage.getSliceLeft() + ":" + splitImage.getSliceTop() + ":"
                        + splitImage.getSliceRight() + ":" + splitImage.getSliceBottom();
            }
            case "list" -> {
                VexList scrollingList = (VexList) component;
                StringBuilder sb = new StringBuilder("[lst]id:" + component.getId() + ",x:" + component.getX()
                        + ",y:" + component.getY());
                if (scrollingList.getChildren() != null) {
                    for (Object child : scrollingList.getChildren()) {
                        if (!(child instanceof VexComponent)) continue;
                        sb.append(ComponentSerializer.serialize((VexComponent) child));
                    }
                }
                yield sb.toString();
            }
            default -> "";
        };
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private static String nullToEmpty(String value) {
        if (value == null) {
            return "";
        }
        return value;
    }
}
