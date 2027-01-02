package com.portofino.realtrainmodunofficial.script.legacy;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** クラスごとの旧メンバー */
public final class LegacyMembers {
    /** members: 最初の引数が owner の static メソッド */
    private record Holder(Class<?> members, Class<?> statics) {
    }

    static final class Registry {
        private final Map<Class<?>, List<Holder>> holders = new HashMap<>();

        void add(Class<?> owner, Class<?> members, Class<?> statics) {
            this.holders.computeIfAbsent(owner, key -> new ArrayList<>()).add(new Holder(members, statics));
        }
    }

    private record Key(Class<?> type, boolean statics, String name) {
    }

    private static final class Table {
        static final Registry REGISTRY = new Registry();

        static {
            // 先に登録した方が優先
            LegacyCommonMembers.register(REGISTRY);
            GeneratedCommonIndex.register(REGISTRY);
            if (CLIENT) {
                LegacyClientMembers.register(REGISTRY);
                GeneratedClientIndex.register(REGISTRY);
            }
        }
    }

    private static final boolean CLIENT = net.neoforged.fml.loading.FMLEnvironment.dist.isClient();
    private static final Map<Key, Optional<LegacyMember>> CACHE = new ConcurrentHashMap<>();

    private LegacyMembers() {
    }

    static boolean isGl(Class<?> type) {
        return CLIENT && LegacyGl.owns(type);
    }

    /** 相手自身が持つ名前なら null */
    static LegacyMember find(Class<?> type, boolean statics, String name, boolean setter) {
        if (!(statics && isGl(type)) && declares(type, statics, name, setter)) {
            return null;
        }
        Key key = new Key(type, statics, name);
        Optional<LegacyMember> cached = CACHE.get(key);
        if (cached == null) {
            // 作る途中で別の名前も引くので、computeIfAbsent の中では作れない
            cached = Optional.ofNullable(build(key));
            CACHE.put(key, cached);
        }
        LegacyMember member = cached.orElse(null);
        return member == null || setter && !member.isWritable() ? null : member;
    }

    /** テスト用 */
    public static boolean supports(Class<?> type, boolean statics, String name) {
        return declares(type, statics, name, false) || find(type, statics, name, false) != null;
    }

    private static boolean declares(Class<?> type, boolean statics, String name, boolean setter) {
        try {
            var field = type.getField(name);
            if (!statics || Modifier.isStatic(field.getModifiers())) {
                return !setter || !Modifier.isFinal(field.getModifiers());
            }
        } catch (NoSuchFieldException ignored) {
        }
        String property = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (Method method : type.getMethods()) {
            if (statics && !Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            String found = method.getName();
            if (setter ? found.equals("set" + property) : found.equals(name) || found.equals("get" + property)) {
                return true;
            }
        }
        return false;
    }

    private static LegacyMember build(Key key) {
        LegacyMember member = new LegacyMember(key.name);
        if (key.statics && isGl(key.type)) {
            LegacyGl.collect(member, key.type, key.name);
            return member.isEmpty() ? null : member;
        }
        Class<?> actual = LegacyValues.actualType(key.type);
        for (Class<?> root : actual == key.type ? List.of(actual) : List.of(key.type, actual)) {
            Object constant = key.statics ? LegacyConstants.find(root, key.name) : null;
            if (constant != null) {
                member.addConstant(constant);
                return member;
            }
            for (Class<?> type : hierarchy(root)) {
                for (Holder holder : Table.REGISTRY.holders.getOrDefault(type, List.of())) {
                    collect(member, key.statics ? holder.statics : holder.members, key.name, !key.statics);
                    if (!member.isEmpty()) {
                        return member;
                    }
                }
            }
            // 読める名前で持っている時
            String readable = LegacyNames.READABLE.get(key.name);
            if (readable != null && root.getName().startsWith("jp.ngt.")) {
                for (Method method : root.getMethods()) {
                    if (method.getName().equals(readable) && Modifier.isStatic(method.getModifiers()) == key.statics) {
                        member.addInstance(method);
                    }
                }
                if (!member.isEmpty()) {
                    return member;
                }
            }
        }
        // 包んだ側だけが持つ物
        Class<?> wrapper = key.statics ? null : LegacyValues.wrapperType(key.type);
        if (wrapper != null) {
            for (Method method : wrapper.getMethods()) {
                if (method.getName().equals(key.name) && !Modifier.isStatic(method.getModifiers())) {
                    member.addInstance(method);
                }
            }
        }
        if (member.isEmpty() && key.statics && jp.ngt.mccompat.LegacyProperty.find(key.name) != null) {
            member.addConstant(jp.ngt.mccompat.LegacyProperty.find(key.name));
        }
        if (member.isEmpty()) {
            LegacyFixed.collect(member, key.name);
        }
        return member.isEmpty() ? null : member;
    }

    private static void collect(LegacyMember member, Class<?> holder, String name, boolean self) {
        if (holder == null) {
            return;
        }
        for (Method method : holder.getMethods()) {
            if (method.getName().equals(name) && Modifier.isStatic(method.getModifiers())) {
                member.addStatic(method, self);
            }
        }
    }

    private static Set<Class<?>> hierarchy(Class<?> type) {
        Set<Class<?>> result = new LinkedHashSet<>();
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            result.add(current);
        }
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            interfaces(current, result);
        }
        return result;
    }

    private static void interfaces(Class<?> type, Set<Class<?>> result) {
        for (Class<?> parent : type.getInterfaces()) {
            if (result.add(parent)) {
                interfaces(parent, result);
            }
        }
    }
}
