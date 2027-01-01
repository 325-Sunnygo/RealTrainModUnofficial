package jp.ngt.ngtlib.renderer;

import java.util.Comparator;

/** 四角を遠い順に並べる (1.12.2)。頂点 1 つは 8 個 */
public final class QuadComparator implements Comparator<Integer> {
    private final int[] buffer;
    private final float x, y, z;

    public QuadComparator(int[] buf, float x, float y, float z) {
        this.buffer = buf;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    private float distance(int quad) {
        float sumX = 0.0F, sumY = 0.0F, sumZ = 0.0F;
        for (int i = 0; i < 4; i++) {
            sumX += Float.intBitsToFloat(this.buffer[quad + i * 8]) - this.x;
            sumY += Float.intBitsToFloat(this.buffer[quad + i * 8 + 1]) - this.y;
            sumZ += Float.intBitsToFloat(this.buffer[quad + i * 8 + 2]) - this.z;
        }
        return (sumX * sumX + sumY * sumY + sumZ * sumZ) * 0.0625F;
    }

    @Override
    public int compare(Integer par1, Integer par2) {
        return Float.compare(this.distance(par2), this.distance(par1));
    }
}
