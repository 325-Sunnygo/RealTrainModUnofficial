package jp.ngt.ngtlib.math;

/** 整数の箱 */
public class AABBInt {
    public int minX, minY, minZ;
    public int maxX, maxY, maxZ;

    /** 1.12.2 */
    @FunctionalInterface
    public interface RepeatFunc {
        void processing(int x, int y, int z, int index);
    }

    public AABBInt(int sizeX, int sizeY, int sizeZ) {
        this(0, 0, 0, sizeX, sizeY, sizeZ);
    }

    /** 中の全部の場所 */
    public void repeat(RepeatFunc func) {
        int count = 0;
        for (int x = this.minX; x < this.maxX; x++) {
            for (int y = this.minY; y < this.maxY; y++) {
                for (int z = this.minZ; z < this.maxZ; z++) {
                    func.processing(x, y, z, count++);
                }
            }
        }
    }

    public AABBInt(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    public boolean isCollided(AABBInt other) {
        return this.minX < other.maxX && this.maxX > other.minX && this.minY < other.maxY && this.maxY > other.minY
            && this.minZ < other.maxZ && this.maxZ > other.minZ;
    }

    public int sizeX() {
        return this.maxX - this.minX;
    }

    public int sizeY() {
        return this.maxY - this.minY;
    }

    public int sizeZ() {
        return this.maxZ - this.minZ;
    }
}
