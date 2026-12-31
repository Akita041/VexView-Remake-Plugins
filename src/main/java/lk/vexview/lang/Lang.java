package lk.vexview.lang;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import lk.vexview.Main;

/**
 * Localized messages for the plugin. Strings are loaded from the
 * {@code lk/vexview/lang/VexView*.properties} resource bundles.
 */
public final class Lang {
    public static String LOAD_START;
    public static String LOAD_HOOK_SUCCESS;
    public static String LOAD_HOOK_SKIP;
    public static String LOAD_INFO_AUTHOR;
    public static String LOAD_INFO_VERSION;
    public static String LOAD_END;
    public static String COMMAND_ILLEGAL_ARGS_FLOWVIEW;
    public static String COMMAND_NO_PERMISSION;
    public static String COMMAND_RELOAD_SUCCESS;
    public static String COMMAND_SENDHUD_ARGS;
    public static String FILE_NOT_FOUND;
    public static String SCOREBOARD_FAILED;
    public static String USE_VEXVIEW;
    public static String CANT_LOAD_VEXVIEW;
    public static String YOUR_VERSION;
    public static String TAG_ADD;
    public static String TAG_REMOVE;
    public static String TAG_ILLEGAL;
    public static String TAG_WORLD_LIST;
    public static String TAG_LOCAL;
    public static String TAG_PLAYER_LIST;
    public static String DATABASE_LOAD;
    public static String DATABASE_NONE;
    public static String ITEM_ERROR;
    public static String LANG_SET;
    public static String LOAD_FINISH;

    private Lang() {
    }

    public static void load() {
        get("allow.function");
        LOAD_FINISH = get("load.finish");
        DATABASE_LOAD = get("database.load");
        DATABASE_NONE = get("database.none");
        SCOREBOARD_FAILED = get("sbfailed");
        get("sbsuccess");
        ITEM_ERROR = get("item.error");
        LANG_SET = get("lang.set") + "§f" + Locale.getDefault().getDisplayCountry() + " §e(" + Locale.getDefault() + ")";
        LOAD_START = get("load.start");
        LOAD_HOOK_SUCCESS = get("load.hook.success");
        LOAD_HOOK_SKIP = get("load.hook.skip");
        LOAD_INFO_AUTHOR = get("load.info.author");
        LOAD_INFO_VERSION = get("load.info.version", Main.main.getDescription().getVersion());
        LOAD_END = get("load.end");
        get("command.illegal.args.gui");
        COMMAND_ILLEGAL_ARGS_FLOWVIEW = get("command.illegal.args.flowview");
        COMMAND_NO_PERMISSION = get("command.no.permission");
        COMMAND_RELOAD_SUCCESS = get("command.reload.success");
        COMMAND_SENDHUD_ARGS = get("command.sendhud.args");
        FILE_NOT_FOUND = get("file.not.found");
        USE_VEXVIEW = get("use.vexview");
        get("unload.vexview");
        CANT_LOAD_VEXVIEW = get("cantload.vexview");
        YOUR_VERSION = get("your.version");
        get("version.hook");
        get("version.nothook");
        get("class.not.found");
        TAG_ADD = get("tag.add");
        TAG_REMOVE = get("tag.remove");
        TAG_ILLEGAL = get("tag.illegal");
        TAG_WORLD_LIST = get("tag.worldlist");
        TAG_PLAYER_LIST = get("tag.playerlist");
        TAG_LOCAL = get("tag.local");
    }

    public static String get(String key, Object... args) {
        Locale locale = Locale.getDefault();
        ResourceBundle bundle = ResourceBundle.getBundle("lk/vexview/lang/VexView", locale);
        return new MessageFormat(bundle.getString(key)).format(args);
    }
}
