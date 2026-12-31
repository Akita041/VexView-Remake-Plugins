package lk.vexview.core.perfuilder;

import lk.vexview.core.component.entity.VexPlayerDraw;

public class PlayerDrawBuilder {
    private final VexPlayerDraw component;

    public PlayerDrawBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexPlayerDraw(id, x, y, width, height);
    }

    public PlayerDrawBuilder player(String playerName) {
        this.component.setPlayerName(playerName);
        return this;
    }

    public PlayerDrawBuilder scale(double scale) {
        this.component.setScale(scale);
        return this;
    }

    public PlayerDrawBuilder yaw(int yaw) {
        this.component.setRotationYaw(yaw);
        return this;
    }

    public PlayerDrawBuilder pitch(int pitch) {
        this.component.setRotationPitch(pitch);
        return this;
    }

    public PlayerDrawBuilder pose(String pose) {
        this.component.setPose(pose);
        return this;
    }

    public VexPlayerDraw build() {
        return this.component;
    }
}

