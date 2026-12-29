package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import jp.ngt.ngtlib.io.NGTFileLoader;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.model.Material;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.TextureSet;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.WirePartsRenderer;
import net.minecraft.client.renderer.MultiBufferSource;

import javax.script.ScriptEngine;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** catenary catenary scriptrendering ModelWire_*.json rendererPat */
public final class WireScriptRenderers {

    private static final Map<String, Scripted> CACHE = new ConcurrentHashMap<>();
    private static final Scripted INVALID = new Scripted(null, null, null);

    private WireScriptRenderers() {
    }

    /** catenary rendering return ★script catenary return */
    public static Scripted get(InstalledObjectDefinition def) {
        if (def == null) {
            return null;
        }
        Scripted s = CACHE.computeIfAbsent(def.getId(), id -> create(def));
        return s == INVALID ? null : s;
    }

    private static Scripted create(InstalledObjectDefinition def) {
        try {
            String scriptPath = def.getScriptPath();
            boolean hasScript = scriptPath != null && !scriptPath.isBlank();
            boolean mayModify = false;
            WirePartsRenderer renderer;
            if (hasScript) {
                byte[] bytes = NGTFileLoader.findAsset(scriptPath);
                if (bytes == null) {
                    RealTrainModUnofficial.LOGGER.warn("[wire] スクリプトが見つかりません: {} ({})",
                            def.getId(), scriptPath);
                    return INVALID;
                }
                // Shift_JIS PackTextDecoder ( UTF-…
                String source = com.portofino.realtrainmodunofficial.util.PackTextDecoder.decodeText(bytes);
                source = com.portofino.realtrainmodunofficial.script.PackScriptSource.prepare(source, scriptPath);
                mayModify = ScriptModels.mayModify(source);
                ScriptEngine se = ScriptUtil.doScript(source, scriptPath);
                if (se.get("renderClass") == null) {
                    RealTrainModUnofficial.LOGGER.warn("[wire] renderClass がありません: {}", def.getId());
                    return INVALID;
                }
                jp.ngt.rtm.render.PartsRenderer pr = jp.ngt.rtm.render.PartsRenderer.getRendererWithScript(se);
                if (!(pr instanceof WirePartsRenderer wpr)) {
                    return INVALID;
                }
                renderer = wpr;
                renderer.scriptName = def.getId() + " (" + scriptPath + ")";
                se.put("renderer", renderer);
            } else {
                renderer = new WirePartsRenderer(new String[0]);
                renderer.scriptName = def.getId() + " (スクリプト無し)";
            }

            // (JSON) value original WireConfig
            renderer.sectionLength = def.getSectionLength();
            renderer.deflectionCoefficient = def.getDeflectionCoefficient();
            renderer.lengthCoefficient = def.getLengthCoefficient();
            renderer.smoothing = def.isSmoothing();

            ModelObject mo = new ModelObject(new TextureSet[0]);
            mo.model = ScriptModels.load(def.getModelFile(), jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM, mayModify);
            mo.setTextures(jp.ngt.ngtlib.renderer.model.LegacyTextureLayout.create(mo.model, def.getTextureOverrides()));

            // Legacy behavior.
            jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> modelSet =
                    jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getScriptOnlyModelSet(
                            "wire-script:" + def.getId(), def.getDisplayName(), "ModelWire",
                            null, null, null, def.getButtonTexture());
            renderer.init(modelSet, mo);
            if (mayModify) {
                mo.model = ScriptModels.settle(mo.model, def.getModelFile(), jp.ngt.ngtlib.renderer.model.VecAccuracy.MEDIUM);
            }
            return new Scripted(renderer, mo, resolveDefaultTexture(def));
        } catch (Throwable t) {
            RealTrainModUnofficial.LOGGER.warn("Failed to init wire script renderer for {}", def.getId(), t);
            return INVALID;
        }
    }

    /** model "default" texture ( first 1 ) set … */
    private static net.minecraft.resources.ResourceLocation resolveDefaultTexture(InstalledObjectDefinition def) {
        Map<String, String> overrides = def.getTextureOverrides();
        if (overrides == null || overrides.isEmpty()) {
            return null;
        }
        String path = overrides.get("default");
        if (path == null) {
            path = overrides.values().iterator().next();
        }
        int meta = path.indexOf("|ptmeta=");
        if (meta >= 0) {
            path = path.substring(0, meta);
        }
        return NGTFileLoader.resolvePackTexture(path);
    }

    public static final class Scripted {
        private final WirePartsRenderer renderer;
        private final ModelObject modelObject;
        /** model "default" texture */
        private final net.minecraft.resources.ResourceLocation defaultTexture;

