package lk.vexview.core.protocol.serializer;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

public final class ComponentDeserializer {
    private ComponentDeserializer() {
    }

    public static AbstractMap.SimpleEntry<String, Map<String, String>> parse(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        int closeBracket = text.indexOf(']');
        if (closeBracket < 0) {
            return null;
        }
        String tag = text.substring(1, closeBracket);
        String rest = text.substring(closeBracket + 1);
        LinkedHashMap<String, String> fields = new LinkedHashMap<>();
        if (!rest.isEmpty()) {
            int nextBracket = rest.indexOf('[');
            if (nextBracket >= 0) {
                rest = rest.substring(0, nextBracket);
            }
            if (!rest.isEmpty()) {
                String[] pairs = rest.split(",");
                for (String pair : pairs) {
                    int colon = pair.indexOf(':');
                    if (colon <= 0) continue;
                    fields.put(pair.substring(0, colon), pair.substring(colon + 1));
                }
            }
        }
        return new AbstractMap.SimpleEntry<>(tag, fields);
    }

    public static VexComponent deserialize(String tag, Map<String, String> fields) {
        if (tag == null || fields == null) {
            return null;
        }
        return switch (tag) {
            case "but", "button" -> {
                VexButton button = new VexButton();
                button.setId(getString(fields, "id", ""));
                button.setX(getInt(fields, "x", 0));
                button.setY(getInt(fields, "y", 0));
                button.setWidth(getInt(fields, "width", 0));
                button.setHeight(getInt(fields, "height", 0));
                button.setName(getString(fields, "name", ""));
                button.setText(getString(fields, "text", ""));
                button.setNormalUrl(getString(fields, "normalUrl", getString(fields, "image", "")));
                button.setHoverUrl(getString(fields, "hoverUrl", getString(fields, "url2", "")));
                button.setDisabledUrl(getString(fields, "disabledUrl", getString(fields, "url3", "")));
                button.setEnabled(getBoolean(fields, "enabled", !getBoolean(fields, "disabled", false)));
                button.setWebUrl(getString(fields, "webUrl", getString(fields, "openUrl", "")));
                button.setHoverText(getString(fields, "hover", ""));
                button.setFunction(getString(fields, "function", ""));
                yield button;
            }
            case "txt", "text" -> {
                VexText text = new VexText();
                text.setId(getString(fields, "id", ""));
                text.setX(getInt(fields, "x", 0));
                text.setY(getInt(fields, "y", 0));
                text.setContent(getString(fields, "text", ""));
                text.setScale(getDouble(fields, "scale", 1.0));
                text.setShadow(getBoolean(fields, "shadow", false));
                text.setColor(getString(fields, "color", ""));
                text.setAlign(getString(fields, "align", "left"));
                text.setLines(splitLines(getString(fields, "lines", "")));
                text.setHoverLines(splitLines(getString(fields, "hover", "")));
                yield text;
            }
            case "img", "image" -> {
                VexImage image = new VexImage();
                image.setId(getString(fields, "id", ""));
                image.setX(getInt(fields, "x", 0));
                image.setY(getInt(fields, "y", 0));
                image.setWidth(getInt(fields, "width", 0));
                image.setHeight(getInt(fields, "height", 0));
                image.setUrl(getString(fields, "url", ""));
                yield image;
            }
            case "slot" -> {
                VexSlot slot = new VexSlot();
                slot.setId(getString(fields, "id", ""));
                slot.setX(getInt(fields, "x", 0));
                slot.setY(getInt(fields, "y", 0));
                slot.setSlotIndex(getInt(fields, "index", -1));
                slot.setDragIn(getBoolean(fields, "dragIn", false));
                slot.setDragOut(getBoolean(fields, "dragOut", false));
                slot.setTakeBackOnClose(getBoolean(fields, "takeBack", false));
                slot.setItemId(getString(fields, "itemId", ""));
                yield slot;
            }
            case "cbx", "checkbox" -> {
                VexCheckBox checkbox = new VexCheckBox();
                checkbox.setId(getString(fields, "id", ""));
                checkbox.setX(getInt(fields, "x", 0));
                checkbox.setY(getInt(fields, "y", 0));
                checkbox.setText(getString(fields, "text", ""));
                checkbox.setChecked(getBoolean(fields, "checked", false));
                yield checkbox;
            }
            case "ftx", "text_field" -> {
                VexTextField textField = new VexTextField();
                textField.setId(getString(fields, "id", ""));
                textField.setX(getInt(fields, "x", 0));
                textField.setY(getInt(fields, "y", 0));
                textField.setWidth(getInt(fields, "width", 0));
                textField.setHeight(getInt(fields, "height", 0));
                textField.setPlaceholder(getString(fields, "placeholder", ""));
                textField.setMaxLength(getInt(fields, "max", 0));
                yield textField;
            }
            case "atx", "text_area" -> {
                VexTextArea textArea = new VexTextArea();
                textArea.setId(getString(fields, "id", ""));
                textArea.setX(getInt(fields, "x", 0));
                textArea.setY(getInt(fields, "y", 0));
                textArea.setWidth(getInt(fields, "width", 0));
                textArea.setHeight(getInt(fields, "height", 0));
                textArea.setMaxLength(getInt(fields, "max", 0));
                textArea.setRows(getInt(fields, "rows", 0));
                yield textArea;
            }
            case "slt", "scrolling_list" -> {
                VexScrollingList scrollingList = new VexScrollingList();
                scrollingList.setId(getString(fields, "id", ""));
                scrollingList.setX(getInt(fields, "x", 0));
                scrollingList.setY(getInt(fields, "y", 0));
                scrollingList.setWidth(getInt(fields, "width", 0));
                scrollingList.setHeight(getInt(fields, "height", 0));
                String items = getString(fields, "items", "");
                if (!items.isEmpty()) {
                    ArrayList<String> itemList = new ArrayList<>();
                    for (String item : items.split("\n")) {
                        if (item.isEmpty()) continue;
                        itemList.add(item);
                    }
                    scrollingList.setItems(itemList);
                }
                yield scrollingList;
            }
            case "hvt", "hover_text" -> {
                VexHoverText hoverText = new VexHoverText();
                hoverText.setId(getString(fields, "id", ""));
                hoverText.setX(getInt(fields, "x", 0));
                hoverText.setY(getInt(fields, "y", 0));
                String lines = getString(fields, "lines", "");
                if (!lines.isEmpty()) {
                    ArrayList<String> lineList = new ArrayList<>();
                    for (String line : lines.split("\n")) {
                        if (line.isEmpty()) continue;
                        lineList.add(line);
                    }
                    hoverText.setLines(lineList);
                }
                yield hoverText;
            }
            case "pdr", "player_draw" -> {
                VexPlayerDraw playerDraw = new VexPlayerDraw();
                playerDraw.setId(getString(fields, "id", ""));
                playerDraw.setX(getInt(fields, "x", 0));
                playerDraw.setY(getInt(fields, "y", 0));
                playerDraw.setWidth(getInt(fields, "width", 0));
                playerDraw.setHeight(getInt(fields, "height", 0));
                playerDraw.setPlayerName(getString(fields, "player", ""));
                playerDraw.setScale(getDouble(fields, "scale", 1.0));
                yield playerDraw;
            }
            case "edr", "entity_draw" -> {
                VexEntityDraw entityDraw = new VexEntityDraw();
                entityDraw.setId(getString(fields, "id", ""));
                entityDraw.setX(getInt(fields, "x", 0));
                entityDraw.setY(getInt(fields, "y", 0));
                entityDraw.setWidth(getInt(fields, "width", 0));
                entityDraw.setHeight(getInt(fields, "height", 0));
                entityDraw.setEntityType(getString(fields, "entity", ""));
                entityDraw.setScale(getDouble(fields, "scale", 1.0));
                yield entityDraw;
            }
            case "spi", "split_image" -> {
                VexSplitImage splitImage = new VexSplitImage();
                splitImage.setId(getString(fields, "id", ""));
                splitImage.setX(getInt(fields, "x", 0));
                splitImage.setY(getInt(fields, "y", 0));
                splitImage.setWidth(getInt(fields, "width", 0));
                splitImage.setHeight(getInt(fields, "height", 0));
                splitImage.setUrl(getString(fields, "url", ""));
                String slice = getString(fields, "slice", "");
                if (!slice.isEmpty()) {
                    String[] parts = slice.split(":");
                    if (parts.length > 0) {
                        splitImage.setSliceLeft(parseInt(parts[0], 0));
                    }
                    if (parts.length >= 2) {
                        splitImage.setSliceTop(parseInt(parts[1], 0));
                    }
                    if (parts.length >= 3) {
                        splitImage.setSliceRight(parseInt(parts[2], 0));
                    }
                    if (parts.length >= 4) {
                        splitImage.setSliceBottom(parseInt(parts[3], 0));
                    }
                }
                yield splitImage;
            }
            case "gif", "gif_image" -> {
                VexGifImage gifImage = new VexGifImage();
                gifImage.setId(getString(fields, "id", ""));
                gifImage.setX(getInt(fields, "x", 0));
                gifImage.setY(getInt(fields, "y", 0));
                gifImage.setWidth(getInt(fields, "width", 0));
                gifImage.setHeight(getInt(fields, "height", 0));
                gifImage.setUrl(getString(fields, "url", ""));
                gifImage.setFrames(getInt(fields, "frames", 0));
                gifImage.setDelay(getInt(fields, "delay", 0));
                yield gifImage;
            }
            case "bimg", "base64_image" -> {
                VexBase64Image base64Image = new VexBase64Image();
                base64Image.setId(getString(fields, "id", ""));
                base64Image.setX(getInt(fields, "x", 0));
                base64Image.setY(getInt(fields, "y", 0));
                base64Image.setWidth(getInt(fields, "width", 0));
                base64Image.setHeight(getInt(fields, "height", 0));
                base64Image.setBase64Data(getString(fields, "data", ""));
                yield base64Image;
            }
            case "mcimg", "mc_image" -> {
                VexMcImage mcImage = new VexMcImage();
                mcImage.setId(getString(fields, "id", ""));
                mcImage.setX(getInt(fields, "x", 0));
                mcImage.setY(getInt(fields, "y", 0));
                mcImage.setWidth(getInt(fields, "width", 0));
                mcImage.setHeight(getInt(fields, "height", 0));
                mcImage.setTextureLocation(getString(fields, "location", ""));
                yield mcImage;
            }
            case "lst", "list" -> {
                VexList scrollingList = new VexList();
                scrollingList.setId(getString(fields, "id", ""));
                scrollingList.setX(getInt(fields, "x", 0));
                scrollingList.setY(getInt(fields, "y", 0));
                yield scrollingList;
            }
            default -> null;
        };
    }

    private static List<String> splitLines(String text) {
        if (text == null || text.isEmpty()) {
            return List.of();
        }
        return List.of(text.split("\\\\n", -1));
    }

    private static int getInt(Map<String, String> fields, String key, int defaultValue) {
        try {
            return Integer.parseInt(fields.get(key));
        } catch (Exception exception) {
            return defaultValue;
        }
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception exception) {
            return 0;
        }
    }

    private static double getDouble(Map<String, String> fields, String key, double defaultValue) {
        try {
            return Double.parseDouble(fields.get(key));
        } catch (Exception exception) {
            return 1.0;
        }
    }

    private static boolean getBoolean(Map<String, String> fields, String key, boolean defaultValue) {
        String value = fields.get(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    private static String getString(Map<String, String> fields, String key, String defaultValue) {
        return fields.getOrDefault(key, defaultValue);
    }
}
