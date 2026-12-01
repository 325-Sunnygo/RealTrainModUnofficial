package jp.ngt.rtm.entity;

import net.minecraft.util.Mth;

/** client position delaybuffer */
public final class ClientMotionBuffer {

    /** count 1 tick 1 1 seconds */
    private static final int CAPACITY = 24;

    /** 1 tick length ( seconds) */
    private static final double TICK_NANOS = 50.0D * 1000000.0D;

    /** tick rear play 2 tick (100ms) */
    private static double delayTicks = 2.0D;

    public static void setDelayMillis(int millis) {
        delayTicks = Math.max(0.0D, Math.min(300.0D, (double) millis)) / 50.0D;
    }

    public static int getDelayMillis() {
        return (int) Math.round(delayTicks * 50.0D);
    }

    private final double[] x = new double[CAPACITY];
    private final double[] y = new double[CAPACITY];
    private final double[] z = new double[CAPACITY];
    private final float[] yaw = new float[CAPACITY];
    private final float[] pitch = new float[CAPACITY];
    private final float[] roll = new float[CAPACITY];
    /** position */
    private int head;
    /** count */
    private int size;
    /** to count i number = totalPushed − size + i */
    private long totalPushed;
    /** play ( number count) */
    private double playhead;
    private long lastSampleNanos;
    private boolean started;

    // result
    public double outX, outY, outZ;
    public float outYaw, outPitch, outRoll;

    /** packet ( ) */
    public void push(double px, double py, double pz, float pyaw, float ppitch, float proll) {
        this.x[this.head] = px;
        this.y[this.head] = py;
        this.z[this.head] = pz;
        // angle front value decompress (179→−179 )
        if (this.size > 0) {
            int last = (this.head - 1 + CAPACITY) % CAPACITY;
            this.yaw[this.head] = this.yaw[last] + Mth.wrapDegrees(pyaw - this.yaw[last]);
            this.pitch[this.head] = this.pitch[last] + Mth.wrapDegrees(ppitch - this.pitch[last]);
            this.roll[this.head] = this.roll[last] + Mth.wrapDegrees(proll - this.roll[last]);
        } else {
            this.yaw[this.head] = pyaw;
            this.pitch[this.head] = ppitch;
            this.roll[this.head] = proll;
        }
        this.head = (this.head + 1) % CAPACITY;
        this.totalPushed++;
        if (this.size < CAPACITY) {
            this.size++;
        }
    }

    /** new position movementpacket float sync (en… */
    public void setLatestRotation(float pyaw, float ppitch, float proll) {
        if (this.size == 0) {
            return;
        }
        int last = (this.head - 1 + CAPACITY) % CAPACITY;
        float base = this.size >= 2 ? this.yaw[(this.head - 2 + CAPACITY) % CAPACITY] : pyaw;
        this.yaw[last] = base + Mth.wrapDegrees(pyaw - base);
        float basePitch = this.size >= 2 ? this.pitch[(this.head - 2 + CAPACITY) % CAPACITY] : ppitch;
        this.pitch[last] = basePitch + Mth.wrapDegrees(ppitch - basePitch);
        float baseRoll = this.size >= 2 ? this.roll[(this.head - 2 + CAPACITY) % CAPACITY] : proll;
        this.roll[last] = baseRoll + Mth.wrapDegrees(proll - baseRoll);
    }

    public int size() {
        return this.size;
    }

    public void clear() {
        this.size = 0;
        this.head = 0;
        this.started = false;
    }

    private int idx(int i) {
        return (this.head - this.size + i + CAPACITY * 2) % CAPACITY;
    }

    /** play state out* */
    public boolean sample() {
        if (this.size < 2) {
            return false;
        }
        long now = System.nanoTime();
        double newest = this.totalPushed - 1;
        double oldest = this.totalPushed - this.size;
        double desired = newest - delayTicks;

        if (!this.started) {
            this.started = true;
            this.playhead = desired;
            this.lastSampleNanos = now;
        } else {
            double dt = (now - this.lastSampleNanos) / TICK_NANOS;
            this.lastSampleNanos = now;
            // (pause prevent)
            this.playhead += Math.max(0.0D, Math.min(4.0D, dt));
            // Comment translated.
            this.playhead += (desired - this.playhead) * 0.05D;
        }
        // range from ( )
        this.playhead = Math.max(oldest, Math.min(newest, this.playhead));

        int i1i = (int) Math.floor(this.playhead - oldest);
        i1i = Math.max(0, Math.min(this.size - 2, i1i));
        double f = (this.playhead - oldest) - i1i;
        f = Math.max(0.0D, Math.min(1.0D, f));
        int i1 = idx(i1i);
        int i2 = idx(i1i + 1);

        // angle angle
        this.outYaw = (float) (this.yaw[i1] + (this.yaw[i2] - this.yaw[i1]) * f);
        this.outPitch = (float) (this.pitch[i1] + (this.pitch[i2] - this.pitch[i1]) * f);
        this.outRoll = (float) (this.roll[i1] + (this.roll[i2] - this.roll[i1]) * f);

        // position frontrear 1 Catmull-Rom
        if (i1i - 1 >= 0 && i1i + 2 <= this.size - 1) {
            int i0 = idx(i1i - 1);
            int i3 = idx(i1i + 2);
            this.outX = catmullRom(this.x[i0], this.x[i1], this.x[i2], this.x[i3], f);
            this.outY = catmullRom(this.y[i0], this.y[i1], this.y[i2], this.y[i3], f);
            this.outZ = catmullRom(this.z[i0], this.z[i1], this.z[i2], this.z[i3], f);
        } else {
            this.outX = this.x[i1] + (this.x[i2] - this.x[i1]) * f;
            this.outY = this.y[i1] + (this.y[i2] - this.y[i1]) * f;
            this.outZ = this.z[i1] + (this.z[i2] - this.z[i1]) * f;
        }
        return true;
    }

    private void set(int i) {
        this.outX = this.x[i];
        this.outY = this.y[i];
        this.outZ = this.z[i];
        this.outYaw = this.yaw[i];
        this.outPitch = this.pitch[i];
        this.outRoll = this.roll[i];
    }

    /** Catmull-Rom p1→p2 frontrear */
    private static double catmullRom(double p0, double p1, double p2, double p3, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return 0.5D * ((2.0D * p1)
            + (-p0 + p2) * t
            + (2.0D * p0 - 5.0D * p1 + 4.0D * p2 - p3) * t2
            + (-p0 + 3.0D * p1 - 3.0D * p2 + p3) * t3);
    }
}