        Scripted(WirePartsRenderer renderer, ModelObject modelObject,
                 net.minecraft.resources.ResourceLocation defaultTexture) {
            this.renderer = renderer;
            this.modelObject = modelObject;
            this.defaultTexture = defaultTexture;
        }

        
        /** 接続 1 本分の記録。 */
        private static final class Wire {
            final ScriptRecorder.Slot[] passes = {
                new ScriptRecorder.Slot(), new ScriptRecorder.Slot(), new ScriptRecorder.Slot()};
            net.minecraft.world.phys.Vec3 from;
            net.minecraft.world.phys.Vec3 to;
        }

        private record WireId(Object owner, net.minecraft.core.BlockPos target, Scripted script) {}

        /** 接続元 → 接続先ごとの記録。接続元が消えれば一緒に消える。 */
        private final Map<Object, Map<net.minecraft.core.BlockPos, Wire>> wires = new java.util.WeakHashMap<>();

        private static final jp.ngt.rtm.render.RenderPass[] PASSES = {
            jp.ngt.rtm.render.RenderPass.NORMAL, jp.ngt.rtm.render.RenderPass.LIGHT,
            jp.ngt.rtm.render.RenderPass.TRANSPARENT};

        /** 本家 RenderElectricalWiring.renderWire。target は端点が動く接続 (手に持った線) なら null。 */
        public boolean render(Object owner, jp.ngt.rtm.electric.Connection connection,
                              net.minecraft.core.BlockPos target, net.minecraft.world.phys.Vec3 from,
                              net.minecraft.world.phys.Vec3 to, float partialTick, PoseStack poseStack,
                              MultiBufferSource buffer, int packedLight, int packedOverlay,
                              MqoModelLoader.MqoModel model) {
            this.renderer.modelGroupNames = model != null ? model.getOriginalGroupNames() : java.util.Set.of();
            Wire wire = target == null ? new Wire()
                : this.wires.computeIfAbsent(owner, k -> new java.util.HashMap<>())
                    .computeIfAbsent(target, k -> new Wire());
            if (!from.equals(wire.from) || !to.equals(wire.to)) {
                wire.from = from;
                wire.to = to;
                for (ScriptRecorder.Slot slot : wire.passes) {
                    slot.invalidate();
                }
            }
            Vec3 vec = new Vec3(to.x - from.x, to.y - from.y, to.z - from.z);
            // スクリプトの無い架線は端点だけで形が決まる。
            long tick = this.renderer.getScript() == null ? 0L : ScriptRecorder.currentTick();

            GLRecorder[] recorded = new GLRecorder[PASSES.length];
            boolean any = false;
            int key = packedLight;
            for (int i = 0; i < PASSES.length; i++) {
                if (i == 1 && !this.modelObject.light || i == 2 && !this.modelObject.alphaBlend) {
                    continue;
                }
                int pass = PASSES[i].id;
                GLRecorder rec = ScriptRecorder.record(wire.passes[i], tick, partialTick, true,
                    out -> this.record(out, owner, connection, from, vec, partialTick, pass));
                if (rec != null && rec.hasGeometry()) {
                    recorded[i] = rec;
                    any = true;
                    key = 31 * key + GLRecorder.mixKey(rec.contentKey());
                }
            }
            if (!any) {
                return false;
            }
            if (target != null && ObjectMeshCache.draw(new WireId(owner, target, this), owner, poseStack, buffer, key,
                        captured -> this.replay(recorded, new PoseStack(), captured, packedLight, packedOverlay, model))) {
                return true;
            }
            this.replay(recorded, poseStack, buffer, packedLight, packedOverlay, model);
            return true;
        }

        private boolean record(GLRecorder out, Object owner, Object connection, net.minecraft.world.phys.Vec3 from,
                               Vec3 vec, float partialTick, int pass) {
            GLRecorder.activate(out);
            try {
                out.push();
                out.translate((float) from.x, (float) from.y, (float) from.z);
                this.renderer.renderWire(owner, connection, vec, partialTick, pass);
                out.pop();
                return true;
            } catch (RuntimeException e) {
                RealTrainModUnofficial.LOGGER.warn("Wire script render failed", e);
                return false;
            } finally {
                GLRecorder.deactivate();
            }
        }

        private void replay(GLRecorder[] recorded, PoseStack poseStack, MultiBufferSource buffer,
                            int packedLight, int packedOverlay, MqoModelLoader.MqoModel model) {
            for (int i = 0; i < PASSES.length; i++) {
                if (recorded[i] != null) {
                    int light = PASSES[i] == jp.ngt.rtm.render.RenderPass.LIGHT
                        ? net.minecraft.client.renderer.LightTexture.FULL_BRIGHT : packedLight;
                    VehicleScriptRenderers.replay(recorded[i], poseStack, buffer, light, packedOverlay, model,
                        this.modelObject.model, PASSES[i].id, null, this.defaultTexture);
                }
            }
        }
    }
}
