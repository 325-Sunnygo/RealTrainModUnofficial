package jp.apple.appleextended.script;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.modelpack.ModelPackManager;

import javax.script.ScriptEngine;

/** パックのスクリプトを読む */
public final class ScriptLoader {
    private ScriptLoader() {
    }

    /** パスが null なら null */
    public static ScriptEngine load(String scriptPath) {
        if (scriptPath == null) {
            return null;
        }
        String script = ModelPackManager.INSTANCE.getScript(scriptPath);
        if (script == null) {
            throw new IllegalArgumentException("Script not found: " + scriptPath);
        }
        return ScriptUtil.doScript(script, scriptPath);
    }

    public static void clearGroovyCache() {
        GroovyScriptEngine.clearCache();
    }
}
