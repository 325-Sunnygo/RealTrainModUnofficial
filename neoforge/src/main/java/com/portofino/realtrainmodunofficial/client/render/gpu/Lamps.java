package com.portofino.realtrainmodunofficial.client.render.gpu;

/** 室内灯。位置はカメラ基準 */
public record Lamps(float[] positions, float red, float green, float blue) {
    /** 固定機能の空き 4 つ */
    public static final int MAX = 4;
}
