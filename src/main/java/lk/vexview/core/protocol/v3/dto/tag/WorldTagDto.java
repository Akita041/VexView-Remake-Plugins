package lk.vexview.core.protocol.v3.dto.tag;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Objects;
import lk.vexview.core.protocol.v3.NumberCodec;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;

public record WorldTagDto(String scope, double x, double y, double z, Direction direction, boolean background,
                          float worldWidth, float worldHeight, ComponentDto component) {
    public WorldTagDto {
        scope = ComponentDto.validateId(scope);
        TagDtoSupport.requireFinite(x, "x");
        TagDtoSupport.requireFinite(y, "y");
        TagDtoSupport.requireFinite(z, "z");
        if (!Float.isFinite(worldWidth) || !Float.isFinite(worldHeight)) {
            throw new IllegalArgumentException("worldWidth and worldHeight must be finite");
        }
        direction = Objects.requireNonNull(direction, "direction");
        component = TagDtoSupport.normalizeComponent(component);
    }

    public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("scope", this.scope);
        jsonObject.addProperty("x", BigDecimal.valueOf(this.x));
        jsonObject.addProperty("y", BigDecimal.valueOf(this.y));
        jsonObject.addProperty("z", BigDecimal.valueOf(this.z));
        jsonObject.add("direction", this.direction.toJson());
        jsonObject.addProperty("background", this.background);
        jsonObject.addProperty("worldWidth", NumberCodec.fromFloat(this.worldWidth));
        jsonObject.addProperty("worldHeight", NumberCodec.fromFloat(this.worldHeight));
        jsonObject.add("component", TagDtoSupport.writeComponent(this.component));
        return jsonObject;
    }

    public record Direction(float angleX, float angleY, float angleZ, boolean forPlayer, boolean playerCanSee) {
        public Direction {
            if (!(Float.isFinite(angleX) && Float.isFinite(angleY) && Float.isFinite(angleZ))) {
                throw new IllegalArgumentException("direction angles must be finite");
            }
        }

        public JsonObject toJson() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("angleX", NumberCodec.fromFloat(this.angleX));
            jsonObject.addProperty("angleY", NumberCodec.fromFloat(this.angleY));
            jsonObject.addProperty("angleZ", NumberCodec.fromFloat(this.angleZ));
            jsonObject.addProperty("forPlayer", this.forPlayer);
            jsonObject.addProperty("playerCanSee", this.playerCanSee);
            return jsonObject;
        }
    }
}
