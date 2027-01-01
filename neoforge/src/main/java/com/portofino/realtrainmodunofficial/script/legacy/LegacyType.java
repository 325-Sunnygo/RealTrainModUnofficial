package com.portofino.realtrainmodunofficial.script.legacy;

import jdk.dynalink.beans.StaticClass;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.openjdk.nashorn.api.scripting.AbstractJSObject;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** スクリプトから見た Minecraft のクラス */
public final class LegacyType extends AbstractJSObject {
    private final Class<?> type;
    /** 旧名 */
    private final String name;

    private LegacyType(Class<?> type, String name) {
        this.type = type;
        this.name = name;
    }

    /** 無ければ null */
    public static Object find(String name) {
        Class<?> type = LegacyCommonTypes.find(name);
        boolean client = net.neoforged.fml.loading.FMLEnvironment.dist.isClient();
        if (type == null && client) {
            type = LegacyClientTypes.find(name);
        }
        if (type == null) {
            type = GeneratedCommonTypes.find(name);
        }
        if (type == null && client) {
            type = GeneratedClientTypes.find(name);
        }
        if (type == null) {
            return null;
        }
        return LegacyValues.isWrapped(type) || type == BlockPos.class || type == MobEffectInstance.class || type == DamageSource.class || type.isEnum() || LegacyNew.handles(type)
            ? new LegacyType(type, name) : StaticClass.forClass(type);
    }

    Class<?> type() {
        return this.type;
    }

    public String simpleName() {
        return this.name.substring(this.name.lastIndexOf('.') + 1);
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
            // Fabric ではフィールド名が変わる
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
            // 今の名前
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
        // 中の型
        return methods.isEmpty() ? com.portofino.realtrainmodunofficial.script.LegacyScope.resolve(this.name + "$" + name) : methods;
    }

    @Override
    public Object newObject(Object... arguments) {
        if (this.type == BlockPos.class) {
            return newBlockPos(arguments);
        }
        if (this.type == ItemStack.class) {
            return newItemStack(arguments);
        }
        if (this.type == MobEffectInstance.class) {
            return newEffect(arguments);
        }
        if (this.type == DamageSource.class) {
            return LegacyMobMembers.DamageStatics.create(arguments);
        }
        Object made = LegacyNew.create(this.type, arguments);
        return made != null ? made : construct(this.type, arguments);
    }

    /** 引数に一番合うコンストラクタで作る */
    static Object construct(Class<?> type, Object[] arguments) {
        Object[] best = null;
        Constructor<?> chosen = null;
        int bestCost = Integer.MAX_VALUE;
        for (Constructor<?> constructor : type.getConstructors()) {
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
            throw new IllegalArgumentException("new " + type.getSimpleName() + ": no constructor for " + arguments.length + " argument(s)");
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

    /** (番号か効果, 時間, 強さ, 環境, 粒子) */
    private static MobEffectInstance newEffect(Object[] arguments) {
        Object value = LegacyValues.unwrap(arguments[0]);
        MobEffect effect = value instanceof Number id ? LegacyMobMembers.PotionStatics.func_188412_a(id.intValue()) : (MobEffect) value;
        return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), arguments.length > 1 ? floor(arguments[1]) : 0, arguments.length > 2 ? floor(arguments[2]) : 0,
            arguments.length > 3 && Boolean.TRUE.equals(arguments[3]), arguments.length < 5 || Boolean.TRUE.equals(arguments[4]));
    }

    /** (item, 個数, ダメージ) / 1.12.2 は (nbt) */
    private static ItemStack newItemStack(Object[] arguments) {
        if (arguments.length > 0 && LegacyValues.unwrap(arguments[0]) instanceof net.minecraft.nbt.CompoundTag tag) {
            return LegacyItemMembers.StackStatics.func_77949_a(tag);
        }
        Object item = arguments.length == 0 ? LegacyValues.FAILED : LegacyValues.convert(arguments[0], Item.class);
        if (item == LegacyValues.FAILED || item == null) {
            throw new IllegalArgumentException("new ItemStack: " + (arguments.length == 0 ? "no argument" : arguments[0]));
        }
        return jp.ngt.mccompat.LegacyItemForms.stack((Item) item, arguments.length > 1 ? floor(arguments[1]) : 1, arguments.length > 2 ? floor(arguments[2]) : 0);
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
