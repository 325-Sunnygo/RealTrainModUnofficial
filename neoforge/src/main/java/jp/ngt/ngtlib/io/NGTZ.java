package jp.ngt.ngtlib.io;

import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.renderer.model.ModelFormatException;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** NGTO をまとめた zip */
public class NGTZ {
    private final Map<String, NGTObject> objects = new HashMap<>();

    public NGTZ(Object resource) {
        try (InputStream stream = NGTFileLoader.getInputStream(resource)) {
            if (stream == null) throw new FileNotFoundException(String.valueOf(resource));
            this.load(stream);
        } catch (IOException failure) {
            throw new ModelFormatException("IO Exception reading model", failure);
        }
    }

    public void load(InputStream stream) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(stream)) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                if (!entry.isDirectory()) this.objects.put(entry.getName().replace(".ngto", ""), NGTObject.load(new ByteArrayInputStream(zip.readAllBytes())));
            }
        }
    }

    public Map<String, NGTObject> getObjects() {
        return this.objects;
    }
}
