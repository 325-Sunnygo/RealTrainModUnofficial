package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.io.NGTLog;
import net.neoforged.fml.util.thread.EffectiveSide;

/** NGTLib jp.ngt.ngtlib.util.NGTUtil */
public final class NGTUtil {

    private NGTUtil() {
    }

    public static boolean isServer() {
        return EffectiveSide.get().isServer();
    }

    public static boolean isClient() {
        return EffectiveSide.get().isClient();
    }

    /** time use */
    public static long getUniqueId() {
        return System.currentTimeMillis();
    }

    public static net.minecraft.world.entity.player.Player getClientPlayer() {
        Object player = invokeClientOnly("getClientPlayer");
        return player instanceof net.minecraft.world.entity.player.Player p ? p : null;
    }

    /** clientworld (Client Only, script for) */
    public static Object getClientWorld() {
        return invokeClientOnly("getClientWorld");
    }

    /** clientdedicatedprocessing NGTUtilClient dedicatedserver if */
    private static Object invokeClientOnly(String methodName) {
        if (net.neoforged.fml.loading.FMLEnvironment.dist != net.neoforged.api.distmarker.Dist.CLIENT) {
            return null;
        }
        try {
            Class<?> clientUtil = Class.forName("jp.ngt.ngtlib.util.NGTUtilClient");
            return clientUtil.getMethod(methodName).invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /** NGTUtil.setValueToField : (NG */
    public static void setValueToField(Object target, String fieldName, Object value) {
        if (target == null || fieldName == null) {
            return;
        }
        trySetField(target.getClass(), target, value, fieldName);
    }

    /** NGTUtil.setValueToField 4 argument (NGTO Builder */
    public static void setValueToField(Class<?> startClass, Object target, Object value, String fieldName) {
        if (target == null || fieldName == null) {
            return;
        }
        // NGTO Builder Wire : setModelName TileEntit…
        if ("modelName".equals(fieldName) && value instanceof String name
                && target instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity be) {
            be.applyScriptModelName(name);
            return;
        }
        if (trySetField(startClass, target, value, fieldName)) {
            return;
        }
        trySetField(target.getClass(), target, value, fieldName);
    }

    private static boolean trySetField(Class<?> cls, Object target, Object value, String fieldName) {
        while (cls != null) {
            try {
                java.lang.reflect.Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return true;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    /** NGTUtil.getValueFromField */
    public static Object getValueFromField(Object target, String fieldName) {
        if (target == null || fieldName == null) {
            return null;
        }
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                java.lang.reflect.Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    /** NGTUtil.reverse : array */
    /** NGTUtil.getMethod: method return value return */
    public static Object getMethod(Object... params) {
        if (params == null || params.length < 2 || params[1] == null) {
            return null;
        }
        Object instance = params[1];
        java.util.List<String> names = new java.util.ArrayList<>();
        for (int i = 2; i < params.length; i++) {
            collectStrings(params[i], names);
        }
        for (String name : names) {
            java.lang.reflect.Method method = findMethod(instance.getClass(), name);
            if (method != null) {
                try {
                    method.setAccessible(true);
                    return method.invoke(instance);
                } catch (ReflectiveOperationException e) {
                    return null;
                }
            }
        }
        return null;
    }

    /** NGTUtil.getField: */
    public static Object getField(Object... params) {
        if (params == null || params.length < 2 || params[1] == null) {
            return null;
        }
        Object instance = params[1];
        java.util.List<String> names = new java.util.ArrayList<>();
        for (int i = 2; i < params.length; i++) {
            collectStrings(params[i], names);
        }
        for (String name : names) {
            for (Class<?> c = instance.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field field = c.getDeclaredField(name);
                    field.setAccessible(true);
                    return field.get(instance);
                } catch (ReflectiveOperationException ignored) {
                    // class
                }
            }
        }
        return null;
    }

    /** argument string / stringarray / JS array method */
    private static void collectStrings(Object obj, java.util.List<String> out) {
        if (obj instanceof String str) {
            out.add(str);
        } else if (obj instanceof Object[] array) {
            for (Object o : array) {
                collectStrings(o, out);
            }
        } else if (obj instanceof java.util.Collection<?> collection) {
            for (Object o : collection) {
                collectStrings(o, out);
            }
        } else if (obj instanceof java.util.Map<?, ?> map) {
            // Nashorn JS array Map ("0" -> value)
            for (Object o : map.values()) {
                collectStrings(o, out);
            }
        }
    }

    /** argument method private class to */
    private static java.lang.reflect.Method findMethod(Class<?> clazz, String name) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
                // class
            }
        }
        return null;
    }

    public static <T> void reverse(T[] array) {
        for (int i = 0, j = array.length - 1; i < j; ++i, --j) {
            T temp = array[i];
            array[i] = array[j];
            array[j] = temp;
        }
    }

    /** NGTUtil.addArray : array List add */
    public static <T> void addArray(java.util.List<T> list, T[] array) {
        java.util.Collections.addAll(list, array);
    }

    /** originalgetLightValue: light( ) block light large */
    public static int getLightValue(Object world, int x, int y, int z) {
        net.minecraft.world.level.Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level == null) {
            return 15;
        }
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
        int sky = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) - level.getSkyDarken();
        int block = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
        return Math.max(sky, block);
    }

