package jp.ngt.rtm.render;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.model.Material;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** モデル・画像・スクリプトの組 */
public class ModelObject {
    public PolygonModel model;
    /** 並びは材質の番号。無い所は null */
    public final TextureSet[] textures;
    public PartsRenderer renderer;
    public final boolean light, alphaBlend, useTexture;

    public ModelObject() { this(new PolygonModel(), new String[][]{{"default", ""}}); }

    /** rows: {材質, 画像, 指定, 灯の画像…} */
    public ModelObject(PolygonModel model, String[][] rows) {
        this.model = model;
        Material[] materials = this.getMaterials(this.getTextureMap(rows));
        // 数が違えば最初の材質だけ (本家)
        int size = materials.length == rows.length ? materials.length : 1;
        this.textures = new TextureSet[1 + Arrays.stream(materials).mapToInt(material -> material.id & 255).max().orElse(0)];
        boolean anyLight = false, anyAlpha = false;
        for (int i = 0; i < size && rows.length > 0; i++) {
            Material material = materials[i];
            String[] row = rows[size == 1 ? 0 : material.id & 255];
            String option = row.length > 2 && row[2] != null ? row[2] : "";
            boolean light = option.contains("Light"), alpha = option.contains("AlphaBlend");
            String[] names = row.length > 3 ? Arrays.copyOfRange(row, 3, row.length) : new String[0];
            int count = names.length > 0 ? names.length : light && !option.contains("OneTex") ? 3 : 0;
            this.textures[material.id & 255] = new TextureSet(material, count, alpha, light, names);
            anyLight |= light;
            anyAlpha |= alpha;
        }
        if (this.textures[0] == null) {
            this.textures[0] = new TextureSet(new Material((byte) 0, new ResourceLocation("hoge")), 0, false);
        }
        this.light = anyLight;
        this.alphaBlend = anyAlpha;
        this.useTexture = model.getType() != FileType.NGTO && model.getType() != FileType.NGTZ;
    }

    public Material[] getMaterials(Map<String, String> paths) {
        Map<String, Material> materials = this.model.getMaterials();
        if (materials.isEmpty()) return new Material[]{new Material((byte) 0, resource(paths.get("default")))};
        return materials.entrySet().stream()
            .map(entry -> new Material(entry.getValue().id, resource(paths.getOrDefault(entry.getKey(), paths.get("default")))))
            .toArray(Material[]::new);
    }

    private static ResourceLocation resource(String path) { return new ResourceLocation(path == null ? "" : path); }

    protected Map<String, String> getTextureMap(String[][] rows) {
        Map<String, String> paths = new HashMap<>();
        for (String[] row : rows) if (row.length > 1) paths.put(row[0], row[1]);
        return paths;
    }

    /** スクリプトから別のモデルを描く時。pass 0: 通常, 1: 透過と発光 */
    public void render(Object entity, ModelConfig config, int pass, float partialTick) {
        GL11Facade.glPushMatrix();
        if (!config.doCulling) GL11Facade.glDisable(GL11Facade.GL_CULL_FACE);
        if (config.smoothing) GL11Facade.glShadeModel(GL11Facade.GL_SMOOTH);
        if (pass == 0) {
            this.renderWithTexture(entity, 0, partialTick);
        } else if (pass == 1) {
            if (this.alphaBlend) {
                GL11Facade.glEnable(GL11Facade.GL_BLEND);
                GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
                this.renderWithTexture(entity, 1, partialTick);
                GL11Facade.glDisable(GL11Facade.GL_BLEND);
            }
            if (this.light) {
                GLHelper.disableLighting();
                GLHelper.setLightmapMaxBrightness();
                this.renderWithTexture(entity, 2, partialTick);
                GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
                GLHelper.enableLighting();
            }
        }
        if (config.smoothing) GL11Facade.glShadeModel(GL11Facade.GL_FLAT);
        GL11Facade.glEnable(GL11Facade.GL_CULL_FACE);
        GL11Facade.glPopMatrix();
    }

    public void renderWithTexture(Object entity, int pass, float partialTick) {
        for (TextureSet set : this.textures) {
            if (set == null) continue;
            if (this.useTexture) {
                ResourceLocation texture = set.texture(pass);
                if (texture == null) continue;
                NGTUtilClient.bindTexture(texture);
            }
            this.renderer.currentMatId = set.material.id;
            this.renderer.render(entity, pass, partialTick);
        }
    }
}
