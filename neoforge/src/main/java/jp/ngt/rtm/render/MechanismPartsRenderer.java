package jp.ngt.rtm.render;

/** 歯車などの描画 (1.12.2) */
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
