package lk.vexview.gui;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import lk.vexview.lang.Lang;
import lk.vexview.gui.components.ScrollingListComponent;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexCheckBox;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexScrollingList;
import lk.vexview.gui.components.VexSlot;
import lk.vexview.gui.components.VexTextArea;
import lk.vexview.gui.components.VexTextField;

public class VexGui implements Cloneable {
    private String backgroundUrl = null;
    private int x = -1;
    private int y = -1;
    private int width = 0;
    private int height = 0;
    private int displayWidth = 0;
    private int displayHeight = 0;
    List<VexComponents> components = new ArrayList<VexComponents>();
    private boolean closable = true;
    private boolean loading = true;
    private boolean chatOverlay = false;
    private JsonObject uiStyle;

    public List<VexComponents> getComponents() {
        return this.components;
    }

    private <T extends VexComponents> T findComponent(Class<T> type, Predicate<T> matches) {
        for (VexComponents component : components) {
            if (type.isInstance(component) && matches.test(type.cast(component))) {
                return type.cast(component);
            }
        }
        for (VexComponents component : components) {
            if (!(component instanceof VexScrollingList list)) continue;
            for (ScrollingListComponent child : list.getComponents()) {
                if (type.isInstance(child) && matches.test(type.cast(child))) {
                    return type.cast(child);
                }
            }
        }
        return null;
    }

    private <T extends VexComponents> T findById(Class<T> type, String id) {
        return id == null ? null : findComponent(type, component -> id.equals(component.getId()));
    }

    public VexSlot getSlotById(int id) {
        return findComponent(VexSlot.class, slot -> slot.getSlotIndex() == id);
    }

    public VexSlot getSlotById(String id) {
        return findById(VexSlot.class, id);
    }

    public VexScrollingList getList() {
        return findComponent(VexScrollingList.class, list -> true);
    }

    public VexCheckBox getCheckBoxById(int id) {
        return getCheckBoxById(String.valueOf(id));
    }

    public VexCheckBox getCheckBoxById(String id) {
        return findById(VexCheckBox.class, id);
    }

    @Deprecated
    public VexTextField getTextField() {
        return findComponent(VexTextField.class, field -> true);
    }

    public VexTextField getTextField(int id) {
        return findById(VexTextField.class, String.valueOf(id));
    }

    public VexTextArea getTextArea(int id) {
        return findById(VexTextArea.class, String.valueOf(id));
    }

    public void isLoading(boolean loading) {
        this.loading = loading;
    }

    public VexButton getButtonById(Object id) {
        return id == null ? null : findById(VexButton.class, id.toString());
    }

    public VexButton getButtonByHashCode(int hashCode) {
        return findComponent(VexButton.class, button -> button.getId() != null && button.getId().hashCode() == hashCode);
    }

    public void setClosable(boolean closable) {
        this.closable = closable;
    }

    public void setComponents(List<VexComponents> components) {
        this.components = new ArrayList<VexComponents>(components);
    }

    public void addComponent(VexComponents vexComponents) {
        this.components.add(vexComponents);
    }

    public void addAllComponents(List<? extends VexComponents> components) {
        this.components.addAll(components);
    }

    @Deprecated
    public VexGui(String backgroundUrl, int x, int y, int width, int height, int displayWidth, int displayHeight, List<VexComponents> components) {
        this.backgroundUrl = backgroundUrl;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
        this.components = new ArrayList<VexComponents>(components);
    }

    @Deprecated
    public VexGui(String backgroundUrl, int x, int y, int width, int height, int displayWidth, int displayHeight) {
        this.backgroundUrl = backgroundUrl;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
    }

    public VexGui(String backgroundUrl, int x, int y, int width, int height) {
        this.backgroundUrl = backgroundUrl;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.displayWidth = width;
        this.displayHeight = height;
    }

    public VexGui(String backgroundUrl, int x, int y, int width, int height, List<VexComponents> components) {
        this.backgroundUrl = backgroundUrl;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.displayWidth = width;
        this.displayHeight = height;
        this.components = new ArrayList<VexComponents>(components);
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public boolean isClosable() {
        return this.closable;
    }

    public boolean isChatOverlay() {
        return this.chatOverlay;
    }

    public void setChatOverlay(boolean chatOverlay) {
        this.chatOverlay = chatOverlay;
    }

    public JsonObject getUiStyle() {
        return this.uiStyle;
    }

    public void setUiStyle(JsonObject style) {
        this.uiStyle = style == null ? null : style.deepCopy();
    }

    public String getUrl() {
        return this.backgroundUrl;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public boolean isLoading() {
        return this.loading;
    }

    public String toString() {
        return Lang.get("to.string.gui", this.x, this.y, this.width, this.height, this.displayWidth, this.displayHeight, this.backgroundUrl, this.components.size());
    }

    public VexGui clone() {
        try {
            VexGui vexGui = (VexGui)super.clone();
            vexGui.components = new ArrayList<VexComponents>(this.components);
            return vexGui;
        } catch (CloneNotSupportedException cloneNotSupportedException) {
            throw new AssertionError(cloneNotSupportedException);
        }
    }
}
