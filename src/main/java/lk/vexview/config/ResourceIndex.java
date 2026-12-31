package lk.vexview.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lk.vexview.Main;

/**
 * Scans the plugin data folder and keeps an index of the configured GUI,
 * image, text, button and tag resource names (yml file names without extension).
 */
public final class ResourceIndex {
    public static List<String> guiFiles = new ArrayList<>();
    public static List<String> imageFiles = new ArrayList<>();
    public static List<String> textFiles = new ArrayList<>();
    public static List<String> buttonFiles = new ArrayList<>();
    public static List<String> tagFiles = new ArrayList<>();

    private ResourceIndex() {
    }

    public static void loadGuiFiles() {
        guiFiles.clear();
        File dir = new File(Main.path + "/gui");
        File[] files = dir.listFiles();
        if (files == null) {
            dir.mkdirs();
            return;
        }
        for (File file : files) {
            if (file.isDirectory() || !file.getName().contains(".yml")) continue;
            guiFiles.add(file.getName().replace(".yml", ""));
        }
    }

    public static void loadImageFiles() {
        imageFiles.clear();
        File dir = new File(Main.path + "/image");
        File[] files = dir.listFiles();
        if (files == null) {
            dir.mkdirs();
            return;
        }
        for (File file : files) {
            if (file.isDirectory() || !file.getName().contains(".yml")) continue;
            imageFiles.add(file.getName().replace(".yml", ""));
        }
    }

    public static void loadTextFiles() {
        textFiles.clear();
        File dir = new File(Main.path + "/text");
        File[] files = dir.listFiles();
        if (files == null) {
            dir.mkdirs();
            return;
        }
        for (File file : files) {
            if (file.isDirectory() || !file.getName().contains(".yml")) continue;
            textFiles.add(file.getName().replace(".yml", ""));
        }
    }

    public static void loadButtonFiles() {
        buttonFiles.clear();
        File dir = new File(Main.path + "/button");
        File[] files = dir.listFiles();
        if (files == null) {
            dir.mkdirs();
            return;
        }
        for (File file : files) {
            if (file.isDirectory() || !file.getName().contains(".yml")) continue;
            buttonFiles.add(file.getName().replace(".yml", ""));
        }
    }

    public static void loadTagFiles() {
        tagFiles.clear();
        File dir = new File(Main.path + "/tag");
        File[] files = dir.listFiles();
        if (files == null) {
            dir.mkdirs();
            return;
        }
        for (File file : files) {
            if (file.isDirectory() || !file.getName().contains(".yml")) continue;
            tagFiles.add(file.getName().replace(".yml", ""));
        }
    }
}
