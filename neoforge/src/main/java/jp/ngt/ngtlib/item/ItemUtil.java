package jp.ngt.ngtlib.item;

import com.portofino.realtrainmodunofficial.script.legacy.LegacyItemMembers;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** アイテムの比較と NBT */
public final class ItemUtil {
    public ItemUtil() {
    }

    /** ダメージ 32767 は何でも */
    public static boolean isItemEqual(Object first, Object second) {
        ItemStack a = ItemStackCompat.unwrap(first), b = ItemStackCompat.unwrap(second);
        int damage1 = new ItemStackCompat(a).getItemDamage(), damage2 = new ItemStackCompat(b).getItemDamage();
        return a.getItem() == b.getItem() && (damage1 == damage2 || damage1 == 32767 || damage2 == 32767);
    }

    public static NBTTagCompound writeToNBT(NBTTagCompound nbt, Object stack) {
        ItemStack item = ItemStackCompat.unwrap(stack);
        LegacyItemMembers.OfStack.func_77955_b(item, nbt.tag);
        nbt.setInteger("Count", item.getCount());
        return nbt;
    }

    public static ItemStack readFromNBT(NBTTagCompound nbt) {
        ItemStack item = LegacyItemMembers.StackStatics.func_77949_a(nbt.tag);
        if (item != null) item.setCount(nbt.getInteger("Count"));
        return item;
    }

    /** 本の 1 ページ目 */
    public static String[] bookToStrings(Object stack) {
        ItemStack book = ItemStackCompat.unwrap(stack);
        var draft = book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        if (draft != null && !draft.pages().isEmpty()) return draft.pages().getFirst().raw().split("\\n");
        var written = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null && !written.pages().isEmpty()) return written.pages().getFirst().raw().getString().split("\\n");
        return new String[0];
    }

    /** 1.12.2: 面の向こうの場所 */
    public static net.minecraft.core.BlockPos getPlacePos(net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) {
        return pos.relative(side);
    }

    public static ItemStack[] getEmptyArray(int size) {
        ItemStack[] array = new ItemStack[size];
        java.util.Arrays.fill(array, ItemStack.EMPTY);
        return array;
    }
}
