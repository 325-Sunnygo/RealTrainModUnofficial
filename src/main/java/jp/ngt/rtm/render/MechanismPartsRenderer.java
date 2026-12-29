package jp.ngt.rtm.render;

/**
 * 1.12 RTM 由来 MechanismPartsRenderer 互換クラス。
 * RenderGear.js 等の歯車・機構スクリプトの renderClass として機能する。
 */
public class MechanismPartsRenderer extends TileEntityPartsRenderer {
    public MechanismPartsRenderer() {
        super();
    }

    public MechanismPartsRenderer(String... args) {
        super(args);
    }

    public float getRotation(Object entity, float partialTicks) {
        if (entity == null) {
            return 0.0F;
        }
        try {
            var m = entity.getClass().getMethod("getRotation", float.class);
            Object r = m.invoke(entity, partialTicks);
            if (r instanceof Number n) return n.floatValue();
        } catch (Throwable ignored) {
        }
        return (getSystemTime() % 36000L) * 0.01F;
    }

    public float getSpeed(Object entity) {
        if (entity == null) {
            return 0.0F;
        }
        try {
            var m = entity.getClass().getMethod("getSpeed");
            Object r = m.invoke(entity);
            if (r instanceof Number n) return n.floatValue();
        } catch (Throwable ignored) {
        }
        return 0.0F;
    }

    public boolean isPowered(Object entity) {
        if (entity == null) {
            return false;
        }
        try {
            var m = entity.getClass().getMethod("isPowered");
            Object r = m.invoke(entity);
            if (r instanceof Boolean b) return b;
        } catch (Throwable ignored) {
        }
        return false;
    }
}
