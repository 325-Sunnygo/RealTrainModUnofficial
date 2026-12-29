package com.portofino.realtrainmodunofficial.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.cargo.CargoDefinition;
import com.portofino.realtrainmodunofficial.item.CameraItem;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.item.ItemNVD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** 火砲・狙撃銃・暗視装置をのぞいている時の画面 (本家 ClientProxy.getViewMode と GuiIngameCustom)。 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class RtmViewMode {
    public static final int NONE = -1;
    public static final int ARTILLERY = 0;
    public static final int SR = 1;
    public static final int AMR = 2;
    public static final int NVD = 3;
    public static final int CAMERA = 4;

    private static final ResourceLocation SCOPE_TEXTURE =
        ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/scope.png");
    private static final ResourceLocation NVD_TEXTURE =
        ResourceLocation.fromNamespaceAndPath("rtm", "textures/gui/nvd.png");

    /** 画角の倍率。1 tick ごとに目標との差を半分ずつ詰める */
    private static float zoom = 1.0F;
    private static float zoomO = 1.0F;

    private RtmViewMode() {
    }

    public static int get() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.options.getCameraType().isFirstPerson()) {
            return NONE;
        }
        if (mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ItemNVD) {
            return NVD;
        }
        if (mc.player.getVehicle() instanceof EntityArtillery artillery) {
            CargoDefinition def = artillery.getDefinition();
            if (def != null && def.isFpvMode()) {
                return ARTILLERY;
            }
        }
        ItemStack held = mc.player.getMainHandItem();
        if (held.is(RealTrainModUnofficialItems.SNIPER_RIFLE_ITEM.get())) {
            return SR;
        } else if (held.is(RealTrainModUnofficialItems.AMR_ITEM.get())) {
            return AMR;
        }
        return held.getItem() instanceof CameraItem ? CAMERA : NONE;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().isPaused()) {
            return;
        }
        float target = switch (get()) {
            case ARTILLERY, AMR -> 0.1F;
            case SR -> 0.25F;
            default -> 1.0F;
        };
        zoomO = zoom;
        zoom += (target - zoom) * 0.5F;
        if (Math.abs(target - zoom) < 1.0E-3F) {
            zoom = target;
        }
    }

    @SubscribeEvent
    public static void onFov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov() && (zoom != 1.0F || zoomO != 1.0F)) {
            event.setFOV(event.getFOV() * Mth.lerp((float) event.getPartialTick(), zoomO, zoom));
        }
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.mouseHandler.isMouseGrabbed() && mc.isWindowActive()
                && mc.player.getVehicle() instanceof EntityArtillery artillery) {
            artillery.updateYawAndPitch(mc.player);
        }
    }

    @SubscribeEvent
    public static void onHand(RenderHandEvent event) {
        int mode = get();
        if (mode >= ARTILLERY && mode <= AMR) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void beforeGui(RenderGuiEvent.Pre event) {
        int mode = get();
        GuiGraphics g = event.getGuiGraphics();
        if (mode == NVD) {
            renderNVD(g, g.guiWidth(), g.guiHeight());
        } else if (mode == SR || mode == AMR) {
            renderScope(g, g.guiWidth(), g.guiHeight());
        }
    }

    @SubscribeEvent
    public static void afterGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()
                || !(mc.player.getVehicle() instanceof EntityArtillery artillery)) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        g.drawString(mc.font, "Yaw : " + artillery.getBarrelYaw(), 2, g.guiHeight() - 40, 0xFFFFFF);
        g.drawString(mc.font, "Pitch : " + -artillery.getBarrelPitch(), 2, g.guiHeight() - 30, 0xFFFFFF);
    }

    private static void renderScope(GuiGraphics g, int w, int h) {
        int x = (w - h) / 2;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(SCOPE_TEXTURE, x, 0, h, h, 0.0F, 0.0F, 256, 256, 256, 256);
        RenderSystem.disableBlend();
        g.fill(0, 0, x, h, 0xFF000000);
        g.fill(x + h, 0, w, h, 0xFF000000);
        g.flush();
    }

    private static void renderNVD(GuiGraphics g, int w, int h) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        // 画面全体に緑を加算
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var pose = g.pose().last();
        var color = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        color.addVertex(pose, 0, h, 0).setColor(0xFF309030);
        color.addVertex(pose, w, h, 0).setColor(0xFF309030);
        color.addVertex(pose, w, 0, 0).setColor(0xFF309030);
        color.addVertex(pose, 0, 0, 0).setColor(0xFF309030);
        BufferUploader.drawWithShader(color.buildOrThrow());

        // 枠
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, NVD_TEXTURE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        float v = (float) h / (float) w * 0.5F;
        var frame = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        frame.addVertex(pose, 0, h, 0).setUv(0.0F, 0.5F + v);
        frame.addVertex(pose, w, h, 0).setUv(1.0F, 0.5F + v);
        frame.addVertex(pose, w, 0, 0).setUv(1.0F, 0.5F - v);
        frame.addVertex(pose, 0, 0, 0).setUv(0.0F, 0.5F - v);
        BufferUploader.drawWithShader(frame.buildOrThrow());

        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
