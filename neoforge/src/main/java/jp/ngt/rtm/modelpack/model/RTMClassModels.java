package jp.ngt.rtm.modelpack.model;

import com.portofino.realtrainmodunofficial.client.model.ClassModelGeometry;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Java で書かれた本家のモデル */
public class RTMClassModels {
    private static final Map<String, PolygonModel> MODELS = new ConcurrentHashMap<>();

    /** key: ModelBogie.class など。無ければ null */
    public static PolygonModel getModel(String key) {
        return MODELS.computeIfAbsent(key, file -> ClassModelGeometry.build(file) == null ? null : new Builtin(file));
    }

    /** 形は今のモデルと同じ物 */
    static class Builtin extends PolygonModel {
        Builtin(String file) {
            super(file, 7, VecAccuracy.MEDIUM);
            PolygonModel model = ClassModelGeometry.model(file);
            this.groupObjects.addAll(model.groupObjects);
            System.arraycopy(model.sizeBox, 0, this.sizeBox, 0, this.sizeBox.length);
        }

        @Override
        public FileType getType() {
            return FileType.CLASS;
        }
    }
}
