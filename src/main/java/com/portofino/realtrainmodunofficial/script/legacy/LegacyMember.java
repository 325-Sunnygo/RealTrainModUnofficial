package com.portofino.realtrainmodunofficial.script.legacy;

import org.openjdk.nashorn.api.scripting.AbstractJSObject;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/** 1 つの旧メソッド (または旧フィールド)。同じ名前の別の引数もまとめて持つ。スクリプトからは関数に見える。 */
final class LegacyMember extends AbstractJSObject {
    /** @param self 最初の引数が相手のオブジェクトか */
    private record Target(MethodHandle handle, Class<?>[] types, boolean self, boolean varArgs) {
        int arguments() {
            return this.types.length - (this.self ? 1 : 0);
        }
    }

    private final String name;
    private final List<Target> targets = new ArrayList<>();

    LegacyMember(String name) {
        this.name = name;
    }

    /** 相手を最初の引数に取る static メソッド、または相手のクラスの static メソッド */
    void addStatic(Method method, boolean self) {
        this.add(method, self);
    }

    /** 相手自身 (包んだクラス) のメソッド */
    void addInstance(Method method) {
        this.add(method, !Modifier.isStatic(method.getModifiers()));
    }

    private void add(Method method, boolean self) {
        try {
            MethodHandle handle = MethodHandles.publicLookup().unreflect(method).asFixedArity();
            Class<?>[] types = handle.type().parameterArray();
            this.targets.add(new Target(
                handle.asType(handle.type().generic().changeReturnType(Object.class)).asSpreader(Object[].class, types.length),
                types, self, method.isVarArgs()));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(method.toString(), e);
        }
    }

    boolean isEmpty() {
        return this.targets.isEmpty();
    }

    boolean isField() {
        return this.name.startsWith("field_");
    }

    /** 値を書き込めるか */
    boolean isWritable() {
        for (Target target : this.targets) {
            if (target.arguments() == 1) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unused")
    Object get(Object self) {
        return this.call(self);
    }

    @SuppressWarnings("unused")
    void set(Object self, Object value) {
        this.call(self, value);
    }

    @Override
    public boolean isFunction() {
        return true;
    }

    @Override
    public Object call(Object self, Object... arguments) {
        Object[] best = null;
        Target chosen = null;
        int bestCost = Integer.MAX_VALUE;
        for (Target target : this.targets) {
            int count = target.arguments();
            if (target.varArgs ? arguments.length < count - 1 : arguments.length != count) {
                continue;
            }
            Object[] values = new Object[target.types.length];
            int offset = 0;
            int cost = 0;
            if (target.self) {
                values[0] = LegacyValues.convert(self, target.types[0]);
                if (values[0] == LegacyValues.FAILED) {
                    continue;
                }
                offset = 1;
            }
            for (int i = 0; i < count && cost >= 0; i++) {
                Class<?> type = target.types[i + offset];
                Object value;
                if (target.varArgs && i == count - 1) {
                    value = LegacyValues.varArgs(arguments, i, type);
                } else {
                    value = LegacyValues.convert(arguments[i], type);
                    cost += LegacyValues.cost(arguments[i], type);
                }
                if (value == LegacyValues.FAILED) {
                    cost = -1;
                    break;
                }
                values[i + offset] = value;
            }
            if (cost >= 0 && cost < bestCost) {
                best = values;
                chosen = target;
                bestCost = cost;
            }
        }
        if (chosen == null) {
            throw new IllegalArgumentException(this.name + ": no overload for " + arguments.length + " argument(s) "
                + java.util.Arrays.toString(arguments));
        }
        try {
            return LegacyValues.wrap(chosen.handle.invokeExact(best));
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(this.name, e);
        }
    }

    @Override
    public String toString() {
        return "function " + this.name + "() { [native code] }";
    }

    @Override
    public Object getDefaultValue(Class<?> hint) {
        return this.toString();
    }
}
