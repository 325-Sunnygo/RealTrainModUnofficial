package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.NGTZ;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** NGTZ をモデルとして描く。部品はファイルごと */
public class NGTZModel implements IModelNGT {
    private final Map<String, NGTOModel> objects = new HashMap<>();
    private final List<GroupObject> parts = new ArrayList<>();

    public NGTZModel(Object resource, float scale) {
        new NGTZ(resource).getObjects().forEach((name, ngto) -> this.objects.put(name, new NGTOModel(ngto, scale)));
    }

    @Override
    public void renderAll(boolean smoothing) {
        this.objects.values().forEach(model -> model.renderAll(smoothing));
    }

    @Override
    public void renderOnly(boolean smoothing, String... names) {
        for (String name : names) this.renderPart(smoothing, name);
    }

    @Override
    public void renderPart(boolean smoothing, String name) {
        NGTOModel model = this.objects.get(name);
        if (model != null) model.renderAll(smoothing);
    }

    @Override public int getDrawMode() { return 0; }
    @Override public List<GroupObject> getGroupObjects() { return this.parts; }
    @Override public Map<String, Material> getMaterials() { return this.objects.isEmpty() ? new HashMap<>() : this.objects.values().iterator().next().getMaterials(); }
    @Override public FileType getType() { return FileType.NGTZ; }

    /** 全部が入る箱 */
    @Override
    public float[] getSize() {
        float[] box = new float[6];
        for (NGTOModel model : this.objects.values()) {
            float[] part = model.getSize();
            for (int i = 0; i < 3; i++) {
                box[i] = Math.min(box[i], part[i]);
                box[i + 3] = Math.max(box[i + 3], part[i + 3]);
            }
        }
        return box;
    }
}
