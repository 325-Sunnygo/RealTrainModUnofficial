package com.portofino.realtrainmodunofficial.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.client.render.*;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.npc.NpcDefinition;
import com.portofino.realtrainmodunofficial.rail.RailDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.util.HashSet;
import java.util.Set;

/** 選択画面の 3D プレビュー */
final class ModelPreview {
    private static final int LIGHT = LightTexture.FULL_BRIGHT;
    private static final int OVERLAY = OverlayTexture.NO_OVERLAY;
    /** 通り過ぎただけの項目は読まない */
    private static final long LOAD_DELAY_MS = 80L;
    /** 本家と同じ光源 */
    private static final Vector3f LIGHT_0 = new Vector3f(0.2F, 1.0F, -0.7F).normalize();
    private static final Vector3f LIGHT_1 = new Vector3f(-0.2F, 1.0F, 0.7F).normalize();

    private final Set<Object> loaded = new HashSet<>();
    private final Set<Object> failed = new HashSet<>();
    private Object hovered;
    private long hoveredSince;

    /** definition: カーソルの乗った物 */
    void render(GuiGraphics graphics, Object definition) {
        if (definition != this.hovered) {
            this.hovered = definition;
            this.hoveredSince = System.currentTimeMillis();
        }
        if (definition == null || this.failed.contains(definition)
                || !this.loaded.contains(definition) && System.currentTimeMillis() - this.hoveredSince < LOAD_DELAY_MS) {
            return;
        }
        this.loaded.add(definition);

        graphics.flush();
        RenderSystem.backupProjectionMatrix();
        // 視野角 80 度 (本家)
        RenderSystem.setProjectionMatrix(new Matrix4f().setPerspective((float) Math.toRadians(80.0D), 1.0F, 5.0F, 1000.0F),
            VertexSorting.DISTANCE_TO_ORIGIN);
        var modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.setShaderLights(LIGHT_0, LIGHT_1);
        MultiBufferSource.BufferSource buffer = graphics.bufferSource();
        try {
            draw(definition, new PoseStack(), buffer);
        } catch (RuntimeException e) {
            this.failed.add(definition);
            RealTrainModUnofficial.LOGGER.warn("Model preview failed", e);
        } finally {
            buffer.endBatch();
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        }
    }

    /** 置き方と描くパスは本家の renderModelInGui */
    private static void draw(Object definition, PoseStack pose, MultiBufferSource buffer) {
        Brush brush = new Brush(pose, buffer, LIGHT, OVERLAY);
        switch (definition) {
            case VehicleDefinition vehicle -> vehicle(vehicle, pose, buffer);
            case RailDefinition rail -> {
                small(pose);
                whole(PackModels.of(rail, rail.getModel(), rail::getModelSet, PackModels.Kind.RAIL), false, brush);
            }
            case InstalledObjectDefinition object -> installed(object, brush);
            case CargoDefinition cargo -> {
                machine(pose);
                whole(PackModels.of(cargo, cargo.getModel(), cargo::getModelSet, PackModels.Kind.OBJECT), cargo.getModel().smoothing(), brush);
            }
            case NpcDefinition npc -> {
                // 専用モデルのある NPC だけ
                PackModel model = npc.hasModel() ? PackModels.of(npc, npc.getModel(), npc::getModelSet, PackModels.Kind.OBJECT) : null;
                if (model != null) {
                    machine(pose);
                    model.draw(null, 0, MaterialPass.SOLID, npc.getModel().culling(), 0.0F, 0, brush);
                }
            }
            default -> {
            }
        }
    }

    private static void installed(InstalledObjectDefinition object, Brush brush) {
        PackModel model = object.getModel().exists() ? PackModels.of(object) : null;
        if (model == null) {
            return;
        }
        boolean cull = object.getModel().culling();
        switch (object.getCategory()) {
            case INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT, WIRE -> {
                small(brush.pose);
                whole(model, false, brush);
            }
            case SIGNAL -> {
                brush.pose.translate(3.0F, -2.0F, -10.0F);
                brush.pose.mulPose(Axis.YP.rotationDegrees(-50.0F));
                brush.pose.scale(5.0F, 5.0F, 5.0F);
                model.drawObject(null, cull, 0.0F, brush, false);
            }
            default -> {
                machine(brush.pose);
                model.draw(null, 0, MaterialPass.SOLID, cull, 0.0F, 0, brush);
            }
        }
    }

    /** 最初の画像で全部 */
    private static void whole(PackModel model, boolean smooth, Brush brush) {
        if (model == null) return;
        try (var state = jp.ngt.ngtlib.renderer.LegacyRenderState.use(MaterialPass.SOLID.state(true, smooth))) {
            MeshDraw.draw(model.mesh, null, model.texture(), 0, brush);
        }
    }

    private static void vehicle(VehicleDefinition vehicle, PoseStack pose, MultiBufferSource buffer) {
        pose.translate(11.0F, -1.0F, -12.0F);
        pose.mulPose(Axis.YP.rotationDegrees(-65.0F));
        pose.scale(1.2F, 1.2F, 1.2F);
        // 台車は前だけ
        StaticVehicleRenderer.render(vehicle, 1, 0.0F, pose, buffer, LIGHT, OVERLAY);
    }

    private static void machine(PoseStack pose) {
        pose.translate(3.0F, -1.0F, -10.0F);
        pose.mulPose(Axis.YP.rotationDegrees(-60.0F));
    }

    private static void small(PoseStack pose) {
        pose.translate(3.0F, -2.0F, -6.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(10.0F));
        pose.mulPose(Axis.YP.rotationDegrees(-50.0F));
        pose.scale(1.5F, 1.5F, 1.5F);
    }
}
