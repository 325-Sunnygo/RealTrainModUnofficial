package jp.ngt.rtm.electric;

/** jp.ngt.rtm.electric.TileEntityConnectorBase */
public abstract class TileEntityConnectorBase {

    /** modelName: / model (script reflection */
    protected String modelName = "";

    public String getModelName() {
        return this.modelName;
    }

    public void setModelName(String name) {
        this.modelName = name == null ? "" : name;
    }

    /** getDefaultName: model */
    public String getDefaultName() {
        return "";
    }

    public String getModelType() {
        return "ModelConnector";
    }

    public Object getModelSet() {
        return jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getModelSet(this.getModelType(), this.getModelName());
    }

    /** wirePos: position (block from ) */
    public jp.ngt.ngtlib.math.Vec3 wirePos = jp.ngt.ngtlib.math.Vec3.ZERO;

    public jp.ngt.ngtlib.math.Vec3 getWirePos() {
        return this.wirePos;
    }

    /** updateWirePos: set wirePos block coordinates */
    public void updateWirePos(Object cfg) {
    }

    public boolean closeGui(String par1, Object par2) {
        return true;
    }

}
