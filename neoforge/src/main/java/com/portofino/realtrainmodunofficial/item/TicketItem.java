package com.portofino.realtrainmodunofficial.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/** 切符 */
public class TicketItem extends jp.ngt.rtm.item.ItemTicket {

    private static final String KEY_RIDES = "Rides";
    private static final String KEY_ENTERED = "Entered";

    private final int defaultRides;

    public TicketItem(int defaultRides) {
        super(defaultRides > 1 ? 1 : 0, new Properties().stacksTo(1));
        this.defaultRides = defaultRides;
    }

    public ItemStack createIssued() {
        ItemStack stack = new ItemStack(this);
        write(stack, defaultRides, false);
        return stack;
    }

    public ItemStack consume(ItemStack stack) {
        CompoundTag tag = read(stack);
        int rides = tag.contains(KEY_RIDES) ? tag.getInt(KEY_RIDES) : defaultRides;
        boolean entered = tag.getBoolean(KEY_ENTERED);

        if (entered) {
            if (rides <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack out = new ItemStack(this);
            write(out, rides, false);
            return out;
        }
        if (rides <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = new ItemStack(this);
        write(out, rides - 1, true);
        return out;
    }

    public boolean isEntered(ItemStack stack) {
        return read(stack).getBoolean(KEY_ENTERED);
    }

    public int getRides(ItemStack stack) {
        CompoundTag tag = read(stack);
        return tag.contains(KEY_RIDES) ? tag.getInt(KEY_RIDES) : defaultRides;
    }

    public void setRides(ItemStack stack, int rides) {
        write(stack, rides, isEntered(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (defaultRides > 1) {
            tooltip.add(Component.translatable("tooltip.realtrainmodunofficial.ticket.remaining", getRides(stack))
                .withStyle(ChatFormatting.GRAY));
        }
        if (isEntered(stack)) {
            tooltip.add(Component.translatable("tooltip.realtrainmodunofficial.ticket.entered")
                .withStyle(ChatFormatting.GRAY));
        }
    }

    private static CompoundTag read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    private static void write(ItemStack stack, int rides, boolean entered) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(KEY_RIDES, Math.max(0, rides));
        tag.putBoolean(KEY_ENTERED, entered);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
