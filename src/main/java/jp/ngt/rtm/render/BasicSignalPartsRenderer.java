package jp.ngt.rtm.render;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import jp.ngt.ngtlib.renderer.GL11Facade;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** 本家 BasicSignalPartsRenderer。rendererPath の無い信号機。 */
public class BasicSignalPartsRenderer extends SignalPartsRenderer {
    /** SignalLevel.HIGH_SPEED_PROCEED.level */
    private static final int HIGH_SPEED_PROCEED = 6;
    /** 消灯しているライトの明るさ */
    private static final float UNLIT = 0.0625F;

    private final Parts fixture;
    private final Parts body;
    private final Vec3 bodyPos;
    private final boolean rotateBody;
    private final List<InstalledObjectDefinition.LightParts> lights;
    /** lights と同じ並び */
    private final Parts[] lightParts;
    /** [点灯中の番号 + 1][番号]: 消灯として描く部品。同じ部品名が点灯側にある物は除く。 */
    private final Parts[][] unlitParts;

    public BasicSignalPartsRenderer(InstalledObjectDefinition config, String... args) {
        super(args);
        this.fixture = parts(config.getFixtureObjects());
        this.body = parts(config.getRenderObjects());
        this.bodyPos = config.getScriptBodyPos();
        this.rotateBody = config.isRotateBody();
        this.lights = config.getSignalLights();
        int count = this.lights.size();
        this.lightParts = new Parts[count];
        this.unlitParts = new Parts[count + 1][count];
        for (int i = 0; i < count; i++) {
            this.lightParts[i] = parts(this.lights.get(i).parts());
        }
        for (int lit = -1; lit < count; lit++) {
            List<String> excluded = lit < 0 ? List.of() : this.lights.get(lit).parts();
            for (int i = 0; i < count; i++) {
                this.unlitParts[lit + 1][i] = parts(this.lights.get(i).parts().stream()
                    .filter(name -> !excluded.contains(name)).toList());
            }
        }
    }

    private static Parts parts(List<String> names) {
        return new Parts(names.toArray(new String[0]));
    }

    @Override
    public void render(Object entity, int pass, float partialTick) {
        this.currentPass = pass;
        GL11Facade.glPushMatrix();
        if (pass == RenderPass.NORMAL.id) {
            this.fixture.render(this);
        }
        if (this.rotateBody) {
            float yaw = this.getRotation(entity) - this.getBlockDirection(entity);
            GL11Facade.glTranslatef((float) this.bodyPos.x, (float) this.bodyPos.y, (float) this.bodyPos.z);
            GL11Facade.glRotatef(yaw, 0.0F, 1.0F, 0.0F);
            GL11Facade.glTranslatef((float) -this.bodyPos.x, (float) -this.bodyPos.y, (float) -this.bodyPos.z);
        }
        if (pass == RenderPass.NORMAL.id) {
            this.body.render(this);
        } else if (pass == RenderPass.LIGHT.id) {
            this.renderLights(entity);
        }
        GL11Facade.glPopMatrix();
    }

    private void renderLights(Object entity) {
        int lit = this.findLit(Math.min(this.getSignal(entity), HIGH_SPEED_PROCEED));
        if (lit >= 0) {
            int interval = this.lights.get(lit).interval();
            if (interval > 0 && (this.getTick(entity) / interval) % 2 != 0) {
                lit = -1;
            }
        }
        if (lit >= 0) {
            this.lightParts[lit].render(this);
        }
        GL11Facade.glColor4f(UNLIT, UNLIT, UNLIT, 1.0F);
        for (Parts parts : this.unlitParts[lit + 1]) {
            parts.render(this);
        }
        GL11Facade.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int findLit(int signal) {
        for (int i = 0; signal > 0 && i < this.lights.size(); i++) {
            if (signal <= this.lights.get(i).signalLevel()) {
                return i;
            }
        }
        return -1;
    }
}
