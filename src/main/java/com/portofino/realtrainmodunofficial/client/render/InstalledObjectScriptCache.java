package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import jp.ngt.ngtlib.renderer.GLRecorder;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** script object ( / etc. renderClass MqoMode… */
public final class InstalledObjectScriptCache {

    private static final Map<InstalledObjectBlockEntity, Cache> CACHES =
            Collections.synchronizedMap(new WeakHashMap<>());

    /** Cmd reuse every frame */
    private static final ThreadLocal<GLRecorder> SCRATCH = ThreadLocal.withInitial(GLRecorder::new);

    private static final class Cache {
        /** script (baked ) object */
        boolean noCache;
    
        /** script (= every frame ) */
        boolean timeDependent;
    }

    private InstalledObjectScriptCache() {
    }

    public static void render(InstalledObjectBlockEntity be, MqoModelLoader.MqoModel model,
                              PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Cache c = CACHES.computeIfAbsent(be, k -> new Cache());
        // script GLRecorder (baked ) object …
        if (c.noCache) {
            MqoModelLoader.renderModelPreferScript(model, poseStack, buffer, packedLight, be);
            return;
        }
        // ★script execute count RTMU (script )
        GLRecorder rec = SCRATCH.get();
        rec.clear();
        // ★script every frame ( rotation color …
        jp.ngt.rtm.render.PartsRenderer.clearTimeAccessed();
        GLRecorder.activate(rec);
        try {
            MqoModelLoader.renderModelPreferScript(model, poseStack, buffer, packedLight, be);
        } finally {
            GLRecorder.deactivate();
        }
        boolean timeDependent = jp.ngt.rtm.render.PartsRenderer.wasTimeAccessed();
        if (timeDependent) {
            // time every frame
            c.timeDependent = true;
        }
        if (c.timeDependent) {
            VehicleScriptRenderers.replay(rec, poseStack, buffer, packedLight, packedOverlay, model, null);
            return;
        }
        if (rec.hasGeometry()) {
            // ★color : original PartsRenderer rendering
            com.portofino.realtrainmodunofficial.client.ActionPartsHost pickHost =
                com.portofino.realtrainmodunofficial.client.ActionPartsPicker.hostOf(be);
            if (pickHost != null && com.portofino.realtrainmodunofficial.client.ActionPartsPicker.shouldCapture(be)) {
                com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.begin(pickHost);
                try {
                    VehicleScriptRenderers.replay(rec, poseStack, buffer, packedLight, packedOverlay, model, null);
                } finally {
                    int pickedId = com.portofino.realtrainmodunofficial.client.render.ActionPartsPickBuffer.finish();
                    com.portofino.realtrainmodunofficial.client.ActionPartsPicker.setHoveredId(be, pickedId);
                }
                return;
            }
            // ★original RailPartsRenderer.renderRailStatic same : inner …
            int key = 31 * rec.contentKey() + packedLight;
            boolean baked = ObjectMeshCache.draw(be, poseStack, key,
                // play pose …
                buf -> VehicleScriptRenderers.replay(rec, new PoseStack(), buf,
                    packedLight, packedOverlay, model, null));
            if (!baked) {
                // in use etc. CPU
                VehicleScriptRenderers.replay(rec, poseStack, buffer, packedLight, packedOverlay, model, null);
            }
        } else {
            // script = baked cache
            c.noCache = true;
        }
    }
}
