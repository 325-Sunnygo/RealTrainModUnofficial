package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/**
 * 本家の表示リスト (GLHelper.startCompile / callList) に相当する、GPU 上の固定メッシュ。
 *
 * <p>明るさは頂点に焼かない。本家が glMultiTexCoord で「現在の明るさ」を渡すのと同じく、
 * UV2 属性の配列を無効にして定数で渡す。車両が明暗の境を走っても再構築・再送信は起きない。
 */
public final class StaticMesh {

    /** ShaderInstance は VertexFormat の並び順で属性位置を束縛する。 */
    private static final int LIGHT_ATTRIBUTE =
        DefaultVertexFormat.NEW_ENTITY.getElements().indexOf(VertexFormatElement.UV2);

    private static final Matrix4f MODEL_VIEW = new Matrix4f();
    private static final Matrix3f INVERSE_ROTATION = new Matrix3f();

    /** 頂点を三角形の並びで書き出す。明るさ・オーバーレイ・色は書かなくてよい。 */
    public interface Source {
        void emit(Writer writer);

        /**
         * 影 mod 用。影 mod は四角形なら面の法線、三角形なら頂点の法線を使うので、平らな面は四角形で渡す。
         * @param quads true なら平らな面を四角形で、false なら残りを三角形で書く
         */
        default void emitForShaderPack(Writer writer, boolean quads) {
            if (!quads) {
                this.emit(writer);
            }
        }
    }

    public static final class Writer {
        private final VertexConsumer target;

        private final float[] litColor;

        private Writer(VertexConsumer target, float[] litColor) {
            this.target = target;
            this.litColor = litColor;
        }

        private static int lit(float base, float factor, float light) {
            return Math.min(255, Math.round(Math.round(255.0F * base) * factor * light));
        }

