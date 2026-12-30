package com.portofino.realtrainmodunofficial.client.render;

import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;

/**
 * 車内灯をシェーダーへ渡す。本家は固定機能の glLight (GPU) で計算しており、
 * 頂点ごとに CPU で計算して毎フレーム送り直す必要はない。
 */
public final class InteriorLightUniforms {
    /** mat4 の 1 列に灯具 1 つ。2 行列で 8 灯 (GL_LIGHT0..7 と同数)。 */
    public static final int MAX_LIGHTS = 8;

    private static final Matrix4f FIRST = new Matrix4f();
    private static final Matrix4f SECOND = new Matrix4f();
    private static boolean enabled;

    private InteriorLightUniforms() {
    }

    /** 車体の通常パスを描く間だけ有効にする (発光パスには掛からない)。 */
    static void enable(boolean value) {
        enabled = value;
    }

    /** 今シェーダーへ渡すべき灯具。灯具の設定ごとに別の配列なので、同じ物かは参照で比べられる。 */
    static float[] current() {
        return enabled ? InteriorLighting.positions() : null;
    }

    static void apply(ShaderInstance shader) {
        float[] positions = current();
        int count = positions == null ? 0 : Math.min(MAX_LIGHTS, positions.length / 3);
        shader.safeGetUniform("LegacyInteriorCount").set(count);
        if (count == 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            Matrix4f matrix = i < 4 ? FIRST : SECOND;
            int column = i & 3;
            matrix.set(column, 0, positions[i * 3]);
            matrix.set(column, 1, positions[i * 3 + 1]);
            matrix.set(column, 2, positions[i * 3 + 2]);
        }
        shader.safeGetUniform("LegacyInteriorLights0").set(FIRST);
        shader.safeGetUniform("LegacyInteriorLights1").set(SECOND);
        shader.safeGetUniform("LegacyInteriorColor").set(
            InteriorLighting.red(), InteriorLighting.green(), InteriorLighting.blue());
    }
}
