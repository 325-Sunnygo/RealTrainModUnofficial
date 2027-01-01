package jp.kaiz.kaizpatch.fixrtm.model;

import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;

public final class ModelLoaderKt {
    private ModelLoaderKt() {
    }

    public static PolygonModel loadModel(Object resource, VecAccuracy accuracy, Object... options) {
        return ModelLoader.loadModel(resource, accuracy, options);
    }
}
