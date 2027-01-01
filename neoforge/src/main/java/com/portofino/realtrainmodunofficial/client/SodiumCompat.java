package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Sodium が調べた、地形に隠れていない範囲 */
public final class SodiumCompat {
    private static final MethodHandle INSTANCE, VISIBLE;

    static {
        MethodHandle instance = null, visible = null;
        try {
            var type = Class.forName("net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer");
            var lookup = MethodHandles.publicLookup();
            instance = lookup.findStatic(type, "instanceNullable", MethodType.methodType(type))
                .asType(MethodType.methodType(Object.class));
            visible = lookup.findVirtual(type, "isBoxVisible", MethodType.methodType(boolean.class, double.class, double.class,
                    double.class, double.class, double.class, double.class))
                .asType(MethodType.methodType(boolean.class, Object.class, double.class, double.class, double.class,
                    double.class, double.class, double.class));
        } catch (ReflectiveOperationException | LinkageError absent) {
            instance = null;
        }
        INSTANCE = instance;
        VISIBLE = visible;
    }

    private SodiumCompat() {}

    public static void report() {
        if (INSTANCE != null) RealTrainModUnofficial.LOGGER.info("[RTMU] Sodium detected: using its terrain visibility");
    }

    /** このフレームの結果。無ければ null */
    public static Object terrain() {
        if (INSTANCE == null) return null;
        try {
            return (Object) INSTANCE.invokeExact();
        } catch (Throwable unavailable) {
            return null;
        }
    }

    /** 分からなければ true */
    public static boolean visible(Object terrain, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        try {
            return (boolean) VISIBLE.invokeExact(terrain, minX, minY, minZ, maxX, maxY, maxZ);
        } catch (Throwable unavailable) {
            return true;
        }
    }
}
