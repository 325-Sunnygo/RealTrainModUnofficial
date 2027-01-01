package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.io.NGTJson;
import jp.ngt.ngtlib.io.NGTText;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** 決まった JSON でしか読めないモデル (1.12.2 の NPM) */
public class EncryptedModel {
    private final EncryptedData encData;
    private final byte[][] md5;
    private final byte[][] data;

    public EncryptedModel(File modelFile, File... jsonFiles) throws IOException {
        File mtl = new File(modelFile.getParentFile(), modelFile.getName().replace(".obj", ".mtl"));
        this.data = mtl.isFile() && !mtl.equals(modelFile) ? new byte[][]{Files.readAllBytes(modelFile.toPath()), Files.readAllBytes(mtl.toPath())}
            : new byte[][]{Files.readAllBytes(modelFile.toPath())};
        this.md5 = new byte[jsonFiles.length][];
        for (int i = 0; i < jsonFiles.length; i++) {
            this.md5[i] = getMD5(formatJson(NGTText.readText(jsonFiles[i], false, "")));
        }
        this.encData = new EncryptedData();
        this.encData.version = 1;
        this.encData.originalFileName = modelFile.getName();
        this.encData.md5 = pack(this.md5);
        this.encData.data = pack(this.data);
    }

    public EncryptedModel(EncryptedData par1) throws IOException {
        this.encData = par1;
        this.md5 = unpack(par1.md5);
        this.data = unpack(par1.data);
    }

    /** JSON が合わなければ例外 */
    public static EncryptedModel getInstance(InputStream stream, byte[] jsonMD5) {
        EncryptedModel model;
        try {
            model = new EncryptedModel(importData(stream));
        } catch (IOException | RuntimeException e) {
            throw new ModelFormatException("Failed to load NPM", e);
        }
        if (!model.match(jsonMD5)) {
            throw new ModelFormatException("Illegal ModelPack");
        }
        return model;
    }

    public void exportData(File file) {
        NGTJson.writeToJson(NGTJson.getJsonFromObject(this.encData), file);
    }

    public static EncryptedData importData(InputStream stream) throws IOException {
        return NGTJson.getObjectFromJson(new String(stream.readAllBytes(), StandardCharsets.UTF_8), EncryptedData.class);
    }

    public PolygonModel getModel(String name, VecAccuracy accuracy, Object... args) {
        InputStream[] streams = new InputStream[this.data.length];
        for (int i = 0; i < streams.length; i++) {
            streams[i] = new ByteArrayInputStream(this.data[i]);
        }
        return ModelLoader.loadModel(streams, this.encData.originalFileName, accuracy, args);
    }

    private boolean match(byte[] json) {
        for (byte[] known : this.md5) {
            if (MessageDigest.isEqual(json, known)) {
                return true;
            }
        }
        return false;
    }

    public static String formatJson(String json) {
        return json.replaceAll("[\n\r \t]", "");
    }

    public static byte[] getMD5(String text) {
        try {
            return MessageDigest.getInstance("MD5").digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String[] pack(byte[][] arrays) throws IOException {
        String[] packed = new String[arrays.length];
        for (int i = 0; i < arrays.length; i++) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
                gzip.write(arrays[i]);
            }
            packed[i] = Base64.getEncoder().encodeToString(out.toByteArray());
        }
        return packed;
    }

    private static byte[][] unpack(String[] packed) throws IOException {
        byte[][] arrays = new byte[packed.length][];
        for (int i = 0; i < packed.length; i++) {
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(packed[i])))) {
                arrays[i] = gzip.readAllBytes();
            }
        }
        return arrays;
    }
}
