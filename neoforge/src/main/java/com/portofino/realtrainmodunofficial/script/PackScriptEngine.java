package com.portofino.realtrainmodunofficial.script;

import org.openjdk.nashorn.api.scripting.JSObject;
import org.openjdk.nashorn.api.scripting.NashornScriptEngine;
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory;

import javax.script.AbstractScriptEngine;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptException;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** スクリプト 1 本分の実行環境 */
public final class PackScriptEngine extends AbstractScriptEngine implements Invocable, Compilable {
    /** これより長い本文は訳すのに何秒もかかる */
    private static final int HEAVY = 1_000_000;

    /** 訳した物の置き場所。訳す間は他の本文を待たせる */
    private static final class Translator {
        static final NashornScriptEngineFactory FACTORY = new NashornScriptEngineFactory();

        final NashornScriptEngine engine = create();
        final CompiledScript bootstrap;
        /** 先に訳した物。使うまで捨てさせない */
        private volatile CompiledScript ready;

        Translator() {
            try {
                this.bootstrap = this.engine.compile(LegacyScope.BOOTSTRAP);
            } catch (ScriptException e) {
                throw new IllegalStateException("Script bootstrap failed", e);
            }
        }

        /** 追加のリンカーはこのスレッドのローダーから探される */
        private static NashornScriptEngine create() {
            Thread thread = Thread.currentThread();
            ClassLoader previous = thread.getContextClassLoader();
            ClassLoader own = PackScriptEngine.class.getClassLoader();
            thread.setContextClassLoader(own);
            try {
                return (NashornScriptEngine) FACTORY.getScriptEngine(new String[]{"-doe", "--language=es6"}, own);
            } finally {
                thread.setContextClassLoader(previous);
            }
        }

        Object eval(String script, ScriptContext context) throws ScriptException {
            try {
                return this.engine.eval(PackScriptSource.floorHeights(script), context);
            } finally {
                this.ready = null;
            }
        }

        void warm(String script, String name) throws ScriptException { this.ready = this.compile(script, name); }

        /** 同じ名前と本文なら、eval で使い回される */
        synchronized CompiledScript compile(String script, Object name) throws ScriptException {
            this.engine.getContext().setAttribute(ScriptEngine.FILENAME, name, ScriptContext.ENGINE_SCOPE);
            return this.engine.compile(PackScriptSource.floorHeights(script));
        }
    }

    private static final class Common { static final Translator INSTANCE = new Translator(); }

    /** 長い物は 1 本ずつ分けて、他を待たせない */
    private static final Map<String, Translator> HEAVIES = new ConcurrentHashMap<>();

    private static Translator translator(String source, String name) {
        return source.length() < HEAVY ? Common.INSTANCE : HEAVIES.computeIfAbsent(String.valueOf(name), key -> new Translator());
    }

    private final Translator translator;

    public PackScriptEngine() { this(Common.INSTANCE); }

    private PackScriptEngine(Translator translator) {
        super(translator.engine.createBindings());
        this.translator = translator;
        try {
            this.put("__rtm", new LegacyScope());
            translator.bootstrap.eval(this.context);
        } catch (ScriptException e) {
            throw new IllegalStateException("Script bootstrap failed", e);
        }
    }

    /** この本文を動かす物 */
    public static PackScriptEngine of(String source, String name) { return new PackScriptEngine(translator(source, name)); }

    /** 長い本文を先に訳しておく。別のスレッドから */
    public static void warm(String source, String name) throws ScriptException {
        if (source.length() >= HEAVY) translator(source, name).warm(source, name);
    }

    @Override
    public Object eval(String script, ScriptContext context) throws ScriptException {
        return this.translator.eval(script, context);
    }

    @Override
    public Object eval(Reader reader, ScriptContext context) throws ScriptException {
        return this.eval(read(reader), context);
    }

    @Override
    public Bindings createBindings() {
        return this.translator.engine.createBindings();
    }

    @Override
    public ScriptEngineFactory getFactory() {
        return Translator.FACTORY;
    }

    @Override
    public CompiledScript compile(String script) throws ScriptException {
        CompiledScript compiled = this.translator.compile(script, this.get(ScriptEngine.FILENAME));
        return new CompiledScript() {
            @Override
            public Object eval(ScriptContext context) throws ScriptException {
                return compiled.eval(context);
            }

            @Override
            public PackScriptEngine getEngine() {
                return PackScriptEngine.this;
            }
        };
    }

    @Override
    public CompiledScript compile(Reader reader) throws ScriptException {
        return this.compile(read(reader));
    }

    private static String read(Reader reader) {
        try {
            java.io.StringWriter text = new java.io.StringWriter();
            reader.transferTo(text);
            return text.toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Object invokeFunction(String name, Object... args) throws NoSuchMethodException {
        if (this.get(name) instanceof JSObject function && function.isFunction()) {
            return function.call(null, args);
        }
        throw new NoSuchMethodException(name);
    }

    @Override
    public Object invokeMethod(Object target, String name, Object... args) throws NoSuchMethodException {
        if (target instanceof JSObject object && object.getMember(name) instanceof JSObject function && function.isFunction()) {
            return function.call(target, args);
        }
        throw new NoSuchMethodException(name);
    }

    @Override
    public <T> T getInterface(Class<T> type) {
        return this.translator.engine.getInterface(this.getBindings(ScriptContext.ENGINE_SCOPE), type);
    }

    @Override
    public <T> T getInterface(Object target, Class<T> type) {
        return this.translator.engine.getInterface(target, type);
    }
}
