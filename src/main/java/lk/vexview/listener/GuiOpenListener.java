package lk.vexview.listener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import lk.vexview.core.protocol.v3.dto.component.GuiUpdateData;
import lk.vexview.event.VexSlotInteractEvent;
import lk.vexview.item.ItemSerializer;
import lk.vexview.network.ActionDispatcher;
import lk.vexview.network.PacketSender;
import lk.vexview.network.session.ViewRegistry;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.VexInventoryGui;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexSlot;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class GuiOpenListener implements Listener {
    public static Map<Player, VexGui> pendingGuis = new ConcurrentHashMap<>();
    public static Map<Player, VexGui> openGuis = new ConcurrentHashMap<>();
    public static Map<String, Integer> clientWidths = new ConcurrentHashMap<>();
    public static Map<String, Integer> clientHeights = new ConcurrentHashMap<>();

    @EventHandler
    void onQuit(PlayerQuitEvent event) {
        ActionDispatcher.closeAll(event.getPlayer());
        pendingGuis.remove(event.getPlayer());
        openGuis.remove(event.getPlayer());
        clientWidths.remove(event.getPlayer().getName());
        clientHeights.remove(event.getPlayer().getName());
    }

    public static void clear() {
        for (Player player : new ArrayList<>(openGuis.keySet())) {
            ActionDispatcher.closeGui(player);
        }
        pendingGuis.clear();
        openGuis.clear();
        clientWidths.clear();
        clientHeights.clear();
    }

    public static void handleSlotClick(Player player, ViewRegistry.View view, String componentId, boolean rightClick, Consumer<Event> dispatcher) {
        VexSlot slot;
        VexInventoryGui inventoryGui;
        Object gui = view.gui();
        if (!(gui instanceof VexInventoryGui) || view.projection() == null || !((view.getComponent(componentId)) instanceof VexSlot)) {
            return;
        }
        inventoryGui = (VexInventoryGui) gui;
        slot = (VexSlot) view.getComponent(componentId);
        if (!isActiveView(player, view)) {
            return;
        }
        int inventoryIndex = view.projection().slotIndex(componentId);
        int slotId = inventoryIndex >= 0 ? inventoryIndex - 36 : slot.getSlotIndex();
        ItemStack currentItem = inventoryIndex >= 0 ? player.getInventory().getItem(inventoryIndex) : slot.getItem();
        Map<String, ItemStack> snapshot = new HashMap<>();
        for (Map.Entry<String, VexComponents> entry : view.components().entrySet()) {
            VexComponents component = entry.getValue();
            if (!(component instanceof VexSlot)) continue;
            VexSlot otherSlot = (VexSlot) component;
            if (view.getComponentId(component) == null) continue;
            int index = view.projection().slotIndex(entry.getKey());
            snapshot.put(entry.getKey(), index >= 0 ? player.getInventory().getItem(index) : otherSlot.getItem());
        }
        VexSlotInteractEvent.Pre pre = new VexSlotInteractEvent.Pre(player, slotId, currentItem);
        dispatcher.accept(pre);
        if (!isActiveView(player, view) || view.getComponent(componentId) != slot) {
            return;
        }
        if (pre.isCancelled()) {
            restoreItems(player, view, componentId, snapshot);
            return;
        }
        ItemStack cursor = normalizeItem(inventoryGui.getCrossItem());
        ItemStack target = normalizeItem(inventoryIndex >= 0 ? player.getInventory().getItem(inventoryIndex) : slot.getItem());
        boolean canDragOut = cursor != null && (target == null || rightClick && !target.isSimilar(cursor));
        boolean canDragIn = target != null && (cursor == null || cursor.isSimilar(target) || rightClick);
        if (canDragOut && !slot.isDragOut() || canDragIn && !slot.isDragIn()) {
            restoreItems(player, view, componentId, snapshot);
            return;
        }
        if (cursor == null) {
            if (target != null) {
                int amount = rightClick ? (target.getAmount() + 1) / 2 : target.getAmount();
                cursor = target.clone();
                cursor.setAmount(amount);
                target.setAmount(target.getAmount() - amount);
            }
        } else if (target == null) {
            int amount = rightClick ? 1 : Math.min(cursor.getAmount(), cursor.getMaxStackSize());
            target = cursor.clone();
            target.setAmount(amount);
            cursor.setAmount(cursor.getAmount() - amount);
        } else if (target.isSimilar(cursor)) {
            int amount = Math.min(rightClick ? 1 : cursor.getAmount(), Math.max(0, target.getMaxStackSize() - target.getAmount()));
            target.setAmount(target.getAmount() + amount);
            cursor.setAmount(cursor.getAmount() - amount);
        } else if (!rightClick && cursor.getAmount() <= cursor.getMaxStackSize()) {
            ItemStack swap = target;
            target = cursor;
            cursor = swap;
        }
        target = normalizeItem(target);
        cursor = normalizeItem(cursor);
        slot.setItem(target);
        if (inventoryIndex >= 0) {
            player.getInventory().setItem(inventoryIndex, target);
        }
        inventoryGui.setCrossItem(cursor);
        dispatcher.accept(new VexSlotInteractEvent.Post(player, slotId, target));
        if (isActiveView(player, view)) {
            restoreItems(player, view, componentId, snapshot);
        }
    }

    private static boolean isActiveView(Player player, ViewRegistry.View view) {
        return view.isOpen() && view == ActionDispatcher.getGuiView(player) && view.gui() == openGuis.get(player);
    }

    private static ItemStack normalizeItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir() || itemStack.getAmount() <= 0) {
            return null;
        }
        return itemStack.clone();
    }

    private static void restoreItems(Player player, ViewRegistry.View view, String componentId, Map<String, ItemStack> snapshot) {
        VexGui gui = view.gui();
        if (!(gui instanceof VexInventoryGui) || view.projection() == null) {
            return;
        }
        VexInventoryGui inventoryGui = (VexInventoryGui) gui;
        boolean componentChanged = !(view.getComponent(componentId) instanceof VexSlot);
        ItemStack cursor = normalizeItem(inventoryGui.getCrossItem());
        for (Map.Entry<String, VexComponents> entry : view.components().entrySet()) {
            String id = entry.getKey();
            VexComponents component = entry.getValue();
            if (!(component instanceof VexSlot)) continue;
            VexSlot slot = (VexSlot) component;
            int index = view.projection().slotIndex(id);
            ItemStack item = index >= 0 ? player.getInventory().getItem(index) : slot.getItem();
            if (item != null && (item.getType().isAir() || item.getAmount() <= 0)) {
                item = null;
            }
            if (index >= 0 && !Objects.equals(slot.getItem(), item)) {
                slot.setItem(normalizeItem(item));
            }
            if (!id.equals(componentId) && !componentChanged && Objects.equals(snapshot.get(id), item)) continue;
            componentChanged = false;
            JsonObject obj = new JsonObject();
            obj.add("item", serializeItem(item));
            obj.add("cursor", serializeItem(cursor));
            long seq = view.nextSeq();
            if (seq <= 0L) {
                return;
            }
            PacketSender.sendGuiUpdate(player, GuiUpdateData.patch(view.viewInstanceId(), seq, id, view.parentOf(id), obj));
        }
        player.updateInventory();
    }

    private static JsonElement serializeItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir() || itemStack.getAmount() <= 0) {
            return JsonNull.INSTANCE;
        }
        return ItemSerializer.serialize(itemStack).toJson();
    }

    public static void closeGui(Player player, ViewRegistry.View view) {
        Object gui = view.gui();
        if (!(gui instanceof VexInventoryGui)) {
            return;
        }
        VexInventoryGui inventoryGui = (VexInventoryGui) gui;
        ArrayList<ItemStack> toReturn = new ArrayList<>();
        ItemStack cursor = normalizeItem(inventoryGui.getCrossItem());
        inventoryGui.setCrossItem(null);
        if (cursor != null) {
            toReturn.add(cursor);
        }
        if (view.projection() != null) {
            for (Map.Entry<String, VexComponents> entry : view.components().entrySet()) {
                VexComponents component = entry.getValue();
                if (view.projection().slotIndex(entry.getKey()) >= 0 || !(component instanceof VexSlot)) continue;
                VexSlot slot = (VexSlot) component;
                if (!slot.isTakeBackOnClose()) continue;
                ItemStack item = normalizeItem(slot.getItem());
                slot.setItem(null);
                if (item == null) continue;
                toReturn.add(item);
            }
        }
        for (ItemStack item : toReturn) {
            for (ItemStack leftover : player.getInventory().addItem(item).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftover);
            }
        }
    }
}
