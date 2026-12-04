package jp.ngt.rtm.render;

/** jp.ngt.rtm.render.MCModelRenderer */
@SuppressWarnings("unused")
public class MCModelRenderer extends VehiclePartsRenderer {
    private boolean light;
    private boolean alphaBlend;

    public MCModelRenderer(String... par1) {
        super(par1);
    }

    public void init(Object par1, ModelObject par2) {
        super.init(par1, par2);
        if (par2 != null) {
            this.light = par2.light;
            this.alphaBlend = par2.alphaBlend;
        }
    }

    @Override
    public void render(Object entity, int pass, float par3) {
        if ((!this.light && pass >= 2) || (!this.alphaBlend && pass == 1)) {
            return;
        }
        if (this.modelObj != null) {
            this.modelObj.renderWithTexture(entity, pass, par3);
        }
    }
}
