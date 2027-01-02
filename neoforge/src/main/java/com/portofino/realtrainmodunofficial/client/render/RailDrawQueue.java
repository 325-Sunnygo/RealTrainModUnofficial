package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.renderer.MuzzleFlashRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

/** ワールド描画の区切り */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class RailDrawQueue {
    private RailDrawQueue() {}

    @SubscribeEvent
    public static void beforeFrame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
        // Iris の影は地形より先
        int epoch = ShaderCompat.epoch();
        ShaderCompat.refresh();
        if (ShaderCompat.epoch() != epoch) {
            RailwayRenderer.reset();
            RailScriptRenderers.clearRenderCaches();
        }
        VehicleVisibility.beginFrame();
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (ShaderCompat.shadowPass()) return;
        var stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) {
            // カメラの向き。この後 Minecraft が同じ行列を使う
            RailwayRenderer.begin(new org.joml.Matrix4f().rotation(event.getCamera().rotation().conjugate(new org.joml.Quaternionf())),
                event.getProjectionMatrix());
            Sight.begin(event.getCamera().getPosition());
            RailScriptRenderers.beginFrame();
            LatePass.begin();
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            VehicleVisibility.schedule();
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            Placed.drawRest();
            RailwayRenderer.finish();
        } else if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            var buffer = net.minecraft.client.Minecraft.getInstance().renderBuffers().bufferSource();
            MuzzleFlashRenderer.submit(buffer, event.getCamera());
            RailwayRenderer.beginLatePass();
            try {
                LatePass.flush(buffer);
            } finally {
                RailwayRenderer.finish();
                Sight.end();
            }
        }
    }

    private static java.lang.reflect.Field lightDirs;
    private static boolean unavailable;

    public static Vector3f[] currentShaderLights() {
        if (unavailable) return null;
        try {
            if (lightDirs == null) {
                lightDirs = RenderSystem.class.getDeclaredField("shaderLightDirections");
                lightDirs.setAccessible(true);
            }
            if (lightDirs.get(null) instanceof Vector3f[] dirs && dirs.length >= 2
                    && dirs[0] != null && dirs[1] != null) {
                return new Vector3f[]{new Vector3f(dirs[0]), new Vector3f(dirs[1])};
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            unavailable = true;
        }
        return null;
    }
}
