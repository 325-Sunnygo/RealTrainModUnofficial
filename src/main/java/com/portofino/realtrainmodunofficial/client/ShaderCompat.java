package com.portofino.realtrainmodunofficial.client;

import java.lang.reflect.Method;

/** Optional Iris/Oculus pack detection. */
public final class ShaderCompat {
    private static Boolean available;
    private static Object irisApiInstance;
    private static Method isShaderPackInUse;
    private static Method isRenderingShadowPass;
    private static java.lang.invoke.MethodHandle levelFlag;

    private ShaderCompat() {}

    /** 1 frame 1 result check rendering from */
    private static boolean cachedActive;
    /** ON/OFF check */
    private static int epoch;

    /** frame 1 call #epoch */
    public static void refresh() {
        // A secondary sky view temporarily uses Iris's vani…
        if(com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer.rendering())return;
        boolean now = isShaderPackInUse();
        if (now != cachedActive) {
            cachedActive = now;
            epoch++;
        }
    }

    /** #refresh enabled ( ) */
    public static boolean active() {
        return cachedActive&&!com.portofino.realtrainmodunofficial.client.mirror.IrisMirrorView.vanillaView();
    }

    /** 影 mod の影用の描画中か。影に出ない物 (灯火・表示など) を省くために使う。 */
    public static boolean shadowPass() {
        if (!active()) {
            return false;
        }
        try {
            return (boolean) isRenderingShadowPass.invoke(irisApiInstance);
        } catch (Throwable t) {
            return false;
        }
    }

    /** 影 mod のシェーダーで世界を描いている最中か (GUI の中では false)。 */
    public static boolean renderingLevel() {
        if (!active() || levelFlag == null) {
            return false;
        }
        try {
            return (boolean) levelFlag.invokeExact();
        } catch (Throwable t) {
            return false;
        }
    }

    public static int epoch() {
        return epoch;
    }

    public static boolean isShaderPackInUse() {
        try {
            if (available == null) {
                init();
            }
            if (!available) {
                return false;
            }
            Object result = isShaderPackInUse.invoke(irisApiInstance);
            return result instanceof Boolean && (Boolean) result;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void init() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            irisApiInstance = api.getMethod("getInstance").invoke(null);
            isShaderPackInUse = api.getMethod("isShaderPackInUse");
            isRenderingShadowPass = api.getMethod("isRenderingShadowPass");
            available = irisApiInstance != null;
            levelFlag = java.lang.invoke.MethodHandles.publicLookup().findStaticGetter(
                Class.forName("net.irisshaders.iris.vertices.ImmediateState"), "isRenderingLevel", boolean.class);
        } catch (Throwable t) {
            available = irisApiInstance != null && isRenderingShadowPass != null;
        }
    }
}