    /** originalcontains: array */
    public static <E> boolean contains(E[] array, E obj) {
        if (array == null) {
            return false;
        }
        for (E e : array) {
            if (java.util.Objects.equals(e, obj)) {
                return true;
            }
        }
        return false;
    }

    /** originalgetChunkLoadDistance: renderingdistance(chunk)×16 */
    public static int getChunkLoadDistance() {
        try {
            return net.minecraft.client.Minecraft.getInstance().options.renderDistance().get() * 16;
        } catch (Throwable t) {
            return 128;
        }
    }

    public static double getChunkLoadDistanceSq() {
        int i = getChunkLoadDistance();
        return (double) i * (double) i;
    }

    /** originalgetServer */
    public static net.minecraft.server.MinecraftServer getServer() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    /** originalisSMP: */
    public static boolean isSMP() {
        net.minecraft.server.MinecraftServer server = getServer();
        return server == null || !server.isSingleplayer();
    }

    /** originalopenedLANWorld */
    public static boolean openedLANWorld() {
        net.minecraft.server.MinecraftServer server = getServer();
        return server != null && server.isSingleplayer() && server.isPublished();
    }

    /** originalisEquippedItem: player item */
    public static boolean isEquippedItem(Object player, Object item) {
        if (player instanceof net.minecraft.world.entity.player.Player p) {
            net.minecraft.world.item.ItemStack stack = p.getMainHandItem();
            return !stack.isEmpty() && stack.getItem() == item;
        }
        return false;
    }

    public static int byteArrayToInteger(byte[] par1) {
        return java.nio.ByteBuffer.wrap(par1).asIntBuffer().get();
    }

    public static byte[] integerToByteArray(int par1) {
        return new byte[]{(byte) (par1 >>> 24), (byte) (par1 >>> 16), (byte) (par1 >>> 8), (byte) par1};
    }

    /** originalgetNewRenderType: 1.21 unused */
    public static int getNewRenderType() {
        return -1;
    }

    /** originalsendPacketToServer: RTMU feature sync if */
    public static void sendPacketToServer(Object packet) {
    }

    /** originalsendPacketToClient: up */
    public static void sendPacketToClient(Object packet, Object player) {
    }

    /** RTMU JS API */
    public static long getCurrentTime() {
        return System.currentTimeMillis();
    }

    /** current world (client ) server null */
    public static Object getCurrentWorld() {
        return getClientWorld();
    }

    /** current player (client ) server null */
    public static Object getCurrentPlayer() {
        return getClientPlayer();
    }

    public static String getMCVersion() {
        return "1.21.1";
    }

    /** check false */
    public static boolean isLanguage(String lang) {
        return false;

    }
    // ---- original KaizPatchX NGTUtil.java:122-143 (scriptcompatibility) ----

    /** NGTUtil.getField(Class, Object, String...): */
    public static Object getField(Class<?> clazz, Object instance, String... names) {
        try {
            java.lang.reflect.Field field = null;
            for (Class<?> c = clazz; c != null && field == null; c = c.getSuperclass()) {
                for (String name : names) {
                    try {
                        field = c.getDeclaredField(name);
                        field.setAccessible(true);
                        break;
                    } catch (NoSuchFieldException ignored) {
                    }
                }
            }
            if (field == null) {
                throw new NoSuchFieldException(java.util.Arrays.toString(names));
            }
            return field.get(instance);
        } catch (ReflectiveOperationException e) {
            NGTLog.debug("[NGTUtil] Field access failed", e);
        }
        return null;
    }

    /** NGTUtil.getMethod(Class, E, String[], Class[], Object...): method call */
    public static <E> Object getMethod(Class<? super E> clazz, E instance, String[] names, Class<?>[] types, Object... args) {
        try {
            java.lang.reflect.Method method = null;
            for (Class<?> c = clazz; c != null && method == null; c = c.getSuperclass()) {
                for (String name : names) {
                    try {
                        method = c.getDeclaredMethod(name, types);
                        method.setAccessible(true);
                        break;
                    } catch (NoSuchMethodException ignored) {
                    }
                }
            }
            if (method == null) {
                throw new NoSuchMethodException(java.util.Arrays.toString(names));
            }
            return method.invoke(instance, args);
        } catch (ReflectiveOperationException e) {
            NGTLog.debug("[NGTUtil] Method invoke failed", e);
        }
        return null;
    }

}
