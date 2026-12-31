package jp.ngt.rtm.render;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.rtm.modelpack.cfg.SignalConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetSignal;
import jp.ngt.rtm.modelpack.modelset.ModelSetSignal.LightParts;

import java.util.ArrayList;
import java.util.List;

/** スクリプトの無い信号機 */
public class BasicSignalPartsRenderer extends SignalPartsRenderer {
    private static final int HIGH_SPEED_PROCEED = 6;

    private final SignalConfig config;
    public final LightParts[] lightParts;
    private final List<String> lit = new ArrayList<>();

    public BasicSignalPartsRenderer(SignalConfig config, String... args) {
        super(args);
        this.config = config;
        this.lightParts = ModelSetSignal.parseLightParts(config.lights == null ? new String[0] : config.lights);
    }

    @Override
    public void render(Object entity, int pass, float partialTick) {
        this.currentPass = pass;
        GL11Facade.glPushMatrix();
        this.lit.clear();
        PolygonModel model = this.modelObj.model;
        boolean smoothing = this.config.smoothing;
        if (pass == 0) model.renderOnly(smoothing, this.config.modelPartsFixture.objects);
        if (this.config.rotateBody) {
            float[] pos = this.config.modelPartsBody.pos;
            GL11Facade.glTranslatef(pos[0], pos[1], pos[2]);
            GL11Facade.glRotatef(this.getRotation(entity) - this.getBlockDirection(entity), 0.0F, 1.0F, 0.0F);
            GL11Facade.glTranslatef(-pos[0], -pos[1], -pos[2]);
        }
        if (pass == 0) {
            model.renderOnly(smoothing, this.config.modelPartsBody.objects);
        } else if (pass == 2) {
            int signal = Math.min(this.getSignal(entity), HIGH_SPEED_PROCEED);
            boolean found = false;
            for (LightParts light : this.lightParts) {
                if (found || signal <= 0 || signal > light.signalLevel) continue;
                found = true;
                // 点滅
                if (light.interval > 0 && this.getTick(entity) / light.interval % 2 != 0) continue;
                for (String name : light.parts) {
                    model.renderPart(smoothing, name);
                    this.lit.add(name);
                }
            }
            // 消えている灯
            GL11Facade.glColor4f(0.0625F, 0.0625F, 0.0625F, 1.0F);
            for (LightParts light : this.lightParts) {
                for (String name : light.parts) if (!this.lit.contains(name)) model.renderPart(smoothing, name);
            }
        }
        GL11Facade.glPopMatrix();
    }
}
