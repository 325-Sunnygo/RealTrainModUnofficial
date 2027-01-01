package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import jp.ngt.rtm.block.BlockMachineBase;

/** スピーカー */
public class BlockSpeaker extends BlockMachineBase implements IBlockConnective {
    public BlockSpeaker() {
        super(InstalledObjectCategory.SPEAKER, 1.0F, 5.0F);
    }
}
