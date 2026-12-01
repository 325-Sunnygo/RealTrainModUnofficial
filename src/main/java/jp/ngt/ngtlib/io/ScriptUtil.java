package jp.ngt.ngtlib.io;

import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.script.Invocable;
import javax.script.ScriptEngine;
import javax.script.ScriptException;

/** NGTLib (jp.ngt.ngtlib.io.ScriptUtil) */
public final class ScriptUtil {
    private static NashornScriptEngineFactory SEM;

    private ScriptUtil() {
    }

    private static void init() {
        SEM = new NashornScriptEngineFactory();
    }

    private static volatile javax.script.ScriptEngineFactory rhinoFactory;
    /** createEngine rear class flag (ScriptUtil_doScript register for) */
    static boolean bindClassesIndex;
    private static volatile Object classesIndexHelper;

    /** JS type */
    private enum EngineKind { GRAAL, NASHORN, RHINO }

    /** GraalJS class ( by different) */
    private static Class<?> graalFactoryClass() throws ClassNotFoundException {
        try {
            return Class.forName("com.oracle.truffle.js.scriptengine.GraalJSEngineFactory");
        } catch (ClassNotFoundException oldLayout) {
            return Class.forName("com.oracle.truffle.js.scriptengine.GraalJSEngineFactory");
        }
    }

    /** Comment translated.
     * 1) -Drtmu.scriptEngine=graal|nashorn|rhino
     * 2) : ★GraalJS ( , Nashorn compatibilitymode) → Nashorn → Rhino */
    private static EngineKind selectEngine() {
        String prop = System.getProperty("rtmu.scriptEngine", "");
        if (prop.equalsIgnoreCase("graal") || prop.equalsIgnoreCase("graaljs")) {
            return EngineKind.GRAAL;
        }
        if (prop.equalsIgnoreCase("nashorn")) {
            return EngineKind.NASHORN;
        }
        if (prop.equalsIgnoreCase("rhino")) {
            return EngineKind.RHINO;
        }
        try {
            graalFactoryClass();
            return EngineKind.GRAAL;
        } catch (Throwable noGraal) {
            // fall through
        }
        try {
            Class.forName("org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory");
            return EngineKind.NASHORN;
        } catch (Throwable noNashorn) {
            return EngineKind.RHINO;
        }
    }

    /** GraalJS generate (Nashorn compatibilitymode + )
     * GraalJS jar ( — Truffle support)
     * 25.x API: GraalJSScriptEngine.create(Engine, Context.Builder) */
    private static ScriptEngine createGraalEngine() throws Exception {
        Class<?> contextBuilderClass = Class.forName("org.graalvm.polyglot.Context$Builder");
        Object builder = Class.forName("org.graalvm.polyglot.Context")
            .getDeclaredMethod("newBuilder", String[].class)
            .invoke(null, (Object) new String[]{"js"});
        contextBuilderClass.getMethod("allowHostClassLookup", java.util.function.Predicate.class)
            .invoke(builder, (java.util.function.Predicate<String>) name -> true);
        // ★ class RTMU class from (Truffle implementation mod
        // (KubeJS ) class from RTMU class )
        try {
            contextBuilderClass.getMethod("hostClassLoader", ClassLoader.class)
                .invoke(builder, ScriptUtil.class.getClassLoader());
        } catch (Throwable noHostClassLoaderOption) {
            // (old GraalVM option)
        }
        contextBuilderClass.getMethod("allowHostClassLoading", boolean.class).invoke(builder, true);
        contextBuilderClass.getMethod("allowAllAccess", boolean.class).invoke(builder, true);
        contextBuilderClass.getMethod("option", String.class, String.class)
            .invoke(builder, "js.nashorn-compat", "true");
        // (engine.WarnInterpreterOnly Engine option forexclude)
        Object engine = Class.forName("org.graalvm.polyglot.Engine")
            .getDeclaredMethod("newBuilder").invoke(null);
        engine = Class.forName("org.graalvm.polyglot.Engine$Builder")
            .getMethod("build").invoke(engine);
        Class<?> engineClass = Class.forName("com.oracle.truffle.js.scriptengine.GraalJSScriptEngine");
        return (ScriptEngine) engineClass
            .getMethod("create", Class.forName("org.graalvm.polyglot.Engine"), contextBuilderClass)
            .invoke(null, engine, builder);
    }

    /** Rhino for Nashorn compatibility (Java.type ) option */
    private static final String RHINO_PRELUDE =
        "var Java = {};\n"
        + "Java.type = function(name) {\n"
        + "  var scope = Packages;\n"
        + "  var parts = String(name).split('.');\n"
        + "  for (var i = 0; i < parts.length; i++) {\n"
        + "    scope = scope[parts[i]];\n"
        + "  }\n"
        + "  var f = function() {\n"
        + "    switch (arguments.length) {\n"
        + "      case 0: return new scope();\n"
        + "      case 1: return new scope(arguments[0]);\n"
        + "      case 2: return new scope(arguments[0], arguments[1]);\n"
        + "      case 3: return new scope(arguments[0], arguments[1], arguments[2]);\n"
        + "      case 4: return new scope(arguments[0], arguments[1], arguments[2], arguments[3]);\n"
        + "      case 5: return new scope(arguments[0], arguments[1], arguments[2], arguments[3], arguments[4]);\n"
        + "      case 6: return new scope(arguments[0], arguments[1], arguments[2], arguments[3], arguments[4], arguments[5]);\n"
        + "      default: throw new Error('Too many constructor args: ' + name);\n"
        + "    }\n"
        + "  };\n"
        + "  for (var k in scope) {\n"
        + "    try { f[k] = scope[k]; } catch (e) {}\n"
        + "  }\n"
        + "  return f;\n"
        + "};\n"
        + "Java.from = function(value) {\n"
        + "  var out = [];\n"
        + "  for (var i = 0; i < value.length; i++) out.push(value[i]);\n"
        + "  return out;\n"
        + "};\n";

