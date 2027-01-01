package jp.ngt.rtm.render;

/** スクリプトの無いモデルをそのまま描く (1.12.2) */
public class MCVehicleRenderer extends VehiclePartsRenderer {
    public MCVehicleRenderer(String... par1) {
        super(par1);
    }

    @Override
    public void render(Object entity, int pass, float partialTick) {
        ModelObject object = this.getModelObject();
        if (object != null && (pass < 2 || object.light) && (pass != 1 || object.alphaBlend)) {
            this.currentPass = pass;
            object.model.renderAll(false);
        }
    }
}
