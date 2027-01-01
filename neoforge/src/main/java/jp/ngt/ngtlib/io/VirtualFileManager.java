package jp.ngt.ngtlib.io;

import javax.tools.DiagnosticListener;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import java.security.SecureClassLoader;
import java.util.HashMap;
import java.util.Map;

/** コンパイルした物をメモリに置いて読む */
public class VirtualFileManager extends ForwardingJavaFileManager<JavaFileManager> {
    protected final Map<String, ByteCodeObject> map = new HashMap<>();
    protected ClassLoader loader;

    public VirtualFileManager(JavaCompiler compiler, DiagnosticListener<? super JavaFileObject> listener) {
        super(compiler.getStandardFileManager(listener, null, null));
    }

    @Override
    public JavaFileObject getJavaFileForOutput(Location location, String className, JavaFileObject.Kind kind, FileObject sibling) {
        ByteCodeObject code = new ByteCodeObject(className, kind);
        this.map.put(className, code);
        return code;
    }

    @Override
    public ClassLoader getClassLoader(Location location) {
        if (this.loader == null) this.loader = new Loader();
        return this.loader;
    }

    public byte[] getByteData(String className) {
        return this.map.get(className).getBytes();
    }

    private final class Loader extends SecureClassLoader {
        Loader() {
            super(VirtualFileManager.class.getClassLoader());
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            ByteCodeObject code = VirtualFileManager.this.map.get(name);
            if (code == null) return super.findClass(name);
            if (code.getDefinedClass() == null) {
                byte[] bytes = code.getBytes();
                code.setDefinedClass(this.defineClass(name, bytes, 0, bytes.length));
            }
            return code.getDefinedClass();
        }
    }
}
