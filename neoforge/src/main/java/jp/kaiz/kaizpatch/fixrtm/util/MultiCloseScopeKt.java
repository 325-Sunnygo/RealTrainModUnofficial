package jp.kaiz.kaizpatch.fixrtm.util;

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class MultiCloseScopeKt {
    private MultiCloseScopeKt() {
    }

    /** 閉じる時の例外は投げない (本家) */
    public static <T> T closeScope(Function<MultiCloseScope, T> block) {
        List<Closeable> closeables = new ArrayList<>();
        Throwable cause = null;
        try {
            return block.apply(new MultiCloseScope() {
                @Override
                public <C extends Closeable> C closer(C closeable) {
                    closeables.add(closeable);
                    return closeable;
                }
            });
        } catch (RuntimeException | Error failure) {
            cause = failure;
            throw failure;
        } finally {
            for (Closeable closeable : closeables) {
                try {
                    closeable.close();
                } catch (IOException | RuntimeException failure) {
                    if (cause != null) cause.addSuppressed(failure);
                }
            }
        }
    }
}
