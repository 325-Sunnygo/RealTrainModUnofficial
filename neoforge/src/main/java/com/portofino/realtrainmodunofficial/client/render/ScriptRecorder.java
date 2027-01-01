package com.portofino.realtrainmodunofficial.client.render;

import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import jp.ngt.rtm.render.PartsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** スクリプトの実行回数を決める */
final class ScriptRecorder {
    /** これより遠い物は 1 tick に 2 回まで */
    private static final double SMOOTH_DISTANCE_SQ = 48.0D * 48.0D;

    /** スクリプトが無く、入力だけで決まる物 */
    static final int ONCE = -1;

    interface Body { void record(Slot slot); }

    /** 1 パス分の記録。材質で変わる時だけ 2 つ以上 */
    static final class Slot {
        private final List<GLRecorder> recorders = new ArrayList<>(1);
        private int[] starts = new int[1];
        private int count;
        private boolean recorded, animated, half;
        private long tick = Long.MIN_VALUE;
        private float partialTick;
        private long contentKey;

        /** 次の記録先。from: 受け持つ最初の材質の順番 */
        GLRecorder next(int from) {
            if (this.count == this.recorders.size()) this.recorders.add(new GLRecorder());
            if (this.count == this.starts.length) this.starts = java.util.Arrays.copyOf(this.starts, this.count * 2);
            this.starts[this.count] = from;
            GLRecorder recorder = this.recorders.get(this.count++);
            recorder.clear();
            return recorder;
        }

        int count() { return this.count; }
        GLRecorder get(int index) { return this.recorders.get(index); }
        int from(int index) { return this.starts[index]; }
        /** total: 材質の数 */
        int to(int index, int total) { return index + 1 < this.count ? this.starts[index + 1] : total; }

        /** 入力が変わった時 */
        void invalidate() { this.recorded = false; }

        private boolean viewDependent() {
            for (int i = 0; i < this.count; i++) if (this.recorders.get(i).isViewDependent()) return true;
            return false;
        }

        private long key() {
            long key = this.count;
            for (int i = 0; i < this.count; i++) key = 31 * key + this.recorders.get(i).contentKey();
            return key;
        }
    }

    private ScriptRecorder() {
    }

    /** 1 tick に動かす回数。0 なら毎フレーム */
    static int samples(Object target) {
        if (!(target instanceof Entity) && !(target instanceof BlockEntity)) return 2;
        var minecraft = Minecraft.getInstance();
        Vec3 eye = minecraft.gameRenderer.getMainCamera().getPosition();
        double distance = target instanceof Entity entity ? eye.distanceToSqr(entity.position())
            : ((BlockEntity) target).getBlockPos().distToCenterSqr(eye);
        if (!(target instanceof EntityVehicleBase<?>)) return distance < SMOOTH_DISTANCE_SQ ? 0 : 2;
        // 車両の移動は別に補間する
        if (distance < 16D * 16D || minecraft.player != null && minecraft.player.getVehicle() == target) return 0;
        return distance < SMOOTH_DISTANCE_SQ ? 2 : 1;
    }

    /**
     * 要る時だけ動かす。変わらない物は 1 tick に 1 回
     * @param owner 何の記録か。番は物ごとにずれる
     * @param samples 変わる物を 1 tick に動かす回数。0 なら毎フレーム、ONCE なら入力が変わった時だけ
     */
    static void record(Slot slot, Object owner, float partialTick, int samples, Body body) {
        double now = Scene.clock(owner, partialTick);
        long tick = (long) Math.floor(now);
        boolean half = now - tick >= 0.5D, first = !slot.recorded, newTick = first || samples != ONCE && slot.tick != tick;
        if (newTick || needsFrame(slot, partialTick, half, samples)) {
            slot.count = 0;
            PartsRenderer.clearTimeAccessed();
            body.record(slot);
            long key = slot.key();
            if (newTick) slot.animated = PartsRenderer.wasTimeAccessed() || !first && key != slot.contentKey;
            slot.recorded = true;
            slot.contentKey = key;
            slot.tick = tick;
            slot.half = half;
            slot.partialTick = partialTick;
        }
        if (slot.animated || slot.viewDependent()) Scene.live();
    }

    private static boolean needsFrame(Slot slot, float partialTick, boolean half, int samples) {
        if (slot.viewDependent()) return true;
        if (!slot.animated || partialTick == slot.partialTick) return false;
        return samples == 0 || samples == 2 && half != slot.half;
    }
}
