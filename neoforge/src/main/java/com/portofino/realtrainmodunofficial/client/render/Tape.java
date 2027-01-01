package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.client.render.gpu.Bundle;
import com.portofino.realtrainmodunofficial.client.render.gpu.Geometry;
import com.portofino.realtrainmodunofficial.client.render.gpu.ScriptShader;
import com.portofino.realtrainmodunofficial.client.render.gpu.Surface;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import java.util.ArrayList;

/** エンジンに渡した物の記録。スクリプトの次の番まで、同じ物をそのまま渡す */
final class Tape {
    /** bundle、pieces、vertices のどれか。pose: 物の位置から */
    private static final class Entry {
        Bundle bundle;
        Geometry.Pieces pieces;
        int[] vertices;
        Surface surface;
        int layer, light;
        float[] tint;
        Matrix4f pose;
        /** ここから別の物 */
        boolean first;
    }

    private final ArrayList<Entry> solid = new ArrayList<>(2), late = new ArrayList<>(2);
    private final Matrix4f work = new Matrix4f();
    /** 何に対する記録か */
    private Object shape;
    private int tick, light, version;
    private boolean live, first;
    private float x, y, z;

    void begin(Object shape, int tick, int light, int version, Matrix4fc at) {
        solid.clear();
        late.clear();
        this.shape = shape;
        this.tick = tick;
        this.light = light;
        this.version = version;
        live = first = false;
        place(at);
    }

    void place(Matrix4fc at) {
        x = at.m30();
        y = at.m31();
        z = at.m32();
    }

    boolean fits(Object shape, int tick, int light, int version) {
        return !live && this.tick == tick && this.light == light && this.version == version && this.shape == shape
            && open(solid) && open(late);
    }

    /** 作り直された形が無いか */
    private static boolean open(ArrayList<Entry> list) {
        for (int i = 0; i < list.size(); i++) {
            var pieces = list.get(i).pieces;
            if (pieces != null && pieces.geometry.closed()) return false;
        }
        return true;
    }

    /** 毎フレーム変わる */
    void live() { live = true; }

    void next() { first = true; }

    void add(boolean later, Bundle bundle, Geometry.Pieces pieces, Surface surface, int layer, int light, float[] tint, Matrix4fc pose) {
        Entry entry = entry(later, surface, layer);
        if (entry == null) return;
        entry.bundle = bundle;
        entry.pieces = pieces;
        entry.light = light;
        entry.tint = tint.clone();
        entry.pose = new Matrix4f(pose);
        entry.pose.m30(pose.m30() - x).m31(pose.m31() - y).m32(pose.m32() - z);
    }

    /** その場で書く頂点の場所を取る。後から write で埋める。記録しないなら null */
    Object reserve(boolean later, Surface surface, int layer) { return entry(later, surface, layer); }

    void write(Object reserved, int[] vertices) {
        Entry entry = (Entry) reserved;
        entry.vertices = vertices;
        entry.pose = new Matrix4f().translation(-x, -y, -z);
    }

    private Entry entry(boolean later, Surface surface, int layer) {
        if (ScriptShader.current() != null) live = true;
        if (live) return null;
        var entry = new Entry();
        entry.surface = surface;
        entry.layer = layer;
        entry.first = first;
        first = false;
        (later ? late : solid).add(entry);
        return entry;
    }

    boolean later() { return !late.isEmpty(); }

    boolean replay(boolean later) {
        var list = later ? late : solid;
        for (int i = 0; i < list.size(); i++) {
            Entry entry = list.get(i);
            if (entry.first) RailwayRenderer.next();
            if (entry.pose == null) continue;
            work.set(entry.pose);
            work.m30(work.m30() + x).m31(work.m31() + y).m32(work.m32() + z);
            if (!(entry.vertices != null ? RailwayRenderer.submit(entry.vertices, entry.surface, entry.layer, work)
                : RailwayRenderer.submit(entry.bundle, entry.pieces, entry.surface, entry.layer, entry.light, entry.tint, work))) return false;
        }
        return true;
    }
}
