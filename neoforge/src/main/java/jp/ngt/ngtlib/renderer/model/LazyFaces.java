package jp.ngt.ngtlib.renderer.model;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** 使う時に読む面。書き換えると自分の物になる */
final class LazyFaces extends AbstractList<Face> {
    private final Supplier<List<Face>> source;
    private List<Face> faces;
    private boolean own;

    LazyFaces(Supplier<List<Face>> source) { this.source = source; }

    boolean touched() { return this.own; }

    private synchronized List<Face> faces() {
        if (this.faces == null) this.faces = this.source.get();
        return this.faces;
    }

    private synchronized List<Face> writable() {
        if (!this.own) this.faces = new ArrayList<>(this.faces());
        this.own = true;
        this.modCount++;
        return this.faces;
    }

    @Override public Face get(int index) { return this.faces().get(index); }
    @Override public int size() { return this.faces().size(); }
    @Override public Face set(int index, Face face) { return this.writable().set(index, face); }
    @Override public void add(int index, Face face) { this.writable().add(index, face); }
    @Override public Face remove(int index) { return this.writable().remove(index); }
}
