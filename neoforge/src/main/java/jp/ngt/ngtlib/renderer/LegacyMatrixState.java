package jp.ngt.ngtlib.renderer;

import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** 固定機能の行列スタック */
public final class LegacyMatrixState {
    private static final int MODELVIEW = 5888, PROJECTION = 5889, TEXTURE = 5890, TEXTURE0 = 33984;

    /** 一番上が今の行列。下ろした分は使い回す */
    private static final class Stack {
        final ArrayList<Matrix4f> entries = new ArrayList<>();
        int top;

        Stack() { entries.add(new Matrix4f()); }

        Matrix4f current() { return entries.get(top); }

        void push() {
            if (++top == entries.size()) entries.add(new Matrix4f());
            entries.get(top).set(entries.get(top - 1));
        }

        void clear() {
            top = 0;
            entries.get(0).identity();
        }
    }

    private final GLRecorder recorder;
    /** モデル、投影、画像の番号ごと */
    private Stack[] stacks = {new Stack(), new Stack(), new Stack()};
    public int mode = MODELVIEW, activeTexture = TEXTURE0;
    public final Map<Integer, Integer> textureBindings = new HashMap<>(), textureEnvironments = new HashMap<>();
    public final Map<Integer, Boolean> textureEnabled = new HashMap<>();
    public final Map<Integer, float[]> textureCoords = new HashMap<>();
    public boolean[] colorMask = {true, true, true, true};

    LegacyMatrixState(GLRecorder recorder) { this.recorder = recorder; }

    public void clear() {
        mode = MODELVIEW;
        activeTexture = TEXTURE0;
        for (Stack stack : stacks) if (stack != null) stack.clear();
        textureBindings.clear();
        textureEnvironments.clear();
        textureEnabled.clear();
        textureCoords.clear();
        colorMask = new boolean[]{true, true, true, true};
    }

    private Stack stack(int mode) {
        int index = mode == MODELVIEW ? 0 : mode == PROJECTION ? 1 : 2 + activeTexture - TEXTURE0;
        if (index >= stacks.length) stacks = Arrays.copyOf(stacks, index + 1);
        if (stacks[index] == null) stacks[index] = new Stack();
        return stacks[index];
    }

    Matrix4f modelView() { return stacks[0].current(); }
    public Matrix4f current() { return stack(mode).current(); }

    public float[] get(int query) {
        return stack(query == 2983 ? PROJECTION : query == 2984 ? TEXTURE : MODELVIEW).current().get(new float[16]);
    }

    public int depth(int target) { return 1 + stack(target).top; }

    public void load(Matrix4f matrix) {
        current().set(matrix);
        emit();
    }

    public void multiply(Matrix4f matrix) {
        current().mul(matrix);
        emit();
    }

    public void push() {
        stack(mode).push();
        if (mode == MODELVIEW) recorder.push();
    }

    public void pop() {
        Stack stack = stack(mode);
        if (stack.top == 0) throw new IllegalStateException("glPopMatrix without glPushMatrix");
        stack.top--;
        if (mode == MODELVIEW) recorder.pop();
        else emit();
    }

    private void emit() {
        float[] values = current().get(new float[16]);
        if (mode == MODELVIEW) recorder.loadMatrix(values);
        else if (mode == PROJECTION) recorder.projection(values);
    }

    /** 画像の行列を掛けた UV */
    public float[] uv(float u, float v) {
        var moved = stack(TEXTURE).current().transform(new Vector4f(u, v, 0, 1));
        return new float[]{moved.x / moved.w, moved.y / moved.w};
    }
}
