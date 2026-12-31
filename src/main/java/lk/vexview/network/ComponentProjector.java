package lk.vexview.network;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.component.VexComponent;
import lk.vexview.core.protocol.serializer.ComponentSerializer;
import lk.vexview.core.protocol.v3.dto.component.ComponentDto;
import lk.vexview.core.protocol.v3.dto.component.ComponentDtoFactory;
import lk.vexview.core.protocol.v3.dto.component.GifImageDto;
import lk.vexview.core.protocol.v3.dto.component.GuiOpenData;
import lk.vexview.core.protocol.v3.dto.component.ImageDto;
import lk.vexview.core.protocol.v3.dto.component.McImageDto;
import lk.vexview.core.protocol.v3.dto.component.SplitImageDto;
import lk.vexview.core.protocol.v3.dto.component.TextDto;
import lk.vexview.core.protocol.v3.dto.tag.HudTagDto;
import lk.vexview.core.protocol.v3.dto.tag.WorldTagDto;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexText;
import lk.vexview.hud.VexBase64ImageShow;
import lk.vexview.hud.VexButtonShow;
import lk.vexview.hud.VexEntityDrawShow;
import lk.vexview.hud.VexImageShow;
import lk.vexview.hud.VexMcImageShow;
import lk.vexview.hud.VexPlayerDrawShow;
import lk.vexview.hud.VexShow;
import lk.vexview.hud.VexSplitImageShow;
import lk.vexview.hud.VexTextShow;
import lk.vexview.inventory.VexInventoryExtra;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexEntityDrawTag;
import lk.vexview.tag.components.VexGifImageTag;
import lk.vexview.tag.components.VexImageTag;
import lk.vexview.tag.components.VexMcImageTag;
import lk.vexview.tag.components.VexSpiltImageTag;
import lk.vexview.tag.components.VexTag;
import lk.vexview.tag.components.VexTextTag;
import com.google.gson.JsonObject;
import org.bukkit.entity.Player;

/**
 * Converts server-side component models (GUI / HUD / tag / inventory) into their
 * shared-protocol DTOs and JSON envelope data.
 */
public final class ComponentProjector {
    private ComponentProjector() {
    }

    public static JsonObject fillGui(JsonObject target, VexGui gui, Player player) {
        GuiOpenData data = projectGuiData(gui, player);
        target.addProperty("base", data.toCanonicalJson());
        target.addProperty("viewInstanceId", data.viewInstanceId().toString());
        return target;
    }

    public static GuiProjection projectGui(VexGui gui, Player player) {
        if (gui == null) {
            throw new IllegalArgumentException("gui must not be null");
        }
        return GuiProjection.create(gui, UUID.randomUUID(), player);
    }

    public static GuiOpenData projectGuiData(VexGui gui, Player player) {
        return projectGui(gui, player).data();
    }

    static ComponentDto projectComponent(VexComponent component) {
        return ComponentDtoFactory.toDto(component);
    }

    public static String serializeComponent(VexComponents component, Player player) {
        if (component instanceof lk.vexview.gui.components.VexPlayerDraw) {
            lk.vexview.gui.components.VexPlayerDraw draw = (lk.vexview.gui.components.VexPlayerDraw) component;
            return "[pdr]" + draw.getX() + "<&>" + draw.getY() + "<&>" + draw.getScale()
                    + "<&>" + draw.isSeeMouse() + "<&>" + draw.getData();
        }
        return ComponentSerializer.serialize(component);
    }

    public static String serializeComponent(VexComponents component, JsonObject target, Player player) {
        return serializeComponent(component, player);
    }

    public static HudTagDto projectHud(VexShow show, Double anchorX, Double anchorY) {
        Objects.requireNonNull(show, "show");
        String id = show.getID();
        boolean rotate = false;
        ComponentDto componentDto;
        if (show instanceof VexTextShow) {
            VexTextShow textShow = (VexTextShow) show;
            List<String> lines = textShow.getText() == null ? List.of() : textShow.getText();
            componentDto = new TextDto(id, show.getX(), show.getY(), 0, 0,
                    String.join("\n", lines), lines, "", textShow.getScale(), true, "left", List.of());
        } else if (show instanceof VexBase64ImageShow) {
            componentDto = ComponentDtoFactory.toDto(((VexBase64ImageShow) show).base64Image);
        } else if (show instanceof VexButtonShow) {
            componentDto = ComponentDtoFactory.toDto(((VexButtonShow) show).getButton());
        } else if (show instanceof VexEntityDrawShow) {
            componentDto = ComponentDtoFactory.toDto(((VexEntityDrawShow) show).getEntityDraw());
            rotate = ((VexEntityDrawShow) show).isRotate();
        } else if (show instanceof VexPlayerDrawShow) {
            componentDto = ComponentDtoFactory.toDto(((VexPlayerDrawShow) show).getPlayerDraw());
            rotate = ((VexPlayerDrawShow) show).isRotate();
        } else if (show instanceof VexMcImageShow) {
            VexMcImageShow imageShow = (VexMcImageShow) show;
            componentDto = new McImageDto(id, show.getX(), show.getY(), imageShow.getXs(), imageShow.getYs(),
                    imageShow.getUrl(), imageShow.getW(), imageShow.getH(),
                    imageShow.getU(), imageShow.getV(), imageShow.getuWidth(), imageShow.getvHeight());
        } else if (show instanceof VexSplitImageShow) {
            VexSplitImageShow imageShow = (VexSplitImageShow) show;
            componentDto = new SplitImageDto(id, show.getX(), show.getY(), imageShow.getXs(), imageShow.getYs(),
                    imageShow.getUrl(), imageShow.getU(), imageShow.getV(),
                    imageShow.getuWidth(), imageShow.getvHeight(), imageShow.getW(), imageShow.getH(), true);
        } else if (show instanceof VexImageShow) {
            VexImageShow imageShow = (VexImageShow) show;
            componentDto = imageShow.getImage() != null ? ComponentDtoFactory.toDto(imageShow.getImage())
                    : new ImageDto(id, show.getX(), show.getY(), imageShow.getWidth(), imageShow.getHeight(),
                            imageShow.getUrl(), imageShow.getImageWidth(), imageShow.getImageHeight());
        } else {
            throw new IllegalArgumentException("unsupported HUD type: " + show.getClass().getName());
        }
        return new HudTagDto(id, componentDto, show.getZ(),
                show.getTime() <= 0 ? -1 : show.getTime(), anchorX, anchorY, rotate);
    }

