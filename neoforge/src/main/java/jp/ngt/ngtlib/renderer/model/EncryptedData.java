package jp.ngt.ngtlib.renderer.model;

/** NPM の中身 (1.12.2) */
public class EncryptedData {
    public int version;
    public String originalFileName;
    public String[] md5;
    public String[] data;
}
