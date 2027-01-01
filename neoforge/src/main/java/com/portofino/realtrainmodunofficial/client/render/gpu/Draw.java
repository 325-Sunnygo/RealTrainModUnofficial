package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.util.ArrayList;
import java.util.Arrays;

/** 1 回の設定で出す描画。表の行は copies 組、stride おき */
final class Draw {
    /** 表の引き方 */
    static final int PIECES = 0, STREAM = 1, WHOLE = 2;
    /** これより短い隙間は、命令を分けるより描いた方が早い */
    private static final int MAX_GAP = 256 * 3, NEVER = 1 << 28;
    final ArrayList<Batch> batches = new ArrayList<>();
    Batch head;
    int mode, table, stride, copies;
    /** 最初の番号と数。sure はアルファテストが要らない */
    int[] sure = new int[16], tested = new int[16];
    int sureSize, testedSize;

    Draw begin(Batch head, int mode, int table, int stride, int copies) {
        this.head = head;
        this.mode = mode;
        this.table = table;
        this.stride = stride;
        this.copies = copies;
        sureSize = testedSize = 0;
        batches.clear();
        return this;
    }

    /** 写る塊だけ足す */
    void add(Batch batch, Culler culler) {
        batches.add(batch);
        View view = batch.ranges.view;
        float[] bounds = view.clusters.bounds;
        int last = -2, sureGap = 0, testedGap = 0;
        for (int cluster : batch.ranges.clusters) {
            int unit = cluster - view.first;
            if (cluster != last + 1) sureGap = testedGap = NEVER;
            last = cluster;
            int surely = view.sureCount[unit], maybe = view.testedCount[unit];
            if (culler.hidden(bounds, cluster * Clusters.FLOATS)) {
                sureGap += surely;
                testedGap += maybe;
                continue;
            }
            if (batch.image) {
                sure = room(sure, sureSize, 2);
                sureSize = append(sure, sureSize, view.sureStart[unit], surely, sureGap);
            } else {
                addTested(view.sureStart[unit], surely, NEVER);
            }
            addTested(view.testedStart[unit], maybe, batch.image ? testedGap : NEVER);
            if (surely > 0) sureGap = 0;
            if (maybe > 0) testedGap = 0;
        }
    }

    private void addTested(int start, int count, int gap) {
        tested = room(tested, testedSize, 2);
        testedSize = append(tested, testedSize, start, count, gap);
    }

    /** gap: 前の範囲との間にある、飛ばした番号の数 */
    private static int append(int[] out, int size, int start, int count, int gap) {
        if (count == 0) return size;
        if (size > 0 && gap <= MAX_GAP && out[size - 2] + out[size - 1] + gap == start) {
            out[size - 1] += gap + count;
            return size;
        }
        out[size] = start;
        out[size + 1] = count;
        return size + 2;
    }

    /** ピースの範囲を足す */
    void add(Batch batch) {
        batches.add(batch);
        Geometry.Ranges ranges = batch.ranges;
        if (batch.image) {
            sureSize = append(sure = room(sure, sureSize, ranges.sure.length), sureSize, ranges.sure);
            addTested(ranges.tested);
        } else if (batch.surface.test() == AlphaTest.CUTOUT) {
            // 薄くなっても通る画素は増えない
            addTested(ranges.sure);
            addTested(ranges.tested);
        } else {
            addTested(ranges.everything);
        }
    }

    private void addTested(int[] ranges) {
        testedSize = append(tested = room(tested, testedSize, ranges.length), testedSize, ranges);
    }

    /** アルファテストを切れない時に 1 本へまとめる */
    void joinTested() {
        sure = room(sure, sureSize, testedSize);
        System.arraycopy(tested, 0, sure, sureSize, testedSize);
        sureSize += testedSize;
        testedSize = 0;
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
