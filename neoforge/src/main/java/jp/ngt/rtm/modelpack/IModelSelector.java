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

    /** 選び終わった時。true なら画面を閉じてサーバーへ送る */
    default boolean closeGui(String name, Object state) {
        return true;
    }

    Object getModelSet();

    /** 1.12.2: 変えた中身を画面側に送る */
    default void updateResourceState() {
        jp.ngt.ngtlib.network.PacketNBT.sendToClient(this);
    }

    default int[] getSelectorPos() {
        return this.getPos();
    }

    default boolean closeGui(Object state) {
        return this.closeGui("", state);
    }
}
