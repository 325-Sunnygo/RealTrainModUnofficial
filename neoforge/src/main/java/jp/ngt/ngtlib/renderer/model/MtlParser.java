package jp.ngt.ngtlib.renderer.model;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** MTL の材質名。番号は出てきた順 */
public class MtlParser {
    private final Map<String, Material> materials = new HashMap<>();

    public MtlParser(InputStream stream) {
        if (stream == null) return;
        try (stream) {
            read(stream.readAllBytes(), this.materials);
        } catch (IOException failure) {
            throw new ModelFormatException("IO Exception reading material", failure);
        }
    }

    static void read(byte[] mtl, Map<String, Material> materials) {
        ModelReader.decode(mtl).lines().map(line -> line.trim().split("\\s+")).filter(words -> words.length > 1 && words[0].equals("newmtl"))
            .forEach(words -> materials.put(words[1], new Material((byte) materials.size(), null)));
    }

    public Map<String, Material> getMaterials() {
        return this.materials;
    }
}
