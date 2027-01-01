package jp.ngt.ngtlib.io;

import javax.tools.SimpleJavaFileObject;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URI;

/** メモリ上の class ファイル */
public class ByteCodeObject extends SimpleJavaFileObject {
    protected final ByteArrayOutputStream bos = new ByteArrayOutputStream();
    private Class<?> clazz;

    public ByteCodeObject(String name, Kind kind) {
        super(URI.create("string:///" + name.replace('.', '/') + kind.extension), kind);
    }

    @Override
    public OutputStream openOutputStream() {
        return this.bos;
    }

    public byte[] getBytes() {
        return this.bos.toByteArray();
    }

    public void setDefinedClass(Class<?> c) {
        this.clazz = c;
    }

    public Class<?> getDefinedClass() {
        return this.clazz;
    }
}
