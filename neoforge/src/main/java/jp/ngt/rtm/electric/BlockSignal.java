package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.rtm.block.BlockInstalled;

/** 信号機 */
public class BlockSignal extends BlockInstalled implements IBlockConnective {
    public BlockSignal() {
        super(InstalledObjectCategory.SIGNAL, 1.0F, 5.0F);
    }

    /** 元のブロック */
    public Object getRenderBlock(Object world, int x, int y, int z) {
        return jp.ngt.ngtlib.block.BlockUtil.getTileEntity(world, x, y, z) instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity tile
            ? tile.getRenderBlock() : null;
    }
}
