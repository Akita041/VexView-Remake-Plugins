package lk.vexview.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.File;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lk.vexview.Main;
import lk.vexview.api.VexViewAPI;
import lk.vexview.event.PlayerClientWindowSizeEvent;
import lk.vexview.event.VerificationFinishEvent;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexText;
import lk.vexview.gui.components.VexTextField;
import lk.vexview.network.ActionDispatcher;
import lk.vexview.network.PacketSender;
import lk.vexview.network.packet.PacketPayload;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * VexView-Remake 原生扩展功能（各自独立配置文件）：
 * <ul>
 *   <li>announcement.yml：进服公告 GUI（可选等待 AuthMe 登录后再打开）</li>
 *   <li>login.yml：AuthMe 自定义登录界面（VexGui + VexTextField）</li>
 * </ul>
 * 使用新版字段（enabled / wait-authme / background 等），不读取旧版配置格式。
 */
public final class Features implements Listener {
    private static final int LOGIN_FIELD_ID = 190001;
    private static final String LOGIN_BUTTON = "vexview_login_button";

    private static boolean announcementEnabled;
    private static String announcementGui = "normal";
    private static boolean announcementAuthme;

    private static boolean loginEnabled;
    private static boolean loginFullscreen = true;
    private static String loginUrl = "[local]login.png";
    private static int loginX = -1, loginY = -1;
    private static int loginWidth = 694, loginHeight = 434;
    private static String loginColor = "3F76E4";
    private static boolean loginAlpha = true;
    private static LoginStyle loginStyle = LoginStyle.load(new YamlConfiguration());

    private static final Map<UUID, LoginSession> loginSessions = new ConcurrentHashMap<>();
    private static final Map<UUID, BukkitTask> authPollTasks = new ConcurrentHashMap<>();

    public Features() {
    }

    public static void init() {
        shutdown();
        loadAnnouncement();
        loadLogin();
    }

    // ------------------------------------------------------------------ config

    private static YamlConfiguration loadConfig(String name) {
        File file = new File(Main.path, name);
        if (!file.isFile()) {
            try {
                if (Main.main != null) Main.main.saveResource(name, false);
            } catch (RuntimeException ex) {
                Main.main.getLogger().warning("无法初始化 " + name + ": " + ex.getMessage());
            }
            file = new File(Main.path, name);
        }
        return file.isFile() ? YamlConfiguration.loadConfiguration(file) : new YamlConfiguration();
    }

    private static void loadAnnouncement() {
        YamlConfiguration config = loadConfig("announcement.yml");
        announcementEnabled = config.getBoolean("enabled", false);
        announcementAuthme = config.getBoolean("wait-authme", false);
        announcementGui = config.getString("gui", "normal");
    }

    private static void loadLogin() {
        YamlConfiguration config = loadConfig("login.yml");
        loginEnabled = config.getBoolean("enabled", false);
        loginFullscreen = config.getBoolean("fullscreen", true);
        loginUrl = config.getString("background", "[local]login.png");
        loginX = config.getInt("x", -1);
        loginY = config.getInt("y", -1);
        loginWidth = clampSize(config.getInt("width", 694), 694);
        loginHeight = clampSize(config.getInt("height", 434), 434);
        loginColor = config.getString("textfield.color", "3F76E4");
        loginAlpha = config.getBoolean("textfield.alpha", true);
        loginStyle = LoginStyle.load(config);
    }

    private static int clampSize(int value, int fallback) {
        if (value <= 0 || value > 4096) return fallback;
        return value;
    }

    // ------------------------------------------------------------------ events

    @EventHandler
    public void onVerified(VerificationFinishEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        cancelPoll(id);
        closeLogin(player);
        if (!loginEnabled && !announcementEnabled) return;
        boolean waitForAuth = loginEnabled || (announcementEnabled && announcementAuthme);
        Boolean authenticated = waitForAuth && authMeAvailable() ? isAuthenticated(player) : Boolean.TRUE;
        if (Boolean.TRUE.equals(authenticated)) {
            openAnnouncement(player);
            return;
        }
        if (loginEnabled && Boolean.FALSE.equals(authenticated)) {
            showLogin(player);
        }
        scheduleAuthPoll(player);
    }

