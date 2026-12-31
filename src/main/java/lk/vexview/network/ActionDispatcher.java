package lk.vexview.network;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.Main;
import lk.vexview.core.component.VexTextArea;
import lk.vexview.core.component.VexTextField;
import lk.vexview.core.protocol.v3.Channel;
import lk.vexview.core.protocol.v3.Envelope;
import lk.vexview.core.protocol.v3.Session;
import lk.vexview.core.protocol.v3.dto.inventory.InventoryActionDto;
import lk.vexview.event.ButtonClickEvent;
import lk.vexview.event.CheckBoxEvent;
import lk.vexview.event.KeyBoardPressEvent;
import lk.vexview.event.VexChannelChatEvent;
import lk.vexview.event.VexSlotClickEvent;
import lk.vexview.compat.Features;
import lk.vexview.event.VexTextInputEvent;
import lk.vexview.event.gui.VexGuiCloseEvent;
import lk.vexview.event.gui.VexGuiOpenEvent;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.VexInventoryGui;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexCheckBox;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexSlot;
import lk.vexview.listener.GuiOpenListener;
import lk.vexview.listener.VerificationListener;
import lk.vexview.manager.InventoryManager;
import lk.vexview.network.session.ActionVerifier;
import lk.vexview.network.session.Decision;
import lk.vexview.network.session.GuiAction;
import lk.vexview.network.session.GuiCloseAction;
import lk.vexview.network.session.GuiInputAction;
import lk.vexview.network.session.SessionRegistry;
import lk.vexview.network.session.ViewRegistry;
import lk.vexview.network.session.ViewType;
import com.google.gson.JsonElement;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

/**
 * Dispatches incoming client actions (button clicks, input changes, slot clicks,
 * GUI close, sidebar interactions) to the corresponding Bukkit events.
 */
public final class ActionDispatcher {
    private static final SessionRegistry sessions = new SessionRegistry();
    private static final ViewRegistry views = new ViewRegistry();
    private static final ActionVerifier verifier = new ActionVerifier(sessions, views);

    private final Executor mainThreadExecutor;
    private final Dispatcher eventDispatcher;

    public ActionDispatcher() {
        this(runnable -> Bukkit.getScheduler().runTask(Main.main, runnable),
                event -> Bukkit.getPluginManager().callEvent(event));
    }

    private ActionDispatcher(Executor mainThreadExecutor, Dispatcher eventDispatcher) {
        this.mainThreadExecutor = Objects.requireNonNull(mainThreadExecutor, "mainThreadExecutor");
        this.eventDispatcher = Objects.requireNonNull(eventDispatcher, "eventDispatcher");
    }

    public static void registerProjection(Player player, InventoryProjection projection) {
        if (player == null || projection == null) {
            throw new IllegalArgumentException("player/projection must not be null");
        }
        views.create(player.getUniqueId(), projection.dto().viewInstanceId(), projection.enabled(), Map.of(),
                projection.components(), ViewType.SIDEBAR);
        sessions.getOrCreate(player.getUniqueId());
    }

    public static void registerGui(Player player, GuiProjection projection) {
        if (player == null || projection == null) {
            return;
        }
        views.create(player.getUniqueId(), projection);
        sessions.getOrCreate(player.getUniqueId());
    }

    public static void registerGui(Player player, UUID viewInstanceId, VexGui gui) {
        if (player == null || viewInstanceId == null || gui == null) {
            return;
        }
        views.create(player.getUniqueId(), viewInstanceId, gui);
        sessions.getOrCreate(player.getUniqueId());
    }

    public static ViewRegistry.View getCurrentView(Player player) {
        if (player == null) {
            return null;
        }
        return views.getOpenView(player.getUniqueId());
    }

    public static ViewRegistry.View getGuiView(Player player) {
        if (player == null) {
            return null;
        }
        return views.getOpenView(player.getUniqueId(), ViewType.GUI);
    }

    public static void closeGui(Player player) {
        ViewRegistry.View view = getGuiView(player);
        if (view == null || !view.close()) {
            return;
        }
        GuiOpenListener.closeGui(player, view);
        GuiOpenListener.openGuis.remove(player, view.gui());
        GuiOpenListener.pendingGuis.remove(player, view.gui());
    }

    public static void closeAll(Player player) {
        if (player == null) {
            return;
        }
        closeGui(player);
        UUID playerId = player.getUniqueId();
        HudButtons.clear(playerId);
        views.removePlayer(playerId);
        sessions.remove(playerId);
    }

    public static void shutdown() {
        HudButtons.clear(null);
        views.clear();
        sessions.clear();
    }

