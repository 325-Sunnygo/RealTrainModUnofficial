package jp.ngt.mccompat.forge;

/** 旧 NetworkRegistry */
public enum NetworkRegistry {
    INSTANCE;

    public SimpleNetworkWrapper newSimpleChannel(String name) {
        return SimpleNetworkWrapper.channel(name);
    }

    /** 送る範囲 */
    public static final class TargetPoint {
        public final int dimension;
        public final double x, y, z, range;

        public TargetPoint(int dimension, double x, double y, double z, double range) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.range = range;
        }
    }
}
