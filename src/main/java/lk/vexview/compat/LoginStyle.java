package lk.vexview.compat;

import com.google.gson.JsonObject;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Reads the style section of login.yml and turns it into the client-side render style.
 * The layout values (field/button sizes, card padding/position) are needed on the server
 * to place the VexGui components; all visual values are passed through as JSON.
 *
 * <p>Defaults follow Minecraft's pixel/bevel language while keeping the login panel docked
 * at the bottom so a background's central logo/artwork stays unobstructed.</p>
 */
final class LoginStyle {
    final String layout;
    final double splitRatio;
    final boolean cardEnabled;
    final int cardPadding;
    final int cardWidth;
    final int cardMargin;
    final String cardPosition;
    final String titleColor;
    final double titleScale;
    final boolean titleBold;
    final boolean titleShadow;
    final int fieldWidth;
    final int fieldHeight;
    final int buttonWidth;
    final int buttonHeight;
    final int buttonGap;
    final boolean chatMatchFormWidth;
    private final JsonObject renderBase;

    private LoginStyle(String layout, double splitRatio, boolean cardEnabled, int cardPadding, int cardWidth,
                       int cardMargin, String cardPosition,
                       String titleColor, double titleScale, boolean titleBold, boolean titleShadow,
                       int fieldWidth, int fieldHeight, int buttonWidth, int buttonHeight, int buttonGap,
                       boolean chatMatchFormWidth,
                       JsonObject renderBase) {
        this.layout = layout;
        this.splitRatio = splitRatio;
        this.cardEnabled = cardEnabled;
        this.cardPadding = cardPadding;
        this.cardWidth = cardWidth;
        this.cardMargin = cardMargin;
        this.cardPosition = cardPosition;
        this.titleColor = titleColor;
        this.titleScale = titleScale;
        this.titleBold = titleBold;
        this.titleShadow = titleShadow;
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.buttonWidth = buttonWidth;
        this.buttonHeight = buttonHeight;
        this.buttonGap = buttonGap;
        this.chatMatchFormWidth = chatMatchFormWidth;
        this.renderBase = renderBase;
    }

