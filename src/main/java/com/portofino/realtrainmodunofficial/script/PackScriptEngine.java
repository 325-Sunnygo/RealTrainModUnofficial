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
import javax.script.ScriptEngineFactory;
import javax.script.ScriptException;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;

/**
 * スクリプト 1 本分の実行環境。変数は完全に独立しているが、Nashorn 本体と互換用の初期化コードは
 * 全スクリプトで 1 つを共有する (本体の生成が 1 本あたり数十 ms かかるため)。
 */
public final class PackScriptEngine extends AbstractScriptEngine implements Invocable, Compilable {
    private static final class Shared {
        static final NashornScriptEngineFactory FACTORY = new NashornScriptEngineFactory();
        static final NashornScriptEngine ENGINE = create();
        static final CompiledScript BOOTSTRAP;

        /** Nashorn は追加のリンカー (LegacyLinkerExporter) を、このスレッドのクラスローダーから探す */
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

        static {
            try {
                BOOTSTRAP = ENGINE.compile(LegacyScope.BOOTSTRAP);
            } catch (ScriptException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    public PackScriptEngine() {
        super(Shared.ENGINE.createBindings());
        try {
            this.put("__rtm", new LegacyScope());
            Shared.BOOTSTRAP.eval(this.context);
        } catch (ScriptException e) {
            throw new IllegalStateException("Script bootstrap failed", e);
        }
    }

    @Override
    public Object eval(String script, ScriptContext context) throws ScriptException {
        return Shared.ENGINE.eval(script, context);
    }

    @Override
    public Object eval(Reader reader, ScriptContext context) throws ScriptException {
        return Shared.ENGINE.eval(reader, context);
    }

    @Override
    public Bindings createBindings() {
        return Shared.ENGINE.createBindings();
    }

    @Override
    public ScriptEngineFactory getFactory() {
        return Shared.FACTORY;
    }

    @Override
    public CompiledScript compile(String script) throws ScriptException {
        CompiledScript compiled = Shared.ENGINE.compile(script);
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
        try {
            java.io.StringWriter text = new java.io.StringWriter();
            reader.transferTo(text);
            return this.compile(text.toString());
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
        return Shared.ENGINE.getInterface(this.getBindings(ScriptContext.ENGINE_SCOPE), type);
    }

    @Override
    public <T> T getInterface(Object target, Class<T> type) {
        return Shared.ENGINE.getInterface(target, type);
    }
}
