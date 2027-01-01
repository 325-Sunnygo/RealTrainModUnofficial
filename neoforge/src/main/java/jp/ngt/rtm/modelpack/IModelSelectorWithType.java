package jp.ngt.rtm.modelpack;

/** 同じ種類だけを選べる物 */
public interface IModelSelectorWithType extends IModelSelector {
    String getSubType();
}
