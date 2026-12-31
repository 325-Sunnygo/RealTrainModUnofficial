package jp.ngt.ngtlib.io;

/** ファイル名の条件 */
public interface FileMatcher {
    boolean match(java.io.File file);
}
