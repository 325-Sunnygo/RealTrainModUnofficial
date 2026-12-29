package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 本家 TileEntityTrainWorkBench: 作業台の中身 (0-24 = 材料、25-29 = 道床) と製作の進み */
public class TileEntityTrainWorkBench extends BlockEntity {
    public static final int GRID_SIZE = 25;
    public static final int BALLAST_SIZE = 5;
    public static final int MAX_CRAFTING_TIME = 64;

    public final NonNullList<ItemStack> items = NonNullList.withSize(GRID_SIZE + BALLAST_SIZE, ItemStack.EMPTY);
    private int craftingTime;
    private boolean crafting;
    private boolean creative;

    public TileEntityTrainWorkBench(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.TRAIN_WORKBENCH.get(), pos, state);
    }

    public void tick() {
        if (!this.crafting) {
            return;
        }
        if (this.craftingTime < MAX_CRAFTING_TIME) {
            this.craftingTime = this.creative ? MAX_CRAFTING_TIME : this.craftingTime + 1;
        } else {
            this.craftingTime = 0;
            this.crafting = false;
        }
    }

    public int getCraftingTime() {
        return this.craftingTime;
    }

    public boolean isCrafting() {
        return this.crafting;
    }

    public void startCrafting(boolean creative) {
        this.craftingTime = 0;
        this.crafting = true;
        this.creative = creative;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);
        ContainerHelper.saveAllItems(nbt, this.items, provider);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);
        this.items.clear();
        ContainerHelper.loadAllItems(nbt, this.items, provider);
    }
}
