package jp.ngt.rtm.render;

import javax.script.ScriptEngine;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import jp.ngt.rtm.modelpack.ModelPackManager;

/** 本家 RTMRenderers */
public final class RTMRenderers {

    private RTMRenderers() {
    }

    public static PartsRenderer getRendererWithScript(Object resource, String... args) {
        String script = ModelPackManager.INSTANCE.getScript(resource);
        if (script == null || script.isBlank()) {
            RealTrainModUnofficial.LOGGER.warn("[RTMRenderers] スクリプトが読めません: {}", resource);
            return null;
        }
        try {
            ScriptEngine se = jp.ngt.ngtlib.io.ScriptUtil.doScript(script, String.valueOf(resource));
            return PartsRenderer.getRendererWithScript(se, args);
        } catch (ReflectiveOperationException | RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("[RTMRenderers] レンダラ生成に失敗: {}", resource, e);
            return null;
        }
    }

    /** 名前からレンダラを作る */
    public static PartsRenderer getRenderer(String name, String... args) {
        String simple = name.replace(PartsRenderer.PACKAGE_NAME + ".", "");
        try {
            return (PartsRenderer) Class.forName(PartsRenderer.PACKAGE_NAME + "." + simple)
                .getConstructor(String[].class).newInstance((Object) args);
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new IllegalArgumentException("PartsRenderer not found. " + name, e);
        }
    }
}
