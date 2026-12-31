package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.electric.Connection;
import jp.ngt.rtm.render.RenderPass;
import jp.ngt.rtm.render.WirePartsRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** 架線 (本家 RenderElectricalWiring.renderWire) */
public final class WireDrawing {
    /** 1 本分の記録 */
    private static final class Wire {
        final ScriptRecorder.Slot[] passes = {new ScriptRecorder.Slot(), new ScriptRecorder.Slot(), new ScriptRecorder.Slot()};
        net.minecraft.world.phys.Vec3 from, to;
    }

    private record Key(InstalledObjectDefinition wire, BlockPos target) {}

    /** 接続元 → 線 */
    private static final Map<Object, Map<Key, Wire>> WIRES = new WeakHashMap<>();

    private WireDrawing() {}

    public static void clear() { WIRES.clear(); }

    /** target: 手に持った線なら null。from と to は pose からの位置 */
    public static void draw(InstalledObjectDefinition definition, Object owner, Connection connection, BlockPos target,
                            net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, float partialTick,
                            PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        PackModel model = PackModels.of(definition, definition.getModel(), definition::getModelSet, PackModels.Kind.WIRE);
        if (model == null || !(model.renderer instanceof WirePartsRenderer renderer)) return;
        Wire wire = target == null ? new Wire()
            : WIRES.computeIfAbsent(owner, key -> new HashMap<>()).computeIfAbsent(new Key(definition, target), key -> new Wire());
        if (!from.equals(wire.from) || !to.equals(wire.to)) {
            wire.from = from;
            wire.to = to;
            for (ScriptRecorder.Slot slot : wire.passes) slot.invalidate();
        }
        Vec3 vector = new Vec3(to.x - from.x, to.y - from.y, to.z - from.z);
        // スクリプトが無ければ端だけで決まる
        long tick = renderer.getScript() == null ? 0L : ScriptRecorder.currentTick();
        boolean cull = model.spec.culling();
        record Pass(RenderPass id, MaterialPass look) {}
        Pass normal = new Pass(RenderPass.NORMAL, MaterialPass.SOLID), glow = new Pass(RenderPass.LIGHT, MaterialPass.GLOW),
            clear = new Pass(RenderPass.TRANSPARENT, MaterialPass.TRANSPARENT);
        for (Pass pass : new Pass[]{normal, glow, clear}) {
            if (pass == glow && !model.object.light || pass == clear && !model.object.alphaBlend) continue;
            ScriptRecorder.Slot slot = wire.passes[pass.id.id];
            ScriptRecorder.record(slot, tick, partialTick, 0, out -> model.recordOnce(out.next(0), pass.look, cull, () -> {
                var recorder = jp.ngt.ngtlib.renderer.GLRecorder.active();
                recorder.push();
                recorder.translate((float) from.x, (float) from.y, (float) from.z);
                renderer.renderWire(owner, connection, vector, partialTick, pass.id.id);
                recorder.pop();
            }));
            if (slot.count() == 0 || !slot.get(0).hasGeometry()) continue;
            if (pass == normal) {
                model.replayOnce(slot.get(0), pass.look, 0, new Brush(pose, buffer, light, overlay));
            } else {
                // 発光、透過の順で後から (本家 pass 1)
                LatePass.submit(pose, buffer, (late, target2) ->
                    model.replayOnce(slot.get(0), pass.look, 0, new Brush(late, target2, light, overlay)));
            }
        }
    }
}
