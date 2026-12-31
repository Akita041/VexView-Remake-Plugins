package lk.vexview.network.session;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lk.vexview.network.GuiProjection;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.VexInventoryGui;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexSlot;

/**
 * Tracks the currently open server-side "views" per player (GUI / sidebar).
 */
public final class ViewRegistry {
    private final ConcurrentMap<UUID, View> views = new ConcurrentHashMap<>();

    public View create(UUID playerId, UUID viewInstanceId, Map<String, Boolean> enabledMap) {
        if (playerId == null || viewInstanceId == null) {
            throw new IllegalArgumentException("playerId/viewInstanceId must not be null");
        }
        if (enabledMap == null) {
            throw new IllegalArgumentException("components must not be null");
        }
        HashMap<String, Boolean> normalized = new HashMap<>();
        for (Map.Entry<String, Boolean> entry : enabledMap.entrySet()) {
            normalized.put(normalizeId(entry.getKey()), Boolean.TRUE.equals(entry.getValue()));
        }
        return this.create(playerId, viewInstanceId, normalized, Map.of(), null, null, ViewType.GUI);
    }

    public View create(UUID playerId, GuiProjection projection) {
        if (projection == null) {
            throw new IllegalArgumentException("projection must not be null");
        }
        return this.create(playerId, projection.viewInstanceId(), projection.enabled(), projection.parents(),
                projection.gui(), projection, ViewType.GUI);
    }

    public View create(UUID playerId, UUID viewInstanceId, VexGui gui) {
        return this.create(playerId, GuiProjection.create(gui, viewInstanceId));
    }

    public View create(UUID playerId, UUID viewInstanceId, Map<String, Boolean> enabledMap,
                       Map<String, String> parents, Map<String, VexComponents> components, ViewType type) {
        if (playerId == null || viewInstanceId == null || enabledMap == null || parents == null || components == null || type == null) {
            throw new IllegalArgumentException("view state arguments must not be null");
        }
        View view = new View(playerId, viewInstanceId, enabledMap, parents, null, null, components, type);
        this.replaceIfSame(playerId, viewInstanceId, type, view);
        this.removePlayer(playerId, type);
        this.views.put(viewInstanceId, view);
        return view;
    }

    private View create(UUID playerId, UUID viewInstanceId, Map<String, Boolean> enabledMap,
                        Map<String, String> parents, VexGui gui, GuiProjection projection, ViewType type) {
        if (playerId == null || viewInstanceId == null || enabledMap == null || parents == null) {
            throw new IllegalArgumentException("view state arguments must not be null");
        }
        Map<String, VexComponents> components = projection == null ? Map.of() : projection.components();
        View view = new View(playerId, viewInstanceId, enabledMap, parents, gui, projection, components, type);
        this.replaceIfSame(playerId, viewInstanceId, type, view);
        this.removePlayer(playerId, type);
        this.views.put(viewInstanceId, view);
        return view;
    }

    private void replaceIfSame(UUID playerId, UUID viewInstanceId, ViewType type, View view) {
        View existing = this.views.get(viewInstanceId);
        if (existing != null && playerId.equals(existing.owner()) && type == existing.type()) {
            view.copyActionState(existing);
        }
    }

    public View get(UUID viewInstanceId) {
        if (viewInstanceId == null) {
            return null;
        }
        return this.views.get(viewInstanceId);
    }

    public View getOpenView(UUID playerId) {
        if (playerId == null) {
            return null;
        }
        for (View view : this.views.values()) {
            if (playerId.equals(view.owner()) && view.isOpen()) {
                return view;
            }
        }
        return null;
    }

    public View getOpenView(UUID playerId, ViewType type) {
        if (playerId == null) {
            return null;
        }
        for (View view : this.views.values()) {
            if (playerId.equals(view.owner()) && view.type() == type && view.isOpen()) {
                return view;
            }
        }
        return null;
    }

    public boolean closeView(UUID playerId, UUID viewInstanceId) {
        View view = this.get(viewInstanceId);
        if (view == null || !view.owner().equals(playerId)) {
            return false;
        }
        return view.close();
    }

    public void removePlayer(UUID playerId) {
        if (playerId == null) {
            return;
        }
        this.views.entrySet().removeIf(entry -> entry.getValue().owner().equals(playerId));
    }

    public void removePlayer(UUID playerId, ViewType type) {
        if (playerId == null || type == null) {
            return;
        }
        this.views.entrySet().removeIf(entry -> playerId.equals(entry.getValue().owner()) && type == entry.getValue().type());
    }

    public int size() {
        return this.views.size();
    }

    public void clear() {
        this.views.clear();
    }

