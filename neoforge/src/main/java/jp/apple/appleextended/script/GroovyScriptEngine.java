package jp.apple.appleextended.script;

import com.portofino.realtrainmodunofficial.script.GroovyPackEngine;

import javax.script.ScriptEngine;

public final class GroovyScriptEngine {
    /** 使うまで Groovy を読み込まない */
    private static volatile boolean used;

    private GroovyScriptEngine() {
    }

    public static ScriptEngine getEngineForScript(String scriptPath) {
        used = true;
        ScriptEngine engine = new GroovyPackEngine();
        engine.put(ScriptEngine.FILENAME, scriptPath);
        return engine;
    }

    public static void clearCache() {
        if (used) {
            GroovyPackEngine.clearCache();
        }
    }
}
