package jp.ngt.rtm.electric;

/** コネクタを挿せるブロック */
public interface IBlockConnective {
    default boolean canConnect(Object world, int x, int y, int z) {
        return true;
    }
}
