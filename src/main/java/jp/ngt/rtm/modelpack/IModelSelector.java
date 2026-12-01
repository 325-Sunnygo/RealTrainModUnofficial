package jp.ngt.rtm.modelpack;

/** jp.ngt.rtm.modelpack.IModelSelector */
public interface IModelSelector {

    /** getResourceState */
    Object getResourceState();

    /** getModelType ("ModelTrain" ) */
    default String getModelType() {
        return "";
    }

    /** getModelName */
    String getModelName();

    /** setModelName */
    void setModelName(String name);

    /** getPos {x,y,z} {entityId,-1,0} */
    default int[] getPos() {
        return new int[]{0, 0, 0};
    }

    /** closeGui( / GUI) if */
    default boolean closeGui(String guiName, Object state) {
        return false;
    }

    /** getModelSet RTMU ModelSetCompat (= ModelSetB */
    Object getModelSet();
}
