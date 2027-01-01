package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import com.portofino.realtrainmodunofficial.client.model.ModelMesh;
import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import com.portofino.realtrainmodunofficial.client.render.gpu.ScriptShader;
import jp.ngt.mccompat.forge.MinecraftForgeClient;
import jp.ngt.ngtlib.io.NGTText;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.LegacySelection;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.PartsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL20;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** パックのモデル 1 つ。本家の ModelObject と描き方 */
public final class PackModel {
    private static final int PASSES = 5;

    public final ModelSpec spec;
    public final ModelObject object;
    public final PartsRenderer renderer;
    public final ModelMesh mesh;
    /** currentMatId を見るスクリプトは材質ごとに動かす */
    private final boolean perMaterial;
    private final MaterialLayer[] layers = new MaterialLayer[PASSES];
    private final Map<Object, ScriptRecorder.Slot[]> recordings = new WeakHashMap<>();
    private final GLRecorder picking = new GLRecorder();
    private MaterialLayer once;
    /** spec のシェーダー。0 は未作成、負は失敗 */
    private int program;

    PackModel(ModelSpec spec, ModelObject object, ModelMesh mesh, boolean perMaterial) {
        this.spec = spec;
        this.object = object;
        this.renderer = object.renderer;
        this.mesh = mesh;
        this.perMaterial = perMaterial;
    }

    /** このパスで描く材質 (本家 renderWithTexture) */
    public MaterialLayer layer(int pass) {
        if (this.layers[pass] != null) return this.layers[pass];
        List<Integer> materials = new ArrayList<>();
        List<ResourceLocation> textures = new ArrayList<>();
        if (!this.object.useTexture) {
            // ブロックの形: 0 は透けない面, 1 は透ける面
            if (pass < 2) {
                materials.add(pass);
                textures.add(InventoryMenu.BLOCK_ATLAS);
            }
        } else {
            for (TextureSet set : this.object.textures) {
                var texture = set == null ? null : set.texture(pass);
                if (texture == null) continue;
                materials.add(set.material.id & 255);
                textures.add(PackTextures.find(texture, this.spec.pack()));
            }
        }
        return this.layers[pass] = MaterialLayer.of(materials.stream().mapToInt(Integer::intValue).toArray(),
            textures.toArray(ResourceLocation[]::new));
    }

    /** 最初の材質の画像 */
    public ResourceLocation texture() {
        MaterialLayer layer = this.layer(0);
        return layer.count() == 0 ? PackTextures.MISSING : layer.textures()[0];
    }

    /**
     * 1 パス描く
     * @param target 描く物。プレビューなら null
     * @param pass スクリプトに渡す番号
     * @param depth 重なる面の順番
     */
    public void draw(Object target, int pass, MaterialPass look, boolean cull, float partialTick, int depth, Brush brush) {
        MaterialLayer layer = this.layer(pass);
        if (layer.count() == 0) return;
        if (pass == 0) this.pick(target, partialTick, brush.pose);
        Object owner = target == null ? this : target;
        ScriptRecorder.Slot slot = this.recordings.computeIfAbsent(owner, key -> slots())[pass];
        ScriptRecorder.record(slot, owner, partialTick, ScriptRecorder.samples(target),
            out -> this.record(out, target, pass, look, cull, partialTick, layer));
        ScriptShader.Use previous = this.beginShader();
        try {
            for (int i = 0; i < slot.count(); i++) {
                ScriptReplay.replay(slot.get(i), new ScriptReplay.Target(this.mesh, this.object.model, look, depth, layer,
                    slot.from(i), slot.to(i, layer.count())), brush);
            }
        } finally {
            ScriptShader.activate(previous);
        }
    }

    /** モデルの設定のシェーダー (1.12.2)。前の物を返す */
    private ScriptShader.Use beginShader() {
        ScriptShader.Use previous = ScriptShader.current();
        if (this.spec.shaders() == null || this.program < 0) return previous;
        if (this.program == 0) {
            this.program = GLHelper.getShaderProgram(shader(this.spec.shaders()[0]), shader(this.spec.shaders()[1]));
            if (this.program < 0) return previous;
        }
        ScriptGl.glUseProgram(this.program);
        ScriptGl.glUniform1i(GL20.glGetUniformLocation(this.program, "texture"), 0);
        ScriptGl.glUniform1i(GL20.glGetUniformLocation(this.program, "time"), (int) (System.currentTimeMillis() % (24000 * 50)));
        return previous;
    }

    void close() {
        if (this.program > 0) ScriptGl.glDeleteProgram(this.program);
    }

    private static String shader(String path) { return NGTText.getText(new jp.ngt.mccompat.ResourceLocation(path), true); }

    /** 材質を回さない物 (架線・レール)。最初の画像を貼って 1 回だけ動かす */
    public void recordOnce(GLRecorder recorder, MaterialPass look, boolean cull, Runnable body) {
        String pack = PackTextures.enter(this.spec.pack());
        look.begin(recorder.state(), cull, this.spec.smoothing());
        GLRecorder.activate(recorder);
        try {
            this.renderer.currentMatId = 0;
            recorder.bindTexture(this.texture());
            body.run();
        } finally {
            GLRecorder.deactivate();
            PackTextures.enter(pack);
        }
    }

