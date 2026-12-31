package lk.vexview.gui.components.expand;

public class VexMcImage extends VexSplitImage {
    public VexMcImage(String url, int x, int y, int u, int v, int width, int height, int cropWidth, int cropHeight, int imageWidth, int imageHeight) {
        super(url, x, y, u, v, width, height, cropWidth, cropHeight, imageWidth, imageHeight);
    }

    @Override
    public String getType() {
        return "mcimage";
    }

    @Override
    public String getTypeTag() {
        return "mcimage";
    }
}

