package jp.ngt.rtm.modelpack.state;

/** 値の制限 */
public interface IDataFilter {
    boolean check(Object data);
}
