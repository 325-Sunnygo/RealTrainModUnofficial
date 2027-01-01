package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.util.Arrays;

/** 1 回で描くインデックス範囲 */
final class Draw {
    Surface surface;
    View view;
    int layer, table;
    long key;
    /** 渡された順に描く */
    boolean ordered;
    Lamps lamps;
    ScriptShader.Use shader;
    int[] sure = new int[16], tested = new int[16];
    int sureSize, testedSize;
    Geometry[] items;
    int[] instances;
    int itemCount;
    /** α が 1 で、画像だけで決まる物 */
    boolean image;
    /** repeated[i] の行は repeatTable[i] から */
    Geometry[] repeated = NOTHING;
    int[] repeatTable, repeatCount;
    int repeats;
    private static final Geometry[] NOTHING = new Geometry[0];
    /** 影パック用: 元のピース */
    Geometry.Pieces[] parts = NO_PARTS;
    int[] partInstances = Geometry.EMPTY;
    int partCount;
    private static final Geometry.Pieces[] NO_PARTS = new Geometry.Pieces[0];
    Stream stream;

    Draw begin(Surface surface, View view, int layer, int table) {
        this.surface = surface;
        this.view = view;
        this.layer = layer;
        this.table = table;
        lamps = null;
        shader = null;
        ordered = false;
        stream = null;
        sureSize = testedSize = 0;
        if (itemCount > 0) Arrays.fill(items, 0, itemCount, null);
        if (repeats > 0) Arrays.fill(repeated, 0, repeats, null);
        if (partCount > 0) Arrays.fill(parts, 0, partCount, null);
        itemCount = repeats = partCount = 0;
        return this;
    }

    void addSure(int[] ranges) {
        sureSize = append(sure = room(sure, sureSize, ranges.length), sureSize, ranges);
    }

    void addTested(int[] ranges) {
        testedSize = append(tested = room(tested, testedSize, ranges.length), testedSize, ranges);
    }

    /** アルファテストを切れない時に 1 本へまとめる */
    void joinTested() {
        sure = room(sure, sureSize, testedSize);
        System.arraycopy(tested, 0, sure, sureSize, testedSize);
        sureSize += testedSize;
        testedSize = 0;
    }

    void part(Geometry.Pieces pieces, int instance) {
        if (partCount == parts.length) {
            parts = Arrays.copyOf(parts, Math.max(8, partCount * 2));
            partInstances = Arrays.copyOf(partInstances, parts.length);
        }
        parts[partCount] = pieces;
        partInstances[partCount++] = instance;
    }

    void item(Geometry geometry, int instance) {
        if (items == null) {
            items = new Geometry[8];
            instances = new int[8];
        } else if (itemCount == items.length) {
            items = Arrays.copyOf(items, itemCount * 2);
            instances = Arrays.copyOf(instances, itemCount * 2);
        }
        items[itemCount] = geometry;
        instances[itemCount++] = instance;
    }

    void repeat(Geometry geometry, int table, int count) {
        if (repeats == repeated.length) {
            int size = Math.max(4, repeats * 2);
            repeated = Arrays.copyOf(repeated, size);
            repeatTable = repeatTable == null ? new int[size] : Arrays.copyOf(repeatTable, size);
            repeatCount = repeatCount == null ? new int[size] : Arrays.copyOf(repeatCount, size);
        }
        repeated[repeats] = geometry;
        repeatTable[repeats] = table;
        repeatCount[repeats++] = count;
    }

    private static int[] room(int[] ranges, int size, int more) {
        return size + more <= ranges.length ? ranges : Arrays.copyOf(ranges, Math.max(ranges.length * 2, size + more));
    }

    /** 隣り合う範囲は繋げる */
    private static int append(int[] out, int size, int[] ranges) {
        int from = 0;
        if (size > 0 && ranges.length > 0 && out[size - 2] + out[size - 1] == ranges[0]) {
            out[size - 1] += ranges[1];
            from = 2;
        }
        System.arraycopy(ranges, from, out, size, ranges.length - from);
        return size + ranges.length - from;
    }
}
