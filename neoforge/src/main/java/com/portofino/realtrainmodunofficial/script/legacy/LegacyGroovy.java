package com.portofino.realtrainmodunofficial.script.legacy;

import com.portofino.realtrainmodunofficial.script.LegacyScope;
import groovy.lang.GroovyInterceptable;
import groovy.lang.GroovyObjectSupport;
import groovy.lang.MissingMethodException;
import jdk.dynalink.beans.StaticClass;
import org.codehaus.groovy.runtime.InvokerHelper;
import org.openjdk.nashorn.api.scripting.JSObject;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Groovy スクリプトから旧名を使うための窓口 (呼び出しは GroovyNames が書き換える) */
public final class LegacyGroovy {
    private record Key(Class<?> type, boolean statics, String name) {
    }

    private static final Map<String, Type> TYPES = new ConcurrentHashMap<>();
    private static final Map<Key, LegacyMember> METHODS = new ConcurrentHashMap<>();

    private LegacyGroovy() {
    }

    /** クラス名 */
    public static Type type(String fqn) {
        return TYPES.computeIfAbsent(fqn, name -> new Type(LegacyScope.resolve(name)));
    }

    public static Object create(String fqn, Object[] arguments) {
        return type(fqn).create(plain(arguments));
    }

    public static boolean isInstance(Object value, String fqn) {
        return type(fqn).isInstance(value);
    }

    /** obj.xxx の obj */
    public static Object on(Object target) {
        return target == null || target instanceof groovy.lang.GroovyObject ? target : new Receiver(target);
    }

    /** obj*.xxx の obj */
    public static Object onEach(Object targets) {
        if (!(targets instanceof Collection<?> values)) {
            return on(targets);
        }
        List<Object> result = new ArrayList<>(values.size());
        values.forEach(value -> result.add(on(value)));
        return result;
    }

    private static Object[] arguments(Object value) {
        return plain(value == null ? new Object[0] : value instanceof Object[] array ? array : new Object[]{value});
    }

    private static Object[] plain(Object[] values) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof Type type) {
                values[i] = type.represented();
            }
        }
        return values;
    }

    /** 型が合わない時だけ、包んだ値を直して呼び直す */
    private static Object invoke(Object target, Class<?> type, boolean statics, String name, Object[] arguments) {
        LegacyMember member = LegacyMembers.find(type, statics, name, false);
        if (member != null) {
            return member.call(target, arguments);
        }
        try {
            return InvokerHelper.invokeMethod(target, name, arguments);
        } catch (MissingMethodException e) {
            if (!name.equals(e.getMethod()) || e.getType() != type) {
                throw e;
            }
            member = METHODS.computeIfAbsent(new Key(type, statics, name), LegacyGroovy::methods);
            if (member.isEmpty()) {
                throw e;
            }
            return member.call(target, arguments);
        }
    }

    private static LegacyMember methods(Key key) {
        LegacyMember member = new LegacyMember(key.name);
        for (Method method : key.type.getMethods()) {
            if (method.getName().equals(key.name) && !method.isBridge() && (!key.statics || Modifier.isStatic(method.getModifiers()))) {
                member.addInstance(method);
            }
        }
        return member;
    }

    private static final class Receiver extends GroovyObjectSupport implements GroovyInterceptable {
        private final Object target;

        private Receiver(Object target) {
            this.target = target;
        }

        @Override
        public Object invokeMethod(String name, Object arguments) {
            return invoke(this.target, this.target.getClass(), false, name, arguments(arguments));
        }

        @Override
        public Object getProperty(String name) {
            LegacyMember member = LegacyMembers.find(this.target.getClass(), false, name, false);
            return member != null && member.isField() ? member.get(this.target) : InvokerHelper.getProperty(this.target, name);
        }

        @Override
        public void setProperty(String name, Object value) {
            LegacyMember member = LegacyMembers.find(this.target.getClass(), false, name, true);
            if (member != null) {
                member.set(this.target, value);
            } else {
                InvokerHelper.setProperty(this.target, name, value);
            }
        }
    }

    /** JS の型 (LegacyScope が返す物) を Groovy から使う */
    public static final class Type extends GroovyObjectSupport implements GroovyInterceptable {
        private final Object type;

        private Type(Object type) {
            this.type = type;
        }

        private Object represented() {
            return this.type instanceof StaticClass statics ? statics.getRepresentedClass() : ((JSObject) this.type).getMember("class");
        }

        private boolean isInstance(Object value) {
            return this.type instanceof StaticClass statics ? statics.getRepresentedClass().isInstance(value) : ((JSObject) this.type).isInstance(value);
        }

        private Object create(Object[] arguments) {
            if (!(this.type instanceof StaticClass statics)) {
                return ((JSObject) this.type).newObject(arguments);
            }
            Class<?> owner = statics.getRepresentedClass();
            try {
                return InvokerHelper.invokeConstructorOf(owner, arguments);
            } catch (groovy.lang.GroovyRuntimeException e) {
                return LegacyType.construct(owner, arguments);
            }
        }

        @Override
        public Object invokeMethod(String name, Object arguments) {
            Object[] values = arguments(arguments);
            if (this.type instanceof StaticClass statics) {
                return invoke(statics.getRepresentedClass(), statics.getRepresentedClass(), true, name, values);
            }
            if (((JSObject) this.type).getMember(name) instanceof JSObject method) {
                return method.call(null, values);
            }
            return InvokerHelper.invokeMethod(this.represented(), name, values);
        }

        @Override
        public Object getProperty(String name) {
            if (this.type instanceof JSObject js) {
                return js.getMember(name);
            }
            Class<?> owner = ((StaticClass) this.type).getRepresentedClass();
            LegacyMember member = LegacyMembers.find(owner, true, name, false);
            return name.equals("class") ? owner : member != null && member.isField() ? member.get(null) : InvokerHelper.getProperty(owner, name);
        }

        @Override
        public void setProperty(String name, Object value) {
            if (this.type instanceof JSObject js) {
                js.setMember(name, value);
                return;
            }
            Class<?> owner = ((StaticClass) this.type).getRepresentedClass();
            LegacyMember member = LegacyMembers.find(owner, true, name, true);
            if (member != null) {
                member.set(null, value);
            } else {
                InvokerHelper.setProperty(owner, name, value);
            }
        }
    }
}
