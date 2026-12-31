package jp.ngt.rtm.modelpack;

/** モデルを選べる物 */
public interface IModelSelector {

    Object getResourceState();

    default String getModelType() {
        return "";
    }

    String getModelName();

    void setModelName(String name);

    default int[] getPos() {
        return new int[]{0, 0, 0};
    }

    default boolean closeGui(String guiName, Object state) {
        return false;
    }

    Object getModelSet();
}
