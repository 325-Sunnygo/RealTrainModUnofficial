package com.portofino.realtrainmodunofficial.script.legacy;

import jdk.dynalink.beans.StaticClass;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.openjdk.nashorn.api.scripting.AbstractJSObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * 包んだ物と実物の両方がスクリプトに渡る Minecraft のクラス (World, ItemStack, IBlockState…)。
 * instanceof はどちらでも成り立ち、new は旧バージョンの引数を受け取る。
 */
public final class LegacyType extends AbstractJSObject {
    private final Class<?> type;
    private final String legacyName;

    private LegacyType(Class<?> type, String legacyName) {
        this.type = type;
        this.legacyName = legacyName;
    }

    /** 旧クラス名に当たる物 (LegacyType か StaticClass)。無ければ null */
    public static Object find(String name) {
        Class<?> type = GeneratedCommonTypes.find(name);
        if (type == null && net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            type = GeneratedClientTypes.find(name);
        }
        if (type == null) {
            return null;
        }
        return LegacyValues.isWrapped(type) || type == BlockPos.class || type.isEnum()
            ? new LegacyType(type, name.substring(name.lastIndexOf('.') + 1)) : StaticClass.forClass(type);
    }

    public String simpleName() {
        return this.legacyName;
    }

    @Override
    public boolean isFunction() {
        return true;
    }

    @Override
    public boolean isInstance(Object value) {
        return value != null && (this.type.isInstance(value) || this.type.isInstance(LegacyValues.unwrap(value)));
    }

    @Override
    public boolean hasMember(String name) {
        return this.getMember(name) != null;
    }

    @Override
    public Object getMember(String name) {
        if ("class".equals(name)) {
            return this.type;
        }
        if (this.type.isEnum()) {
            // Fabric では定数のフィールド名が変わるので、定数自身の名前で引く
            String constant = this.type == net.minecraft.world.item.DyeColor.class && name.equals("SILVER") ? "LIGHT_GRAY" : name;
            for (Object value : this.type.getEnumConstants()) {
                if (((Enum<?>) value).name().equals(constant)) {
                    return value;
                }
            }
        }
        try {
            LegacyMember member = LegacyMembers.find(this.type, true, name, false);
            if (member != null) {
                return member.isField() ? member.get(null) : member;
            }
            // 今の名前での参照
            for (var field : this.type.getFields()) {
                if (field.getName().equals(name) && Modifier.isStatic(field.getModifiers())) {
                    return field.get(null);
                }
            }
        } catch (IllegalAccessException e) {
            return null;
        }
        LegacyMember methods = new LegacyMember(name);
        for (Method method : this.type.getMethods()) {
            if (method.getName().equals(name) && Modifier.isStatic(method.getModifiers())) {
                methods.addStatic(method, false);
            }
        }
        return methods.isEmpty() ? null : methods;
    }

    @Override
    public Object newObject(Object... arguments) {
        if (this.type == BlockPos.class) {
            return newBlockPos(arguments);
        }
        if (this.type == ItemStack.class) {
            return newItemStack(arguments);
        }
        Object[] best = null;
        Constructor<?> chosen = null;
        int bestCost = Integer.MAX_VALUE;
        for (Constructor<?> constructor : this.type.getConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != arguments.length) {
                continue;
            }
            Object[] values = new Object[types.length];
            int cost = 0;
            for (int i = 0; i < types.length && cost >= 0; i++) {
                values[i] = LegacyValues.convert(arguments[i], types[i]);
                cost = values[i] == LegacyValues.FAILED ? -1 : cost + LegacyValues.cost(arguments[i], types[i]);
            }
            if (cost >= 0 && cost < bestCost) {
                best = values;
                chosen = constructor;
                bestCost = cost;
            }
        }
        if (chosen == null) {
            throw new IllegalArgumentException("new " + this.legacyName + ": no constructor for " + arguments.length + " argument(s)");
        }
        try {
            return chosen.newInstance(best);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException cause ? cause : new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static BlockPos newBlockPos(Object[] arguments) {
        if (arguments.length == 3) {
            return new BlockPos(floor(arguments[0]), floor(arguments[1]), floor(arguments[2]));
        }
        Object value = arguments.length == 0 ? null : LegacyValues.unwrap(arguments[0]);
        if (value instanceof Entity entity) {
            return entity.blockPosition();
        }
        if (value instanceof Vec3 vec) {
            return BlockPos.containing(vec);
        }
        if (value instanceof net.minecraft.core.Vec3i vec) {
            return new BlockPos(vec);
        }
        throw new IllegalArgumentException("new BlockPos: " + value);
    }

    private static int floor(Object value) {
        return Mth.floor(((Number) LegacyValues.convert(value, double.class)).doubleValue());
    }

    /** (item または block, 個数, ダメージ値) / 1.12.2 の (nbt) */
    private static ItemStack newItemStack(Object[] arguments) {
        if (arguments.length > 0 && LegacyValues.unwrap(arguments[0]) instanceof net.minecraft.nbt.CompoundTag tag) {
            return LegacyItemMembers.StackStatics.func_77949_a(tag);
        }
        Object item = arguments.length == 0 ? LegacyValues.FAILED : LegacyValues.convert(arguments[0], Item.class);
        if (item == LegacyValues.FAILED || item == null) {
            throw new IllegalArgumentException("new ItemStack: " + (arguments.length == 0 ? "no argument" : arguments[0]));
        }
        ItemStack stack = new ItemStack((Item) item, arguments.length > 1 ? floor(arguments[1]) : 1);
        if (arguments.length > 2 && stack.isDamageableItem()) {
            stack.setDamageValue(floor(arguments[2]));
        }
        return stack;
    }

    @Override
    public Object getDefaultValue(Class<?> hint) {
        return this.toString();
    }

    @Override
    public String toString() {
        return "[JavaClass " + this.type.getName() + "]";
    }
}
