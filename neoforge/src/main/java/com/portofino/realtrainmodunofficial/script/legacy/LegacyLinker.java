package com.portofino.realtrainmodunofficial.script.legacy;

import jdk.dynalink.NamedOperation;
import jdk.dynalink.NamespaceOperation;
import jdk.dynalink.Operation;
import jdk.dynalink.StandardOperation;
import jdk.dynalink.beans.StaticClass;
import jdk.dynalink.linker.GuardedInvocation;
import jdk.dynalink.linker.LinkRequest;
import jdk.dynalink.linker.LinkerServices;
import jdk.dynalink.linker.TypeBasedGuardingDynamicLinker;
import org.openjdk.nashorn.api.scripting.JSObject;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** SRG 名の呼び出しを今のメソッドへ繋ぐ */
final class LegacyLinker implements TypeBasedGuardingDynamicLinker {
    private static final MethodHandle SAME_CLASS;
    private static final MethodHandle SAME_OBJECT;
    private static final MethodHandle GET;
    private static final MethodHandle SET;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            SAME_CLASS = lookup.findStatic(LegacyLinker.class, "sameClass", MethodType.methodType(boolean.class, Class.class, Object.class));
            SAME_OBJECT = lookup.findStatic(LegacyLinker.class, "sameObject", MethodType.methodType(boolean.class, Object.class, Object.class));
            GET = lookup.findVirtual(LegacyMember.class, "get", MethodType.methodType(Object.class, Object.class));
            SET = lookup.findVirtual(LegacyMember.class, "set", MethodType.methodType(void.class, Object.class, Object.class));
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @SuppressWarnings("unused")
    private static boolean sameClass(Class<?> type, Object value) {
        return value != null && value.getClass() == type;
    }

    @SuppressWarnings("unused")
    private static boolean sameObject(Object expected, Object value) {
        return expected == value;
    }

    @Override
    public boolean canLinkType(Class<?> type) {
        return !JSObject.class.isAssignableFrom(type) && !type.isArray();
    }

    @Override
    public GuardedInvocation getGuardedInvocation(LinkRequest request, LinkerServices services) {
        Object self = request.getReceiver();
        if (self == null || !(request.getCallSiteDescriptor().getOperation() instanceof NamedOperation named)
            || !(named.getName() instanceof String name)
            || !(name.startsWith("func_") || name.startsWith("field_") || (name.startsWith("gl") || name.startsWith("GL_"))
                && self instanceof StaticClass owner && LegacyMembers.isGl(owner.getRepresentedClass()))) {
            return null;
        }
        Operation operation = NamespaceOperation.getBaseOperation(named.getBaseOperation());
        boolean setter = operation == StandardOperation.SET;
        if (!setter && operation != StandardOperation.GET) {
            return null;
        }
        Class<?> statics = self instanceof StaticClass type ? type.getRepresentedClass() : null;
        LegacyMember member = LegacyMembers.find(statics == null ? self.getClass() : statics, statics != null, name, setter);
        if (member == null) {
            return null;
        }
        MethodHandle guard = statics == null ? SAME_CLASS.bindTo(self.getClass()) : MethodHandles.insertArguments(SAME_OBJECT, 0, self);
        if (setter) {
            return new GuardedInvocation(SET.bindTo(member), guard);
        }
        return new GuardedInvocation(member.isField()
            ? GET.bindTo(member)
            : MethodHandles.dropArguments(MethodHandles.constant(Object.class, member), 0, Object.class), guard);
    }
}
