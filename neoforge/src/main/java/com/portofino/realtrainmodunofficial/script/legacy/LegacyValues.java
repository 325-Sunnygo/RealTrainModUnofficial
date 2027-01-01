package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.AxisAlignedBB;
import jp.ngt.mccompat.BlockStateCompat;
import jp.ngt.mccompat.EnumFacingCompat;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.MovingObjectPosition;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.mccompat.TextComponentCompat;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.mccompat.nbt.NBTTagList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.openjdk.nashorn.api.scripting.ScriptUtils;

import java.lang.reflect.Array;
import java.util.Map;

/** スクリプトと Java の値の変換 */
final class LegacyValues {
    static final Object FAILED = new Object();

    private static final Map<Class<?>, Class<?>> ACTUAL = Map.ofEntries(
        Map.entry(WorldCompat.class, Level.class),
        Map.entry(PlayerCompat.class, Player.class),
        Map.entry(PlayerCompat.InventoryCompat.class, net.minecraft.world.entity.player.Inventory.class),
        Map.entry(ItemStackCompat.class, ItemStack.class),
        Map.entry(BlockStateCompat.class, BlockState.class),
        Map.entry(AxisAlignedBB.class, AABB.class),
        Map.entry(jp.ngt.ngtlib.math.Vec3.class, Vec3.class),
        Map.entry(jp.ngt.mccompat.Vec3Compat.class, Vec3.class),
        Map.entry(MovingObjectPosition.Vec3Compat.class, Vec3.class),
        Map.entry(EnumFacingCompat.class, Direction.class),
        Map.entry(ResourceLocation.class, net.minecraft.resources.ResourceLocation.class),
        Map.entry(NBTTagCompound.class, CompoundTag.class),
        Map.entry(NBTTagList.class, ListTag.class),
        Map.entry(TextComponentCompat.class, Component.class),
        Map.entry(jp.ngt.mccompat.MathHelper.class, net.minecraft.util.Mth.class),
        Map.entry(jp.ngt.mccompat.init.Blocks.class, net.minecraft.world.level.block.Blocks.class));

    private static final Map<Class<?>, Class<?>> BOXES = Map.of(
        int.class, Integer.class, long.class, Long.class, float.class, Float.class, double.class, Double.class,
        short.class, Short.class, byte.class, Byte.class, boolean.class, Boolean.class, char.class, Character.class);

    private LegacyValues() {
    }

    /** 包んだ物の中身のクラス */
    static Class<?> actualType(Class<?> type) {
        Class<?> actual = ACTUAL.get(type);
        if (actual != null) {
            return actual;
        }
        if (type.getName().startsWith("jp.ngt.mccompat.Minecraft")) {
            actual = LegacyClientMembers.actualType(type);
        }
        return actual == null ? type : actual;
    }

    static Class<?> wrapperType(Class<?> type) {
        if (Level.class.isAssignableFrom(type)) {
            return WorldCompat.class;
        }
        if (Player.class.isAssignableFrom(type)) {
            return PlayerCompat.class;
        }
        if (type == ItemStack.class) {
            return ItemStackCompat.class;
        }
        if (type == BlockState.class) {
            return BlockStateCompat.class;
        }
        if (type == AABB.class) {
            return AxisAlignedBB.class;
        }
        if (type == Vec3.class) {
            return jp.ngt.ngtlib.math.Vec3.class;
        }
        if (type == CompoundTag.class) {
            return NBTTagCompound.class;
        }
        return type == ListTag.class ? NBTTagList.class : null;
    }

    /** 包んだクラスがあるか */
    static boolean isWrapped(Class<?> type) {
        return wrapperType(type) != null || type == Direction.class || type.isAssignableFrom(Player.class) && type != Object.class
            && net.minecraft.world.entity.Entity.class.isAssignableFrom(type);
    }

    static Object unwrap(Object value) {
        if (value instanceof WorldCompat world) {
            return world.level;
        }
        if (value instanceof PlayerCompat player) {
            return player.player;
        }
        if (value instanceof ItemStackCompat stack) {
            return stack.stack;
        }
        if (value instanceof BlockStateCompat state) {
            return state.vanilla();
        }
        if (value instanceof AxisAlignedBB box) {
            return box.aabb;
        }
        if (value instanceof jp.ngt.ngtlib.math.Vec3 vec) {
            return new Vec3(vec.getX(), vec.getY(), vec.getZ());
        }
        if (value instanceof jp.ngt.mccompat.Vec3Compat vec) {
            return new Vec3(vec.field_72450_a, vec.field_72448_b, vec.field_72449_c);
        }
        if (value instanceof MovingObjectPosition.Vec3Compat vec) {
            return new Vec3(vec.field_72450_a, vec.field_72448_b, vec.field_72449_c);
        }
        if (value instanceof EnumFacingCompat facing) {
            return facing.toDirection();
        }
        if (value instanceof ResourceLocation location) {
            return location.toReal();
        }
        if (value instanceof NBTTagCompound tag) {
            return tag.tag;
        }
        if (value instanceof NBTTagList list) {
            return list.list;
        }
        if (value instanceof TextComponentCompat text) {
            return text.component;
        }
        if (value instanceof jp.ngt.mccompat.tileentity.TileEntityCommandBlock command) {
            return command.blockEntity;
        }
        if (value instanceof PlayerCompat.InventoryCompat inventory) {
            return inventory.player.getInventory();
        }
        if (value.getClass().getName().startsWith("jp.ngt.mccompat.Minecraft")) {
            return LegacyClientMembers.unwrap(value);
        }
        return value instanceof Holder<?> holder ? holder.value() : value;
    }

