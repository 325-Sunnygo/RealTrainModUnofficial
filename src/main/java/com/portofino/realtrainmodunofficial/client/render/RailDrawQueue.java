package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** rail mesh (VBO) RenderType */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class RailDrawQueue {

    /** normal は回転が無ければ null */
    private record Draw(VertexBuffer vbo, Matrix4f modelView, Matrix3f normal) {
    }

    private static final Map<RenderType, List<Draw>> QUEUE = new LinkedHashMap<>();

    private RailDrawQueue() {
    }

    public static void enqueue(VertexBuffer vbo, RenderType renderType, PoseStack poseStack) {
        if (vbo == null || vbo.isInvalid()) {
            return;
        }
        PoseStack.Pose pose = poseStack.last();
        Matrix3f normal = isIdentity(pose.normal()) ? null : new Matrix3f(pose.normal());
        QUEUE.computeIfAbsent(renderType, t -> new ArrayList<>()).add(
            new Draw(vbo, new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.pose()), normal));
    }

    /** 影 mod は影用と本番用で別々に描くので、溜めずにその場で描く。 */
    static void drawForShaderPack(VertexBuffer vbo, RenderType type, PoseStack poseStack) {
        if (vbo == null || vbo.isInvalid()) {
            return;
        }
        type.setupRenderState();
        try {
            ShaderInstance shader = RenderSystem.getShader();
            if (shader != null) {
                vbo.bind();
                vbo.drawWithShader(SCRATCH.set(RenderSystem.getModelViewMatrix()).mul(poseStack.last().pose()),
                    RenderSystem.getProjectionMatrix(), shader);
                VertexBuffer.unbind();
            }
        } finally {
            type.clearRenderState();
        }
    }

    private static final Matrix4f SCRATCH = new Matrix4f();

    private static boolean isIdentity(Matrix3f m) {
        return m.m00() == 1.0F && m.m11() == 1.0F && m.m22() == 1.0F
            && m.m01() == 0.0F && m.m02() == 0.0F
            && m.m10() == 0.0F && m.m12() == 0.0F
            && m.m20() == 0.0F && m.m21() == 0.0F;
    }

    /** blockentity rendering rear rail */
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        // entityrendering front world
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) {
            // ON/OFF 1 frame 1 (check )
            int prevEpoch = com.portofino.realtrainmodunofficial.client.ShaderCompat.epoch();
            com.portofino.realtrainmodunofficial.client.ShaderCompat.refresh();
            if (com.portofino.realtrainmodunofficial.client.ShaderCompat.epoch() != prevEpoch) {
                RailScriptRenderers.clearRenderCaches();
                ObjectMeshCache.clear();
            }
            // フレーム開始時のリセット処理をここに一本化
            ObjectMeshCache.beginFrame();
            RailScriptRenderers.beginFrame();
            VehicleScriptRenderers.beginLevelRender();
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES
                && com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
            // 影 mod はエンティティ用のシェーダーを、エンティティの描画中だけ選ぶ。
            VehicleScriptRenderers.flushDeferredTranslucent();
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            // Forge 1.7.10 entity pass 1 follows translucent te…
            VehicleScriptRenderers.flushDeferredTranslucent();
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            return;
        }
        flush();

    }

    /** 材質ごとに状態設定は 1 回。2 本目からは行列と光源だけを差し替える (地形のセクション描画と同じ)。 */
    private static void flush() {
        if (QUEUE.isEmpty()) {
            return;
        }
        net.minecraft.client.renderer.LightTexture lightTexture =
            net.minecraft.client.Minecraft.getInstance().gameRenderer.lightTexture();
        lightTexture.turnOnLightLayer();
        try {
            Vector3f[] lights = currentShaderLights();
            for (Map.Entry<RenderType, List<Draw>> entry : QUEUE.entrySet()) {
                RenderType type = entry.getKey();
                type.setupRenderState();
                try {
                    ShaderInstance shader = RenderSystem.getShader();
                    if (shader != null) {
                        drawAll(type, shader, entry.getValue(), lights);
                    }
                } finally {
                    type.clearRenderState();
                }
            }
        } catch (RuntimeException e) {
            RealTrainModUnofficial.LOGGER.warn("Rail merged draw failed", e);
        } finally {
            lightTexture.turnOffLightLayer();
            QUEUE.clear();
        }
    }

    private static void drawAll(RenderType type, ShaderInstance shader, List<Draw> draws, Vector3f[] lights) {
        boolean applied = false;
        boolean lightsRotated = false;
        try {
            for (Draw draw : draws) {
                if (draw.vbo().isInvalid()) {
                    continue;
                }
                if (!applied) {
                    shader.setDefaultUniforms(type.mode(), draw.modelView(), RenderSystem.getProjectionMatrix(),
                        net.minecraft.client.Minecraft.getInstance().getWindow());
                    shader.apply();
                    applied = true;
                } else if (shader.MODEL_VIEW_MATRIX != null) {
                    shader.MODEL_VIEW_MATRIX.set(draw.modelView());
                    shader.MODEL_VIEW_MATRIX.upload();
                }
                if (lights != null && (draw.normal() != null || lightsRotated)) {
                    uploadLights(shader, lights, draw.normal());
                    lightsRotated = draw.normal() != null;
                }
                draw.vbo().bind();
                draw.vbo().draw();
            }
        } finally {
            VertexBuffer.unbind();
            if (applied) {
                shader.clear();
            }
        }
    }

    /** 法線はモデル空間のままなので、光源の方を逆回転させる。 */
    private static void uploadLights(ShaderInstance shader, Vector3f[] lights, Matrix3f normal) {
        Matrix3f inverse = normal == null ? new Matrix3f() : new Matrix3f(normal).transpose();
        if (shader.LIGHT0_DIRECTION != null) {
            shader.LIGHT0_DIRECTION.set(inverse.transform(new Vector3f(lights[0])));
            shader.LIGHT0_DIRECTION.upload();
        }
        if (shader.LIGHT1_DIRECTION != null) {
            shader.LIGHT1_DIRECTION.set(inverse.transform(new Vector3f(lights[1])));
            shader.LIGHT1_DIRECTION.upload();
        }
    }

    // ---- light sourcedirection (rotation rail ) ----

    private static java.lang.reflect.Field shaderLightDirsField;
    private static boolean shaderLightDirsFailed;

    public static Vector3f[] currentShaderLights() {
        if (shaderLightDirsFailed) {
            return null;
        }
        try {
            if (shaderLightDirsField == null) {
                shaderLightDirsField = RenderSystem.class.getDeclaredField("shaderLightDirections");
                shaderLightDirsField.setAccessible(true);
            }
            Object dirs = shaderLightDirsField.get(null);
            if (dirs instanceof Vector3f[] array && array.length >= 2
                && array[0] != null && array[1] != null) {
                return new Vector3f[]{new Vector3f(array[0]), new Vector3f(array[1])};
            }
        } catch (Throwable t) {
            shaderLightDirsFailed = true;
        }
        return null;
    }
}
