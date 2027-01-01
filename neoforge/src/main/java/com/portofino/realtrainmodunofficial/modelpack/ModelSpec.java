package com.portofino.realtrainmodunofficial.modelpack;

import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;

/**
 * モデルの仕様 (本家 ModelSource と ModelConfig)
 * @param textures {材質, 画像, 指定, 灯の画像…}
 * @param scale NGTO だけ
 * @param shaders {頂点, 画素}。付けなければ null
 */
public record ModelSpec(String pack, String file, String[][] textures, String script,
                        VecAccuracy accuracy, boolean smoothing, boolean culling, float scale, String[] shaders) {
    public static final ModelSpec NONE = new ModelSpec("", "", new String[0][], "", VecAccuracy.MEDIUM, false, false, 1.0F, null);

    public ModelSpec {
        file = file == null ? "" : file;
        textures = textures == null ? new String[0][] : textures;
        script = script == null || script.isBlank() ? "" : script;
        scale = scale <= 0.0F ? 1.0F : scale;
    }

    public static ModelSpec of(String pack, ModelConfig.ModelSource source, ModelConfig config) {
        if (source == null) return NONE;
        return new ModelSpec(pack, source.modelFile, source.textures, source.rendererPath, accuracy(config),
            config.smoothing, config.doCulling, config.scale, source.shaders());
    }

    /** 画像 1 枚のモデル */
    public static ModelSpec simple(String pack, String file, String texture, ModelConfig config) {
        return new ModelSpec(pack, file, new String[][]{{"default", texture}}, "", accuracy(config),
            config.smoothing, config.doCulling, config.scale, null);
    }

    /** MEDIUM 以外は LOW (本家) */
    public static VecAccuracy accuracy(ModelConfig config) {
        return config.accuracy == null || config.accuracy.equals("MEDIUM") ? VecAccuracy.MEDIUM : VecAccuracy.LOW;
    }

    public boolean exists() { return !this.file.isBlank(); }
    public boolean scripted() { return !this.script.isEmpty(); }
}
