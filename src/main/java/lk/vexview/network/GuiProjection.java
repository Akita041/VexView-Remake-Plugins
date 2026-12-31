package lk.vexview.network;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.component.VexScrollingList;
import lk.vexview.core.component.misc.VexList;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;
import lk.vexview.core.protocol.v3.dto.component.GuiMetadata;
import lk.vexview.core.protocol.v3.dto.component.GuiOpenData;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.VexInventoryGui;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexSlot;
import lk.vexview.gui.components.expand.VexClickableButton;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.bukkit.entity.Player;

/**
 * Projects a {@link VexGui} into its wire DTO plus component id maps.
 */
public final class GuiProjection {
    private final VexGui gui;
    private final GuiOpenData data;
    private final Map<String, VexComponents> components;
    private final Map<String, Boolean> enabled;
    private final Map<String, String> parents;
    private final IdentityHashMap<VexComponents, String> componentIds;
    private final Map<String, Integer> slotIndices;

    private GuiProjection(VexGui gui, GuiOpenData data, Map<String, VexComponents> components, Map<String, Boolean> enabled,
                          Map<String, String> parents, IdentityHashMap<VexComponents, String> componentIds,
                          Map<String, Integer> slotIndices) {
        this.gui = gui;
        this.data = data;
        this.components = Map.copyOf(components);
        this.enabled = Map.copyOf(enabled);
        this.parents = Map.copyOf(parents);
        this.componentIds = new IdentityHashMap<>(componentIds);
        this.slotIndices = Map.copyOf(slotIndices);
    }

    public static GuiProjection create(VexGui gui, UUID viewInstanceId) {
        return GuiProjection.create(gui, viewInstanceId, null);
    }

    public static GuiProjection create(VexGui gui, UUID viewInstanceId, Player player) {
        Objects.requireNonNull(gui, "gui");
        Objects.requireNonNull(viewInstanceId, "viewInstanceId");
        return new Builder(gui, viewInstanceId, player).build();
    }

    public VexGui gui() {
        return this.gui;
    }

    public GuiOpenData data() {
        return this.data;
    }

    public UUID viewInstanceId() {
        return this.data.viewInstanceId();
    }

    public Map<String, VexComponents> components() {
        return this.components;
    }

    public Map<String, Boolean> enabled() {
        return this.enabled;
    }

    public Map<String, String> parents() {
        return this.parents;
    }

    public int slotIndex(String id) {
        return this.slotIndices.getOrDefault(id, -1);
    }

    private static final class Builder {
        private final VexGui gui;
        private final UUID viewInstanceId;
        private final Map<String, VexComponents> components = new LinkedHashMap<>();
        private final Map<String, Boolean> enabled = new LinkedHashMap<>();
        private final Map<String, String> parents = new LinkedHashMap<>();
        private final IdentityHashMap<VexComponents, String> componentIds = new IdentityHashMap<>();
        private final Player player;
        private final Map<String, Integer> slotIndices = new LinkedHashMap<>();

        private Builder(VexGui gui, UUID viewInstanceId, Player player) {
            this.gui = gui;
            this.viewInstanceId = viewInstanceId;
            this.player = player;
        }

        private GuiProjection build() {
            List<ComponentDto> componentDtos = new ArrayList<>();
            for (VexComponents component : this.gui.getComponents()) {
                if (component == null) continue;
                componentDtos.add(this.project(component, null));
            }
            if (this.gui instanceof VexInventoryGui) {
                VexInventoryGui inventoryGui = (VexInventoryGui) this.gui;
                if (this.player != null) {
                    for (int i = 0; i < 36; i++) {
                        int row = i < 9 ? 3 : (i - 9) / 9;
                        VexSlot slot = new VexSlot(i, inventoryGui.slotLeft + i % 9 * 18, inventoryGui.slotTop + row * 18,
                                this.player.getInventory().getItem(i));
                        slot.setId("inventory-" + i);
                        slot.setDragIn(true);
                        slot.setDragOut(true);
                        ComponentDto dto = this.project(slot, null);
                        this.slotIndices.put(dto.id(), i);
                        componentDtos.add(dto);
                    }
                }
            }
            GuiMetadata guiMeta = new GuiMetadata(this.gui.getWidth(), this.gui.getHeight(), this.gui.getX(), this.gui.getY(),
                    this.gui.isClosable(), this.gui instanceof VexInventoryGui, this.gui.getUrl(),
                    this.gui.isChatOverlay(), this.gui.getUiStyle());
            GuiOpenData data = new GuiOpenData(this.viewInstanceId, guiMeta, componentDtos);
            return new GuiProjection(this.gui, data, this.components, this.enabled, this.parents, this.componentIds, this.slotIndices);
        }

        private ComponentDto project(VexComponents component, String parentId) {
            ComponentDto dto = ComponentProjector.projectComponent(component);
            String id = this.uniqueId(dto.kind(), dto.id());
            this.components.put(id, component);
            this.componentIds.put(component, id);
            this.enabled.put(id, isEnabled(component));
            if (parentId != null) {
                this.parents.put(id, parentId);
            }
            List<VexComponents> children = childrenOf(component);
            if (children.isEmpty()) {
                return dto.withId(id);
            }
            List<ComponentDto> childDtos = new ArrayList<>();
            for (VexComponents child : children) {
                childDtos.add(this.project(child, id));
            }
            if (!"list".equals(dto.kind()) && !"scrolling_list".equals(dto.kind())) {
                return dto.withId(id);
            }
            JsonObject obj = dto.data().getAsJsonObject();
            JsonArray arr = new JsonArray();
            for (ComponentDto child : childDtos) {
                JsonObject childObj = new JsonObject();
                childObj.addProperty("kind", child.kind());
                childObj.addProperty("id", child.id());
                childObj.add("data", child.data());
                arr.add(childObj);
            }
            obj.add("children", arr);
            return ComponentDto.of(dto.kind(), id, obj);
        }

        private String uniqueId(String kind, String id) {
            if (id == null || id.isBlank()) {
                throw new IllegalArgumentException("GUI component id must not be blank");
            }
            if (!this.components.containsKey(id)) {
                return id;
            }
            int suffix = 0;
            String candidate;
            while (this.components.containsKey(candidate = kind + "-" + suffix++)) {
            }
            return candidate;
        }

        private static boolean isEnabled(VexComponents component) {
            boolean enabled = !(component instanceof VexButton) || ((VexButton) component).isEnabled();
            if (component instanceof VexClickableButton) {
                enabled = enabled && ((VexClickableButton) component).isClickable();
            }
            return enabled;
        }

        private static List<VexComponents> childrenOf(VexComponents component) {
            List<VexComponents> children = new ArrayList<>();
            if (component instanceof VexList && ((VexList) component).getChildren() != null) {
                for (Object child : ((VexList) component).getChildren()) {
                    if (child instanceof VexComponents) {
                        children.add((VexComponents) child);
                    }
                }
            }
            if (component instanceof VexScrollingList && ((VexScrollingList) component).getNestedComponents() != null) {
                for (VexComponent child : ((VexScrollingList) component).getNestedComponents()) {
                    if (child instanceof VexComponents) {
                        children.add((VexComponents) child);
                    }
                }
            }
            if (component instanceof lk.vexview.gui.components.VexScrollingList) {
                for (Object child : ((lk.vexview.gui.components.VexScrollingList) component).getComponents()) {
                    if (child instanceof VexComponents) {
                        children.add((VexComponents) child);
                    }
                }
            }
            return children;
        }
    }
}
