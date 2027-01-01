package jp.kaiz.kaizpatch.fixrtm.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** SHA-1 */
public final class DigestUtils {
    public static final int STREAM_BUFFER_LENGTH = 0x10000;
    public static final DigestUtils INSTANCE = new DigestUtils();

    private DigestUtils() {
    }

    private static MessageDigest digest() {
        try {
            return MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public byte[] sha1(String text) { return this.sha1(text.getBytes(StandardCharsets.UTF_8)); }
    public byte[] sha1(byte[] bytes) { return digest().digest(bytes); }
    public String sha1Hex(String text) { return this.hex(this.sha1(text)); }
    public String sha1Hex(byte[] bytes) { return this.hex(this.sha1(bytes)); }

    /** stream は閉じない (本家) */
    public String sha1Hex(InputStream stream) throws IOException {
        MessageDigest sha1 = digest();
        byte[] buffer = new byte[STREAM_BUFFER_LENGTH];
        for (int read; (read = stream.read(buffer)) > -1; ) sha1.update(buffer, 0, read);
        return this.hex(sha1.digest());
    }

    public String hex(byte[] bytes) { return HexFormat.of().formatHex(bytes); }
}
