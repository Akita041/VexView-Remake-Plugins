package lk.vexview.network;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;
import lk.vexview.core.protocol.v3.dto.inventory.InventoryUpdateDto;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.inventory.VexInventoryExtra;

/**
 * A projected inventory-extra (sidebar) view: DTO plus component id maps.
 */
public final class InventoryProjection {
    private final InventoryUpdateDto dto;
    private final Map<String, VexComponents> components;
    private final Map<String, Boolean> enabled;

    private InventoryProjection(InventoryUpdateDto dto, Map<String, VexComponents> components, Map<String, Boolean> enabled) {
        this.dto = dto;
        this.components = Map.copyOf(components);
        this.enabled = Map.copyOf(enabled);
    }

    public static InventoryProjection build(List<VexInventoryExtra> extras, UUID viewInstanceId, long seq, String style, int page) {
        if (extras == null) {
            throw new IllegalArgumentException("extras must not be null");
        }
        List<ComponentDto> componentDtos = new ArrayList<>();
        LinkedHashMap<String, VexComponents> components = new LinkedHashMap<>();
        LinkedHashMap<String, Boolean> enabled = new LinkedHashMap<>();
        int counter = 0;
        for (VexInventoryExtra extra : extras) {
            if (extra == null) continue;
            for (Object obj : extra.getComponents()) {
                if (!(obj instanceof VexComponents)) continue;
                VexComponents component = (VexComponents) obj;
                String id = "c" + counter++;
                componentDtos.add(ComponentProjector.projectComponent(component).withId(id));
                components.put(id, component);
                enabled.put(id, !(component instanceof VexButton) || ((VexButton) component).isEnabled());
            }
        }
        return new InventoryProjection(new InventoryUpdateDto(viewInstanceId, seq, style, page, componentDtos), components, enabled);
    }

    public InventoryUpdateDto dto() {
        return this.dto;
    }

    public Map<String, VexComponents> components() {
        return this.components;
    }

    public Map<String, Boolean> enabled() {
        return this.enabled;
    }
}
