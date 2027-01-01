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

        boolean draws(RenderPass pass) {
            ScriptRecorder.Slot slot = this.passes[pass.id];
            return slot.count() > 0 && slot.get(0).hasGeometry();
        }

        void replay(PackModel model, RenderPass pass, MaterialPass look, Brush brush) {
            if (this.draws(pass)) model.replayOnce(this.passes[pass.id].get(0), look, 0, brush);
        }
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
        if (target == null) Scene.live();
        Wire wire = target == null ? new Wire()
            : WIRES.computeIfAbsent(owner, key -> new HashMap<>()).computeIfAbsent(new Key(definition, target), key -> new Wire());
        if (!from.equals(wire.from) || !to.equals(wire.to)) {
            wire.from = from;
            wire.to = to;
            for (ScriptRecorder.Slot slot : wire.passes) slot.invalidate();
        }
        Vec3 vector = new Vec3(to.x - from.x, to.y - from.y, to.z - from.z);
        Pass record = (pass, look) -> ScriptRecorder.record(wire.passes[pass.id], wire, partialTick,
            renderer.getScript() == null ? ScriptRecorder.ONCE : 0, out -> model.recordOnce(out.next(0), look, model.spec.culling(), () -> {
                var recorder = jp.ngt.ngtlib.renderer.GLRecorder.active();
                recorder.push();
                recorder.translate((float) from.x, (float) from.y, (float) from.z);
                renderer.renderWire(owner, connection, vector, partialTick, pass.id);
                recorder.pop();
            }));
        record.run(RenderPass.NORMAL, MaterialPass.SOLID);
        wire.replay(model, RenderPass.NORMAL, MaterialPass.SOLID, new Brush(pose, buffer, light, overlay));
        if (model.object.light) record.run(RenderPass.LIGHT, MaterialPass.GLOW);
        if (model.object.alphaBlend) record.run(RenderPass.TRANSPARENT, MaterialPass.TRANSPARENT);
        if (!wire.draws(RenderPass.LIGHT) && !wire.draws(RenderPass.TRANSPARENT)) return;
        // 発光、透過の順で後から (本家 pass 1)
        LatePass.submit(pose, buffer, (late, target2) -> {
            var brush = new Brush(late, target2, light, overlay);
            wire.replay(model, RenderPass.LIGHT, MaterialPass.GLOW, brush);
            wire.replay(model, RenderPass.TRANSPARENT, MaterialPass.TRANSPARENT, brush);
        });
    }

    private interface Pass { void run(RenderPass pass, MaterialPass look); }
}
