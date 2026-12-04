package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader.MqoModel;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.Map;

public class BogieRenderer {
    static final double BOGIE_VISUAL_LIFT = 0.24D;
    private static final double RTM_BOGIE_RENDER_LIFT = 1.1875D;
    private static final double WORLD_BOGIE_RENDER_LIFT = 0.02D;
    private static final String DEFAULT_CLASS_BOGIE_MODEL = "ModelBogie_ft1.obj";

    public static void renderStandaloneBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                             VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                             float yaw, float pitch, float partialTicks) {
        renderStandaloneBogie(poseStack, bogieDef, parentDef, buffer, packedLight, yaw, pitch, partialTicks, 0.0D, 0.0D, 0.0D);
    }

    public static void renderWorldBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                        VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                        float yaw, float pitch, float partialTicks) {
        renderWorldBogie(poseStack, bogieDef, parentDef, buffer, packedLight, yaw, pitch, partialTicks, 0.0D, 0.0D, 0.0D);
    }

    public static double getStandaloneRenderLift(VehicleDefinition parentDef) {
        if (parentDef == null) {
            return 0.0D;
        }
        // ★ original bogie modelset ModelConf…
        return RTM_BOGIE_RENDER_LIFT + BOGIE_VISUAL_LIFT;
    }

    public static void renderStandaloneBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                             VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                             float yaw, float pitch, float partialTicks,
                                             double visualOffsetX, double visualOffsetY, double visualOffsetZ) {
        renderBogieModel(
            poseStack,
            bogieDef,
            parentDef,
            buffer,
            packedLight,
            yaw,
            pitch,
            partialTicks,
            visualOffsetX,
            visualOffsetY + getStandaloneRenderLift(parentDef),
            visualOffsetZ
        );
    }

    public static void renderWorldBogie(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                        VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                        float yaw, float pitch, float partialTicks,
                                        double visualOffsetX, double visualOffsetY, double visualOffsetZ) {
        renderBogieModel(
            poseStack,
            bogieDef,
            parentDef,
            buffer,
            packedLight,
            yaw,
            pitch,
            partialTicks,
            visualOffsetX,
            visualOffsetY + WORLD_BOGIE_RENDER_LIFT,
            visualOffsetZ
        );
    }

    private static void renderBogieModel(PoseStack poseStack, VehicleDefinition.BogieDefinition bogieDef,
                                         VehicleDefinition parentDef, MultiBufferSource buffer, int packedLight,
                                         float yaw, float pitch, float partialTicks,
                                         double visualOffsetX, double visualOffsetY, double visualOffsetZ) {
        MqoModel bogieModel = loadBogieModel(bogieDef, parentDef);
        if (bogieModel == null || parentDef == null) {
            return;
        }

        poseStack.pushPose();
        try {
            float renderYaw = Mth.rotLerp(partialTicks, yaw, yaw);
            poseStack.translate(
                visualOffsetX,
                visualOffsetY,
                visualOffsetZ
            );
            poseStack.mulPose(Axis.YP.rotationDegrees(renderYaw));
            if (Math.abs(pitch) > 0.001F) {
                poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
            }
            // bogie original (up getStandaloneRenderLift …
            MqoModelLoader.renderModel(bogieModel, poseStack, buffer, packedLight);
        } finally {
            poseStack.popPose();
        }
    }

    static MqoModel loadBogieModel(VehicleDefinition.BogieDefinition bogieDef, VehicleDefinition parentDef) {
        if (bogieDef == null || bogieDef.modelFile() == null || bogieDef.modelFile().isBlank()) {
            return null;
        }

        String modelFile = bogieDef.modelFile();
        if (isDummyBogieModel(modelFile)) {
            return null;
        }
        Map<String, String> textureOverrides = bogieDef.textureOverrides();
        // Legacy behavior.
        if (modelFile.toLowerCase(Locale.ROOT).endsWith(".class")
                && !com.portofino.realtrainmodunofficial.client.model.ClassModelGeometry.isSupported(modelFile)) {
            modelFile = DEFAULT_CLASS_BOGIE_MODEL;
            if (textureOverrides == null || textureOverrides.isEmpty()) {
                textureOverrides = Map.of("default", "textures/train/bogie.png");
            }
        }

        // ★ original RenderBogie isDummy display …
        return MqoModelLoader.loadModelForVehiclePart(parentDef, modelFile, textureOverrides, bogieDef.scriptPath());
    }

    public static boolean isDummyBogieModel(String modelFile) {
        if (modelFile == null) {
            return true;
        }
        String normalized = modelFile.replace('\\', '/').trim().toLowerCase(Locale.ROOT);
        int slash = normalized.lastIndexOf('/');
        String leaf = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        int dot = leaf.lastIndexOf('.');
        String stem = dot > 0 ? leaf.substring(0, dot) : leaf;
        return stem.equals("air")
            || stem.equals("none")
            || stem.equals("null")
            || stem.equals("dummy")
            || stem.equals("empty")
            || stem.equals("transparent");
    }
}
