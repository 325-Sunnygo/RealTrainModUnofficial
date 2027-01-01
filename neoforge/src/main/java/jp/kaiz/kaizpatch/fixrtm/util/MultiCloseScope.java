package jp.kaiz.kaizpatch.fixrtm.util;

import java.io.Closeable;

/** 後でまとめて閉じる */
public interface MultiCloseScope {
    <C extends Closeable> C closer(C closeable);
}
