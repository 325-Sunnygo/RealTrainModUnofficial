package jp.ngt.ngtlib.io;

import jp.ngt.ngtlib.NGTCore;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;
import java.io.File;
import java.net.URI;
import java.util.List;

/** クラスの名前と、その場でのコンパイル */
public final class NGTClassUtil {
    private static final String PATH_HEAD = "jp/ngt/";
    /** JRE だけなら null */
    private static final JavaCompiler COMPILER = ToolProvider.getSystemJavaCompiler();

    public NGTClassUtil() {
    }

    public static Class<?> loadClassFromFile(File file) throws ClassNotFoundException {
        String inside = pathStartFrom(file.getPath(), "zip");
        return NGTCore.class.getClassLoader().loadClass(resourceNameToClassName(pathStartWith(inside, PATH_HEAD)));
    }

    public static String fileNameToClassName(String name) {
        return name.substring(0, name.length() - ".class".length());
    }

    public static String resourceNameToClassName(String resourceName) {
        return fileNameToClassName(resourceName).replace(File.separatorChar, '.');
    }

    public static String pathStartWith(String path, String start) {
        int index = path.indexOf(start);
        return index >= 0 ? path.substring(index) : path;
    }

    public static String pathStartFrom(String path, String start) {
        int index = path.indexOf(start);
        return index > 0 ? path.substring(index + start.length()) : path;
    }

    public static <T> T getInstance(String name, String source) throws ReflectiveOperationException {
        Class<T> type = compile(name, source);
        return type.getDeclaredConstructor().newInstance();
    }

    @SuppressWarnings("unchecked")
    public static <T> Class<T> compile(String name, String source) {
        if (COMPILER == null) {
            NGTLog.debug("*** Compiler not found ***");
            return null;
        }
        String text = source.replace("\t", "");
        var unit = new SimpleJavaFileObject(URI.create("string:///" + name.replace('.', '/') + JavaFileObject.Kind.SOURCE.extension), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreErrors) {
                return text;
            }
        };
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        var manager = new VirtualFileManager(COMPILER, diagnostics);
        if (!COMPILER.getTask(null, manager, diagnostics, List.of("-classpath", System.getProperty("java.class.path")), null, List.of(unit)).call()) {
            diagnostics.getDiagnostics().forEach(problem -> NGTLog.debug("Error on line %d in %s", problem.getLineNumber(), problem));
            throw new RuntimeException("Error on parse source : " + name);
        }
        try {
            return (Class<T>) manager.getClassLoader(StandardLocation.CLASS_OUTPUT).loadClass(name);
        } catch (ClassNotFoundException failure) {
            throw new RuntimeException(failure);
        }
    }
}
