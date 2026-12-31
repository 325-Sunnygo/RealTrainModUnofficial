package jp.ngt.rtm.render;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.rtm.modelpack.cfg.WireConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetWire;

/** 架線の描画 */
public class WirePartsRenderer extends TileEntityPartsRenderer {
    private boolean useScript = true;

    private WireConfig config = WireConfig.getDummy();

    @Override
    public void init(Object modelSet, Object modelObject) {
        if (modelSet instanceof ModelSetWire set) this.config = set.getConfig();
        super.init(modelSet, modelObject);
    }

    public WirePartsRenderer(String... par1) {
        super(par1);
    }

    public WirePartsRenderer(boolean useScript, String... args) {
        super(args);
        this.useScript = useScript;
    }

    public void renderWire(Object tile, Object connection, Object vec, float partialTicks, RenderPass pass) {
        this.renderWire(tile, connection, vec, partialTicks, pass.id);
    }

    @Deprecated
    public void renderWireDeflection2(Object tile, Object connection, Object vector, float partialTicks, int pass) {
        GLRecorder rec = GLRecorder.active();
        Vec3 target = toVec3(vector);
        if (rec == null || target == null || this.config.sectionLength <= 0.0F) return;
        double lx = Math.sqrt(target.getX() * target.getX() + target.getZ() * target.getZ());
        if (lx == 0.0D) {
            this.renderWireStraight(tile, connection, vector, partialTicks, pass, null);
            return;
        }
        double alpha = this.config.deflectionCoefficient * NGTMath.cos(target.getPitch())
                / Math.pow(1.0F + this.config.lengthCoefficient, lx);
        if (alpha == 0.0D) {
            this.renderWireStraight(tile, connection, vector, partialTicks, pass, null);
            return;
        }
        double a = (lx - target.getY() / (alpha * lx)) / 2.0D;
        rec.push();
        rec.rotate(target.getYaw(), 0.0F, 1.0F, 0.0F);
        for (double x = 0.0D; x < lx;) {
            double y = alpha * (x * x - 2.0D * a * x);
            double angle = Math.atan(2.0D * alpha * (x - a));
            rec.push();
            rec.translate(0.0F, (float) y, (float) x);
            rec.rotate((float) -Math.toDegrees(angle) + 90.0F, 1.0F, 0.0F, 0.0F);
            this.renderPartsOrModel(null);
            rec.pop();
            double step = Math.cos(angle) * this.config.sectionLength;
            if (!(step > 0.0D) || !Double.isFinite(step)) break;
            x += step;
        }
        rec.pop();
    }

    public void renderWire(Object tile, Object connection, Object vec, float partialTicks, int pass) {
        this.bindTexture(this.modelObj.textures[0].material.texture);
        this.renderWireStatic(tile, connection, vec, partialTicks, pass);
        this.renderWireDynamic(tile, connection, vec, partialTicks, pass);
    }

    public void renderWireStatic(Object tile, Object connection, Object vec, float partialTicks, int pass) {
        if (this.useScript) callWireScript("renderWireStatic", tile, connection, vec, partialTicks, pass);
    }

    public void renderWireDynamic(Object tile, Object connection, Object vec, float partialTicks, int pass) {
        if (this.useScript && this.script != null) {
            callWireScript("renderWireDynamic", tile, connection, vec, partialTicks, pass);
        } else if (pass == RenderPass.NORMAL.id) {
            if (this.config.deflectionCoefficient > 0.0F) {
                this.renderWireDeflection(tile, connection, vec, partialTicks, pass, null);
            } else {
                this.renderWireStraight(tile, connection, vec, partialTicks, pass, null);
            }
        }
    }

    private final java.util.Set<String> loggedFailures = new java.util.HashSet<>();

