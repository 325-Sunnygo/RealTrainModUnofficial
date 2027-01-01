package com.portofino.realtrainmodunofficial.client.render.gpu;

import net.minecraft.client.renderer.texture.AbstractTexture;

import java.util.Arrays;

/** 同じ設定で描く同じピースの組。インスタンスの数だけ出る */
final class Batch {
    Surface surface;
    Lamps lamps;
    ScriptShader.Use shader;
    int layer;
    /** 画像を調べた結果が使える (色の α で変わらない) */
    boolean image;
    /** ストリームなら null */
    Geometry.Pieces pieces;
    Stream stream;
    /** 並べる時に決まる */
    AbstractTexture texture;
    Geometry.Ranges ranges;
    int[] instances = new int[4];
    int count;
    long key;
    /** 順番を守る列での位置。守らないなら -1 */
    int position;
    /** 同じピースの別の設定 */
    Batch next;

    void add(int instance) {
        if (count == instances.length) instances = Arrays.copyOf(instances, count * 2);
        instances[count++] = instance;
    }

    /** ピース以外が同じ */
    boolean matches(Surface surface, int layer, Lamps lamps, ScriptShader.Use shader) {
        return this.surface == surface && this.layer == layer && this.lamps == lamps && this.shader == shader;
    }

    /** 1 つの表で一緒に描ける */
    boolean joins(Batch other) {
        return other.stream == null && other.count == count && other.image == image && other.matches(surface, layer, lamps, shader)
            && (ranges.view == other.ranges.view || pieces.geometry.firstPiece != 0 && other.pieces.geometry.firstPiece != 0);
    }
}
