package jp.ngt.rtm.render;

import jp.ngt.rtm.rail.util.RailMap;

/** レールを描く点の並び */
public record RailRenderSamplePlan(RailMap source, int split, int startIndex, int endIndexExclusive, boolean isSectioned) {
    public RailMap getSource() {
        return this.source;
    }

    public int getSplit() {
        return this.split;
    }

    public int getStartIndex() {
        return this.startIndex;
    }

    public int getEndIndexExclusive() {
        return this.endIndexExclusive;
    }

    public int getLogicalSampleCount() {
        return this.split + 1;
    }

    public int getSampleCount() {
        return Math.max(0, this.endIndexExclusive - this.startIndex);
    }

    public double[] getRailPos(int index) {
        return this.source.getRailPos(this.split, index);
    }

    public double getRailHeight(int index) {
        return this.source.getRailHeight(this.split, index);
    }

    public float getRailYaw(int index) {
        return this.source.getRailYaw(this.split, index);
    }

    public float getRailPitch(int index) {
        return this.source.getRailPitch(this.split, index);
    }

    public float getRailRoll(int index) {
        return this.source.getRailRoll(this.split, index);
    }
}
