package com.portofino.realtrainmodunofficial.client;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** model group name temporary ( for) */
public final class DebugHiddenGroups {

    private static final Set<String> HIDDEN = ConcurrentHashMap.newKeySet();

    private DebugHiddenGroups() {
    }

    
    public static boolean toggle(String groupName) {
        String key = normalize(groupName);
        if (key.isEmpty()) {
            return false;
        }
        if (HIDDEN.remove(key)) {
            return false;
        }
        HIDDEN.add(key);
        return true;
    }

    public static void clear() {
        HIDDEN.clear();
    }

    public static Set<String> listHidden() {
        return Set.copyOf(HIDDEN);
    }

    /** 1 false ( ) */
    public static boolean isHidden(String groupName) {
        if (HIDDEN.isEmpty() || groupName == null) {
            return false;
        }
        return HIDDEN.contains(normalize(groupName));
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }
}