    public void handle(Player player, Channel channel, Envelope envelope) {
        if (player == null || channel == null || envelope == null) {
            return;
        }
        JsonElement data = envelope.data();
        boolean typed = "gui_action".equals(envelope.type()) || "gui_close".equals(envelope.type()) || "sidebar".equals(envelope.type());
        if (!(typed || data.isJsonPrimitive() && data.getAsJsonPrimitive().isString())) {
            return;
        }
        String type = envelope.type();
        String subtype = envelope.subType();
        String payload = (data.isJsonPrimitive() && data.getAsJsonPrimitive().isString()) ? data.getAsString() : "";
        this.mainThreadExecutor.execute(() -> this.dispatch(channel, player, envelope, type, subtype, payload));
    }

    private static boolean parentMatches(ViewRegistry.View view, GuiAction action) {
        String parent = view.parentOf(action.componentId());
        JsonElement value = action.value();
        if (parent == null) {
            return value == null || value.isJsonNull() || !value.isJsonObject() || !value.getAsJsonObject().has("parentComponentId");
        }
        if (value == null || !value.isJsonObject()) {
            return false;
        }
        JsonElement parentElement = value.getAsJsonObject().get("parentComponentId");
        return parentElement != null && parentElement.isJsonPrimitive() && parentElement.getAsJsonPrimitive().isString()
                && parent.equals(parentElement.getAsString());
    }

    private void dispatchOpenEvent(Player player) {
        this.eventDispatcher.dispatch(new VexGuiOpenEvent(player));
    }

    private void dispatchKeyPress(int key, Player player, boolean pressed, String type) {
        this.eventDispatcher.dispatch(new KeyBoardPressEvent(key, player, pressed, type));
    }

    private void dispatch(Channel channel, Player player, Envelope envelope, String type, String subtype, String payload) {
        if (!player.isOnline()) return;
        if (channel == Channel.CHAT) {
            ChatManager.handleChat(player, envelope);
            return;
        }
        if (channel != Channel.NORMAL) return;
        if ("gui_action".equals(type)) {
            if ("slot".equals(subtype)) {
                this.dispatchSlotClick(player, envelope);
                return;
            }
            if (!"button".equals(subtype)) {
                this.dispatchInput(player, envelope);
                return;
            }
            this.dispatchButtonClick(player, envelope);
            return;
        }
        if ("gui_close".equals(type)) {
            this.dispatchGuiClose(player, envelope);
            return;
        }
        if ("sidebar".equals(type)) {
            this.dispatchSidebar(player, envelope, subtype);
            return;
        }
        this.dispatchLegacy(player, type, subtype, payload);
    }

    private void dispatchSlotClick(Player player, Envelope envelope) {
        GuiAction action;
        InventoryActionDto slotAction;
        try {
            action = GuiAction.parse(envelope);
            if (!action.value().isJsonObject()) {
                return;
            }
            slotAction = InventoryActionDto.fromJson(action.viewInstanceId(), action.componentId(),
                    action.actionSeq(), action.value().getAsJsonObject());
        } catch (IllegalArgumentException e) {
            return;
        }
        ViewRegistry.View view = views.get(action.viewInstanceId());
        if (view == null || view.gui() == null || !parentMatches(view, action)) {
            return;
        }
        VexComponents component = view.getComponent(action.componentId());
        if (!(component instanceof VexSlot)) {
            return;
        }
        if (((lk.vexview.core.component.VexSlot) component).getSlotIndex() != slotAction.slotIndex()) {
            return;
        }
        UUID playerId = player.getUniqueId();
        Decision decision = verifier.verify(playerId, sessions.getOrCreate(playerId), action);
        if (!decision.isAllowed()) {
            return;
        }
        VexSlotClickEvent.ClickType clickType;
        if (slotAction.clickType() == InventoryActionDto.ClickType.LEFT) {
            clickType = VexSlotClickEvent.ClickType.LEFT_CLICK;
        } else if (slotAction.clickType() == InventoryActionDto.ClickType.RIGHT) {
            clickType = VexSlotClickEvent.ClickType.RIGHT_CLICK;
        } else {
            clickType = VexSlotClickEvent.ClickType.MIDDLE_CLICK;
        }
        if (!(view.gui() instanceof VexInventoryGui)) {
            this.eventDispatcher.dispatch(new VexSlotClickEvent(clickType, player, component.getId()));
            return;
        }
        if (slotAction.clickType() == InventoryActionDto.ClickType.MIDDLE) {
            return;
        }
        GuiOpenListener.handleSlotClick(player, view, action.componentId(),
                slotAction.clickType() == InventoryActionDto.ClickType.RIGHT, this.eventDispatcher::dispatch);
    }

