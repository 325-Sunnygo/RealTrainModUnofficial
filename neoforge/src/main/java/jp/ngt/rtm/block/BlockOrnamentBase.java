package jp.ngt.rtm.block;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;

/** 飾り */
public abstract class BlockOrnamentBase extends BlockInstalled {
    protected BlockOrnamentBase(InstalledObjectCategory category, float hardness, float resistance) {
        super(category, hardness, resistance);
    }
}
