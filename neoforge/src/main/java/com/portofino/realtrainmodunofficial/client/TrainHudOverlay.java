package com.portofino.realtrainmodunofficial.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.render.VehicleGuiScripts;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import jp.apple.appleextended.ats.AtsAeTickHandler;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import javax.script.ScriptEngine;

/** 運転台の表示 (本家 GuiIngameCustom) */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class TrainHudOverlay {
    private static final ResourceLocation CAB_TEXTURE = ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/cab.png");
    private static final int TEX_SIZE = 512;
    private static final int GREEN = 0x00FF00;
    private static final int WHITE = 0xFFFFFF;

    private TrainHudOverlay() {
    }

    @SubscribeEvent
    public static void onHotbar(RenderGuiLayerEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!VanillaGuiLayers.HOTBAR.equals(event.getName()) || mc.player == null || mc.options.hideGui) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        if (mc.options.getCameraType().isFirstPerson() && mc.player.getVehicle() instanceof EntityTrainBase train
                && !train.hasSeat(mc.player)) {
            renderTrain(g, mc.font, train);
        }
        if (mc.getDebugOverlay().showDebugScreen()) {
            g.drawString(mc.font, "Time : " + getWorldTime(), 2, g.guiHeight() - 20, WHITE);
            g.drawString(mc.font, "Time : " + getTime(), 2, g.guiHeight() - 10, WHITE);
        }
    }

    private static void renderTrain(GuiGraphics g, Font font, EntityTrainBase train) {
        VehicleDefinition def = VehicleRegistry.getById(train.getModelName());
        ResourceLocation custom = VehicleGuiScripts.resolveGuiTexture(def);
        ResourceLocation texture = custom != null ? custom : CAB_TEXTURE;
        ScriptEngine script = VehicleGuiScripts.get(def);
        if (script != null) {
            jp.ngt.ngtlib.io.ScriptUtil.doScriptIgnoreError(script, "renderGui", train,
                new VehicleGuiScripts.Gui(g, font, g.guiWidth(), g.guiHeight(), texture));
        } else if (def != null && def.isNotDisplayCab()) {
            renderText(g, font, train);
        } else {
            renderCab(g, font, train, texture);
        }
    }

    private static void renderText(GuiGraphics g, Font font, EntityTrainBase train) {
        int h = g.guiHeight();
        g.drawString(font, "Speed : " + getSpeed(train), 2, h - 50, WHITE);
        g.drawString(font, "Notch : " + train.getNotch(), 2, h - 40, WHITE);
        g.drawString(font, "Signal : " + train.getSignal(), 2, h - 30, WHITE);
        g.drawString(font, "Time : " + getWorldTime(), 2, h - 20, WHITE);
        g.drawString(font, "Time : " + getTime(), 2, h - 10, WHITE);
    }

    private static void renderCab(GuiGraphics g, Font font, EntityTrainBase train, ResourceLocation texture) {
        int k = g.guiWidth() / 2;
        int h = g.guiHeight();
        g.blit(texture, k - 208, h - 48, 0.0F, 0.0F, 416, 48, TEX_SIZE, TEX_SIZE);

        // 速度計
        float[] maxSpeed = train.getConfig().maxSpeed;
        drawNeedle(g, texture, k - 136, h - 29, 64, 270.0F * Math.abs(train.getSpeed()) / maxSpeed[maxSpeed.length - 1]);
        // 赤: 空気残量、黒: ブレーキ圧
        drawNeedle(g, texture, k - 176, h - 29, 32, 240.0F * train.brakeAirCount / EntityTrainBase.MAX_AIR_COUNT);
        drawNeedle(g, texture, k - 176, h - 29, 0, 240.0F * getBrake(train) / 432.0F);
        // レバー
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(k - 104, h + train.getNotch() * 3 - 21.0F, 0.0F);
        g.blit(texture, -4, 0, 0.0F, 80.0F, 8, 3, TEX_SIZE, TEX_SIZE);
        pose.popPose();
        // 時計
        int time = getWorldTime();
        drawNeedle(g, texture, k + 112, h - 16, 96, 360.0F * ((time / 1000 + 6) % 12) / 12.0F + 135.0F);
        drawNeedle(g, texture, k + 112, h - 16, 128, 360.0F * getMinute(time) / 60.0F + 135.0F);

        drawCentered(g, font, String.valueOf(getSpeed(train)), k - 136, h - 11);
        drawCentered(g, font, String.valueOf(getBrake(train)), k - 176, h - 11);
        g.drawString(font, String.valueOf(time), k + 130, h - 40, GREEN, false);
        g.drawString(font, getTime(), k + 130, h - 30, GREEN, false);
        if (AtsAeTickHandler.isEnabled(train)) {
            renderAts(g, font, train, k - 208, h - 66);
        }
    }

    /** AE の ATS: 制限速度 / パターン速度 */
    private static void renderAts(GuiGraphics g, Font font, EntityTrainBase train, int x, int y) {
        var map = train.getResourceState().getDataMap();
        int limit = map.contains("atsLimit") ? map.getInt("atsLimit") : -1;
        int pattern = map.contains("atsPattern") ? map.getInt("atsPattern") : -1;
        String[] texts = {"[ON]", limit >= 0 ? String.valueOf(limit) : "--", "/", pattern >= 0 ? "P" + pattern : "P--"};
        int[] colors = {0x40FF40, limit >= 0 ? 0x40FF40 : 0x808080, 0x808080, pattern >= 0 ? 0xFFA040 : 0x808080};
        int width = 4 * (texts.length - 1);
        for (String text : texts) {
            width += font.width(text);
        }
        g.fill(x - 2, y, x + width + 6, y + 12, 0x80000000);
        for (int i = 0, at = x + 2; i < texts.length; at += font.width(texts[i++]) + 4) {
            g.drawString(font, texts[i], at, y + 2, colors[i]);
        }
    }

    /** 窓の中央に置く */
    private static void drawCentered(GuiGraphics g, Font font, String text, int centerX, int y) {
        g.drawString(font, text, centerX - font.width(text) / 2, y, GREEN, false);
    }

    private static void drawNeedle(GuiGraphics g, ResourceLocation texture, int x, int y, int u, float rotation) {
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(rotation));
        g.blit(texture, -16, -16, u, 48.0F, 32, 32, TEX_SIZE, TEX_SIZE);
        pose.popPose();
    }

    private static int getSpeed(EntityTrainBase train) {
        return (int) (train.getSpeed() * 72.0F + 0.5F);
    }

    private static int getBrake(EntityTrainBase train) {
        return train.brakeCount * 3;
    }

    private static int getWorldTime() {
        return (int) (Minecraft.getInstance().level.getDayTime() % 24000L);
    }

    private static int getMinute(int time) {
        return (int) (time % 1000 * 0.06F);
    }

    private static String getTime() {
        int time = getWorldTime();
        return String.format("%d:%02d", (time / 1000 + 6) % 24, getMinute(time));
    }
}
