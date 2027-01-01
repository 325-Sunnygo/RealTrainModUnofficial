package jp.ngt.ngtlib.world;

import jp.ngt.ngtlib.block.BlockSet;
import net.minecraft.world.level.BlockAndTintGetter;

/** NGTObject を世界として見る */
public interface IBlockAccessNGT extends BlockAndTintGetter {
    BlockSet getBlockSet(int x, int y, int z);
}