    public static void shutdown() {
        authPollTasks.values().forEach(BukkitTask::cancel);
        authPollTasks.clear();
        for (UUID id : List.copyOf(loginSessions.keySet())) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) closeLogin(player);
        }
        loginSessions.clear();
    }

    private static boolean isCurrent(Player player, LoginSession session) {
        var view = ActionDispatcher.getGuiView(player);
        return session != null && view != null && view.gui() == session.gui();
    }

    private static void closeLogin(Player player) {
        LoginSession session = loginSessions.remove(player.getUniqueId());
        if (!isCurrent(player, session)) return;
        var view = ActionDispatcher.getGuiView(player);
        PacketSender.send(player, new PacketPayload("gui", view.viewInstanceId().toString(), "close") {});
        ActionDispatcher.closeGui(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        loginSessions.remove(uuid);
        BukkitTask task = authPollTasks.remove(uuid);
        if (task != null) task.cancel();
    }

    @EventHandler
    public void onClientWindowSize(PlayerClientWindowSizeEvent event) {
        LoginSession session = loginSessions.get(event.getPlayer().getUniqueId());
        if (!loginFullscreen || !isCurrent(event.getPlayer(), session) || !Boolean.FALSE.equals(isAuthenticated(event.getPlayer()))) {
            return;
        }
        showLogin(event.getPlayer());
    }

    // ------------------------------------------------------------------ announcement

    private static void openAnnouncement(Player player) {
        if (!announcementEnabled || announcementGui == null || announcementGui.isBlank()) return;
        VexViewAPI.openGui(player, announcementGui);
    }

    private static void scheduleAuthPoll(Player player) {
        UUID uuid = player.getUniqueId();
        if (authPollTasks.containsKey(uuid)) return;
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(Main.main, () -> {
            Player online = Bukkit.getPlayer(uuid);
            if (online == null || !online.isOnline()) {
                cancelPoll(uuid);
                return;
            }
            Boolean authenticated = isAuthenticated(online);
            if (authenticated == null || authenticated) {
                cancelPoll(uuid);
                closeLogin(online);
                if (Boolean.TRUE.equals(authenticated)) openAnnouncement(online);
            }
        }, 10L, 10L);
        authPollTasks.put(uuid, task);
    }

    private static void cancelPoll(UUID uuid) {
        BukkitTask task = authPollTasks.remove(uuid);
        if (task != null) task.cancel();
    }

    // ------------------------------------------------------------------ login GUI

    private static void showLogin(Player player) {
        UUID uuid = player.getUniqueId();
        int clientWidth = VexViewAPI.getPlayerClientWindowWidth(player);
        int clientHeight = VexViewAPI.getPlayerClientWindowHeight(player);
        boolean fullscreen = loginFullscreen && clientWidth > 0 && clientHeight > 0;
        int guiWidth;
        int guiHeight;
        int guiX;
        int guiY;
        if (fullscreen) {
            guiWidth = clientWidth;
            guiHeight = clientHeight;
            guiX = 0;
            guiY = 0;
        } else {
            guiWidth = loginWidth;
            guiHeight = loginHeight;
            guiX = loginFullscreen ? -1 : loginX;
            guiY = loginFullscreen ? -1 : loginY;
        }
        VexGui gui = new VexGui(loginUrl, guiX, guiY, guiWidth, guiHeight);
        gui.setClosable(false);
        gui.setChatOverlay(true);

        // 2.6.3-style dedicated login/register screen: two titles, masked password,
        // show/hide password, primary action button and "leave server".
        Boolean registered = isRegistered(player);
        if (registered == null) return;
        String titleText = registered ? "在下面输入密码即可完成登录" : "填写下面信息即可完成注册";
        String actionText = registered ? "登录" : "注册";

        LoginStyle style = loginStyle;
        boolean split = "split".equals(style.layout) && style.cardEnabled;
        int padding = style.cardEnabled ? style.cardPadding : 0;
        int leftWidth = split ? (int) Math.round(guiWidth * style.splitRatio) : 0;
        int rightWidth = split ? Math.max(1, guiWidth - leftWidth) : guiWidth;
        int contentLimit = split ? rightWidth : guiWidth;
        int horizontalMargin;
        if (split) {
            // Keep the same side margins relative to the right panel across GUI sizes.
            double factor = rightWidth / 272.0;
            horizontalMargin = (int) Math.round(padding * factor);
            horizontalMargin = Math.max(12, Math.min(36, horizontalMargin));
        } else {
            horizontalMargin = Math.max(12, padding);
        }
        int available = Math.max(100, contentLimit - horizontalMargin * 2);
        int toggleWidth = contentLimit >= 360 ? 80 : Math.min(72, Math.max(52, available / 3));
        int fieldWidth = Math.min(style.fieldWidth, Math.max(80, available - toggleWidth - 8));
        int fieldHeight = style.fieldHeight;
        int fieldGap = 8;
        int totalWidth = fieldWidth + fieldGap + toggleWidth;
        int fieldX;
        int toggleX;

        int buttonHeight = style.buttonHeight;
        int buttonGap = style.buttonGap;
        int buttonWidth;
        boolean sideBySide;
        if (split && available >= 60 * 2 + buttonGap) {
            buttonWidth = Math.min(style.buttonWidth, Math.max(60, (available - buttonGap) / 2));
            sideBySide = true;
        } else {
            buttonWidth = Math.min(style.buttonWidth, Math.max(70, available));
            sideBySide = available >= buttonWidth * 2 + buttonGap;
        }
        int buttonRowWidth = sideBySide ? buttonWidth * 2 + buttonGap : buttonWidth;
        int contentWidth = Math.max(totalWidth, buttonRowWidth);
        double titleScale = style.titleScale;
        int titleEstimate = estimateTextWidth(titleText, titleScale);
        if (split && titleEstimate > available && titleScale > 1.0) {
            int baseTitleWidth = Math.max(1, estimateTextWidth(titleText, 1.0));
            titleScale = Math.max(1.0, Math.min(titleScale, available / (double) baseTitleWidth));
            titleEstimate = estimateTextWidth(titleText, titleScale);
        }

        int titleHeight = (int) Math.ceil(9 * titleScale);
        int titleGap = 18;
        int fieldGapY = 12;
        int buttonBlockHeight = sideBySide ? buttonHeight : buttonHeight * 2 + 8;
        int contentHeight = titleHeight + titleGap + fieldHeight + fieldGapY + buttonBlockHeight;
        int titleY;
        int titleX;
        int titleAreaWidth;
        int cardLeft;
        int cardTop;
        int cardWidth;
        int cardHeight;
        int mainX;
        int leaveX;
        if (split) {
            cardLeft = leftWidth;
            cardTop = 0;
            cardWidth = rightWidth;
            cardHeight = guiHeight;
            titleX = leftWidth;
            titleAreaWidth = rightWidth;
            if ("top".equals(style.cardPosition)) {
                titleY = style.cardMargin;
            } else if ("center".equals(style.cardPosition)) {
                titleY = (guiHeight - contentHeight) / 2;
            } else {
                titleY = guiHeight - contentHeight - style.cardMargin;
            }
            titleY = Math.max(8, Math.min(titleY, Math.max(8, guiHeight - contentHeight - 8)));
            fieldX = Math.max(leftWidth, leftWidth + (rightWidth - totalWidth) / 2);
            toggleX = fieldX + fieldWidth + fieldGap;
            mainX = Math.max(leftWidth, leftWidth + (rightWidth - buttonRowWidth) / 2);
            leaveX = sideBySide ? mainX + buttonWidth + buttonGap : mainX + (buttonRowWidth - buttonWidth) / 2;
        } else {
            int minCardWidth = Math.max(160, contentWidth + padding * 2);
            int maxCardWidth = Math.max(160, guiWidth - 16);
            cardWidth = style.cardWidth > 0
                    ? Math.max(style.cardWidth, contentWidth + padding * 2)
                    : Math.max(contentWidth, titleEstimate) + padding * 2;
            cardWidth = Math.min(Math.max(minCardWidth, cardWidth), maxCardWidth);
            cardHeight = contentHeight + padding * 2;
            int maxCardTop = Math.max(8, guiHeight - cardHeight - 8);
            if ("top".equals(style.cardPosition)) {
                cardTop = style.cardMargin;
            } else if ("center".equals(style.cardPosition)) {
                cardTop = (guiHeight - cardHeight) / 2;
            } else {
                cardTop = guiHeight - cardHeight - style.cardMargin;
            }
            cardTop = Math.max(8, Math.min(maxCardTop, Math.max(0, cardTop)));
            cardLeft = Math.max(0, (guiWidth - cardWidth) / 2);
            titleX = 0;
            titleAreaWidth = guiWidth;
            titleY = cardTop + padding;
            fieldX = Math.max(0, (guiWidth - totalWidth) / 2);
            toggleX = fieldX + fieldWidth + fieldGap;
            mainX = Math.max(0, (guiWidth - buttonRowWidth) / 2);
            leaveX = sideBySide ? mainX + buttonWidth + buttonGap : Math.max(0, (guiWidth - buttonWidth) / 2);
        }
        int fieldY = titleY + titleHeight + titleGap;
        int buttonY = fieldY + fieldHeight + fieldGapY;
        int leaveY = sideBySide ? buttonY : buttonY + buttonHeight + 8;

        JsonObject styleJson = style.render(cardLeft, cardTop, cardWidth, cardHeight);
        if (split && style.chatMatchFormWidth) {
            JsonObject chatStyle = styleJson.getAsJsonObject("chat");
            if (chatStyle != null) {
                // Fixed to the form content width, so its share of the panel stays stable.
                chatStyle.addProperty("width", available);
                chatStyle.addProperty("offsetX", horizontalMargin);
            }
        }
        gui.setUiStyle(styleJson);

        String titleLine = (style.titleBold ? "§l" : "") + titleText;
        VexText title = new VexText(titleX, titleY, List.of(titleLine), titleScale);
        title.setWidth(titleAreaWidth);
        title.setAlign("center");
        title.setColor(style.titleColor);
        title.setShadow(style.titleShadow);
        gui.addComponent(title);

        VexTextField field = new VexTextField(fieldX, fieldY, fieldWidth, fieldHeight, 64, LOGIN_FIELD_ID);
        field.setPlaceholder("密码");
        field.setMasked(true);
        field.setMainColor(fieldMainColor());
        field.setSideColor(loginAlpha ? "#80000000" : "#FF000000");
        gui.addComponent(field);

        VexButton toggle = new VexButton("vexview_toggle_password:" + LOGIN_FIELD_ID, "显示密码",
                "", "", toggleX, fieldY, toggleWidth, fieldHeight);
        gui.addComponent(toggle);

        VexButton button = new VexButton(LOGIN_BUTTON, actionText, "",
                "", mainX, buttonY, buttonWidth, buttonHeight);
        gui.addComponent(button);

        VexButton leave = new VexButton("vexview_leave_server", "离开服务器", "",
                "", leaveX, leaveY, buttonWidth, buttonHeight);
        leave.setFunction(leavingPlayer -> leavingPlayer.kickPlayer("§7已离开服务器"));
        gui.addComponent(leave);

        VexViewAPI.openGui(player, gui);
        loginSessions.put(uuid, new LoginSession(gui, registered));
    }

    public static boolean isLoginGui(Player player, VexGui gui) {
        LoginSession session = loginSessions.get(player.getUniqueId());
        return session != null && session.gui() == gui;
    }

    // Login input is submitted once with the verified button action, never as a text change.
    public static void submitLogin(Player player, VexGui gui, String id, JsonElement value) {
        LoginSession session = loginSessions.get(player.getUniqueId());
        if (!LOGIN_BUTTON.equals(id) || !isCurrent(player, session) || session.gui() != gui
                || !value.isJsonObject()) return;
        JsonElement input = value.getAsJsonObject().get("password");
        if (input == null || !input.isJsonPrimitive() || !input.getAsJsonPrimitive().isString()) return;
        String password = input.getAsString();
        if (password.isEmpty() || password.codePointCount(0, password.length()) > 64
                || password.codePoints().anyMatch(ch -> Character.isWhitespace(ch) || Character.isISOControl(ch))) return;
        if (!Boolean.FALSE.equals(isAuthenticated(player))) return;
        Boolean registered = isRegistered(player);
        if (registered == null) return;
        if (registered != session.registered()) {
            showLogin(player);
            return;
        }
        player.performCommand(registered ? "login " + password : "register " + password + " " + password);
    }

    private static String fieldMainColor() {
        String value = loginColor == null ? "" : loginColor.trim();
        if (value.startsWith("#") || value.startsWith("0x") || value.startsWith("0X")) {
            return value;
        }
        if (value.matches("[0-9A-Fa-f]{6}")) {
            return (loginAlpha ? "#80" : "#FF") + value;
        }
        return (loginAlpha ? "#80" : "#FF") + "3F76E4";
    }

    private static int estimateTextWidth(String text, double scale) {
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            width += codePoint > 0x7F ? 9 : 6;
        }
        return (int) Math.ceil(width * scale);
    }

    // ------------------------------------------------------------------ AuthMe reflection

    private static Object authMeApi() {
        Plugin authMe = Bukkit.getPluginManager().getPlugin("AuthMe");
        if (authMe == null || !authMe.isEnabled()) return null;
        try {
            Class<?> apiClass = Class.forName("fr.xephi.authme.api.v3.AuthMeApi", true,
                    authMe.getClass().getClassLoader());
            return apiClass.getMethod("getInstance").invoke(null);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException ex) {
            return null;
        }
    }

    private static boolean authMeAvailable() {
        return authMeApi() != null;
    }

    private static Boolean isAuthenticated(Player player) {
        Object api = authMeApi();
        if (api == null) return null;
        try {
            Method method = api.getClass().getMethod("isAuthenticated", Player.class);
            return (Boolean) method.invoke(api, player);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException ex) {
            return null;
        }
    }

    private static Boolean isRegistered(Player player) {
        Object api = authMeApi();
        if (api == null) return null;
        try {
            Method method = api.getClass().getMethod("isRegistered", String.class);
            return (Boolean) method.invoke(api, player.getName());
        } catch (ReflectiveOperationException | LinkageError | ClassCastException ex) {
            return null;
        }
    }

    private record LoginSession(VexGui gui, boolean registered) {}
}
