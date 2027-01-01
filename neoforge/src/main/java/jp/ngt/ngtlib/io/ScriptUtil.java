package jp.ngt.ngtlib.io;

import jp.apple.appleextended.script.GroovyScriptEngine;
import com.portofino.realtrainmodunofficial.script.PackScriptEngine;
import com.portofino.realtrainmodunofficial.script.PackScriptSource;
import org.openjdk.nashorn.api.scripting.JSObject;

import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** スクリプトの実行 */
public final class ScriptUtil {
    private static final Set<String> LOGGED_FAILURES = ConcurrentHashMap.newKeySet();
    private static final Object MISSING = new Object();
    private static final Map<ScriptEngine, ConcurrentHashMap<String, Object>> FN_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    public ScriptUtil() {
    }

    public static ScriptEngine createEngine() {
        return new PackScriptEngine();
    }

    /** .groovy は Groovy、他は JavaScript */
    private static ScriptEngine createEngine(String source, String fileName) {
        return groovy(fileName) ? GroovyScriptEngine.getEngineForScript(fileName) : PackScriptEngine.of(source, fileName);
    }

    private static boolean groovy(String fileName) { return fileName != null && fileName.endsWith(".groovy"); }

    /** doScript で動かす本文を先に訳しておく */
    public static void warm(String source, String fileName) {
        try {
            if (!groovy(fileName)) PackScriptEngine.warm(source, fileName);
        } catch (ScriptException broken) {
            throw new IllegalStateException("Script warm error in " + fileName, broken);
        }
    }

    public static ScriptEngine doScript(String s) {
        return doScript(s, "<unnamed script>");
    }

    /** //include を展開して実行 */
    public static ScriptEngine doScript(String s, String fileName) {
        String source = s == null ? "" : s;
        if (source.contains("//include")) {
            source = PackScriptSource.prepare(source, fileName);
        }
        ScriptEngine se = createEngine(source, fileName);
        try {
            se.getContext().setAttribute(ScriptEngine.FILENAME, fileName == null ? "<unnamed script>" : fileName,
                    javax.script.ScriptContext.ENGINE_SCOPE);
            se.eval(source);
            return se;
        } catch (ScriptException e) {
            throw new RuntimeException("Script exec error in " + fileName, e);
        }
    }

    public static ScriptEngine doServerScript(String s, String fileName) {
        return doScript(s, fileName);
    }

    public static ScriptEngine doScript(jp.ngt.mccompat.ResourceLocation resource) {
        return doScript(NGTText.getText(resource, true), resource.getResourcePath());
    }

    public static ScriptEngine doScript(net.minecraft.resources.ResourceLocation resource) {
        return doScript(NGTText.getText(resource, true), resource.getPath());
    }

    /** 1.12.2 */
    public static CompiledScript compile(ScriptEngine engine, jp.ngt.mccompat.ResourceLocation resource) {
        try {
            String script = NGTText.getText(resource, true);
            if (script.contains("//include")) {
                script = PackScriptSource.prepare(script, resource.getResourcePath());
            }
            if (!(engine instanceof Compilable compilable)) {
                throw new RuntimeException("Script engine is not compilable: " + engine.getClass().getName());
            }
            CompiledScript compiled = compilable.compile(script);
            compiled.eval();
            return compiled;
        } catch (ScriptException e) {
            throw new RuntimeException("Script load error : " + resource.getResourcePath(), e);
        }
    }

    public static Object doScriptFunction(ScriptEngine se, String func, Object... args) {
        if ("init".equals(func) && se != null) {
            FN_CACHE.remove(se);
        }
        try {
            Object fn = resolveFunction(se, func);
            if (fn instanceof JSObject js) {
                return js.call(null, args);
            }
            return ((Invocable) se).invokeFunction(func, args);
        } catch (NoSuchMethodException | ScriptException e) {
            throw new RuntimeException("Script exec error : " + func, e);
        } catch (RuntimeException e) {
            if (e.getCause() instanceof NoSuchMethodException || e.getCause() instanceof ScriptException) {
                throw new RuntimeException("Script exec error : " + func, e);
            }
            throw e;
        }
    }

    public static boolean hasFunction(ScriptEngine se, String func) {
        if (se == null || func == null) {
            return false;
        }
        // スクリプトが関数を差し替えることがある
        var cached = FN_CACHE.get(se);
        if (cached != null) cached.remove(func);
        Object fn = resolveFunction(se, func);
        return fn instanceof JSObject || fn instanceof Invocable;
    }

    public static Object doScriptIgnoreError(ScriptEngine se, String func, Object... args) {
        if (se == null || func == null) {
            return null;
        }
        Object fn = resolveFunction(se, func);
        if (fn == MISSING) {
            return null;
        }
        try {
            if (fn instanceof JSObject js) {
                return js.call(null, args);
            }
            if (se instanceof Invocable inv) {
                return inv.invokeFunction(func, args);
            }
            return null;
        } catch (NoSuchMethodException e) {
            return null;
        } catch (ScriptException e) {
            logFailureOnce(func, e.getCause() != null ? e.getCause() : e);
            return null;
        } catch (RuntimeException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            if (cause instanceof NoSuchMethodException) {
                return null;
            }
            logFailureOnce(func, cause);
            return null;
        }
    }

    public static Object getScriptField(ScriptEngine se, String fieldName) {
        return se.get(fieldName);
    }

    private static void logFailureOnce(String func, Throwable cause) {
        String key = func + "|" + cause;
        if (LOGGED_FAILURES.size() < 256 && LOGGED_FAILURES.add(key)) {
            NGTLog.debug("[ScriptUtil] %s failed: %s", func, String.valueOf(cause));
        }
    }

    private static Object resolveFunction(ScriptEngine se, String func) {
        if (se == null || func == null) {
            return MISSING;
        }
        ConcurrentHashMap<String, Object> map = FN_CACHE.get(se);
        if (map == null) {
            synchronized (FN_CACHE) {
                map = FN_CACHE.computeIfAbsent(se, k -> new ConcurrentHashMap<>());
            }
        }
        Object cached = map.get(func);
        if (cached != null) {
            return cached;
        }
        Object value = se.get(func);
        if (value == null) {
            return MISSING;
        }
        if (value instanceof JSObject js) {
            if (!js.isFunction()) {
                return MISSING;
            }
            map.putIfAbsent(func, js);
            return js;
        }
        map.putIfAbsent(func, value);
        return value;
    }
}
