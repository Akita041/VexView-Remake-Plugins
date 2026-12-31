package lk.vexview.potions;

public class VexPotion {
    private String iconUrl;
    public String name;
    public int duration;
    private int level;
    private boolean harmful;

    public VexPotion(String iconUrl, String name, int duration, int level, boolean harmful) {
        this.iconUrl = iconUrl;
        this.name = name;
        this.duration = duration;
        this.level = level;
        this.harmful = harmful;
    }

    public int getLeftTime() {
        return this.duration;
    }

    public String NetCode() {
        return this.iconUrl + "<&>" + this.name + "<&>" + this.duration + "<&>" + this.level + "<&>" + this.harmful;
    }
}

