package net.neoforged.neoforge.common.extensions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/** Entity に足すメソッド */
public interface IEntityExtension {
    default void onAddedToLevel() {
    }

    default void onRemovedFromLevel() {
    }

    default ItemStack getPickedResult(HitResult target) {
        ItemStack stack = ((Entity) (Object) this).getPickResult();
        return stack == null ? ItemStack.EMPTY : stack;
    }

    /** 実体は EntityMixin */
    default CompoundTag getPersistentData() {
        throw new AssertionError("EntityMixin was not applied");
    }
}
