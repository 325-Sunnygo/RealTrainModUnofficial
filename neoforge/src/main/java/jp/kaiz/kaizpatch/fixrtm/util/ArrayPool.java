package jp.kaiz.kaizpatch.fixrtm.util;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

/** 配列の使い回し */
public final class ArrayPool<T> {
    public static final Companion Companion = new Companion();

    private final IntFunction<T> factory;
    private final ToIntFunction<T> size;
    private final BitSet using = new BitSet();
    private final List<CloseableArray<T>> arrays = new ArrayList<>(16);

    public ArrayPool(IntFunction<T> factory, ToIntFunction<T> size) {
        this.factory = factory;
        this.size = size;
    }

    public CloseableArray<T> request(int size) {
        for (int i = 0; i < this.arrays.size(); i++) {
            if (!this.using.get(i) && this.size.applyAsInt(this.arrays.get(i).getArray()) >= size) {
                this.using.set(i);
                return this.arrays.get(i);
            }
        }
        int length = 16;
        while (length < size) length *= 2;
        T array = this.factory.apply(length);
        int index = this.arrays.size();
        CloseableArray<T> created = new CloseableArray<>() {
            @Override
            public T getArray() {
                return array;
            }

            @Override
            public void close() {
                ArrayPool.this.using.clear(index);
            }
        };
        this.using.set(index);
        this.arrays.add(created);
        return created;
    }

    public T get(int size) {
        return this.request(size).getArray();
    }

    public void release(T array) {
        this.arrays.stream().filter(held -> held.getArray() == array).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("the array is not created from this")).close();
    }

    public interface CloseableArray<T> extends Closeable {
        T getArray();

        @Override
        void close();
    }

    /** スレッドごとに持つ */
    public static final class Companion {
        private static final ThreadLocal<ArrayPool<byte[]>> BYTES = ThreadLocal.withInitial(() -> new ArrayPool<>(byte[]::new, array -> array.length));
        private static final ThreadLocal<ArrayPool<char[]>> CHARS = ThreadLocal.withInitial(() -> new ArrayPool<>(char[]::new, array -> array.length));

        private Companion() {
        }

        public ArrayPool<byte[]> getBytePool() { return BYTES.get(); }
        public ArrayPool<char[]> getCharPool() { return CHARS.get(); }
    }
}
