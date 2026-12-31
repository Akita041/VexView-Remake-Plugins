package lk.vexview.hud;

public class VexMcImageShow extends VexSplitImageShow {
    public VexMcImageShow(String id, String url, int x, int y, int imageWidth, int imageHeight, int displayWidth, int displayHeight, int time, int cropWidth, int cropHeight, int u, int v) {
        super(id, url, x, y, imageWidth, imageHeight, displayWidth, displayHeight, time, cropWidth, cropHeight, u, v);
    }

    public VexMcImageShow(String id, String url, int x, int y, int z, int imageWidth, int imageHeight, int displayWidth, int displayHeight, int time, int cropWidth, int cropHeight, int u, int v) {
        super(id, url, x, y, z, imageWidth, imageHeight, displayWidth, displayHeight, time, cropWidth, cropHeight, u, v);
    }

    @Override
    public String getType() {
        return "mcimage";
    }
}

