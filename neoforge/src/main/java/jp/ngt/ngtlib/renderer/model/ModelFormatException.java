package jp.ngt.ngtlib.renderer.model;

/** 壊れたモデル */
public class ModelFormatException extends RuntimeException {
    public ModelFormatException(String message) {super(message);}
    public ModelFormatException(String message,Throwable cause) {super(message,cause);}
}
