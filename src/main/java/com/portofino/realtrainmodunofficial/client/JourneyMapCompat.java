package com.portofino.realtrainmodunofficial.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** JourneyMap map temporary disabled */
public final class JourneyMapCompat {
    private static Boolean savedEnabled;
    private static boolean unavailable;

    private JourneyMapCompat() {
    }

    /** suppress=true map false return */
    public static void setSuppressed(boolean suppress) {
        if (unavailable) {
            return;
        }
        try {
            Class<?> clientClass = Class.forName("journeymap.client.JourneymapClient");
            Object instance = clientClass.getMethod("getInstance").invoke(null);
            Object props = clientClass.getMethod("getActiveMiniMapProperties").invoke(instance);
            if (props == null) {
                return;
            }
            Field enabledField = props.getClass().getField("enabled");
            Object boolField = enabledField.get(props);
            Method get = boolField.getClass().getMethod("get");
            Method set = findSetter(boolField.getClass());
            if (set == null) {
                unavailable = true;
                return;
            }
            if (suppress) {
                if (savedEnabled == null) {
                    savedEnabled = (Boolean) get.invoke(boolField);
                }
                set.invoke(boolField, Boolean.FALSE);
            } else if (savedEnabled != null) {
                set.invoke(boolField, savedEnabled);
                savedEnabled = null;
            }
        } catch (ClassNotFoundException notInstalled) {
            unavailable = true;
        } catch (Throwable ignored) {
            // API change
        }
    }

    private static Method findSetter(Class<?> boolFieldClass) {
        for (Method m : boolFieldClass.getMethods()) {
            if (m.getName().equals("set") && m.getParameterCount() == 1) {
                return m;
            }
        }
        return null;
    }
}
