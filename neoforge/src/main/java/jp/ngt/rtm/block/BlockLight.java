package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;

/** 照明 */
public class BlockLight extends BlockMachineBase {
    public BlockLight() {
        super(InstalledObjectCategory.LIGHT, 1.0F, 5.0F);
    }
}
