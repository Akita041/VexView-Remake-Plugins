package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Objects;
import lk.vexview.core.component.entity.VexPlayerDraw;
import lk.vexview.core.protocol.v3.dto.inventory.PlayerProfile;

public record PlayerDrawDto(String id, int x, int y, int width, int height, String playerName, double scale,
                            int rotationYaw, int rotationPitch, String pose, PlayerProfile profile,
                            boolean seeMouse) implements ComponentDto {
    public PlayerDrawDto {
        id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "player_draw");
        playerName = DtoSupport.nullToEmpty(playerName);
        pose = DtoSupport.nullToEmpty(pose);
        if (profile != null) {
            if (!playerName.isEmpty() && !playerName.equals(profile.name())) {
                throw new IllegalArgumentException("player name must match profile name");
            }
            playerName = profile.name();
        }
        if (!Double.isFinite(scale) || scale < 0.0) {
            throw new IllegalArgumentException("player scale must be finite and non-negative");
        }
    }

    @Override
    public String kind() {
        return "player_draw";
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("playerName", this.playerName);
        if (this.profile != null) {
            jsonObject.add("profile", this.profile.toJson());
        }
        jsonObject.addProperty("scale", BigDecimal.valueOf(this.scale));
        jsonObject.addProperty("rotationYaw", this.rotationYaw);
        jsonObject.addProperty("rotationPitch", this.rotationPitch);
        jsonObject.addProperty("pose", this.pose);
        jsonObject.addProperty("seeMouse", this.seeMouse);
        return jsonObject;
    }

    public static PlayerDrawDto from(VexPlayerDraw component) {
        Objects.requireNonNull(component, "component");
        return new PlayerDrawDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getPlayerName(), component.getScale(), component.getRotationYaw(),
                component.getRotationPitch(), component.getPose(), component.getProfile(), component.isSeeMouse());
    }
}
