package jp.ngt.ngtlib.io;

/** 読み込みの失敗 */
public class NGTFileLoadException extends RuntimeException {
    public NGTFileLoadException() {
        super();
    }

    public NGTFileLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