        public void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            int r = 255, g = 255, b = 255;
            if (this.litColor != null) {
                float factor = InteriorLighting.factor(x, y, z, nx, ny, nz);
                r = lit(this.litColor[0], factor, InteriorLighting.red());
                g = lit(this.litColor[1], factor, InteriorLighting.green());
                b = lit(this.litColor[2], factor, InteriorLighting.blue());
            }
            this.target.addVertex(x, y, z)
                .setColor(r, g, b, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0)
                .setNormal(nx, ny, nz);
        }
    }

    private VertexBuffer buffer;
    private boolean failed;
    /** 影 mod の頂点形式で作った物。0 = 四角形、1 = 三角形 */
    private VertexBuffer[] shaderPackBuffers;

    /** 室内灯の色を頂点色に焼いた物。灯具の配置ごとに 1 つ、虹色は色が変わった時だけ作り直す。 */
    private static final int MAX_LIT = 4;
    private java.util.ArrayDeque<Lit> litMeshes;
    /** この物自身が焼き込み用の時だけ非 null (材質の色) */
    private float[] litColor;

    private record Lit(float[] positions, boolean white, float red, float green, float blue, StaticMesh mesh) {
    }

    /** 今の室内灯で照らしたメッシュ。base は材質の色で、飽和の前に掛ける。 */
    public StaticMesh litByInterior(float baseRed, float baseGreen, float baseBlue) {
        float[] positions = InteriorLighting.positions();
        float red = InteriorLighting.red();
        float green = InteriorLighting.green();
        float blue = InteriorLighting.blue();
        boolean white = red == 1.0F && green == 1.0F && blue == 1.0F;
        if (this.litMeshes == null) {
            this.litMeshes = new java.util.ArrayDeque<>();
        }
        for (java.util.Iterator<Lit> it = this.litMeshes.iterator(); it.hasNext(); ) {
            Lit lit = it.next();
            if (lit.white != white || !java.util.Arrays.equals(lit.positions, positions)) {
                continue;
            }
            if (lit.red == red && lit.green == green && lit.blue == blue) {
                return lit.mesh;
            }
            lit.mesh.close();
            it.remove();
            break;
        }
        if (this.litMeshes.size() >= MAX_LIT) {
            this.litMeshes.removeFirst().mesh.close();
        }
        StaticMesh mesh = new StaticMesh();
        mesh.litColor = new float[]{baseRed, baseGreen, baseBlue};
        this.litMeshes.addLast(new Lit(positions.clone(), white, red, green, blue, mesh));
        return mesh;
    }

    /** 影 mod 使用中は世界の描画だけ。UV のずらしは頂点に焼く必要があるので対象外。 */
    public static boolean usable() {
        if (!com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
            return true;
        }
        var state = jp.ngt.ngtlib.renderer.LegacyRenderState.playback();
        return com.portofino.realtrainmodunofficial.client.ShaderCompat.renderingLevel()
            && (state == null || state.textureU() == 0 && state.textureV() == 0);
    }

    /** @return 描けたら true。false なら呼び出し側が頂点を直接流す。 */
    public boolean draw(Source source, RenderType type, PoseStack pose, int packedLight,
                        float red, float green, float blue, float alpha) {
        if (com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
            return this.drawForShaderPack(source, type, pose, packedLight, red, green, blue, alpha);
        }
        if (!this.prepare(source)) {
            return false;
        }
        Matrix4f local = pose.last().pose();
        if (openType != type || openInterior != InteriorLightUniforms.current()) {
            closeRun();
            if (!openRun(type)) {
                return false;
            }
        }
        try {
            return this.drawInRun(type, pose, local, packedLight, red, green, blue, alpha);
        } finally {
            if (scopes == 0) {
                closeRun();
            }
        }
    }

    private boolean drawInRun(RenderType type, PoseStack pose, Matrix4f local, int packedLight,
                              float red, float green, float blue, float alpha) {
        boolean moved = (local.properties() & Matrix4fc.PROPERTY_TRANSLATION) == 0;
        if (moved && openLights == null) {
            closeRun();
            return false;
        }
        ShaderInstance shader = openShader;
        MODEL_VIEW.set(RenderSystem.getModelViewMatrix()).mul(local);
        if (!openApplied) {
            shader.setDefaultUniforms(type.mode(), MODEL_VIEW, RenderSystem.getProjectionMatrix(),
                net.minecraft.client.Minecraft.getInstance().getWindow());
            shader.apply();
            openApplied = true;
        } else if (shader.MODEL_VIEW_MATRIX != null) {
            shader.MODEL_VIEW_MATRIX.set(MODEL_VIEW);
            shader.MODEL_VIEW_MATRIX.upload();
        }
        // 法線はモデル空間のまま GPU に渡すので、光源の方をモデル空間へ回す。
        if (moved || openLightsMoved) {
            INVERSE_ROTATION.set(pose.last().normal()).transpose();
            uploadLight(shader.LIGHT0_DIRECTION, 0);
            uploadLight(shader.LIGHT1_DIRECTION, 1);
            openLightsMoved = moved;
        }
        if (red == 1.0F && green == 1.0F && blue == 1.0F && alpha == 1.0F) {
            float[] base = RenderSystem.getShaderColor();
            red = base[0];
            green = base[1];
            blue = base[2];
            alpha = base[3];
        }
        if (shader.COLOR_MODULATOR != null
                && (red != openColor[0] || green != openColor[1] || blue != openColor[2] || alpha != openColor[3])) {
            shader.COLOR_MODULATOR.set(red, green, blue, alpha);
            shader.COLOR_MODULATOR.upload();
            openColor[0] = red;
            openColor[1] = green;
            openColor[2] = blue;
            openColor[3] = alpha;
        }
        this.buffer.bind();
        GL30.glVertexAttribI2i(LIGHT_ATTRIBUTE, packedLight & 0xFFFF, packedLight >>> 16 & 0xFFFF);
        this.buffer.draw();
        return true;
    }

    // ---- 同じ材質が続く間は、シェーダーとテクスチャの設定をやり直さない。描く順番は変えない。

    private static final Vector3f LIGHT = new Vector3f();
    private static final float[] openColor = new float[4];
    private static int scopes;
    private static RenderType openType;
    private static ShaderInstance openShader;
    private static Vector3f[] openLights;
    private static float[] openInterior;
    private static boolean openApplied;
    private static boolean openLightsMoved;

    /** この間は、続けて描く同じ材質の設定を使い回す。StaticMesh 以外で描く前には {@link #closeRun} を呼ぶこと。 */
    static void beginScope() {
        scopes++;
    }

    static void endScope() {
        closeRun();
        scopes--;
    }

    private static boolean openRun(RenderType type) {
        type.setupRenderState();
        ShaderInstance shader = RenderSystem.getShader();
        if (shader == null) {
            type.clearRenderState();
            return false;
        }
        openType = type;
        openShader = shader;
        openLights = RailDrawQueue.currentShaderLights();
        openInterior = InteriorLightUniforms.current();
        openApplied = false;
        openLightsMoved = false;
        float[] color = RenderSystem.getShaderColor();
        System.arraycopy(color, 0, openColor, 0, 4);
        return true;
    }

    /** 使い回していた設定を元へ戻す */
    public static void closeRun() {
        if (openType == null) {
            return;
        }
        RenderType type = openType;
        openType = null;
        VertexBuffer.unbind();
        if (openApplied) {
            openShader.clear();
        }
        openShader = null;
        type.clearRenderState();
    }

    private static void uploadLight(com.mojang.blaze3d.shaders.Uniform uniform, int index) {
        if (uniform != null) {
            uniform.set(INVERSE_ROTATION.transform(LIGHT.set(openLights[index])));
            uniform.upload();
        }
    }

    /** 影 mod は光源を自分で計算し、法線行列も渡した行列から作る。 */
    private boolean drawForShaderPack(Source source, RenderType type, PoseStack pose, int packedLight,
                                      float red, float green, float blue, float alpha) {
        if (this.shaderPackBuffers == null) {
            if (this.failed) {
                return false;
            }
            this.shaderPackBuffers = new VertexBuffer[]{
                this.upload(w -> source.emitForShaderPack(w, true), VertexFormat.Mode.QUADS),
                this.upload(w -> source.emitForShaderPack(w, false), VertexFormat.Mode.TRIANGLES)};
        }
        if (this.failed) {
            return false;
        }
        boolean tinted = red != 1.0F || green != 1.0F || blue != 1.0F || alpha != 1.0F;
        float[] savedColor = tinted ? RenderSystem.getShaderColor().clone() : null;
        if (tinted) {
            RenderSystem.setShaderColor(red, green, blue, alpha);
        }
        type.setupRenderState();
        try {
            ShaderInstance shader = RenderSystem.getShader();
            if (shader == null) {
                return false;
            }
            MODEL_VIEW.set(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
            for (VertexBuffer part : this.shaderPackBuffers) {
                if (part != null && !part.isInvalid()) {
                    part.bind();
                    GL30.glVertexAttribI2i(LIGHT_ATTRIBUTE, packedLight & 0xFFFF, packedLight >>> 16 & 0xFFFF);
                    part.drawWithShader(MODEL_VIEW, RenderSystem.getProjectionMatrix(), shader);
                }
            }
            VertexBuffer.unbind();
            return true;
        } finally {
            type.clearRenderState();
            if (savedColor != null) {
                RenderSystem.setShaderColor(savedColor[0], savedColor[1], savedColor[2], savedColor[3]);
            }
        }
    }

    private boolean prepare(Source source) {
        if (this.buffer != null && !this.buffer.isInvalid()) {
            return true;
        }
        if (this.failed) {
            closeRun();
            return false;
        }
        this.buffer = this.upload(source, VertexFormat.Mode.TRIANGLES);
        this.failed |= this.buffer == null;
        if (this.failed) {
            closeRun();
        }
        return !this.failed;
    }

    /** @return 頂点が無ければ null */
    private VertexBuffer upload(Source source, VertexFormat.Mode mode) {
        // Tesselator の共有バッファは描画途中の BufferBuilder と競合し得るので専用に確保する。
        try (ByteBufferBuilder memory = new ByteBufferBuilder(1 << 16)) {
            BufferBuilder builder = new BufferBuilder(memory,
                mode, DefaultVertexFormat.NEW_ENTITY);
            source.emit(new Writer(builder, this.litColor));
            MeshData mesh = builder.build();
            if (mesh == null) {
                return null;
            }
            VertexBuffer created = new VertexBuffer(VertexBuffer.Usage.STATIC);
            created.bind();
            created.upload(mesh);
            // この無効化は VAO ごとに記録される。
            GL20.glDisableVertexAttribArray(LIGHT_ATTRIBUTE);
            VertexBuffer.unbind();
            return created;
        } catch (RuntimeException e) {
            this.failed = true;
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                "Static mesh upload failed; falling back to direct vertices", e);
            return null;
        }
    }

    /** GPU 資源だけを捨てる。次の draw で作り直される。 */
    public void close() {
        if (this.buffer != null && !this.buffer.isInvalid()) {
            this.buffer.close();
        }
        this.buffer = null;
        if (this.shaderPackBuffers != null) {
            for (VertexBuffer part : this.shaderPackBuffers) {
                if (part != null && !part.isInvalid()) {
                    part.close();
                }
            }
            this.shaderPackBuffers = null;
        }
        if (this.litMeshes != null) {
            this.litMeshes.forEach(lit -> lit.mesh.close());
            this.litMeshes = null;
        }
        this.failed = false;
    }
}