    static LoginStyle load(YamlConfiguration config) {
        String layout = config.getString("style.layout", "split");
        layout = layout == null ? "split" : layout.trim().toLowerCase();
        if (!"dock".equals(layout)) {
            layout = "split";
        }
        double splitRatio = clampDouble(config.getDouble("style.split.ratio", 0.55), 0.35, 0.7);
        boolean cardEnabled = config.getBoolean("style.card.enabled", true);
        int cardPadding = clamp(config.getInt("style.card.padding", 20), 0, 80);
        int configuredCardWidth = config.getInt("style.card.width", 0);
        int cardWidth = configuredCardWidth > 0 ? clamp(configuredCardWidth, 160, 2048) : 0;
        int cardMargin = clamp(config.getInt("style.card.margin", 18), 0, 200);
        String cardPosition = config.getString("style.card.position", "bottom");
        cardPosition = cardPosition == null ? "bottom" : cardPosition.trim().toLowerCase();
        if (!"top".equals(cardPosition) && !"center".equals(cardPosition)) {
            cardPosition = "bottom";
        }
        String titleColor = config.getString("style.title.color", "#FFF2F2F2");
        if (titleColor == null || titleColor.isBlank()) {
            titleColor = "#FFF2F2F2";
        }
        double titleScale = clampDouble(config.getDouble("style.title.scale", 1.5), 0.8, 2.5);
        boolean titleBold = config.getBoolean("style.title.bold", true);
        boolean titleShadow = config.getBoolean("style.title.shadow", true);
        int fieldWidth = clamp(config.getInt("style.field.width", 220), 80, 420);
        int fieldHeight = clamp(config.getInt("style.field.height", 24), 18, 40);
        int buttonWidth = clamp(config.getInt("style.button.width", 132), 70, 320);
        int buttonHeight = clamp(config.getInt("style.button.height", 24), 18, 40);
        int buttonGap = clamp(config.getInt("style.button.gap", 10), 2, 40);
        boolean chatMatchFormWidth = config.getBoolean("style.chat.match-form-width", true);

        JsonObject base = new JsonObject();
        base.addProperty("layout", layout);
        base.addProperty("scrim", string(config, "style.scrim", "#33000000"));
        base.addProperty("scrimBottom", string(config, "style.scrim-bottom", "#A6000000"));

        JsonObject card = new JsonObject();
        card.addProperty("enabled", cardEnabled);
        card.addProperty("color", string(config, "style.card.color", "#E61B2029"));
        card.addProperty("borderColor", string(config, "style.card.border-color", "#FF343A46"));
        card.addProperty("radius", clamp(config.getInt("style.card.radius", 0), 0, 40));
        card.addProperty("borderWidth", clamp(config.getInt("style.card.border-width", 1), 1, 4));
        card.addProperty("shadow", config.getBoolean("style.card.shadow", true));
        card.addProperty("bevel", config.getBoolean("style.card.bevel", true));
        card.addProperty("position", cardPosition);
        card.addProperty("margin", cardMargin);
        base.add("card", card);

        JsonObject field = new JsonObject();
        field.addProperty("radius", clamp(config.getInt("style.field.radius", 0), 0, 40));
        field.addProperty("bevel", config.getBoolean("style.field.bevel", false));
        field.addProperty("texture", config.getBoolean("style.field.texture", true));
        field.addProperty("background", string(config, "style.field.background", "#C0000000"));
        field.addProperty("focusBackground", string(config, "style.field.focus-background", "#D9000000"));
        field.addProperty("border", string(config, "style.field.border", "#FFA0A0A0"));
        field.addProperty("focusBorder", string(config, "style.field.focus-border", "#FFD7E6FF"));
        field.addProperty("text", string(config, "style.field.text", "#FFFFFFFF"));
        field.addProperty("placeholder", string(config, "style.field.placeholder", "#FF808080"));
        base.add("field", field);

        JsonObject button = new JsonObject();
        button.addProperty("radius", clamp(config.getInt("style.button.radius", 0), 0, 40));
        button.addProperty("bevel", config.getBoolean("style.button.bevel", true));
        button.addProperty("texture", config.getBoolean("style.button.texture", true));
        button.addProperty("primary", string(config, "style.button.primary", "#FF3B7D45"));
        button.addProperty("primaryHover", string(config, "style.button.primary-hover", "#FF4E9959"));
        button.addProperty("primaryBorder", string(config, "style.button.primary-border", "#FF12301A"));
        button.addProperty("secondary", string(config, "style.button.secondary", "#FF6D6D6D"));
        button.addProperty("secondaryHover", string(config, "style.button.secondary-hover", "#FF7A7A7A"));
        button.addProperty("secondaryBorder", string(config, "style.button.secondary-border", "#FF1E1E1E"));
        button.addProperty("text", string(config, "style.button.text", "#FFF5F5F5"));
        button.addProperty("disabled", string(config, "style.button.disabled", "#FF4A4A4A"));
        button.addProperty("disabledText", string(config, "style.button.disabled-text", "#FFA0A0A0"));
        base.add("button", button);

        JsonObject chat = new JsonObject();
        chat.addProperty("enabled", config.getBoolean("style.chat.enabled", true));
        chat.addProperty("position", string(config, "style.chat.position", "bottom-center").trim().toLowerCase());
        chat.addProperty("offsetX", clamp(config.getInt("style.chat.offset-x", 10), 0, 2000));
        chat.addProperty("offsetY", clamp(config.getInt("style.chat.offset-y", 20), 0, 2000));
        chat.addProperty("width", clamp(config.getInt("style.chat.width", 180), 120, 1200));
        chat.addProperty("fillWidth", config.getBoolean("style.chat.fill-width", false));
        chat.addProperty("fillHeight", config.getBoolean("style.chat.fill-height", true));
        chat.addProperty("topMargin", clamp(config.getInt("style.chat.top-margin", 10), 0, 2000));
        chat.addProperty("maxMessages", clamp(config.getInt("style.chat.max-messages", 8), 1, 32));
        chat.addProperty("maxLines", clamp(config.getInt("style.chat.max-lines", 16), 1, 60));
        chat.addProperty("maxAgeSeconds", clamp(config.getInt("style.chat.max-age-seconds", 60), 1, 300));
        chat.addProperty("padding", clamp(config.getInt("style.chat.padding", 4), 0, 32));
        chat.addProperty("lineHeight", clamp(config.getInt("style.chat.line-height", 9), 9, 24));
        chat.addProperty("radius", clamp(config.getInt("style.chat.radius", 0), 0, 40));
        chat.addProperty("bevel", config.getBoolean("style.chat.bevel", false));
        chat.addProperty("background", string(config, "style.chat.background", "#D90E1014"));
        chat.addProperty("border", string(config, "style.chat.border", "#FF3A404A"));
        chat.addProperty("shadow", config.getBoolean("style.chat.shadow", false));
        chat.addProperty("textShadow", config.getBoolean("style.chat.text-shadow", true));
        chat.addProperty("title", string(config, "style.chat.title", "服务器消息"));
        chat.addProperty("titleColor", string(config, "style.chat.title-color", "#FFE6C877"));
        chat.addProperty("titleBold", config.getBoolean("style.chat.title-bold", true));
        base.add("chat", chat);

        return new LoginStyle(layout, splitRatio, cardEnabled, cardPadding, cardWidth, cardMargin, cardPosition,
                titleColor, titleScale, titleBold, titleShadow, fieldWidth, fieldHeight, buttonWidth, buttonHeight,
                buttonGap, chatMatchFormWidth, base);
    }

    JsonObject render(int cardX, int cardY, int cardWidth, int cardHeight) {
        JsonObject json = this.renderBase.deepCopy();
        JsonObject card = json.getAsJsonObject("card");
        card.addProperty("x", cardX);
        card.addProperty("y", cardY);
        card.addProperty("width", cardWidth);
        card.addProperty("height", cardHeight);
        card.addProperty("enabled", this.cardEnabled);
        return json;
    }

    private static String string(YamlConfiguration config, String path, String fallback) {
        String value = config.getString(path, fallback);
        return value == null ? fallback : value;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