    private void callWireScript(String function, Object tile, Object connection, Object vec,
                                float partialTicks, int pass) {
        if (this.script == null) {
            return;
        }
        try {
            ScriptUtil.doScriptFunction(this.script, function, tile, connection, vec, partialTicks, pass);
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            if (cause instanceof NoSuchMethodException) {
                return;
            }
            String key = function + "|" + cause;
            if (this.loggedFailures.size() < 16 && this.loggedFailures.add(key)) {
                com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                    "[架線] スクリプトが落ちました {} script={}: {}",
                    function, this.scriptName == null ? "?" : this.scriptName, String.valueOf(cause));
            }
        }
    }

    public boolean shouldRenderObject(Object tile, int split, int index, int pass) {
        if (this.script == null) {
            return true;
        }
        Object result = ScriptUtil.doScriptIgnoreError(this.script, "shouldRenderObject", tile, split, index, pass);
        if (result instanceof Boolean b) {
            return b;
        }
        return true;
    }

    public void renderWireStraight(Object tile, Object connection, Object vecObj, float partialTicks, int pass, Parts parts) {
        GLRecorder rec = GLRecorder.active();
        Vec3 target = toVec3(vecObj);
        if (rec == null || target == null || this.config.sectionLength <= 0.0F) {
            return;
        }
        double length = target.length();
        int split = (int) Math.floor(length / (double) this.config.sectionLength);
        if (split < 1) {
            return;
        }
        float scaleY = (float) (length / (double) split / (double) this.config.sectionLength);

        rec.push();
        rec.rotate(target.getYaw() + 180.0F, 0.0F, 1.0F, 0.0F);
        rec.rotate(target.getPitch() - 90.0F, 1.0F, 0.0F, 0.0F);
        rec.scale(1.0F, scaleY, 1.0F);
        for (int i = 0; i < split; i++) {
            if (this.shouldRenderObject(tile, split, i, pass)) {
                this.renderPartsOrModel(parts);
            }
            rec.translate(0.0F, this.config.sectionLength, 0.0F);
        }
        rec.pop();
    }

    public void renderWireDeflection(Object tile, Object connection, Object vecObj, float partialTicks, int pass, Parts parts) {
        GLRecorder rec = GLRecorder.active();
        Vec3 target = toVec3(vecObj);
        if (rec == null || target == null || this.config.sectionLength <= 0.0F) {
            return;
        }
        double lx = Math.sqrt(target.getX() * target.getX() + target.getZ() * target.getZ());
        if (lx == 0.0D) {
            this.renderWireStraight(tile, connection, vecObj, partialTicks, pass, parts);
            return;
        }
        float pitch = target.getPitch();
        double ly = target.getY();
        float lc = 1.0F + this.config.lengthCoefficient;
        double alpha = (double) (this.config.deflectionCoefficient * NGTMath.cos(pitch)) / Math.pow((double) lc, lx);
        double a = (lx - ly / (alpha * lx)) / 2.0D;

        rec.push();
        rec.rotate(target.getYaw(), 0.0F, 1.0F, 0.0F);
        double x = 0.0D;
        for (int i = 0; x < lx && i < 4096; i++) {
            rec.push();
            double y = alpha * (x * x - 2.0D * a * x);
            double slope = 2.0D * alpha * (x - a);
            float dx = (float) Math.cos(Math.atan(slope)) * this.config.sectionLength * 0.99F;
            double nextX = x + (double) dx;
            double nextY = alpha * (nextX * nextX - 2.0D * a * nextX);
            double cX = (x + nextX) * 0.5D;
            double cY = (y + nextY) * 0.5D;
            float pitchC = -((float) Math.toDegrees(Math.atan2(nextY - y, nextX - x)));
            rec.translate(0.0F, (float) cY, (float) cX);
            rec.rotate(pitchC + 90.0F, 1.0F, 0.0F, 0.0F);
            rec.translate(0.0F, -this.config.sectionLength * 0.5F, 0.0F);
            if (this.shouldRenderObject(tile, 0, i, pass)) {
                this.renderPartsOrModel(parts);
            }
            rec.pop();
            if (dx <= 0.0F) {
                break;
            }
            x = nextX;
        }
        rec.pop();
    }

    private void renderPartsOrModel(Parts parts) {
        if (parts != null) {
            parts.render(this);
            return;
        }
        this.modelObj.model.renderAll(this.config.smoothing);
    }

    private static Vec3 toVec3(Object obj) {
        if (obj instanceof Vec3 v) {
            return v;
        }
        return null;
    }
}
