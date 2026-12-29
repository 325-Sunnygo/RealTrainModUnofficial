package com.portofino.realtrainmodunofficial.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.client.render.MachineScriptRenderers;
import com.portofino.realtrainmodunofficial.client.render.StaticVehicleRenderer;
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

/**
 * 本家 GuiSelectModel.renderModel + 各 ModelSet の renderModelInGui。
 * カーソルが乗っている 1 つだけを、固定の視点で描く。
 */
final class ModelPreview {
    private static final int LIGHT = LightTexture.FULL_BRIGHT;
    private static final int OVERLAY = OverlayTexture.NO_OVERLAY;
    /** スクロールで通り過ぎただけの項目を読み込まないための待ち時間 */
    private static final long LOAD_DELAY_MS = 80L;
    /** 本家 RenderHelper.enableStandardItemLighting の光源 (視点座標) */
    private static final Vector3f LIGHT_0 = new Vector3f(0.2F, 1.0F, -0.7F).normalize();
    private static final Vector3f LIGHT_1 = new Vector3f(-0.2F, 1.0F, 0.7F).normalize();

    private final Set<Object> loaded = new HashSet<>();
    private final Set<Object> failed = new HashSet<>();
    private Object hovered;
    private long hoveredSince;

    /** @param definition カーソルが乗っている定義。無ければ null */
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
        // 視野角 80°、縦横比 1 を画面全体に広げる (本家 gluPerspective と同じ)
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

    private static void draw(Object definition, PoseStack pose, MultiBufferSource buffer) {
        switch (definition) {
            case VehicleDefinition vehicle -> vehicle(vehicle, pose, buffer);
            case RailDefinition rail -> {
                small(pose);
                adjust(pose, rail.getModelOffset(), rail.getModelScale());
                plain(MqoModelLoader.loadModelForRail(rail), pose, buffer);
            }
            case InstalledObjectDefinition object -> installed(object, pose, buffer);
            case CargoDefinition cargo -> {
                machine(pose);
                plain(MqoModelLoader.loadModelFromPack(cargo.getPackName(), cargo.getModelFile(),
                    cargo.getTextureOverrides(), null, jp.ngt.rtm.RTMConfig.smoothing), pose, buffer);
            }
            case NpcDefinition npc -> {
                // 本家と同じく、専用モデルを持つ NPC だけ
                if (npc.hasModel()) {
                    machine(pose);
                    MqoModelLoader.MqoModel model = MqoModelLoader.loadModelFromPack(npc.getPackName(),
                        npc.getModelFile(), npc.getTextureOverrides(), null, npc.isSmoothing());
                    MachineScriptRenderers.Scripted renderer = MachineScriptRenderers.get(npc);
                    if (model != null && (renderer == null || !renderer.renderForPreview(pose, buffer, LIGHT, OVERLAY, model))) {
                        plain(model, pose, buffer);
                    }
                }
            }
            default -> {
            }
        }
    }

    private static void installed(InstalledObjectDefinition object, PoseStack pose, MultiBufferSource buffer) {
        if (object.getModelFile() == null || object.getModelFile().isBlank()) {
            return;
        }
        MqoModelLoader.MqoModel model = MqoModelLoader.loadModelForObject(object);
        boolean scripted = false;
        switch (object.getCategory()) {
            case INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT, WIRE -> small(pose);
            case SIGNAL -> {
                pose.translate(3.0F, -2.0F, -10.0F);
                pose.mulPose(Axis.YP.rotationDegrees(-50.0F));
                pose.scale(5.0F, 5.0F, 5.0F);
                scripted = true;
            }
            default -> {
                machine(pose);
                scripted = true;
            }
        }
        adjust(pose, object.getModelOffset(), object.getModelScale());
        if (model == null) {
            return;
        }
        MachineScriptRenderers.Scripted renderer = scripted ? MachineScriptRenderers.get(object) : null;
        if (renderer == null || !renderer.renderForPreview(pose, buffer, LIGHT, OVERLAY, model)) {
            plain(model, pose, buffer);
        }
    }

    private static void vehicle(VehicleDefinition vehicle, PoseStack pose, MultiBufferSource buffer) {
        pose.translate(11.0F, -1.0F, -12.0F);
        pose.mulPose(Axis.YP.rotationDegrees(-65.0F));
        pose.scale(1.2F, 1.2F, 1.2F);
        // 本家 ModelSetTrainClient.renderPartsInGui: 台車は前だけ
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

    private static void adjust(PoseStack pose, Vec3 offset, float scale) {
        pose.translate(offset.x, offset.y, offset.z);
        pose.scale(scale, scale, scale);
    }

    private static void plain(MqoModelLoader.MqoModel model, PoseStack pose, MultiBufferSource buffer) {
        StaticVehicleRenderer.plain(model, pose, buffer, LIGHT, OVERLAY);
    }
}