    static Object wrap(Object value) {
        if (value instanceof Level level) {
            return WorldCompat.of(level);
        }
        if (value instanceof ItemStack stack) {
            return new ItemStackCompat(stack);
        }
        if (value instanceof BlockState state) {
            return new BlockStateCompat(state);
        }
        if (value instanceof AABB box) {
            return new AxisAlignedBB(box);
        }
        if (value instanceof Vec3 vec) {
            return new jp.ngt.ngtlib.math.Vec3(vec.x, vec.y, vec.z);
        }
        if (value instanceof HitResult hit) {
            return MovingObjectPosition.of(hit);
        }
        if (value instanceof CompoundTag tag) {
            return new NBTTagCompound(tag);
        }
        if (value instanceof ListTag list) {
            return new NBTTagList(list);
        }
        if (value instanceof Component component) {
            return new TextComponentCompat(component);
        }
        return value;
    }

    static Object varArgs(Object[] arguments, int from, Class<?> type) {
        if (arguments.length == from + 1) {
            Object whole = convert(arguments[from], type);
            if (whole != FAILED && whole != null) {
                return whole;
            }
        }
        Object array = Array.newInstance(type.getComponentType(), arguments.length - from);
        for (int i = from; i < arguments.length; i++) {
            Object value = convert(arguments[i], type.getComponentType());
            if (value == FAILED) {
                return FAILED;
            }
            Array.set(array, i - from, value);
        }
        return array;
    }

    /** 小さいほど型が合う */
    static int cost(Object value, Class<?> type) {
        if (type == Object.class) {
            return 20;
        }
        if (value instanceof Number number && type.isPrimitive()) {
            boolean whole = number.doubleValue() == Math.rint(number.doubleValue());
            boolean integer = number instanceof Integer || number instanceof Long || whole;
            if (type == double.class) {
                return integer ? 2 : 0;
            }
            if (type == float.class) {
                return integer ? 3 : 1;
            }
            if (type == int.class) {
                return integer ? 0 : 8;
            }
            return integer ? 4 : 9;
        }
        return value == null || type.isInstance(value) || type.isPrimitive() ? 0 : 5;
    }

    static Object convert(Object value, Class<?> type) {
        if (value == null || "undefined".equals(value.toString()) && !(value instanceof CharSequence)) {
            return type.isPrimitive() ? FAILED : null;
        }
        if (type.isPrimitive()) {
            return primitive(value, type);
        }
        if (type.isInstance(value)) {
            return value;
        }
        if (type == String.class) {
            return value instanceof CharSequence || value instanceof Number || value instanceof Boolean ? value.toString() : FAILED;
        }
        if (type == WorldCompat.class) {
            return value instanceof Level level ? WorldCompat.of(level) : FAILED;
        }
        if (type == PlayerCompat.class) {
            return value instanceof Player player ? PlayerCompat.of(player) : FAILED;
        }
        if (BOXES.containsValue(type)) {
            for (Map.Entry<Class<?>, Class<?>> box : BOXES.entrySet()) {
                if (box.getValue() == type) {
                    return primitive(value, box.getKey());
                }
            }
        }
        if (type == Class.class) {
            return value instanceof jdk.dynalink.beans.StaticClass known ? known.getRepresentedClass() : value instanceof LegacyType legacy ? legacy.type()
                : value instanceof org.openjdk.nashorn.api.scripting.JSObject named && named.getMember("class") instanceof Class<?> found ? found : FAILED;
        }
        Object actual = unwrap(value);
        if (type.isInstance(actual)) {
            return actual;
        }
        if (type == Component.class && value instanceof CharSequence) {
            return Component.literal(value.toString());
        }
        if (type == net.minecraft.resources.ResourceLocation.class && value instanceof CharSequence) {
            return net.minecraft.resources.ResourceLocation.tryParse(value.toString());
        }
        if (type == BlockState.class && actual instanceof Block block) {
            return block.defaultBlockState();
        }
        if (type == Item.class && actual instanceof Block block) {
            return block.asItem();
        }
        if (type == Direction.class && value instanceof Number side) {
            return Direction.from3DDataValue(side.intValue());
        }
        if (type == BlockPos.class && value instanceof jp.ngt.mccompat.ChunkCoordinates position) {
            return new BlockPos(position.posX, position.posY, position.posZ);
        }
        if (type.isInstance(wrap(value))) {
            return wrap(value);
        }
        if (type.isArray() || type.isInterface()) {
            try {
                Object converted = ScriptUtils.convert(value, type);
                return type.isInstance(converted) ? converted : FAILED;
            } catch (RuntimeException e) {
                return FAILED;
            }
        }
        return FAILED;
    }

    private static Object primitive(Object value, Class<?> type) {
        if (type == boolean.class) {
            return value instanceof Boolean ? value : value instanceof Number number ? (Object) (number.doubleValue() != 0.0D) : FAILED;
        }
        if (type == char.class) {
            return value instanceof Character ? value
                : value instanceof CharSequence text && text.length() == 1 ? (Object) text.charAt(0)
                : value instanceof Number number ? (Object) (char) number.intValue() : FAILED;
        }
        Number number;
        if (value instanceof Number given) {
            number = given;
        } else if (value instanceof Boolean flag) {
            number = flag ? 1 : 0;
        } else if (value instanceof CharSequence text) {
            try {
                number = Double.valueOf(text.toString().trim());
            } catch (NumberFormatException e) {
                return FAILED;
            }
        } else {
            return FAILED;
        }
        if (type == int.class) {
            return number.intValue();
        }
        if (type == double.class) {
            return number.doubleValue();
        }
        if (type == float.class) {
            return number.floatValue();
        }
        if (type == long.class) {
            return number.longValue();
        }
        return type == short.class ? (Object) number.shortValue() : (Object) number.byteValue();
    }
}
