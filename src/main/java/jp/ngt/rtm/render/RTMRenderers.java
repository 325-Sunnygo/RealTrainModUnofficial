package jp.ngt.rtm.render;

import javax.script.ScriptEngine;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import jp.ngt.rtm.modelpack.ModelPackManager;

/** jp.ngt.rtm.render.RTMRenderers */
public final class RTMRenderers {

    private RTMRenderers() {
    }

    /** getRendererWithScript(ResourceLocation par1, S */
    public static PartsRenderer getRendererWithScript(Object resource, String... args) {
        String script = ModelPackManager.INSTANCE.getScript(resource);
        if (script == null || script.isBlank()) {
            RealTrainModUnofficial.LOGGER.warn("[RTMRenderers] スクリプトが読めません: {}", resource);
            return null;
        }
        try {
            ScriptEngine se = jp.ngt.ngtlib.io.ScriptUtil.doScript(
                    com.portofino.realtrainmodunofficial.script.PackScriptSource.PRELUDE
                            + com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(script, String.valueOf(resource)));
            return PartsRenderer.getRendererWithScript(se, args);
        } catch (ReflectiveOperationException | RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("[RTMRenderers] レンダラ生成に失敗: {}", resource, e);
            return null;
        }
    }
}
