package jp.ngt.rtm.modelpack;

import jp.ngt.rtm.modelpack.cfg.DataFormConfig;

/** 入力画面を持つ物 */
public interface DataFormProvider extends IModelSelector {
    /** 無ければ null */
    DataFormConfig getDataFormConfig();

    String getDataFormPermission();
}
