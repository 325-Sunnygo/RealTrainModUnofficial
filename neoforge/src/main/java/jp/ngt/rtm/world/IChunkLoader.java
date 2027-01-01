package jp.ngt.rtm.world;

/** 周りを読み込み続ける物 */
public interface IChunkLoader {
    boolean isChunkLoaderEnable();

    void forceChunkLoading(int chunkX, int chunkZ);

    void forceChunkLoading();
}
