package com.portofino.realtrainmodunofficial.client.render.gpu;

import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL31;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.TreeMap;

/** 全モデル共有の静的バッファ */
final class Arena {
    private final int unit;
    private final TreeMap<Integer, Integer> free = new TreeMap<>();
    private int buffer, capacity, end;
    private long used;
    /** GL 名が変わるたびに増える */
    int generation;

    Arena(int unit) { this.unit = unit; }

    int name() { return buffer; }
    long usedBytes() { return used * unit; }
    long capacityBytes() { return (long) capacity * unit; }

    int allocate(int count) {
        used += count;
        Map.Entry<Integer, Integer> best = null;
        for (var hole : free.entrySet())
            if (hole.getValue() >= count && (best == null || hole.getValue() < best.getValue())) best = hole;
        if (best != null) {
            int start = best.getKey(), size = best.getValue();
            free.remove(start);
            if (size > count) free.put(start + count, size - count);
            return start;
        }
        int start = end;
        reserve(Math.addExact(end, count));
        end += count;
        return start;
    }

    void release(int start, int count) {
        if (count == 0) return;
        used -= count;
        var before = free.floorEntry(start);
        if (before != null && before.getKey() + before.getValue() == start) {
            start = before.getKey();
            count += before.getValue();
        }
        var after = free.get(start + count);
        if (after != null) {
            free.remove(start + count);
            count += after;
        }
        if (start + count == end) {
            end = start;
            free.remove(start);
        } else {
            free.put(start, count);
        }
    }

    /** 別の Arena に合わせて広げる時も使う */
    void reserve(int needed) {
        if (needed <= capacity) return;
        int grown = (int) Math.min(Integer.MAX_VALUE, Math.max(needed, Math.max((8L << 20) / unit, capacity * 3L / 2)));
        int next = GL15.glGenBuffers();
        // VAO に影響しないバインド先
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, next);
        GL15.glBufferData(GL31.GL_COPY_WRITE_BUFFER, (long) grown * unit, GL15.GL_STATIC_DRAW);
        if (buffer != 0) {
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER, buffer);
            GL31.glCopyBufferSubData(GL31.GL_COPY_READ_BUFFER, GL31.GL_COPY_WRITE_BUFFER, 0, 0, (long) capacity * unit);
            GL15.glBindBuffer(GL31.GL_COPY_READ_BUFFER, 0);
            GL15.glDeleteBuffers(buffer);
        }
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, 0);
        buffer = next;
        capacity = grown;
        generation++;
    }

    void upload(int start, ByteBuffer data) {
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, buffer);
        GL15.glBufferSubData(GL31.GL_COPY_WRITE_BUFFER, (long) start * unit, data);
        GL15.glBindBuffer(GL31.GL_COPY_WRITE_BUFFER, 0);
    }

    void delete() {
        if (buffer != 0) GL15.glDeleteBuffers(buffer);
        buffer = capacity = end = 0;
        used = 0;
        free.clear();
        generation++;
    }
}
