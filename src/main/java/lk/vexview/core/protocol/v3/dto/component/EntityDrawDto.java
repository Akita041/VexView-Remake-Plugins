package lk.vexview.core.protocol.v3.dto.component;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import lk.vexview.core.component.entity.VexEntityDraw;

public final class EntityDrawDto implements ComponentDto {
    private final String id;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final String entityType;
    private final double scale;
    private final int rotationYaw;
    private final int rotationPitch;
    private final byte[] nbt;
    private final boolean seeMouse;

    public EntityDrawDto(String id, int x, int y, int width, int height, String entityType, double scale,
                         int rotationYaw, int rotationPitch, byte[] nbt, boolean seeMouse) {
        this.id = ComponentDto.validateId(id);
        DtoSupport.requireNonNegativeDimensions(width, height, "entity_draw");
        this.entityType = DtoSupport.nullToEmpty(entityType);
        if (!Double.isFinite(scale) || scale < 0.0) {
            throw new IllegalArgumentException("entity scale must be finite and non-negative");
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.rotationYaw = rotationYaw;
        this.rotationPitch = rotationPitch;
        this.nbt = nbt == null ? new byte[0] : nbt.clone();
        this.seeMouse = seeMouse;
    }

    @Override
    public String kind() {
        return "entity_draw";
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public JsonObject data() {
        JsonObject jsonObject = new JsonObject();
        DtoSupport.writeBounds(jsonObject, this.x, this.y, this.width, this.height);
        jsonObject.addProperty("entityType", this.entityType);
        jsonObject.addProperty("scale", BigDecimal.valueOf(this.scale));
        jsonObject.addProperty("rotationYaw", this.rotationYaw);
        jsonObject.addProperty("rotationPitch", this.rotationPitch);
        jsonObject.addProperty("nbt", Base64.getEncoder().encodeToString(this.nbt));
        jsonObject.addProperty("seeMouse", this.seeMouse);
        return jsonObject;
    }

    public static EntityDrawDto from(VexEntityDraw component) {
        Objects.requireNonNull(component, "component");
        return new EntityDrawDto(component.getId(), component.getX(), component.getY(), component.getWidth(),
                component.getHeight(), component.getEntityType(), component.getScale(), component.getRotationYaw(),
                component.getRotationPitch(), component.getNbt(), component.isSeeMouse());
    }

    @Override
    public boolean equals(Object candidate) {
        if (!(candidate instanceof EntityDrawDto other)) {
            return false;
        }
        return this.id.equals(other.id)
                && this.x == other.x
                && this.y == other.y
                && this.width == other.width
                && this.height == other.height
                && this.entityType.equals(other.entityType)
                && Double.compare(this.scale, other.scale) == 0
                && this.rotationYaw == other.rotationYaw
                && this.rotationPitch == other.rotationPitch
                && Arrays.equals(this.nbt, other.nbt)
                && this.seeMouse == other.seeMouse;
    }

    @Override
    public int hashCode() {
        int hash = Objects.hash(this.id, this.x, this.y, this.width, this.height, this.entityType, this.scale,
                this.rotationYaw, this.rotationPitch, this.seeMouse);
        return hash * 31 + Arrays.hashCode(this.nbt);
    }

    @Override
    public String toString() {
        return "EntityDrawDto[id=" + this.id + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width
                + ", height=" + this.height + ", entityType=" + this.entityType + ", scale=" + this.scale
                + ", rotationYaw=" + this.rotationYaw + ", rotationPitch=" + this.rotationPitch + ", seeMouse="
                + this.seeMouse + "]";
    }
}
