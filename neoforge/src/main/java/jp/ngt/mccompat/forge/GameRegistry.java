package jp.ngt.mccompat.forge;

import jp.ngt.mccompat.LegacyBlockNames;
import jp.ngt.mccompat.LegacyItemForms;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** 旧 GameRegistry。探す方だけ */
@SuppressWarnings("unused")
public final class GameRegistry {
    private GameRegistry() {
    }

    public static Block findBlock(String mod, String name) {
        return LegacyBlockNames.block(mod + ":" + name);
    }

    public static Item findItem(String mod, String name) {
        return LegacyItemForms.item(mod + ":" + name);
    }

    public static ItemStack findItemStack(String mod, String name, int count) {
        Item item = findItem(mod, name);
        return item == null ? null : new ItemStack(item, count);
    }

    /** getFuelValue */
    public static int getFuelValue(ItemStack stack) {
        return net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity.getFuel().getOrDefault(stack.getItem(), 0);
    }

    public static UniqueIdentifier findUniqueIdentifierFor(Object target) {
        var id = target instanceof Block block ? BuiltInRegistries.BLOCK.getKey(block) : target instanceof Item item ? BuiltInRegistries.ITEM.getKey(item) : null;
        return id == null ? null : new UniqueIdentifier(id.getNamespace(), id.getPath());
    }

    public static final class UniqueIdentifier {
        public final String modId;
        public final String name;

        public UniqueIdentifier(String modId, String name) {
            this.modId = modId;
            this.name = name;
        }

        @Override
        public String toString() {
            return this.modId + ":" + this.name;
        }
    }
}
