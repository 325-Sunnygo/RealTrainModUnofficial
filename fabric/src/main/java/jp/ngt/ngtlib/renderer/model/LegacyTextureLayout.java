package jp.ngt.ngtlib.renderer.model;

import java.util.Map;

/** ModelObject's 1.7.10 material-name/default lookup… */
public final class LegacyTextureLayout {
    private LegacyTextureLayout() {}

    public static String resolve(String materialName, Map<String, String> textures) {
        if (textures == null) return null;
        String value = materialName == null ? null : textures.get(materialName);
        if (value != null) return value;
        if (materialName != null) {
            for (String key : textures.keySet()) {
                if (materialName.equalsIgnoreCase(key)) return textures.get(key);
            }
        }
        return textures.get("default");
    }

    private static final String[] EMPTY_STRINGS = new String[0];

    public static TextureSet[] create(PolygonModel model, Map<String, String> textures) {
        if (model.materials.isEmpty()) {
            return new TextureSet[]{fromDescriptor((byte) 0, textures == null ? null : textures.get("default"))};
        }
        int maxId = 0;
        for (Material m : model.materials.values()) {
            int id = m.id & 255;
            if (id > maxId) maxId = id;
        }
        TextureSet[] result = new TextureSet[maxId + 1];
        for (Map.Entry<String, Material> entry : model.materials.entrySet()) {
            Material material = entry.getValue();
            result[material.id & 255] = fromDescriptor(material.id, resolve(entry.getKey(), textures));
        }
        return result;
    }

    public static TextureSet fromDescriptor(byte id, String descriptor) {
        if (descriptor == null) return new TextureSet(new Material(id, null));
        int separator = descriptor.indexOf("|ptmeta=");
        String path = separator < 0 ? descriptor : descriptor.substring(0, separator);
        String[] metadata = separator < 0 ? EMPTY_STRINGS : descriptor.substring(separator + 8).split(",", -1);
        String options = metadata.length == 0 ? "" : metadata[0];
        String[] lights = metadata.length <= 1 ? EMPTY_STRINGS : java.util.Arrays.copyOfRange(metadata, 1, metadata.length);
        boolean hasLightOption = options.contains("Light");
        Material material = new Material(id, new jp.ngt.mccompat.ResourceLocation(path));
        TextureSet result = new TextureSet(material, lights.length > 0 ? lights.length : hasLightOption ? 3 : 0,
                options.contains("AlphaBlend"), lights);
        result.lightOptionDeclared = hasLightOption;
        return result;
    }
}
