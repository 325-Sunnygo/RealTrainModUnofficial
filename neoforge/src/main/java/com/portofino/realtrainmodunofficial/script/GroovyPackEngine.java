package com.portofino.realtrainmodunofficial.script;

import groovy.lang.Binding;
import groovy.lang.GroovyClassLoader;
import groovy.lang.GroovyCodeSource;
import groovy.lang.MissingMethodException;
import groovy.lang.Script;
import jp.ngt.ngtlib.io.NGTFileLoader;
import org.codehaus.groovy.control.CompilationUnit;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.codehaus.groovy.runtime.InvokerHelper;
import org.codehaus.groovy.runtime.MethodClosure;

import javax.script.AbstractScriptEngine;
import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.Invocable;
import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineFactory;
import javax.script.ScriptException;
import javax.script.SimpleBindings;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringWriter;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** .groovy のスクリプト (1.12.2 の AppleExtended) */
public final class GroovyPackEngine extends AbstractScriptEngine implements Invocable, Compilable {
    /** 他の .groovy は assets/minecraft からの位置で import できる */
    private static final class Loader extends GroovyClassLoader {
        Loader(String pack) {
            super(GroovyPackEngine.class.getClassLoader(), configuration());
            this.setResourceLoader(className -> source(className, pack));
        }

        private static CompilerConfiguration configuration() {
            CompilerConfiguration configuration = new CompilerConfiguration();
            configuration.addCompilationCustomizers(new GroovyNames());
            return configuration;
        }

        private static URL source(String className, String pack) {
            String path = className.replace('.', '/') + ".groovy";
            byte[] bytes = NGTFileLoader.findAsset(path, pack);
            if (bytes == null) {
                return null;
            }
            try {
                return URL.of(URI.create("rtmu:/" + path.replace(" ", "%20")), new Memory(bytes));
            } catch (IOException e) {
                return null;
            }
        }

        @Override
        protected CompilationUnit createCompilationUnit(CompilerConfiguration configuration, CodeSource source) {
            CompilationUnit unit = super.createCompilationUnit(configuration, source);
            unit.setClassNodeResolver(new GroovyNames.Resolver());
            return unit;
        }
    }

    private static final class Memory extends URLStreamHandler {
        private final byte[] bytes;

        Memory(byte[] bytes) {
            this.bytes = bytes;
        }

        @Override
        protected URLConnection openConnection(URL url) {
            return new URLConnection(url) {
                @Override
                public void connect() {
                }

                @Override
                public InputStream getInputStream() {
                    return new ByteArrayInputStream(Memory.this.bytes);
                }
            };
        }
    }

    /** パックごと。static 変数は同じパックの中で共有する */
    private static final Map<String, Loader> LOADERS = new ConcurrentHashMap<>();

    private Script script;

    public static void clearCache() {
        LOADERS.clear();
    }

    private static Loader loader(String path) {
        Path pack = NGTFileLoader.getContainer(path);
        return LOADERS.computeIfAbsent(pack == null ? "" : pack.getFileName().toString(), Loader::new);
    }

    @Override
    public Object eval(String source, ScriptContext context) throws ScriptException {
        String name = Objects.toString(context.getAttribute(FILENAME), "Script");
        String className = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf(':')) + 1).replaceAll("\\.groovy$|[^\\w.]", "");
        try {
            Class<?> type = loader(name).parseClass(new GroovyCodeSource(source, className + ".groovy", "/rtmu/script"), false);
            this.script = InvokerHelper.createScript(type, new Binding(context.getBindings(ScriptContext.ENGINE_SCOPE)));
            return this.script.run();
        } catch (RuntimeException | LinkageError e) {
            throw (ScriptException) new ScriptException(e + " in " + name).initCause(e);
        }
    }

    @Override
    public Object eval(Reader reader, ScriptContext context) throws ScriptException {
        return this.compile(reader).eval(context);
    }

    @Override
    public CompiledScript compile(String source) {
        return new CompiledScript() {
            @Override
            public Object eval(ScriptContext context) throws ScriptException {
                return GroovyPackEngine.this.eval(source, context);
            }

            @Override
            public ScriptEngine getEngine() {
                return GroovyPackEngine.this;
            }
        };
    }

    @Override
    public CompiledScript compile(Reader reader) throws ScriptException {
        try {
            StringWriter text = new StringWriter();
            reader.transferTo(text);
            return this.compile(text.toString());
        } catch (IOException e) {
            throw new ScriptException(e);
        }
    }

    /** 変数か関数 */
    @Override
    public Object get(String name) {
        Object value = super.get(name);
        return value != null || this.script == null || this.script.getMetaClass().respondsTo(this.script, name).isEmpty()
            ? value : new MethodClosure(this.script, name);
    }

    @Override
    public Object invokeFunction(String name, Object... arguments) throws ScriptException, NoSuchMethodException {
        return this.invokeMethod(this.script, name, arguments);
    }

    @Override
    public Object invokeMethod(Object target, String name, Object... arguments) throws ScriptException, NoSuchMethodException {
        if (target == null) {
            throw new NoSuchMethodException(name);
        }
        try {
            return InvokerHelper.invokeMethod(target, name, arguments);
        } catch (MissingMethodException e) {
            if (name.equals(e.getMethod()) && e.getType() == target.getClass()) {
                throw new NoSuchMethodException(e.getMessage());
            }
            throw (ScriptException) new ScriptException(e.toString()).initCause(e);
        } catch (RuntimeException e) {
            throw (ScriptException) new ScriptException(e.toString()).initCause(e);
        }
    }

    @Override
    public <T> T getInterface(Class<T> type) {
        return this.getInterface(this.script, type);
    }

    @Override
    public <T> T getInterface(Object target, Class<T> type) {
        return target == null ? null : type.cast(java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
            (proxy, method, arguments) -> InvokerHelper.invokeMethod(target, method.getName(), arguments)));
    }

    @Override
    public Bindings createBindings() {
        return new SimpleBindings();
    }

    @Override
    public ScriptEngineFactory getFactory() {
        return null;
    }
}
