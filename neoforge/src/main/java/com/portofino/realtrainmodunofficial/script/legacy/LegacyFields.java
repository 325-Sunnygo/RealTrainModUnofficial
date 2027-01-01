package com.portofino.realtrainmodunofficial.script.legacy;

/** 旧名のフィールドを Java から読み書きする */
public final class LegacyFields {
    /** 表に無い */
    public static final Object NONE = new Object();

    private LegacyFields() {
    }

    private static LegacyMember find(Object instance, Class<?> type, String[] names, boolean setter) {
        for (String name : names) {
            if (name.startsWith("field_")) {
                LegacyMember member = LegacyMembers.find(instance == null ? type : instance.getClass(), instance == null, name, setter);
                if (member != null && member.isField()) {
                    return member;
                }
            }
        }
        return null;
    }

    public static Object get(Object instance, Class<?> type, String... names) {
        LegacyMember member = find(instance, type, names, false);
        return member == null ? NONE : member.get(instance);
    }

    public static boolean set(Object instance, Class<?> type, Object value, String... names) {
        LegacyMember member = find(instance, type, names, true);
        if (member != null) {
            member.set(instance, value);
        }
        return member != null;
    }
}
