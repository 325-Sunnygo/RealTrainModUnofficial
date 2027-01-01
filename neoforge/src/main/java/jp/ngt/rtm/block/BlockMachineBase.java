package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;

/** 機械 */
public abstract class BlockMachineBase extends BlockInstalled {
    protected BlockMachineBase(InstalledObjectCategory category, float hardness, float resistance) {
        super(category, hardness, resistance);
    }
}