    public static ScriptEngine createEngine() {
        EngineKind kind = selectEngine();
        ScriptEngine se = null;
        if (kind == EngineKind.GRAAL) {
            try {
                se = createGraalEngine();
            } catch (Throwable t) {
                NGTLog.debug("[ScriptUtil] GraalJS init failed, fallback: %s", String.valueOf(t));
            }
        }
        if (se == null) {
            // Nashorn (original RTM/NGTLib same) / Rhino
            kind = EngineKind.NASHORN;
            if (SEM == null) {
                init();
            }
            // MOD class appLoader pass (Packages.jp.ngt.* for)
            se = SEM.getScriptEngine(
                    new String[]{"-doe", "--language=es6"},
                    ScriptUtil.class.getClassLoader());
            try {
                se.eval("load(\"nashorn:mozilla_compat.js\");");
            } catch (javax.script.ScriptException e) {
                NGTLog.debug("[ScriptUtil] mozilla_compat load failed: %s", e.getMessage());
            }
        }
        // ★importPackage (__rtmClassesOf)
        // (PackScriptSource.PRELUDE importPackage/importClass reference )
        try {
            se.put("__rtmClassesOf", new com.portofino.realtrainmodunofficial.script.LegacyPackageIndexHelper());
        } catch (Throwable ignored) {
        }
        return se;
    }

    public static ScriptEngine doScript(String s) {
        return doScript(s, "<unnamed script>");
    }

    /** ScriptUtil.doScript(String, String) * ★ apply script RTMU compatibility front... */
    public static ScriptEngine doScript(String s, String fileName) {
        if (s != null && !s.contains("__rtmBind")) {
            try {
                s = com.portofino.realtrainmodunofficial.script.PackScriptSource.SERVER_PRELUDE + s;
            } catch (Throwable ignored) {
                // ( class )
            }
        }
        ScriptEngine se = createEngine();
        try {
            se.put(ScriptEngine.FILENAME, fileName);
            // script importPackage (GraalJS delay ) for class
            // createEngine() original same mozilla_compat load
            se.eval(s);
            Object bindFails = se.get("__bindFails");
            if (bindFails != null && !bindFails.toString().isBlank()) {
                NGTLog.debug("[ScriptUtil] prelude bind failed: %s", bindFails.toString());
            }
            return se;
        } catch (ScriptException e) {
            throw new RuntimeException("Script exec error in " + fileName, e);
        }
    }

    /** ScriptUtil.doScript(ResourceLocation) */
    public static ScriptEngine doScript(jp.ngt.mccompat.ResourceLocation resource) {
        return doScript(NGTText.getText(resource, true), resource.getResourcePath());
    }

    /** ( ResourceLocation) Java fromoriginal call for */
    public static ScriptEngine doScript(net.minecraft.resources.ResourceLocation resource) {
        return doScript(NGTText.getText(resource, true), resource.getPath());
    }

    public static Object doScriptFunction(ScriptEngine se, String func, Object... args) {
        try {
            return ((Invocable) se).invokeFunction(func, args);
        } catch (NoSuchMethodException | ScriptException e) {
            throw new RuntimeException("Script exec error : " + func, e);
        }
    }

    /** script function Nashorn function foo{} … */
    /** Inspect the current binding: scripts can install… */
    public static boolean hasFunction(ScriptEngine se, String func) {
        if (se == null || func == null) {
            return false;
        }
        // GraalJS javax.script se.get() return value Function
        // (PolyglotMapAndFunction) Nashorn case fastcheck otherwise
        // call (doScriptIgnoreError )
        Object value = se.get(func);
        if (value == null) {
            return false;
        }
        if (value instanceof org.openjdk.nashorn.api.scripting.JSObject js) {
            return js.isFunction();
        }
        String engineName = String.valueOf(se.getFactory().getEngineName());
        if (engineName.contains("Graal")) {
            // function invokeFunction NoSuchMethodException
            try {
                ((javax.script.Invocable) se).invokeFunction(func);
                return true;
            } catch (NoSuchMethodException notDefined) {
                return false;
            } catch (Throwable callable) {
                // failure = function exists
                return true;
            }
        }
        return value instanceof javax.script.Invocable;
    }

    /** samefailure log (type 1 ) */
    private static final java.util.Set<String> LOGGED_FAILURES =
        java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** failure scriptcall function rear from current … */
    public static Object doScriptIgnoreError(ScriptEngine se, String func, Object... args) {
        if (se == null || func == null) {
            return null;
        }
        try {
            Object result = doScriptFunction(se, func, args);
            return result;
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            if (cause instanceof NoSuchMethodException) {
                // ignore rear from thennext
                return null;
            }
            // error function call log type 1
            String key = func + "|" + cause;
            if (LOGGED_FAILURES.size() < 256 && LOGGED_FAILURES.add(key)) {
                NGTLog.debug("[ScriptUtil] %s failed: %s", func, String.valueOf(cause));
            }
            return null;
        }
    }

    public static Object getScriptField(ScriptEngine se, String fieldName) {
        return se.get(fieldName);
    }
}
