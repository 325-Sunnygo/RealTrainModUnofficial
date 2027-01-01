package jp.ngt.ngtlib.renderer.model;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.io.FileType;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.world.NGTWorld;
import net.minecraft.client.Minecraft;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** NGTO をモデルとして描く。原点は底の中心 */
public final class NGTOModel implements IModelNGT {
    public static final String GROUP_NAME = "default";
    private final NGTObject ngto;
    private final float scale;
    private final List<GroupObject> parts = new ArrayList<>();
    private final Map<String, Material> materials = new HashMap<>();
    private NGTWorld world;

    public NGTOModel(Object resource, float scale) {
        this(load(resource), scale);
    }

    NGTOModel(NGTObject ngto, float scale) {
        if (ngto == null) throw new ModelFormatException("Can't load NGTO");
        this.ngto = ngto;
        this.scale = scale;
        this.materials.put(GROUP_NAME, new Material((byte) 0, new ResourceLocation("textures/atlas/blocks.png")));
    }

    private static NGTObject load(Object resource) {
        InputStream stream = NGTFileLoader.getInputStream(resource);
        return stream == null ? null : NGTObject.load(stream);
    }

    @Override
    public void renderAll(boolean smoothing) {
        GLRecorder recorder = GLRecorder.active();
        var level = Minecraft.getInstance().level;
        if (recorder == null || level == null) return;
        if (this.world == null || this.world.world != level) this.world = new NGTWorld(level, this.ngto);
        recorder.push();
        recorder.scale(this.scale, this.scale, this.scale);
        recorder.translate(-this.ngto.xSize * 0.5F, 0.0F, -this.ngto.zSize * 0.5F);
        int pass = recorder.state().snapshot().blend() ? 1 : 0;
        NGTRenderer.renderTileEntities(this.world, 0.0F, pass);
        NGTRenderer.renderEntities(this.world, 0.0F, pass);
        NGTRenderer.renderNGTObject(this.world, this.ngto, true, 0, pass);
        recorder.pop();
    }

    @Override
    public void renderOnly(boolean smoothing, String... names) {
        if (names.length == 1 && names[0].equals(GROUP_NAME)) this.renderAll(smoothing);
    }

    @Override
    public void renderPart(boolean smoothing, String name) {
        if (name.equals(GROUP_NAME)) this.renderAll(smoothing);
    }

    @Override public int getDrawMode() { return 0; }
    @Override public List<GroupObject> getGroupObjects() { return this.parts; }
    @Override public Map<String, Material> getMaterials() { return this.materials; }
    @Override public FileType getType() { return FileType.NGTO; }

    public static void calcSizeBox(NGTObject ngto, float scale, float[] sizeBox) {
        float halfX = ngto.xSize * 0.5F * scale, halfZ = ngto.zSize * 0.5F * scale;
        sizeBox[0] = -halfX;
        sizeBox[1] = 0.0F;
        sizeBox[2] = -halfZ;
        sizeBox[3] = halfX;
        sizeBox[4] = ngto.ySize * scale;
        sizeBox[5] = halfZ;
    }

    @Override
    public float[] getSize() {
        float[] box = new float[6];
        calcSizeBox(this.ngto, this.scale, box);
        return box;
    }
}
