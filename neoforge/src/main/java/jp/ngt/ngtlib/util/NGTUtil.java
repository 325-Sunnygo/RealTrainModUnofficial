package jp.ngt.ngtlib.util;

import jp.ngt.ngtlib.io.NGTLog;
import net.neoforged.fml.util.thread.EffectiveSide;

/** 本家 NGTUtil */
public final class NGTUtil {

    public NGTUtil() {
    }

    public static boolean isServer() {
        return EffectiveSide.get().isServer();
    }

    public static boolean isClient() {
        return EffectiveSide.get().isClient();
    }

    public static long getUniqueId() {
        return System.currentTimeMillis();
    }

    public static Object getClientPlayer() {
        return invokeClientOnly("getClientPlayer");
    }

    public static Object getClientWorld() {
        return invokeClientOnly("getClientWorld");
    }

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

    public static void setValueToField(Object target, String fieldName, Object value) {
        if (target == null || fieldName == null) {
            return;
        }
        trySetField(target.getClass(), target, value, fieldName);
    }

    public static void setValueToField(Class<?> startClass, Object target, Object value, String fieldName) {
        if (target == null || fieldName == null) {
            return;
        }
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
                }
            }
        }
        return null;
    }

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
            for (Object o : map.values()) {
                collectStrings(o, out);
            }
        }
    }

    private static java.lang.reflect.Method findMethod(Class<?> clazz, String name) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                return c.getDeclaredMethod(name);
            } catch (NoSuchMethodException ignored) {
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

    public static <T> void addArray(java.util.List<T> list, T[] array) {
        java.util.Collections.addAll(list, array);
    }

    public static int getLightValue(Object world, int x, int y, int z) {
        net.minecraft.world.level.Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level == null) {
            return 15;
        }
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
        // クライアントでは誰も更新しない
        level.updateSkyBrightness();
        int sky = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) - level.getSkyDarken();
        int block = level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos);
        return Math.max(sky, block);
    }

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

    public static int getChunkLoadDistance() {
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
            return net.minecraft.client.Minecraft.getInstance().options.renderDistance().get() * 16;
        }
        return getServer() == null ? 128 : getServer().getPlayerList().getViewDistance() * 16;
    }

    public static double getChunkLoadDistanceSq() {
        int i = getChunkLoadDistance();
        return (double) i * (double) i;
    }

    public static net.minecraft.server.MinecraftServer getServer() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    public static boolean isSMP() {
        net.minecraft.server.MinecraftServer server = getServer();
        return server == null || !server.isSingleplayer();
    }

    public static boolean openedLANWorld() {
        net.minecraft.server.MinecraftServer server = getServer();
        return server != null && server.isSingleplayer() && server.isPublished();
    }

    public static boolean isEquippedItem(Object player, Object item) {
        var holder = jp.ngt.mccompat.PlayerCompat.unwrap(player);
        return holder != null && !holder.getMainHandItem().isEmpty() && holder.getMainHandItem().getItem() == item;
    }

    public static int byteArrayToInteger(byte[] par1) {
        return java.nio.ByteBuffer.wrap(par1).asIntBuffer().get();
    }

    public static byte[] integerToByteArray(int par1) {
        return new byte[]{(byte) (par1 >>> 24), (byte) (par1 >>> 16), (byte) (par1 >>> 8), (byte) par1};
    }

    private static final java.util.concurrent.atomic.AtomicInteger RENDER_TYPE = new java.util.concurrent.atomic.AtomicInteger(42);

    public static int getNewRenderType() {
        return RENDER_TYPE.getAndIncrement();
    }

    /** 手の物の NBT をサーバーへ */
    public static void sendPacketToServer(Object player, Object stack) {
        jp.ngt.ngtlib.network.PacketNBT.sendToServer(player, stack);
    }

    /** TileEntity の NBT を全員へ */
    public static void sendPacketToClient(Object tileEntity) {
        jp.ngt.ngtlib.network.PacketNBT.sendToClient(tileEntity);
    }

    public static long getCurrentTime() {
        return System.currentTimeMillis();
    }

    public static Object getCurrentWorld() {
        return getClientWorld();
    }

    public static Object getCurrentPlayer() {
        return getClientPlayer();
    }

    public static String getMCVersion() {
        return "1.21.1";
    }

    public static boolean isLanguage(String lang) {
        return net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT
            && net.minecraft.client.Minecraft.getInstance().options.languageCode.equalsIgnoreCase(lang);
    }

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

    /** 1.12.2: 今の時刻の空の明るさ */
    public static int getSkyLight(Object world, int x, int y, int z) {
        return getSkyLight(world, new net.minecraft.core.BlockPos(x, y, z));
    }

    public static int getSkyLight(Object world, net.minecraft.core.BlockPos pos) {
        var level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        float angle = level.getSunAngle(1.0F);
        angle += ((angle < (float) Math.PI ? 0.0F : (float) Math.PI * 2.0F) - angle) * 0.2F;
        level.updateSkyBrightness();
        int light = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) - level.getSkyDarken();
        return Math.clamp(Math.round(light * (float) Math.cos(angle)), 0, 15);
    }

    public static String translate(String key) {
        return net.minecraft.network.chat.Component.translatable(key).getString();
    }

    public static <E> Object getMethod(Class<? super E> clazz, E instance, String name, String obfName, Class<?>[] types, Object... args) {
        return getMethod(clazz, instance, new String[]{name, obfName}, types, args);
    }
}
