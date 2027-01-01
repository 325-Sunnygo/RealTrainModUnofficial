package com.portofino.realtrainmodunofficial.client.render.gpu;

/**
 * 室内灯か、前後の明るさの勾配。位置はカメラ基準
 *
 * @param slope 無ければ null。ブロック光の式 4 つ・空の光の式 4 つ・置き換える元の明るさ 2 つ
 */
public record Lamps(float[] positions, float red, float green, float blue, float[] slope) {
    /** 固定機能の空き 4 つ */
    public static final int MAX = 4;
    private static final float[] NONE = new float[0];

    public Lamps(float[] positions, float red, float green, float blue) {
        this(positions, red, green, blue, null);
    }

    public static Lamps slope(float[] planes) {
        return new Lamps(NONE, 0, 0, 0, planes);
    }

    /** この面に効くか */
    boolean affects(Surface surface) {
        return slope == null ? surface.light() != Surface.FLAT : surface.lit();
    }
}
