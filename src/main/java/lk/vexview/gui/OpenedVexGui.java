package lk.vexview.gui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.misc.VexList;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;
import lk.vexview.core.protocol.v3.dto.component.ComponentDtoFactory;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdateData;
import lk.vexview.network.ActionDispatcher;
import lk.vexview.network.PacketSender;
import lk.vexview.network.session.ViewRegistry;
import lk.vexview.gui.components.DynamicComponent;
import lk.vexview.gui.components.ScrollingListComponent;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexCheckBox;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexScrollingList;
import lk.vexview.gui.components.VexTextArea;
import lk.vexview.gui.components.VexTextField;
import lk.vexview.gui.components.expand.VexClickableButton;
import com.google.gson.JsonObject;
import org.bukkit.entity.Player;

public class OpenedVexGui {
    private VexGui gui;
    private Player player;

    public OpenedVexGui(VexGui gui, Player player) {
        this.gui = gui;
        this.player = player;
    }

    public VexGui getVexGui() {
        return this.gui;
    }

    public void addDynamicComponent(DynamicComponent component) {
        this.add(component, null);
    }

    public void addListDynamicComponent(DynamicComponent component) {
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        if (view != null && !(component instanceof VexScrollingList)) {
            this.add(component, this.findListComponentId(view));
        }
    }

    public void removeDynamicComponent(DynamicComponent component) {
        this.remove(component, null);
    }

    public void removeListDynamicComponent(DynamicComponent component) {
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        if (view != null && !(component instanceof VexScrollingList)) {
            this.remove(component, this.findListComponentId(view));
        }
    }

    public void setButtonClickable(Object id, boolean clickable) {
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        if (view == null) {
            return;
        }
        VexComponents component = this.findComponent(String.valueOf(id));
        if (!(component instanceof VexClickableButton)) {
            return;
        }
        VexClickableButton button = (VexClickableButton) component;
        String componentId = view.getComponentId(button);
        if (componentId == null) {
            return;
        }
        button.setClickable(clickable);
        view.setEnabled(componentId, clickable && button.isEnabled());
        JsonObject obj = new JsonObject();
        obj.addProperty("clickable", clickable);
        this.sendUpdate(GuiUpdateData.patch(view.viewInstanceId(), view.nextSeq(), componentId, null, obj));
    }

    public void setTextFieldContent(int id, String content) {
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        VexComponents component = this.findComponent(String.valueOf(id));
        if (view == null || !(component instanceof VexTextField)) {
            return;
        }
        VexTextField field = (VexTextField) component;
        String componentId = view.getComponentId(field);
        if (componentId == null) {
            return;
        }
        field.setValue(content == null ? "" : content);
        JsonObject obj = new JsonObject();
        obj.addProperty("value", field.getValue());
        this.sendUpdate(GuiUpdateData.patch(view.viewInstanceId(), view.nextSeq(), componentId, null, obj));
    }

    public void setTextAreaContent(int id, List<String> content) {
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        VexComponents component = this.findComponent(String.valueOf(id));
        if (view == null || !(component instanceof VexTextArea)) {
            return;
        }
        VexTextArea area = (VexTextArea) component;
        String componentId = view.getComponentId(area);
        if (componentId == null) {
            return;
        }
        String text = content == null ? "" : String.join("\n", content);
        area.setValue(text);
        JsonObject obj = new JsonObject();
        obj.addProperty("value", text);
        this.sendUpdate(GuiUpdateData.patch(view.viewInstanceId(), view.nextSeq(), componentId, null, obj));
    }

    public void setCheckBox(int id, boolean checked) {
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        VexComponents component = this.findComponent(String.valueOf(id));
        if (view == null || !(component instanceof VexCheckBox)) {
            return;
        }
        VexCheckBox checkBox = (VexCheckBox) component;
        String componentId = view.getComponentId(checkBox);
        if (componentId == null) {
            return;
        }
        checkBox.setChecked(checked);
        JsonObject obj = new JsonObject();
        obj.addProperty("checked", checked);
        this.sendUpdate(GuiUpdateData.patch(view.viewInstanceId(), view.nextSeq(), componentId, null, obj));
    }

