package com.portofino.realtrainmodunofficial.client.render;

import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.ngtlib.renderer.LegacyRenderState.Snapshot;
import net.minecraft.client.renderer.LightTexture;

/** 本家の描画パスと、その始めの状態 */
public enum MaterialPass {
    /** 車体: α = 1 */
    BODY(514, 1F, false, true, true, 1F),
    /** 車の窓: α < 1 */
    GLASS(513, 1F, true, false, true, 1F),
    SOLID(516, .1F, false, true, true, 1F),
    TRANSPARENT(516, .1F, true, false, true, 1F),
    /** 車の灯 */
    LAMP(516, .1F, true, true, false, .8F),
    /** 設置物の灯 */
    GLOW(516, .1F, false, false, false, 1F);

    private static final MaterialPass[] VEHICLE = {BODY, GLASS, SOLID, LAMP, LAMP}, OBJECT = {SOLID, TRANSPARENT, GLOW};
    public final boolean blend, lighting;
    /** glColor の始めの α */
    public final float alpha;
    private final Snapshot[] states = new Snapshot[4];

    MaterialPass(int function, float reference, boolean blend, boolean depthWrite, boolean lighting, float alpha) {
        this.blend = blend;
        this.lighting = lighting;
        this.alpha = alpha;
        var state = new LegacyRenderState();
        state.alpha(function, reference);
        state.enable(LegacyRenderState.BLEND, blend);
        state.enable(LegacyRenderState.LIGHTING, lighting);
        state.depthWrite(depthWrite);
        for (int i = 0; i < states.length; i++) {
            state.enable(LegacyRenderState.CULL, (i & 1) != 0);
            state.shade((i & 2) != 0 ? LegacyRenderState.SMOOTH : LegacyRenderState.FLAT);
            states[i] = state.snapshot();
        }
    }

    public static MaterialPass vehicle(int pass) { return VEHICLE[Math.min(pass, VEHICLE.length - 1)]; }
    public static MaterialPass object(int pass) { return OBJECT[Math.min(pass, OBJECT.length - 1)]; }

    public Snapshot state(boolean cull, boolean smooth) { return states[(cull ? 1 : 0) | (smooth ? 2 : 0)]; }

    /** 灯は最大の明るさ */
    public int light(int packed) { return lighting ? packed : LightTexture.FULL_BRIGHT; }

    /** スクリプトの記録の始まり */
    void begin(LegacyRenderState state, boolean cull, boolean smooth) {
        state.begin(state(cull, smooth));
        state.color(1, 1, 1, alpha);
    }
}
