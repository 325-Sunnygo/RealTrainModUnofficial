package jp.ngt.rtm.gui;

import jp.ngt.mccompat.PlayerCompat;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 作業台の出来上がり。材料は減らさない */
public class SlotWorkBench extends Slot {
    private final Player player;
    private int amountCrafted;

    public SlotWorkBench(Object player, Object craftMatrix, Object result, int index, int x, int y) {
        super((Container) result, index, x, y);
        this.player = PlayerCompat.unwrap(player);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack remove(int count) {
        if (this.hasItem()) {
            this.amountCrafted += Math.min(count, this.getItem().getCount());
        }
        return super.remove(count);
    }

    @Override
    protected void onQuickCraft(ItemStack stack, int count) {
        this.amountCrafted += count;
        this.checkTakeAchievements(stack);
    }

    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        if (this.amountCrafted > 0) {
            stack.onCraftedBy(this.player.level(), this.player, this.amountCrafted);
        }
        this.amountCrafted = 0;
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        this.checkTakeAchievements(stack);
        super.onTake(player, stack);
    }
}
