package lk.vexview.hud;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lk.vexview.gui.components.VexText;

public class VexTextShow extends VexShow {
    private List<String> text;
    private double scale = 1.0;

    @Deprecated
    public VexTextShow(int id, int x, int y, List<String> text, int time) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.id = "" + id;
        this.time = time;
    }

    public VexTextShow(String id, int x, int y, List<String> text, int time) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.id = id;
        this.time = time;
    }

    public VexTextShow(String id, int x, int y, int z, List<String> text, int time) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.text = text;
        this.id = id;
        this.time = time;
    }

    public VexTextShow(String id, int x, int y, int z, List<String> text, int time, double scale) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.text = text;
        this.id = id;
        this.time = time;
        if (scale == 0.0) {
            throw new IllegalArgumentException("VexText的尺寸不能为0");
        }
        this.scale = scale;
    }

    public VexTextShow(String id, int x, int y, List<String> text, int time, double scale) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.id = id;
        this.time = time;
        if (scale == 0.0) {
            throw new IllegalArgumentException("VexText的尺寸不能为0");
        }
        this.scale = scale;
    }

    public VexTextShow(String id, int x, int y, String text, int time, double scale) {
        this(id, x, y, Collections.singletonList(text), time, scale);
    }

    @Deprecated
    public VexTextShow(int id, VexText vexText, int time) {
        this.x = vexText.getX();
        this.y = vexText.getY();
        this.text = vexText.getContent() != null ? Arrays.asList(vexText.getContent()) : new ArrayList<String>();
        this.id = "" + id;
        this.time = time;
    }

    public VexTextShow(String id, VexText vexText, int time) {
        this.x = vexText.getX();
        this.y = vexText.getY();
        this.text = vexText.getContent() != null ? Arrays.asList(vexText.getContent()) : new ArrayList<String>();
        this.id = id;
        this.time = time;
    }

    public VexTextShow(String id, VexText vexText, int time, double scale) {
        this.x = vexText.getX();
        this.y = vexText.getY();
        this.text = vexText.getContent() != null ? Arrays.asList(vexText.getContent()) : new ArrayList<String>();
        this.id = id;
        this.time = time;
        if (scale == 0.0) {
            throw new IllegalArgumentException("VexText的尺寸不能为0");
        }
        this.scale = scale;
    }

    @Override
    public String getType() {
        return "text";
    }

    public double getScale() {
        return this.scale;
    }

    public List<String> getText() {
        return this.text;
    }
}

