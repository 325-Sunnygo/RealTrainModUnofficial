package jp.ngt.rtm.entity;

/** 列車を映す時刻。全車が同じ時刻の姿勢になるので、車間はサーバーと同じ */
public final class MotionClock {
    public static final MotionClock CLIENT = new MotionClock();
    /** 届く間隔の揺れを吸う分だけ遅らせる */
    private static final double DELAY = 2.0D;

    private long newest;
    private boolean arrived;
    private double now;
    private int tick;

    /** この時刻の姿勢が届いた */
    public void arrive(long time) {
        // 大きく戻ったら別のワールド
        if (time > this.newest || time < this.newest - ClientMotionBuffer.CAPACITY) {
            this.newest = time;
        }
        this.arrived = true;
    }

    /** tick: 画面側の今の tick */
    public double at(int tick) {
        this.now += tick - this.tick;
        this.tick = tick;
        if (this.arrived) {
            this.arrived = false;
            double target = this.newest - DELAY;
            double late = target - this.now;
            this.now = Math.abs(late) > ClientMotionBuffer.CAPACITY ? target : Math.min(this.now + late * 0.05D, this.newest);
        }
        return this.now;
    }
}
