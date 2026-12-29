package jp.ngt.rtm.render;

/**
 * 1.12 RTM 由来 FirearmPartsRenderer 互換クラス。
 * RenderPhalanx.js 等の砲塔・火器スクリプトの renderClass として機能する。
 */
public class FirearmPartsRenderer extends EntityPartsRenderer {
    public FirearmPartsRenderer() {
        super();
    }

    public FirearmPartsRenderer(String... args) {
        super(args);
    }

    public float getYaw(Object entity) {
        return readFloatMethod(entity, "getYaw", 0.0F);
    }

    public float getPitch(Object entity) {
        return readFloatMethod(entity, "getPitch", 0.0F);
    }

    public float getRecoil(Object entity) {
        return readFloatMethod(entity, "getRecoil", 0.0F);
    }

    public int getFireCount(Object entity) {
        if (entity == null) {
            return 0;
        }
        try {
            var m = entity.getClass().getMethod("getFireCount");
            Object r = m.invoke(entity);
            if (r instanceof Number n) return n.intValue();
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private static float readFloatMethod(Object entity, String name, float fallback) {
        if (entity == null) {
            return fallback;
        }
        try {
            var m = entity.getClass().getMethod(name);
            Object r = m.invoke(entity);
            if (r instanceof Number n) return n.floatValue();
        } catch (Throwable ignored) {
        }
        return fallback;
    }
}
