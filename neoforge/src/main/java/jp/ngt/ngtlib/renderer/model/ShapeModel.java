package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.renderer.GLRecorder;

import java.util.Set;

/** 部品を見せないモデル (本家 NGTOModel, NGTZModel, MCModel) */
final class ShapeModel extends PolygonModel {
    ShapeModel(PolygonModel source) {
        super(source.fileName, 0, source.accuracy);
        System.arraycopy(source.sizeBox, 0, this.sizeBox, 0, this.sizeBox.length);
        this.getMaterials().putAll(source.getMaterials());
    }

    @Override public void renderAll(boolean smoothing) { this.draw(null); }

    @Override
    public void renderOnly(boolean smoothing, String... names) {
        if (this.getType() == FileType.CLASS || this.getType() == FileType.NGTO && names.length == 1 && names[0].equals("default")) {
            this.draw(null);
        } else if (this.getType() == FileType.NGTZ) {
            for (String name : names) this.draw(Set.of(name));
        }
    }

    @Override public void renderPart(boolean smoothing, String name) { this.renderOnly(smoothing, name); }

    private void draw(Set<String> names) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder != null) recorder.renderGroups(names == null ? null : GLRecorder.sharedNames(names), this, GLRecorder.PASS);
    }
}
