package jp.ngt.mccompat.forge;

import com.portofino.realtrainmodunofficial.script.legacy.LegacyFields;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** 旧 ReflectionHelper */
public class ReflectionHelper {
    protected ReflectionHelper() {
    }

    public static Field findField(Class<?> type, String... names) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (String name : names) {
                try {
                    Field field = c.getDeclaredField(name);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException ignored) {
                    // 次の名前
                }
            }
        }
        throw new IllegalArgumentException("Unable to find field: " + String.join(", ", names));
    }

    @SuppressWarnings("unchecked")
    public static <T, E> T getPrivateValue(Class<? super E> type, E instance, String... names) {
        Object legacy = LegacyFields.get(instance, type, names);
        if (legacy != LegacyFields.NONE) {
            return (T) legacy;
        }
        try {
            return (T) findField(type, names).get(instance);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T, E> T getPrivateValue(Class<? super E> type, E instance, int index) {
        try {
            Field field = type.getDeclaredFields()[index];
            field.setAccessible(true);
            return (T) field.get(instance);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T, E> void setPrivateValue(Class<? super T> type, T instance, E value, String... names) {
        if (LegacyFields.set(instance, type, value, names)) {
            return;
        }
        try {
            findField(type, names).set(instance, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static <T, E> void setPrivateValue(Class<? super T> type, T instance, E value, int index) {
        try {
            Field field = type.getDeclaredFields()[index];
            field.setAccessible(true);
            field.set(instance, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static <E> Method findMethod(Class<? super E> type, E instance, String[] names, Class<?>... parameters) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (String name : names) {
                try {
                    Method method = c.getDeclaredMethod(name, parameters);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored) {
                    // 次の名前
                }
            }
        }
        throw new IllegalArgumentException("Unable to find method: " + String.join(", ", names));
    }
}
