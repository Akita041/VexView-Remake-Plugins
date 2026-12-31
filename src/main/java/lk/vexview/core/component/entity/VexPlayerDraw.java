package lk.vexview.core.component.entity;

import lk.vexview.core.protocol.v3.dto.inventory.PlayerProfile;
import lk.vexview.gui.components.VexComponents;

public class VexPlayerDraw extends VexComponents {
    private String id;
    private int x;
    private int y;
    private int width;
    private int height;
    private String playerName;
    private PlayerProfile profile;
    private double scale;
    private int rotationYaw;
    private int rotationPitch;
    private String pose;
    private boolean seeMouse = true;

    public VexPlayerDraw() {
    }

    public VexPlayerDraw(String id, int x, int y, int width, int height) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public int getX() {
        return this.x;
    }

    @Override
    public int getY() {
        return this.y;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public String getType() {
        return this.getTypeTag();
    }

    @Override
    public String getTypeTag() {
        return "player_draw";
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getPlayerName() {
        return this.playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
        if (this.profile != null && !this.profile.name().equals(playerName)) {
            this.profile = null;
        }
    }

    public PlayerProfile getProfile() {
        return this.profile;
    }

    public void setProfile(PlayerProfile profile) {
        this.profile = profile;
        if (profile != null) {
            this.playerName = profile.name();
        }
    }

    public double getScale() {
        return this.scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }

    public int getRotationYaw() {
        return this.rotationYaw;
    }

    public void setRotationYaw(int rotationYaw) {
        this.rotationYaw = rotationYaw;
    }

    public int getRotationPitch() {
        return this.rotationPitch;
    }

    public void setRotationPitch(int rotationPitch) {
        this.rotationPitch = rotationPitch;
    }

    public String getPose() {
        return this.pose;
    }

    public void setPose(String pose) {
        this.pose = pose;
    }

    public boolean isSeeMouse() {
        return this.seeMouse;
    }

    public void setSeeMouse(boolean seeMouse) {
        this.seeMouse = seeMouse;
    }
}
