package lk.vexview.tag.components;

import lk.vexview.tag.TagDirection;

public class VexTextTag extends VexTag {
    private String text;
    private boolean background;

    @Deprecated
    public VexTextTag(int id, double x, double y, double z, String text, boolean background, TagDirection tagDirection) {
        super(x, y, z, tagDirection, "" + id, "text");
        this.text = text;
        this.background = background;
    }

    @Deprecated
    public VexTextTag(Object id, double x, double y, double z, String text, boolean background, TagDirection tagDirection) {
        super(x, y, z, tagDirection, id.toString(), "text");
        System.err.println("注意，Tag的id只允许使用String类型，Object类型已不再使用！创建Tag的id已被更正为: " + id.toString());
        this.text = text;
        this.background = background;
    }

    public VexTextTag(String id, double x, double y, double z, String text, boolean background, TagDirection tagDirection) {
        super(x, y, z, tagDirection, id, "text");
        this.text = text;
        this.background = background;
    }

    public String getText() {
        return this.text;
    }

    public boolean isBack() {
        return this.background;
    }
}

