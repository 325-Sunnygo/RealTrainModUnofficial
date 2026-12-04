package jp.ngt.rtm.render;

import jp.ngt.ngtlib.renderer.GL11Facade;

/** jp.ngt.rtm.render.BasicSignalPartsRenderer */
@SuppressWarnings("unused")
public class BasicSignalPartsRenderer extends SignalPartsRenderer {

    public BasicSignalPartsRenderer(String... args) {
        super(args);
    }

    public BasicSignalPartsRenderer(Object cfg, String... args) {
        super(args);
    }

    @Override
    public void render(Object entity, int pass, float par3) {
        GL11Facade.glPushMatrix();
        if (this.modelObj != null) {
            this.modelObj.renderWithTexture(entity, pass, par3);
        }
        GL11Facade.glPopMatrix();
    }
}
