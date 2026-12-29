package com.portofino.realtrainmodunofficial.client.render;

import java.util.List;

import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;

/** RenderVehicleBase.preRenderBody → RenderUtil.e */
public final class InteriorLighting {

    /** glLight GL_DIFFUSE */
    private static final float DIFFUSE = 0.7F;
    /** glLight GL_AMBIENT */
    private static final float AMBIENT = 0.2F;

    private static float[] positions = null;
    private static float colorR = 1.0F;
    private static float colorG = 1.0F;
    private static float colorB = 1.0F;

    record Snapshot(float[] positions,float red,float green,float blue) {}
    static Snapshot snapshot() {
        return new Snapshot(positions == null ? null : positions.clone(),colorR,colorG,colorB);
    }
    static void restore(Snapshot state) {
        positions=state.positions(); colorR=state.red(); colorG=state.green(); colorB=state.blue();
    }

    private InteriorLighting() {
    }

    public static boolean isActive() {
        return positions != null;
    }

    
    public static void begin(List<VehicleDefinition.LightDefinition> lights, boolean rainbow, long timeMillis) {
        if (lights == null || lights.isEmpty()) {
            positions = null;
            return;
        }
        float[] pos = new float[lights.size() * 3];
        int i = 0;
        for (VehicleDefinition.LightDefinition light : lights) {
            pos[i++] = (float) light.position().x;
            pos[i++] = (float) light.position().y;
            pos[i++] = (float) light.position().z;
        }
        positions = pos;
        if (rainbow) {
            // Legacy behavior.
            float hue = (float) ((int) ((timeMillis / 50L % 24000L) * 15L) % 360) / 360.0F;
            float[] rgb = hueToRgb(hue);
            colorR = rgb[0];
            colorG = rgb[1];
            colorB = rgb[2];
        } else {
            colorR = 1.0F;
            colorG = 1.0F;
            colorB = 1.0F;
        }
    }

    public static void end() {
        positions = null;
        colorR = 1.0F;
        colorG = 1.0F;
        colorB = 1.0F;
    }

    static float[] positions() {
        return positions;
    }

    /** シェーダーで計算できる灯数か (超える場合だけ CPU 計算)。 */
    public static boolean fitsShader() {
        return positions == null || positions.length <= InteriorLightUniforms.MAX_LIGHTS * 3;
    }

    /** 車体の通常パスを GPU メッシュで描く間だけ true。 */
    public static void useShader(boolean value) {
        InteriorLightUniforms.enable(value);
    }

    public static float red() {
        return colorR;
    }

    public static float green() {
        return colorG;
    }

    public static float blue() {
        return colorB;
    }

    public static float factor(float x, float y, float z, float nx, float ny, float nz) {
        float[] pos = positions;
        if (pos == null) {
            return 1.0F;
        }
        float sum = AMBIENT;
        for (int i = 0; i + 2 < pos.length; i += 3) {
            float dx = pos[i] - x;
            float dy = pos[i + 1] - y;
            float dz = pos[i + 2] - z;
            float len = (float) Math.sqrt((double) dx * dx + (double) dy * dy + (double) dz * dz);
            if (len < 1.0E-5F) {
                sum += DIFFUSE;
                continue;
            }
            float dot = (nx * dx + ny * dy + nz * dz) / len;
            if (dot > 0.0F) {
                sum += DIFFUSE * dot;
            }
        }
        return sum;
    }

    /** convertHueToRGB ( 1 HSV→RGB) */
    private static float[] hueToRgb(float hue) {
        float h = (hue - (float) Math.floor(hue)) * 6.0F;
        int sector = (int) h;
        float f = h - sector;
        float q = 1.0F - f;
        return switch (sector) {
            case 0 -> new float[]{1.0F, f, 0.0F};
            case 1 -> new float[]{q, 1.0F, 0.0F};
            case 2 -> new float[]{0.0F, 1.0F, f};
            case 3 -> new float[]{0.0F, q, 1.0F};
            case 4 -> new float[]{f, 0.0F, 1.0F};
            default -> new float[]{1.0F, 0.0F, q};
        };
    }
}
