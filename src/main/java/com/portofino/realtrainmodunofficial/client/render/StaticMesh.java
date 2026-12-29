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
    }

    public static final class Writer {
        private final VertexConsumer target;

        private Writer(VertexConsumer target) {
            this.target = target;
        }

        public void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
            this.target.addVertex(x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0)
                .setNormal(nx, ny, nz);
        }
    }

    private VertexBuffer buffer;
    private boolean failed;

    /** @return 描けたら true。false なら呼び出し側が頂点を直接流す。 */
    public boolean draw(Source source, RenderType type, PoseStack pose, int packedLight,
                        float red, float green, float blue, float alpha) {
        if (!this.prepare(source)) {
            return false;
        }
        Matrix4f local = pose.last().pose();
        int properties = local.properties();
        boolean identity = (properties & Matrix4fc.PROPERTY_IDENTITY) != 0;
        boolean rotated = !identity && (properties & Matrix4fc.PROPERTY_TRANSLATION) == 0;

        // 法線はモデル空間のまま GPU に渡すので、光源の方をモデル空間へ回す。
        Vector3f[] savedLights = null;
        if (rotated) {
            savedLights = RailDrawQueue.currentShaderLights();
            if (savedLights == null) {
                return false;
            }
            INVERSE_ROTATION.set(pose.last().normal()).transpose();
            RenderSystem.setShaderLights(
                INVERSE_ROTATION.transform(new Vector3f(savedLights[0])),
                INVERSE_ROTATION.transform(new Vector3f(savedLights[1])));
        }
        boolean tinted = red != 1.0F || green != 1.0F || blue != 1.0F || alpha != 1.0F;
        float[] savedColor = tinted ? RenderSystem.getShaderColor().clone() : null;
        try {
            if (tinted) {
                RenderSystem.setShaderColor(red, green, blue, alpha);
            }
            type.setupRenderState();
            try {
                ShaderInstance shader = RenderSystem.getShader();
                if (shader == null) {
                    return false;
                }
                Matrix4f modelView = identity
                    ? RenderSystem.getModelViewMatrix()
                    : MODEL_VIEW.set(RenderSystem.getModelViewMatrix()).mul(local);
                this.buffer.bind();
                GL30.glVertexAttribI2i(LIGHT_ATTRIBUTE, packedLight & 0xFFFF, packedLight >>> 16 & 0xFFFF);
                this.buffer.drawWithShader(modelView, RenderSystem.getProjectionMatrix(), shader);
                VertexBuffer.unbind();
                return true;
            } finally {
                type.clearRenderState();
            }
        } finally {
            if (savedColor != null) {
                RenderSystem.setShaderColor(savedColor[0], savedColor[1], savedColor[2], savedColor[3]);
            }
            if (savedLights != null) {
                RenderSystem.setShaderLights(savedLights[0], savedLights[1]);
            }
        }
    }

    private boolean prepare(Source source) {
        if (this.buffer != null && !this.buffer.isInvalid()) {
            return true;
        }
        if (this.failed) {
            return false;
        }
        // Tesselator の共有バッファは描画途中の BufferBuilder と競合し得るので専用に確保する。
        try (ByteBufferBuilder memory = new ByteBufferBuilder(1 << 16)) {
            BufferBuilder builder = new BufferBuilder(memory,
                VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.NEW_ENTITY);
            source.emit(new Writer(builder));
            MeshData mesh = builder.build();
            if (mesh == null) {
                this.failed = true;
                return false;
            }
            VertexBuffer created = new VertexBuffer(VertexBuffer.Usage.STATIC);
            created.bind();
            created.upload(mesh);
            // この無効化は VAO ごとに記録される。
            GL20.glDisableVertexAttribArray(LIGHT_ATTRIBUTE);
            VertexBuffer.unbind();
            this.buffer = created;
            return true;
        } catch (RuntimeException e) {
            this.failed = true;
            com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                "Static mesh upload failed; falling back to direct vertices", e);
            return false;
        }
    }

    /** GPU 資源だけを捨てる。次の draw で作り直される。 */
    public void close() {
        if (this.buffer != null && !this.buffer.isInvalid()) {
            this.buffer.close();
        }
        this.buffer = null;
        this.failed = false;
    }
}
