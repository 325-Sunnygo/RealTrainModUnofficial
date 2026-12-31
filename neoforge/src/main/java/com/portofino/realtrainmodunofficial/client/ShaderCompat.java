package com.portofino.realtrainmodunofficial.client;

import java.lang.reflect.Method;

/** Iris / Oculus の状態 */
public final class ShaderCompat {
    private static Boolean available;
    private static Object irisApiInstance;
    private static Method isShaderPackInUse;
    private static java.lang.invoke.MethodHandle isRenderingShadowPass;
    private static java.lang.invoke.MethodHandle tessellation;
    private static java.lang.invoke.MethodHandle entityId, blockId, itemId;
    public record VertexIds(int entity, int block, int item) {}

    /** Iris が頂点に書く 3 つの ID */
    public static VertexIds vertexIds() {
        if (entityId == null) return null;
        try {
            return new VertexIds((int) entityId.invokeExact(), (int) blockId.invokeExact(), (int) itemId.invokeExact());
        } catch (Throwable unavailable) {
            return null;
        }
    }

    private ShaderCompat() {}

    private static boolean cachedActive;
    private static int epoch;

    public static void refresh() {
        if(com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer.rendering())return;
        boolean now = isShaderPackInUse();
        if (now != cachedActive) {
            cachedActive = now;
            epoch++;
        }
    }

    public static boolean active() {
        return cachedActive&&!com.portofino.realtrainmodunofficial.client.mirror.IrisMirrorView.vanillaView();
    }

    /** 影パックが有効か。鏡の中でも変わらない */
    public static boolean loaded() { return cachedActive; }

    /** 今のプログラムがテッセレーションを使うか */
    public static boolean tessellated() {
        try {
            return tessellation != null && (boolean) tessellation.invokeExact();
        } catch (Throwable t) {
            return false;
        }
    }

    /** 影パックの影を描いている間か */
    public static boolean shadowPass() {
        if (!active()) {
            return false;
        }
        try {
            return (boolean) isRenderingShadowPass.invokeExact();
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
            var lookup = java.lang.invoke.MethodHandles.publicLookup();
            isRenderingShadowPass = lookup.unreflect(api.getMethod("isRenderingShadowPass")).bindTo(irisApiInstance);
            available = irisApiInstance != null;
            var captured = Class.forName("net.irisshaders.iris.uniforms.CapturedRenderingState");
            Object state = captured.getField("INSTANCE").get(null);
            var getter = java.lang.invoke.MethodType.methodType(int.class);
            blockId = lookup.findVirtual(captured, "getCurrentRenderedBlockEntity", getter).bindTo(state);
            itemId = lookup.findVirtual(captured, "getCurrentRenderedItem", getter).bindTo(state);
            entityId = lookup.findVirtual(captured, "getCurrentRenderedEntity", getter).bindTo(state);
            tessellation = lookup.findStaticGetter(
                Class.forName("net.irisshaders.iris.vertices.ImmediateState"), "usingTessellation", boolean.class);
        } catch (Throwable t) {
            available = irisApiInstance != null && isRenderingShadowPass != null;
        }
    }
}
