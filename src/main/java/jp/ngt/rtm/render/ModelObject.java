package jp.ngt.rtm.render;

import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.ngtlib.renderer.model.Material;

/** jp.ngt.rtm.render.ModelObject */
public class ModelObject {
    public TextureSet[] textures;

    /** IModelNGT (script modelObj.model Parts.ge */
    public jp.ngt.ngtlib.renderer.model.PolygonModel model;

    /** model PartsRenderer ( final ) */
    public PartsRenderer renderer;
    /** emissivetexture (***_light0) */
    public boolean light;
    /** α material include */
    public boolean alphaBlend;

    public ModelObject(TextureSet[] textures) {
        this.setTextures(textures);
    }

    public void setTextures(TextureSet[] textures) {
        this.light = false;
        this.alphaBlend = false;
        this.textures = textures != null ? textures : new TextureSet[0];
        for (TextureSet set : this.textures) {
            if (set == null) {
                continue;
            }
            if (set.doAlphaBlend) {
                this.alphaBlend = true;
            }
            if (set.lightOptionDeclared) {
                this.light = true;
            }
        }
    }

    public Material[] getMaterials(java.util.Map<String, String> textureMap) {
        if (this.model == null || this.model.materials.isEmpty()) {
            String path = textureMap.get("default");
            return new Material[]{new Material((byte) 0, path == null ? null : new jp.ngt.mccompat.ResourceLocation(path))};
        }
        return this.model.materials.entrySet().stream().map(entry -> {
            String path = jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.resolve(entry.getKey(), textureMap);
            return new Material(entry.getValue().id, path == null ? null : new jp.ngt.mccompat.ResourceLocation(path));
        }).toArray(Material[]::new);
    }

    public java.util.Map<String, String> getTextureMap(String[][] rows) {
        java.util.Map<String, String> result = new java.util.LinkedHashMap<>();
        for (String[] row : rows) result.put(row[0], row[1]);
        return result;
    }

    /** originalgetMaterials : textureset */
    public TextureSet[] getMaterials(Object map) {
        return this.textures;
    }

    /** getTextureMap: material → texture support */
    public java.util.Map<String, Object> getTextureMap(Object textures) {
        java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();
        for (int i = 0; i < this.textures.length; i++) {
            TextureSet set = this.textures[i];
            if (set == null || set.material == null) {
                continue;
            }
            map.put(String.valueOf(i), set.material.texture);
        }
        return map;
    }

    public java.util.Map<String, Object> getTextureMap() {
        return this.getTextureMap(this.textures);
    }

    /** originalrender: group GLRecorder */
    public void render(Object entity, Object cfg, int pass, float par3) {
        this.renderWithTexture(entity, pass, par3);
    }

    /** originalrenderWithTexture: group GLRecorder */
    public void renderWithTexture(Object entity, int pass, float par3) {
        jp.ngt.ngtlib.renderer.GLRecorder rec = jp.ngt.ngtlib.renderer.GLRecorder.active();
        if (rec == null || this.model == null) {
            return;
        }
        for (jp.ngt.ngtlib.renderer.model.GroupObject group : this.model.groupObjects) {
            rec.renderParts(group.name);
        }
    }

}
