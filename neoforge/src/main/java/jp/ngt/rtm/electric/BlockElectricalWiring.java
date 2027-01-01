package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.rtm.block.BlockInstalled;

/** 配線できるブロック */
public abstract class BlockElectricalWiring extends BlockInstalled implements IBlockConnective {
    protected BlockElectricalWiring(InstalledObjectCategory category, float hardness, float resistance) {
        super(category, hardness, resistance);
    }

    @Override
    public boolean canConnect(Object world, int x, int y, int z) {
        return false;
    }
}
