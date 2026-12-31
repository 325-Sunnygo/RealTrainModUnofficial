package jp.ngt.rtm.entity;

import net.minecraft.util.Mth;

/** 列車の姿勢の再生。2 ティック遅らせて揺れを吸う */
public final class ClientMotionBuffer {
    /** 車体・前台車・後台車の {yaw, pitch, roll} */
    public static final int ANGLES = 9;
    public static final int BOGIE = 3;

    private static final int CAPACITY = 24;
    private static final double TICK_NANOS = 50.0D * 1000000.0D;
    private static final double DELAY_TICKS = 2.0D;

    private final double[][] position = new double[CAPACITY][3];
    private final float[][] angle = new float[CAPACITY][ANGLES];
    private int head;
    private int size;
    /** 受け取った数 */
    private long received;
    /** 再生位置 */
    private double playhead;
    private long lastSampleNanos;

    public double outX, outY, outZ;
    public final float[] out = new float[ANGLES];

    public void push(double x, double y, double z, float[] angles) {
        double[] p = this.position[this.head];
        p[0] = x;
        p[1] = y;
        p[2] = z;
        float[] next = this.angle[this.head];
        float[] last = this.size > 0 ? this.angle[index(this.size - 1)] : angles;
        for (int i = 0; i < ANGLES; i++) {
            // ±180 をまたいでも連続
            next[i] = last[i] + Mth.wrapDegrees(angles[i] - last[i]);
        }
        this.head = (this.head + 1) % CAPACITY;
        this.received++;
        if (this.size < CAPACITY) {
            this.size++;
        }
        if (this.size == 1) {
            this.playhead = this.received - 1;
            this.lastSampleNanos = System.nanoTime();
        }
    }

    public boolean isEmpty() {
        return this.size == 0;
    }

    private int index(int i) {
        return (this.head - this.size + i + CAPACITY * 2) % CAPACITY;
    }

    /** 届いていなければ false */
    public boolean sample() {
        if (this.size == 0) {
            return false;
        }
        long now = System.nanoTime();
        double newest = this.received - 1;
        double oldest = this.received - this.size;
        this.playhead += Mth.clamp((now - this.lastSampleNanos) / TICK_NANOS, 0.0D, 4.0D);
        this.playhead += (newest - DELAY_TICKS - this.playhead) * 0.05D;
        this.playhead = Mth.clamp(this.playhead, oldest, newest);
        this.lastSampleNanos = now;

        int from = Math.min((int) (this.playhead - oldest), Math.max(this.size - 2, 0));
        int to = Math.min(from + 1, this.size - 1);
        double f = this.playhead - oldest - from;
        double[] a = this.position[index(from)];
        double[] b = this.position[index(to)];
        if (from > 0 && to < this.size - 1) {
            double[] before = this.position[index(from - 1)];
            double[] after = this.position[index(to + 1)];
            this.outX = catmullRom(before[0], a[0], b[0], after[0], f);
            this.outY = catmullRom(before[1], a[1], b[1], after[1], f);
            this.outZ = catmullRom(before[2], a[2], b[2], after[2], f);
        } else {
            this.outX = a[0] + (b[0] - a[0]) * f;
            this.outY = a[1] + (b[1] - a[1]) * f;
            this.outZ = a[2] + (b[2] - a[2]) * f;
        }
        float[] r = this.angle[index(from)];
        float[] s = this.angle[index(to)];
        for (int i = 0; i < ANGLES; i++) {
            this.out[i] = (float) (r[i] + (s[i] - r[i]) * f);
        }
        return true;
    }

    private static double catmullRom(double p0, double p1, double p2, double p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return 0.5D * ((2.0D * p1)
            + (-p0 + p2) * t
            + (2.0D * p0 - 5.0D * p1 + 4.0D * p2 - p3) * t2
            + (-p0 + 3.0D * p1 - 3.0D * p2 + p3) * t3);
    }
}
