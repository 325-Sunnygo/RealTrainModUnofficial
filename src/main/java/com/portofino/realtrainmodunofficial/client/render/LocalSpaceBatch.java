package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix3f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

/** 1.7.10 same vertex model position angle GPU */
public final class LocalSpaceBatch {

    /** for false to CPU convert buffer */
    public static final boolean ENABLED = true;

    /** 1 RenderType front */
    private static final ByteBufferBuilder BUFFER = new ByteBufferBuilder(1 << 20);
    private static final MultiBufferSource.BufferSource SOURCE = MultiBufferSource.immediate(BUFFER);

    /** PoseStack rendering push/pop … */
    private static PoseStack identity = new PoseStack();

    /** push vehicle */
    private static void resetIdentity() {
        identity = new PoseStack();
    }

    /** to */
    private static boolean inside;

    private LocalSpaceBatch() {
    }

    /** #run pass */
    public interface Body {
        boolean run(PoseStack pose, MultiBufferSource buffer);
    }

    /** model */
    public static boolean run(PoseStack poseStack, MultiBufferSource fallback, Body body) {
        if (!ENABLED || inside || poseStack == null || com.portofino.realtrainmodunofficial.client.ShaderCompat.active()) {
            return body.run(poseStack, fallback);
        }

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        // ★ glPushMatrix + glMultMatrix GPU vertex convert
        modelView.pushMatrix();
        modelView.mul(poseStack.last().pose());
        RenderSystem.applyModelViewMatrix();

        Vector3f[] savedLights = pushLocalLights(poseStack);
        inside = true;
        try {
            return body.run(identity, SOURCE);
        } finally {
            inside = false;
            try {
                // ★ tessellator.draw() rendering
                SOURCE.endBatch();
            } catch (Throwable t) {
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "Local-space batch flush failed", t);
            }
            if (savedLights != null) {
                RenderSystem.setShaderLights(savedLights[0], savedLights[1]);
            }
            // ★glPopMatrix
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            if (!identity.clear()) {
                // rendering push vehicle
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "Local-space batch left the pose stack unbalanced");
                resetIdentity();
            }
        }
    }

    /** vehicle return value ( for) null */
    private static Vector3f[] pushLocalLights(PoseStack poseStack) {
        java.lang.reflect.Field field = lightDirsField();
        if (field == null) {
            return null;
        }
        try {
            if (!(field.get(null) instanceof Vector3f[] dirs)
                || dirs.length < 2 || dirs[0] == null || dirs[1] == null) {
                return null;
            }
            Vector3f orig0 = new Vector3f(dirs[0]);
            Vector3f orig1 = new Vector3f(dirs[1]);
            Matrix3f invRot = new Matrix3f(poseStack.last().normal()).transpose();
            RenderSystem.setShaderLights(
                invRot.transform(new Vector3f(orig0)),
                invRot.transform(new Vector3f(orig1)));
            return new Vector3f[]{orig0, orig1};
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** RenderSystem.shaderLightDirections */
    private static java.lang.reflect.Field shaderLightDirsField;
    private static boolean shaderLightDirsFailed;

    private static java.lang.reflect.Field lightDirsField() {
        if (shaderLightDirsField != null || shaderLightDirsFailed) {
            return shaderLightDirsField;
        }
        try {
            java.lang.reflect.Field f = RenderSystem.class.getDeclaredField("shaderLightDirections");
            f.setAccessible(true);
            shaderLightDirsField = f;
        } catch (Throwable t) {
            shaderLightDirsFailed = true;
        }
        return shaderLightDirsField;
    }
}
