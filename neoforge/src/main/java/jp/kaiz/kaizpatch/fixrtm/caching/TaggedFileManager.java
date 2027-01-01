package jp.kaiz.kaizpatch.fixrtm.caching;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/** 番号で種類を分けて読み書きする */
public final class TaggedFileManager {
    private final Map<Integer, Serializer<?>> serializers = new LinkedHashMap<>();

    public interface Serializer<T> {
        Class<T> getType();

        void serialize(OutputStream stream, T value) throws IOException;

        T deserialize(InputStream stream) throws IOException;
    }

    public synchronized void register(int id, Serializer<?> serializer) {
        if (this.serializers.putIfAbsent(id, serializer) != null) {
            throw new IllegalStateException("id duplicate: " + id);
        }
    }

    public Object deserialize(InputStream stream) throws IOException {
        Serializer<?> serializer = this.serializers.get(readId(stream));
        if (serializer == null) {
            throw new IOException("invalid stream: invalid id");
        }
        return serializer.deserialize(stream);
    }

    @SuppressWarnings("unchecked")
    public void serialize(OutputStream stream, Object value) throws IOException {
        for (Map.Entry<Integer, Serializer<?>> entry : this.serializers.entrySet()) {
            if (entry.getValue().getType().isInstance(value)) {
                writeId(stream, entry.getKey());
                ((Serializer<Object>) entry.getValue()).serialize(stream, value);
                return;
            }
        }
        throw new IOException("invalid value: no serializer found.");
    }

    /** 0x80 未満は 1 バイト */
    private static void writeId(OutputStream stream, int id) throws IOException {
        if (id < 0 || id >= 0x4000) {
            throw new IOException((id < 0 ? "too small: " : "too big: ") + id);
        }
        if (id >= 0x80) {
            stream.write(id >>> 8 | 0x80);
        }
        stream.write(id & 0xFF);
    }

    private static int readId(InputStream stream) throws IOException {
        int first = read(stream);
        return (first & 0x80) == 0 ? first : (first & 0x7F) << 8 | read(stream);
    }

    private static int read(InputStream stream) throws IOException {
        int value = stream.read();
        if (value == -1) {
            throw new EOFException();
        }
        return value;
    }
}
