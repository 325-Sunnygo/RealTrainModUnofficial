package jp.ngt.rtm.item;

import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** 塗装ツールの設定 */
public class PaintProperty {
    private static final String KEY = "PaintProp";

    public int color = 0xFFFFFF;
    public int alpha = 0xFF;
    public int radius = 1;
    public int type = 0;

    public static PaintProperty readFromNBT(Object nbt) {
        CompoundTag tag = NBTTagCompound.unwrap(nbt);
        PaintProperty property = new PaintProperty();
        property.color = tag.getInt("Color");
        property.alpha = tag.getInt("Alpha");
        property.radius = tag.getInt("Radius");
        property.type = tag.getInt("Type");
        return property;
    }

    public void writeToNBT(Object nbt) {
        CompoundTag tag = NBTTagCompound.unwrap(nbt);
        tag.putInt("Color", this.color);
        tag.putInt("Alpha", this.alpha);
        tag.putInt("Radius", this.radius);
        tag.putInt("Type", this.type);
    }

    public static PaintProperty getProperty(Object item) {
        CustomData data = ItemStackCompat.unwrap(item).getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return data.contains(KEY) ? readFromNBT(data.copyTag().getCompound(KEY)) : new PaintProperty();
    }

    public void setProperty(Object item) {
        ItemStack stack = ItemStackCompat.unwrap(item);
        CompoundTag nbt = new CompoundTag();
        this.writeToNBT(nbt);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(KEY, nbt));
    }

    public enum EnumPaintType {
        pen_circle(0, 0),
        pen_square(32, 0),
        brush(64, 0),
        eraser_circle(96, 0),
        eraser_square(128, 0);

        public final int iconU;
        public final int iconV;

        EnumPaintType(int u, int v) {
            this.iconU = u;
            this.iconV = v;
        }
    }
}
