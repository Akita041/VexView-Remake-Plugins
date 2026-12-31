package lk.vexview.gui.components.expand;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import lk.vexview.gui.components.HoverTextComponent;
import lk.vexview.gui.components.VexHoverText;

public class VexBase64Image extends lk.vexview.core.component.image.VexBase64Image implements HoverTextComponent {
    private VexHoverText hover;

    @Deprecated
    public VexBase64Image(InputStream inputStream, int id, int x, int y, int width, int height, VexHoverText vexHoverText) {
        this(inputStream, String.valueOf(id), x, y, width, height, vexHoverText);
    }

    public VexBase64Image(InputStream inputStream, String id, int x, int y, int width, int height, VexHoverText vexHoverText) {
        super(String.valueOf(id), x, y, width, height);
        byte[] base64 = VexBase64Image.readBytes(inputStream);
        this.setBase64(base64);
        this.setBase64Data(new String(base64, StandardCharsets.US_ASCII));
        this.setImageWidth(width);
        this.setImageHeight(height);
        this.setHover(vexHoverText);
    }

    @Deprecated
    public VexBase64Image(InputStream inputStream, int id, int x, int y, int width, int height) {
        this(inputStream, String.valueOf(id), x, y, width, height, null);
    }

    public VexBase64Image(InputStream inputStream, String id, int x, int y, int width, int height) {
        this(inputStream, id, x, y, width, height, null);
    }

    private static byte[] readBytes(InputStream inputStream) {
        Objects.requireNonNull(inputStream, "image");
        try (InputStream resource = inputStream) {
            return Base64.getEncoder().encode(resource.readAllBytes());
        }
        catch (IOException ioException) {
            throw new IllegalArgumentException("无法读取 Base64 图片输入流", ioException);
        }
    }

    public int getW() {
        return this.getWidth();
    }

    public int getH() {
        return this.getHeight();
    }

    @Override
    public String getType() {
        return "base64image";
    }

    @Override
    public String getTypeTag() {
        return "base64image";
    }

    public VexHoverText getHover() {
        return this.hover;
    }

    @Override
    public void setHover(VexHoverText vexHoverText) {
        this.hover = vexHoverText;
    }

    @Override
    public void setHover(List<String> hover) {
        this.setHover(new VexHoverText(hover == null ? List.of() : hover));
    }
}
