package jp.ngt.rtm.entity.train;

import jp.ngt.ngtlib.renderer.model.MCModel;

/** 箱で作る列車。箱は init で足す */
public abstract class ModelTrainBase extends MCModel {
    public ModelTrainBase() {
        this(1024, 1024);
    }

    /** 大きさは使わない (本家) */
    public ModelTrainBase(int width, int height) {
        this.init();
    }

    public abstract void init();
}
