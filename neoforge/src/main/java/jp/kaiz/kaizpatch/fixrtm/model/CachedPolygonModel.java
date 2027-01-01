package jp.kaiz.kaizpatch.fixrtm.model;

import com.portofino.realtrainmodunofficial.util.ConfiguredModelCache;
import jp.kaiz.kaizpatch.KaizPatchX;
import jp.kaiz.kaizpatch.fixrtm.modelpack.FIXModelPack;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.renderer.model.IModelNGT;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.rtm.RTMConfig;

import java.util.List;
import java.util.Locale;

/** 読んだモデルの控え。中身は ModelLoader の控え (メモリーの上限まで) */
public final class CachedPolygonModel {
    public static final CachedPolygonModel INSTANCE = new CachedPolygonModel();

    private final FileType type = new FileType("fixrtm-cached-polygon-model-file", "fixrtm cached polygon model file.");

    private CachedPolygonModel() {
    }

    public FileType getType() { return this.type; }

    /** まだ読んでいなければ null */
    public PolygonModel getCachedModel(FIXModelPack pack, Object resource, VecAccuracy accuracy) {
        PolygonModel model = ModelLoader.cached(String.valueOf(resource), pack.getFile().getName(), accuracy);
        return model == null ? null : model.deepCopy();
    }

    public void putCachedModel(FIXModelPack pack, Object resource, VecAccuracy accuracy, PolygonModel model) {
        this.putCachedModelSync(pack, resource, accuracy, model);
    }

    public void putCachedModelSync(FIXModelPack pack, Object resource, VecAccuracy accuracy, PolygonModel model) {
        ModelLoader.cache(String.valueOf(resource), pack.getFile().getName(), accuracy, model.deepCopy());
    }

    /** 面は使う時に控えから読む */
    public PolygonModel createCachedModel(FIXModelPack pack, Object resource, VecAccuracy accuracy, PolygonModel model) {
        this.putCachedModelSync(pack, resource, accuracy, model);
        return model.outline(() -> {
            PolygonModel cached = ModelLoader.cached(String.valueOf(resource), pack.getFile().getName(), accuracy);
            return cached == null ? model : cached;
        });
    }

    public boolean supportsIsolatedInitCopy(IModelNGT model) {
        return model instanceof PolygonModel;
    }

    public IModelNGT copyForIsolatedInit(IModelNGT model) {
        return model instanceof PolygonModel polygon ? polygon.deepCopy() : null;
    }

    /** スクリプトが書き換えた後のモデルを写しておく */
    public IModelNGT persistScriptedModel(String modelFile, String rendererScript, IModelNGT model) {
        boolean known = NGTFileLoader.getContainer("models/" + modelFile) != null;
        return known && model instanceof PolygonModel polygon ? polygon.deepCopy() : null;
    }

    // 控えの出し入れは上限と時間で自動

    public void compact(IModelNGT model) {
    }

    public void pin(IModelNGT model) {
    }

    public void prepareSharedUse(IModelNGT model) {
        if (model instanceof PolygonModel polygon) polygon.calcVertexNormals();
    }

    /** F3 の行 */
    public List<String> getDebugLines() {
        return List.of("", "KaizPatchX/" + KaizPatchX.VERSION, " cached-model",
            String.format(Locale.ROOT, "  mem: %.1f/%.1f MiB, loaded=%d, sec=%d", ConfiguredModelCache.retainedBytes() / 1048576.0D,
                (double) RTMConfig.fixRTMCachedModelMemoryLimitMiB, ConfiguredModelCache.size(), RTMConfig.fixRTMCachedModelProtectSeconds), "");
    }

    public void load() {
    }
}