    private void dispatchButtonClick(Player player, Envelope envelope) {
        GuiAction action;
        try {
            action = GuiAction.parse(envelope);
        } catch (IllegalArgumentException e) {
            return;
        }
        UUID playerId = player.getUniqueId();
        Decision decision = verifier.verify(playerId, sessions.getOrCreate(playerId), action);
        if (!decision.isAllowed()) {
            return;
        }
        ViewRegistry.View view = views.get(action.viewInstanceId());
        if (view == null || view.gui() == null || !parentMatches(view, action)) {
            return;
        }
        VexGui gui = view.gui();
        VexComponents component = view.getComponent(action.componentId());
        if (!(component instanceof VexButton)) {
            return;
        }
        if (!((lk.vexview.core.component.button.VexButton) component).isEnabled()) {
            return;
        }
        ButtonClickEvent event = new ButtonClickEvent((VexButton) component, gui, player);
        this.eventDispatcher.dispatch(event);
        if (event.isCancelled()) {
            return;
        }
        if (Features.isLoginGui(player, gui) && "vexview_login_button".equals(action.componentId())) {
            Features.submitLogin(player, gui, action.componentId(), action.value());
            return;
        }
        ((VexButton) component).run(player);
    }

    private void dispatchInput(Player player, Envelope envelope) {
        GuiInputAction input;
        try {
            input = GuiInputAction.parse(envelope);
        } catch (IllegalArgumentException e) {
            return;
        }
        UUID playerId = player.getUniqueId();
        Decision decision = verifier.verify(playerId, sessions.getOrCreate(playerId), input.action());
        if (!decision.isAllowed()) {
            return;
        }
        ViewRegistry.View view = views.get(input.action().viewInstanceId());
        if (view == null || view.gui() == null || !parentMatches(view, input.action())) {
            return;
        }
        if (Features.isLoginGui(player, view.gui())) return;
        VexComponents component = view.getComponent(input.action().componentId());
        if (component == null) {
            return;
        }
        JsonElement value = input.value();
        if ("checkbox".equals(input.subType())) {
            if (!(component instanceof VexCheckBox)) {
                return;
            }
            VexCheckBox checkBox = (VexCheckBox) component;
            boolean checked;
            if (value.isJsonObject()) {
                JsonElement checkedElement = value.getAsJsonObject().get("checked");
                if (checkedElement == null || !checkedElement.isJsonPrimitive() || !checkedElement.getAsJsonPrimitive().isBoolean()) {
                    return;
                }
                checked = checkedElement.getAsBoolean();
            } else {
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                    return;
                }
                checked = value.getAsBoolean();
            }
            checkBox.setChecked(checked);
            this.eventDispatcher.dispatch(new CheckBoxEvent(player, checkBox));
            return;
        }
        if (!(component instanceof VexTextField) && !(component instanceof lk.vexview.gui.components.VexTextArea)) {
            return;
        }
        String text;
        if (value.isJsonObject()) {
            JsonElement valueElement = value.getAsJsonObject().get("value");
            if (valueElement == null || !valueElement.isJsonPrimitive() || !valueElement.getAsJsonPrimitive().isString()) {
                return;
            }
            text = valueElement.getAsString();
        } else {
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                return;
            }
            text = value.getAsString();
        }
        int maxLength = component instanceof VexTextField
                ? ((VexTextField) component).getMaxLength()
                : ((lk.vexview.gui.components.VexTextArea) component).getMaxLength();
        if (maxLength > 0 && text.codePointCount(0, text.length()) > maxLength) {
            return;
        }
        if (component instanceof VexTextField) {
            ((VexTextField) component).setValue(text);
        } else {
            ((VexTextArea) component).setValue(text);
        }
        this.eventDispatcher.dispatch(new VexTextInputEvent(player, component, text));
    }

    private void dispatchGuiClose(Player player, Envelope envelope) {
        GuiCloseAction close;
        try {
            close = GuiCloseAction.parse(envelope);
        } catch (IllegalArgumentException e) {
            return;
        }
        UUID playerId = player.getUniqueId();
        Decision decision = verifier.verify(playerId, sessions.getOrCreate(playerId), close);
        if (!decision.isAllowed()) {
            return;
        }
        ViewRegistry.View view = views.get(close.viewInstanceId());
        if (view == null || !view.isOpen()) {
            return;
        }
        GuiOpenListener.closeGui(player, view);
        this.eventDispatcher.dispatch(new VexGuiCloseEvent(player));
        GuiOpenListener.openGuis.remove(player, view.gui());
        GuiOpenListener.pendingGuis.remove(player, view.gui());
    }

    private void dispatchSidebar(Player player, Envelope envelope, String subtype) {
        if ("open".equals(subtype) || "close".equals(subtype)) {
            GuiCloseAction close;
            try {
                close = GuiCloseAction.parse(envelope.data());
            } catch (IllegalArgumentException e) {
                return;
            }
            UUID playerId = player.getUniqueId();
            Decision decision = verifier.verify(playerId, sessions.getOrCreate(playerId), close);
            if (!decision.isAllowed()) {
                return;
            }
            ViewRegistry.View view = views.get(close.viewInstanceId());
            if (view == null || view.type() != ViewType.SIDEBAR) {
                return;
            }
            if ("open".equals(subtype) && view.markOpened()) {
                InventoryManager.onOpen(player);
                return;
            }
            if (!"close".equals(subtype)) {
                return;
            }
            InventoryManager.onClose(player);
            views.closeView(playerId, close.viewInstanceId());
            return;
        }
        if (!"button".equals(subtype) && !"click".equals(subtype)) {
            return;
        }
        GuiAction action;
        try {
            action = GuiAction.parse(envelope.data());
        } catch (IllegalArgumentException e) {
            return;
        }
        UUID playerId = player.getUniqueId();
        Decision decision = verifier.verify(playerId, sessions.getOrCreate(playerId), action);
        if (!decision.isAllowed()) {
            return;
        }
        ViewRegistry.View view = views.get(action.viewInstanceId());
        if (view == null || view.type() != ViewType.SIDEBAR) {
            return;
        }
        VexComponents component = view.getComponent(action.componentId());
        if ("button".equals(subtype) && component instanceof VexButton) {
            VexButton button = (VexButton) component;
            ButtonClickEvent event = new ButtonClickEvent(button, null, player);
            this.eventDispatcher.dispatch(event);
            if (event.isCancelled()) {
                return;
            }
            InventoryManager.onButtonClick(player, button);
            return;
        }
        if (!"click".equals(subtype) || !(component instanceof VexSlot)) {
            return;
        }
        InventoryManager.onSlotClick(player, (VexSlot) component);
    }

    private void dispatchLegacy(Player player, String type, String subtype, String payload) {
        switch (type) {
            case "button":
            case "checkbox":
            case "fieldtext":
            case "areatext":
            case "slot_click":
            case "gui_close":
                return;
            case "key_press": {
                if (!VerificationListener.isVerified(player)) return;
                String context = subtype.startsWith("gui_") ? "GUI" : "NOGUI";
                String state = subtype.startsWith("gui_") ? subtype.substring(4) : subtype;
                if ("GUI".equals(context) && getGuiView(player) == null) return;
                int key;
                try {
                    key = Integer.parseInt(payload);
                } catch (NumberFormatException ex) {
                    return;
                }
                if (key < 32 || key > 348) return;
                switch (state) {
                    case "press", "1", "x_1" -> dispatchKeyPress(key, player, true, context);
                    case "release", "0", "x_0" -> dispatchKeyPress(key, player, false, context);
                    case "hold" -> eventDispatcher.dispatch(new lk.vexview.event.KeyBoardHoldEvent(key, player, context));
                }
                return;
            }
            case "gui_open": {
                var view = getGuiView(player);
                if (view != null && view.viewInstanceId().toString().equals(payload)
                        && view.markOpened()) dispatchOpenEvent(player);
                return;
            }
            case "hud_button": {
                VexButton button = HudButtons.get(player, payload);
                if (button == null || !button.isEnabled()) {
                    return;
                }
                ButtonClickEvent event = new ButtonClickEvent(button, null, player);
                this.eventDispatcher.dispatch(event);
                if (event.isCancelled()) {
                    return;
                }
                button.run(player);
                return;
            }
            case "channel_chat": {
                this.eventDispatcher.dispatch(new VexChannelChatEvent(null, player, subtype));
                return;
            }
            case "gamemenu": {
                if ("open".equals(subtype) || "none".equals(subtype)) {
                    this.eventDispatcher.dispatch(new lk.vexview.event.VexGameMenuEvent(player));
                }
                return;
            }
            case "ver": {
                if (!"get".equals(subtype) && !"resize".equals(subtype)) return;
                String[] parts = payload.split(":", 3);
                if (parts.length == 3) {
                    try {
                        int width = Integer.parseInt(parts[1]);
                        int height = Integer.parseInt(parts[2]);
                        if (width > 0 && height > 0 && width <= 65535 && height <= 65535) {
                            String name = player.getName();
                            Integer oldWidth = GuiOpenListener.clientWidths.put(name, width);
                            Integer oldHeight = GuiOpenListener.clientHeights.put(name, height);
                            if (!Objects.equals(oldWidth, width) || !Objects.equals(oldHeight, height)) {
                                eventDispatcher.dispatch(new lk.vexview.event.PlayerClientWindowSizeEvent(player, width, height));
                            }
                        }
                    } catch (NumberFormatException ignored) {
                        // Older clients may omit dimensions.
                    }
                }
                if ("get".equals(subtype)) VerificationListener.verify(player);
                return;
            }
        }
    }

    @FunctionalInterface
    interface Executor {
        void execute(Runnable runnable);
    }

    @FunctionalInterface
    interface Dispatcher {
        void dispatch(Event event);
    }
}
