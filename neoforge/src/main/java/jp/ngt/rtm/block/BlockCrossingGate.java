package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;

/** 遮断機 */
public class BlockCrossingGate extends BlockMachineBase {
    public BlockCrossingGate() {
        super(InstalledObjectCategory.CROSSING, 1.0F, 5.0F);
    }
}
