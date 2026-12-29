package com.portofino.realtrainmodunofficial.client.render;

import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.rtm.render.PartsRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

/**
 * 描画スクリプトの実行回数を決める。
 *
 * <p>ゲーム側の状態は 1 tick に 1 回しか変わらないので、前の tick と同じ内容を出した
 * スクリプトは次の tick まで同じ結果になる。動いている物・時刻や乱数を使う物だけを毎フレーム実行する。
 */
final class ScriptRecorder {

    /** この距離より遠い動く物は 1 tick に 2 回まで。 */
    private static final double SMOOTH_DISTANCE_SQ = 48.0D * 48.0D;

    interface Body {
        /** @return スクリプトが失敗したら false */
        boolean record(GLRecorder target);
    }

    static final class Slot {
        private GLRecorder recorder;
        private long tick = Long.MIN_VALUE;
        private float partialTick;
        private int contentKey;
        private boolean animated;
        private boolean failed;

        /** 入力 (接続先など) が変わった時に呼ぶ。 */
        void invalidate() {
            this.tick = Long.MIN_VALUE;
        }
    }

    private ScriptRecorder() {
    }

    static long currentTick() {
        Level level = Minecraft.getInstance().level;
        return level == null ? Long.MIN_VALUE : level.getGameTime();
    }

    static boolean isNearCamera(double x, double y, double z) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
            .distanceToSqr(x, y, z) < SMOOTH_DISTANCE_SQ;
    }

    /** @return 記録結果。スクリプトが失敗していたら null */
    static GLRecorder record(Slot slot, long tick, float partialTick, boolean near, Body body) {
        boolean newTick = slot.recorder == null || tick == Long.MIN_VALUE || slot.tick != tick;
        if (!newTick && !needsFrame(slot, partialTick, near)) {
            return slot.failed ? null : slot.recorder;
        }
        boolean first = slot.recorder == null;
        if (first) {
            slot.recorder = new GLRecorder();
        }
        slot.recorder.clear();
        PartsRenderer.clearTimeAccessed();
        slot.failed = !body.record(slot.recorder);
        int key = slot.recorder.contentKey();
        if (newTick) {
            slot.animated = PartsRenderer.wasTimeAccessed() || slot.recorder.isViewDependent()
                || (!first && key != slot.contentKey);
        }
        slot.contentKey = key;
        slot.tick = tick;
        slot.partialTick = partialTick;
        return slot.failed ? null : slot.recorder;
    }

    private static boolean needsFrame(Slot slot, float partialTick, boolean near) {
        if (!slot.animated || partialTick == slot.partialTick) {
            return false;
        }
        return near || (partialTick < 0.5F) != (slot.partialTick < 0.5F);
    }
}
