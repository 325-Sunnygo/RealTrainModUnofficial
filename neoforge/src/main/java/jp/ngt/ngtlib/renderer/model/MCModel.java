package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.renderer.GLRecorder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Minecraft の形で描くモデル。上下が逆 */
public abstract class MCModel extends jp.ngt.mccompat.client.ModelBaseCompat implements IModelNGT {
    @Override
    public void renderAll(boolean smoothing) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) return;
        recorder.push();
        recorder.scale(1.0F, -1.0F, -1.0F);
        this.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        recorder.pop();
    }

    @Override public void renderOnly(boolean smoothing, String... names) { this.renderAll(smoothing); }
    @Override public void renderPart(boolean smoothing, String name) { this.renderAll(smoothing); }
    @Override public int getDrawMode() { return 0; }
    @Override public List<GroupObject> getGroupObjects() { return new ArrayList<>(); }
    @Override public Map<String, Material> getMaterials() { return new HashMap<>(); }
    @Override public FileType getType() { return FileType.CLASS; }
}