    private void add(DynamicComponent component, String parentId) {
        if (!(component instanceof VexComponents)) {
            return;
        }
        VexComponents vexComponent = (VexComponents) component;
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        if (view == null) {
            return;
        }
        ComponentDto dto = ComponentDtoFactory.toDto(vexComponent);
        boolean enabled = !(vexComponent instanceof VexButton) || ((VexButton) vexComponent).isEnabled();
        String componentId = view.registerComponent(vexComponent, dto.kind(), enabled, parentId);
        if (componentId == null) {
            return;
        }
        if (!this.addToParent(vexComponent, parentId, view)) {
            view.removeComponent(componentId);
            return;
        }
        this.sendUpdate(GuiUpdateData.add(view.viewInstanceId(), view.nextSeq(), componentId, parentId, dto.withId(componentId)));
    }

    private void remove(DynamicComponent component, String parentId) {
        if (!(component instanceof VexComponents)) {
            return;
        }
        VexComponents vexComponent = (VexComponents) component;
        ViewRegistry.View view = ActionDispatcher.getGuiView(this.player);
        if (view == null) {
            return;
        }
        String componentId = view.getComponentId(vexComponent);
        if (componentId == null || !view.canInteract(componentId) || !this.removeFromParent(vexComponent, parentId, view)) {
            return;
        }
        view.removeComponent(componentId);
        this.sendUpdate(GuiUpdateData.remove(view.viewInstanceId(), view.nextSeq(), componentId, parentId));
    }

    private void sendUpdate(GuiUpdateData update) {
        if (update != null && update.updateSeq() > 0L) {
            PacketSender.sendGuiUpdate(this.player, update);
        }
    }

    private VexComponents findComponent(String id) {
        for (VexComponents component : this.gui.getComponents()) {
            VexComponents found = this.findComponent(component, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private VexComponents findComponent(VexComponents component, String id) {
        if (component == null || id == null) {
            return null;
        }
        if (id.equals(component.getId())) {
            return component;
        }
        if (component instanceof VexList && ((VexList) component).getChildren() != null) {
            for (VexComponent child : ((VexList) component).getChildren()) {
                if (!(child instanceof VexComponents vexChild)) continue;
                VexComponents found = this.findComponent(vexChild, id);
                if (found != null) {
                    return found;
                }
            }
        }
        if (component instanceof VexScrollingList) {
            for (ScrollingListComponent child : ((VexScrollingList) component).getComponents()) {
                if (!(child instanceof VexComponents vexChild)) continue;
                VexComponents found = this.findComponent(vexChild, id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private boolean addToParent(VexComponents component, String parentId, ViewRegistry.View view) {
        if (parentId == null) {
            this.gui.addComponent(component);
            return true;
        }
        VexComponents parent = view.getComponent(parentId);
        if (parent instanceof VexList) {
            if (((VexList) parent).getChildren() == null) {
                ((VexList) parent).setChildren(new ArrayList<>());
            }
            ((VexList) parent).getChildren().add(component);
            return true;
        }
        if (parent instanceof VexScrollingList && component instanceof ScrollingListComponent) {
            ((VexScrollingList) parent).addComponent((ScrollingListComponent) component);
            return true;
        }
        return false;
    }

    private boolean removeFromParent(VexComponents component, String parentId, ViewRegistry.View view) {
        if (parentId == null) {
            return this.gui.getComponents().remove(component);
        }
        VexComponents parent = view.getComponent(parentId);
        if (parent instanceof VexList && ((VexList) parent).getChildren() != null) {
            return ((VexList) parent).getChildren().remove(component);
        }
        if (parent instanceof VexScrollingList) {
            return ((VexScrollingList) parent).getComponents().remove(component);
        }
        return false;
    }

    private String findListComponentId(ViewRegistry.View view) {
        for (VexComponents component : this.gui.getComponents()) {
            if (!(component instanceof VexList) && !(component instanceof VexScrollingList)) continue;
            return view.getComponentId(component);
        }
        return null;
    }
}
