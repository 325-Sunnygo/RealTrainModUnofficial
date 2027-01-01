package jp.ngt.mccompat.forge;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;

/** 旧 ByteBufUtils */
public final class ByteBufUtils {
    private ByteBufUtils() {
    }

    public static int varIntByteCount(int value) {
        return VarInt.getByteSize(value);
    }

    public static int readVarInt(ByteBuf buffer, int maxSize) {
        int value = VarInt.read(buffer);
        if (VarInt.getByteSize(value) > maxSize) {
            throw new IllegalStateException("VarInt too big");
        }
        return value;
    }

    public static int readVarShort(ByteBuf buffer) {
        return VarInt.read(buffer);
    }

    public static void writeVarInt(ByteBuf buffer, int value, int maxSize) {
        if (VarInt.getByteSize(value) > maxSize) {
            throw new IllegalArgumentException("Integer is too big for a maximum of " + maxSize);
        }
        VarInt.write(buffer, value);
    }

    public static void writeVarShort(ByteBuf buffer, int value) {
        VarInt.write(buffer, value);
    }

    public static void writeUTF8String(ByteBuf buffer, String text) {
        new FriendlyByteBuf(buffer).writeUtf(text);
    }

    public static String readUTF8String(ByteBuf buffer) {
        return new FriendlyByteBuf(buffer).readUtf();
    }

    public static void writeTag(ByteBuf buffer, Object tag) {
        CompoundTag data = NBTTagCompound.unwrap(tag);
        new FriendlyByteBuf(buffer).writeNbt(data == null ? new CompoundTag() : data);
    }

    public static NBTTagCompound readTag(ByteBuf buffer) {
        CompoundTag data = new FriendlyByteBuf(buffer).readNbt();
        return new NBTTagCompound(data == null ? new CompoundTag() : data);
    }

    /** 中身は id・数・CustomData */
    public static void writeItemStack(ByteBuf buffer, Object item) {
        ItemStack stack = jp.ngt.mccompat.ItemStackCompat.unwrap(item);
        CompoundTag tag = new CompoundTag();
        if (stack != null && !stack.isEmpty()) {
            tag.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            tag.putInt("Count", stack.getCount());
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            if (data != null) {
                tag.put("tag", data.copyTag());
            }
        }
        writeTag(buffer, tag);
    }

    public static ItemStack readItemStack(ByteBuf buffer) {
        CompoundTag tag = readTag(buffer).tag;
        if (!tag.contains("id")) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(tag.getString("id"))), tag.getInt("Count"));
        if (tag.contains("tag")) {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag.getCompound("tag")));
        }
        return stack;
    }
}
