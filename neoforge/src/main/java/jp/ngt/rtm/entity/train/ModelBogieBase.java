package jp.ngt.rtm.entity.train;

import jp.ngt.ngtlib.renderer.model.MCModel;

/** 箱で作る台車。箱は init で足す */
public abstract class ModelBogieBase extends MCModel {
    public ModelBogieBase() {
        this(256, 256);
    }

    /** 大きさは使わない (本家) */
    public ModelBogieBase(int width, int height) {
        this.init();
    }

    public abstract void init();
}