    public static WorldTagDto projectTag(String scope, VexTag tag) {
        Objects.requireNonNull(tag, "tag");
        TagDirection direction = Objects.requireNonNull(tag.getTagDirection(), "tag direction");
        boolean background = false;
        float worldWidth = 0.0f;
        float worldHeight = 0.0f;
        ComponentDto componentDto;
        if (tag instanceof VexTextTag) {
            VexTextTag textTag = (VexTextTag) tag;
            String text = textTag.getText() == null ? "" : textTag.getText();
            componentDto = new TextDto(tag.id, 0, 0, 0, 0, text, List.of(text), "", 1.0, true, "left", List.of());
            background = textTag.isBack();
        } else if (tag instanceof VexMcImageTag) {
            VexMcImageTag imageTag = (VexMcImageTag) tag;
            componentDto = new McImageDto(tag.id, 0, 0, imageTag.getuWidth(), imageTag.getvHeight(), imageTag.getUrl(),
                    imageTag.getWidth(), imageTag.getHeight(), imageTag.getU(), imageTag.getV(),
                    imageTag.getuWidth(), imageTag.getvHeight());
            worldWidth = imageTag.getXs();
            worldHeight = imageTag.getYs();
        } else if (tag instanceof VexSpiltImageTag) {
            VexSpiltImageTag imageTag = (VexSpiltImageTag) tag;
            componentDto = new SplitImageDto(tag.id, 0, 0, imageTag.getuWidth(), imageTag.getvHeight(), imageTag.getUrl(),
                    imageTag.getU(), imageTag.getV(), imageTag.getuWidth(), imageTag.getvHeight(),
                    imageTag.getWidth(), imageTag.getHeight(), true);
            worldWidth = imageTag.getXs();
            worldHeight = imageTag.getYs();
        } else if (tag instanceof VexGifImageTag) {
            VexGifImageTag imageTag = (VexGifImageTag) tag;
            componentDto = new GifImageDto(tag.id, 0, 0, imageTag.getWidth(), imageTag.getHeight(), imageTag.getUrl(),
                    0, 0, imageTag.getWidth(), imageTag.getHeight());
            worldWidth = imageTag.getXs();
            worldHeight = imageTag.getYs();
        } else if (tag instanceof VexImageTag) {
            VexImageTag imageTag = (VexImageTag) tag;
            componentDto = new ImageDto(tag.id, 0, 0, imageTag.getWidth(), imageTag.getHeight(), imageTag.getUrl(),
                    imageTag.getWidth(), imageTag.getHeight());
            worldWidth = imageTag.getXs();
            worldHeight = imageTag.getYs();
        } else if (tag instanceof VexEntityDrawTag) {
            VexEntityDrawTag entityTag = (VexEntityDrawTag) tag;
            componentDto = ComponentDtoFactory.toDto(entityTag.getEntityDraw());
        } else {
            throw new IllegalArgumentException("unsupported Tag type: " + tag.getClass().getName());
        }
        return new WorldTagDto(scope, tag.x, tag.y, tag.z,
                new WorldTagDto.Direction(direction.getAngleX(), direction.getAngleY(), direction.getAngleZ(),
                        direction.isForPlayer(), direction.isPlayerCanSee()),
                background, worldWidth, worldHeight, componentDto);
    }

    public static String serializeExtras(Player player, List<VexInventoryExtra> extras) {
        List<String> components = new ArrayList<>();
        for (VexInventoryExtra extra : extras) {
            extra.init(player);
            for (Object obj : extra.getComponents()) {
                if (!(obj instanceof VexComponents)) continue;
                components.add(serializeComponent((VexComponents) obj, player));
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < components.size(); i++) {
            sb.append(components.get(i));
            if (i < components.size() - 1) {
                sb.append("<##>");
            }
        }
        return sb.toString();
    }

    public static lk.vexview.core.protocol.v3.dto.inventory.InventoryUpdateDto projectExtras(Player player,
            List<VexInventoryExtra> extras, UUID viewInstanceId, long seq, String style, int page) {
        if (extras == null) {
            throw new IllegalArgumentException("extras must not be null");
        }
        List<ComponentDto> componentDtos = new ArrayList<>();
        for (VexInventoryExtra extra : extras) {
            if (extra == null) continue;
            extra.init(player);
            for (Object obj : extra.getComponents()) {
                if (!(obj instanceof VexComponent)) continue;
                componentDtos.add(projectComponent((VexComponent) obj));
            }
        }
        return new lk.vexview.core.protocol.v3.dto.inventory.InventoryUpdateDto(viewInstanceId, seq, style, page, componentDtos);
    }

    public static String serializeText(VexText text, Player player) {
        return ComponentSerializer.serialize(text);
    }
}
