package net.neoforged.neoforge.common.extensions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/** NeoForge が Entity に足しているメソッド。 */
public interface IEntityExtension {
    default void onAddedToLevel() {
    }

    default void onRemovedFromLevel() {
    }

    default ItemStack getPickedResult(HitResult target) {
        ItemStack stack = ((Entity) (Object) this).getPickResult();
        return stack == null ? ItemStack.EMPTY : stack;
    }

    /** 保存される追加データ。実体は EntityMixin。 */
    default CompoundTag getPersistentData() {
        throw new AssertionError("EntityMixin was not applied");
    }
}