    private static String normalizeId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("component id must not be blank");
        }
        return id;
    }

    public static final class View {
        private final UUID owner;
        private final UUID viewInstanceId;
        private final ViewType type;
        private final Map<String, Boolean> enabled;
        private final Map<String, String> parents;
        private final Map<String, VexComponents> components;
        private final IdentityHashMap<VexComponents, String> componentIds;
        private final VexGui gui;
        private final GuiProjection projection;
        private boolean open = true;
        private long lastActionSeq;
        private long seqCounter;
        private boolean opened;

        private View(UUID owner, UUID viewInstanceId, Map<String, Boolean> enabled, Map<String, String> parents,
                     VexGui gui, GuiProjection projection, Map<String, VexComponents> components, ViewType type) {
            this.owner = owner;
            this.viewInstanceId = viewInstanceId;
            this.enabled = new HashMap<>(enabled);
            this.parents = new HashMap<>(parents);
            this.components = new HashMap<>(components);
            this.componentIds = new IdentityHashMap<>();
            for (Map.Entry<String, VexComponents> entry : this.components.entrySet()) {
                this.componentIds.put(entry.getValue(), entry.getKey());
            }
            this.gui = gui;
            this.projection = projection;
            this.type = type;
        }

        public UUID owner() {
            return this.owner;
        }

        public UUID viewInstanceId() {
            return this.viewInstanceId;
        }

        public ViewType type() {
            return this.type;
        }

        public VexGui gui() {
            return this.gui;
        }

        public GuiProjection projection() {
            return this.projection;
        }

        public synchronized VexComponents getComponent(String id) {
            if (id == null) {
                return null;
            }
            return this.components.get(id);
        }

        public synchronized String getComponentId(VexComponents component) {
            if (component == null) {
                return null;
            }
            return this.componentIds.get(component);
        }

        public synchronized boolean isOpen() {
            return this.open;
        }

        public synchronized Map<String, VexComponents> components() {
            return Map.copyOf(this.components);
        }

        public synchronized boolean canInteract(String id) {
            if (!this.open || !this.enabled.containsKey(id)) {
                return false;
            }
            if (!(this.gui instanceof VexInventoryGui)) {
                return true;
            }
            for (Map.Entry<String, VexComponents> entry : this.components.entrySet()) {
                VexComponents component = entry.getValue();
                if (!(component instanceof VexSlot)) continue;
                var item = ((VexSlot) component).getItem();
                if (item == null || item.getType().isAir() || item.getAmount() <= 0) continue;
                String current = entry.getKey();
                while (current != null) {
                    if (current.equals(id)) {
                        return false;
                    }
                    current = this.parents.get(current);
                }
            }
            return true;
        }

        public synchronized long lastActionSeq() {
            return this.lastActionSeq;
        }

        public synchronized boolean hasComponent(String id) {
            return this.enabled.containsKey(id);
        }

        public synchronized String parentOf(String id) {
            return this.parents.get(id);
        }

        public synchronized boolean isEnabled(String id) {
            return Boolean.TRUE.equals(this.enabled.get(id));
        }

        public synchronized void setEnabled(String id, boolean value) {
            if (this.enabled.containsKey(id)) {
                this.enabled.put(id, value);
            }
        }

        public synchronized boolean addEnabled(String id, boolean value) {
            return this.addEnabled(id, value, null);
        }

        public synchronized boolean addEnabled(String id, boolean value, String parentId) {
            if (id == null || id.isBlank() || this.enabled.containsKey(id)) {
                return false;
            }
            if (parentId != null && !this.enabled.containsKey(parentId)) {
                return false;
            }
            this.enabled.put(id, value);
            if (parentId != null) {
                this.parents.put(id, parentId);
            }
            return true;
        }

        public synchronized String registerComponent(VexComponents component, String id, boolean value, String parentId) {
            if (!this.open || component == null || this.componentIds.containsKey(component)) {
                return null;
            }
            String componentId = component.getId();
            if (componentId == null || componentId.isBlank()) {
                return null;
            }
            if (parentId != null && !this.enabled.containsKey(parentId)) {
                return null;
            }
            if (this.enabled.containsKey(componentId)) {
                id = id == null || id.isBlank() ? "component" : id;
                int suffix = 0;
                while (this.enabled.containsKey(componentId = id + "-" + suffix++)) {
                }
            }
            this.enabled.put(componentId, value);
            this.components.put(componentId, component);
            this.componentIds.put(component, componentId);
            if (parentId != null) {
                this.parents.put(componentId, parentId);
            }
            return componentId;
        }

        public synchronized boolean removeComponent(String id) {
            if (!this.canInteract(id)) {
                return false;
            }
            HashSet<String> toRemove = new HashSet<>();
            ArrayDeque<String> queue = new ArrayDeque<>();
            queue.add(id);
            while (!queue.isEmpty()) {
                String current = queue.removeFirst();
                if (!toRemove.add(current)) continue;
                for (Map.Entry<String, String> entry : this.parents.entrySet()) {
                    if (current.equals(entry.getValue())) {
                        queue.addLast(entry.getKey());
                    }
                }
            }
            for (String key : toRemove) {
                this.enabled.remove(key);
                this.parents.remove(key);
                VexComponents component = this.components.remove(key);
                if (component != null) {
                    this.componentIds.remove(component);
                }
            }
            return true;
        }

        public synchronized boolean markOpened() {
            if (!this.open || this.opened) {
                return false;
            }
            this.opened = true;
            return true;
        }

        private synchronized void copyActionState(View other) {
            synchronized (other) {
                if (other.open) {
                    this.lastActionSeq = other.lastActionSeq;
                    this.opened = other.opened;
                }
            }
        }

        public synchronized long nextSeq() {
            if (!this.open) {
                return -1L;
            }
            return ++this.seqCounter;
        }

        public synchronized boolean isActionSeqValid(long actionSeq) {
            if (!this.open || actionSeq <= this.lastActionSeq) {
                return false;
            }
            this.lastActionSeq = actionSeq;
            return true;
        }

        public synchronized boolean close() {
            if (!this.open) {
                return false;
            }
            this.open = false;
            return true;
        }
    }
}