    public void replayOnce(GLRecorder recorder, MaterialPass look, int depth, Brush brush) {
        if (this.once == null) this.once = MaterialLayer.of(new int[]{0}, new ResourceLocation[]{this.texture()});
        ScriptReplay.replay(recorder, new ScriptReplay.Target(this.mesh, this.object.model, look, depth, this.once, 0, 1), brush);
    }

    /**
     * 本家 ModelObject.render の pass 0 と 1
     * @param late 透過と発光を半透明の地形より後に回す
     */
    public void drawObject(Object target, boolean cull, float partialTick, Brush brush, boolean late) {
        this.draw(target, 0, MaterialPass.SOLID, cull, partialTick, 0, brush);
        if (!this.object.alphaBlend && !this.object.light) return;
        if (late) {
            int light = brush.light, overlay = brush.overlay;
            LatePass.submit(brush.pose, brush.buffer, (pose, buffer) -> this.drawSecond(target, cull, partialTick, new Brush(pose, buffer, light, overlay)));
        } else {
            this.drawSecond(target, cull, partialTick, brush);
        }
    }

    private void drawSecond(Object target, boolean cull, float partialTick, Brush brush) {
        if (this.object.alphaBlend) this.draw(target, 1, MaterialPass.TRANSPARENT, cull, partialTick, 0, brush);
        if (this.object.light) this.draw(target, 2, MaterialPass.GLOW, cull, partialTick, 1, brush);
    }

    /** 入力が変わった時 */
    public void invalidate(Object target) {
        ScriptRecorder.Slot[] slots = this.recordings.get(target);
        if (slots != null) for (ScriptRecorder.Slot slot : slots) slot.invalidate();
    }

    private static ScriptRecorder.Slot[] slots() {
        ScriptRecorder.Slot[] slots = new ScriptRecorder.Slot[PASSES];
        for (int i = 0; i < PASSES; i++) slots[i] = new ScriptRecorder.Slot();
        return slots;
    }

    /** 本家は材質ごとに動かす。結果が同じなら 1 回で済ませる */
    private void record(ScriptRecorder.Slot slot, Object target, int pass, MaterialPass look, boolean cull,
                        float partialTick, MaterialLayer layer) {
        String pack = PackTextures.enter(this.spec.pack());
        GLRecorder previous = null;
        MinecraftForgeClient.setRenderPass(Math.min(pass, 1));
        try {
            for (int i = 0; i < layer.count(); i++) {
                GLRecorder recorder = slot.next(i);
                if (previous == null) {
                    look.begin(recorder.state(), cull, this.spec.smoothing());
                    // ブロックの形は陰を色で持つので、光を当てない (本家 NGTOModel)
                    if (!this.object.useTexture) recorder.state().enable(jp.ngt.ngtlib.renderer.LegacyRenderState.LIGHTING, false);
                    recorder.started();
                } else {
                    recorder.follow(previous);
                }
                GLRecorder.activate(recorder);
                try {
                    this.renderer.currentMatId = layer.materials()[i];
                    this.renderer.render(target, pass, partialTick);
                } finally {
                    GLRecorder.deactivate();
                }
                // 状態を残さないなら、残りの材質も同じ
                if (!this.perMaterial && !recorder.leaks()) break;
                previous = recorder;
            }
        } finally {
            this.renderer.currentMatId = 0;
            MinecraftForgeClient.setRenderPass(-1);
            PackTextures.enter(pack);
        }
    }

    /** 視線の先の部品を選ぶ (本家は通常パスの中) */
    private void pick(Object target, float partialTick, PoseStack pose) {
        if (target == null || !this.renderer.hasActionParts() || ShaderCompat.shadowPass() || MirrorRenderer.rendering()) return;
        Scene.live();
        var window = Minecraft.getInstance().getWindow();
        Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
        Matrix4f projection = RenderSystem.getProjectionMatrix();
        this.picking.clear();
        GLRecorder.activate(this.picking);
        try (var selection = LegacySelection.context(modelView, projection, this.object.model, window.getWidth(), window.getHeight())) {
            this.renderer.currentMatId = 0;
            this.renderer.pick(target, partialTick, this.aimed(new Matrix4f(projection).mul(modelView)));
        } finally {
            GLRecorder.deactivate();
        }
    }

    /** 画面の中央に重なりうるか */
    private boolean aimed(Matrix4f clip) {
        float[] box = this.object.model.sizeBox;
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        var corner = new Vector4f();
        for (int i = 0; i < 8; i++) {
            clip.transform(corner.set(box[(i & 1) * 3] + ((i & 1) * 4 - 2), box[1 + (i >> 1 & 1) * 3] + ((i >> 1 & 1) * 4 - 2),
                box[2 + (i >> 2) * 3] + ((i >> 2) * 4 - 2), 1));
            if (corner.w <= 0) return true;
            minX = Math.min(minX, corner.x / corner.w);
            maxX = Math.max(maxX, corner.x / corner.w);
            minY = Math.min(minY, corner.y / corner.w);
            maxY = Math.max(maxY, corner.y / corner.w);
        }
        return minX <= 0 && maxX >= 0 && minY <= 0 && maxY >= 0;
    }
}
