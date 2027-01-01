package jp.ngt.rtm.render;

/** 点ごとの {x, y, z, yaw, pitch, roll} */
public record RailRenderGeometry(float[][] positions, int logicalSampleCount, int[] logicalIndices, boolean allowsEmpty) {
    public float[][] getPositions() {
        return this.positions;
    }

    public int getLogicalSampleCount() {
        return this.logicalSampleCount;
    }

    public int[] getLogicalIndices() {
        return this.logicalIndices;
    }

    public boolean getAllowsEmpty() {
        return this.allowsEmpty;
    }
}
