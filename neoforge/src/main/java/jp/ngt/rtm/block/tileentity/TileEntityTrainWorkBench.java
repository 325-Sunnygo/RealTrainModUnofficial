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

/** 作業台の中身 (0-24 材料、25-29 道床) */
public class TileEntityTrainWorkBench extends BlockEntity implements jp.ngt.mccompat.tileentity.LegacyTile {
    public static final int GRID_SIZE = 25;
    public static final int BALLAST_SIZE = 5;
    public static final int MAX_CRAFTING_TIME = 64;
    /** 本家の名前 */
    public static final int Max_CraftingTime = MAX_CRAFTING_TIME;

    public final NonNullList<ItemStack> items = NonNullList.withSize(GRID_SIZE + BALLAST_SIZE, ItemStack.EMPTY);
    private int craftingTime;
    private boolean crafting;
    private boolean creative;

    /** 先に作って後から置く */
    public TileEntityTrainWorkBench() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.TRAIN_WORKBENCH.get().defaultBlockState());
    }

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

    public void setCraftingTime(int time) {
        this.craftingTime = time;
    }

    public void startCrafting(Object player, boolean sendPacket) {
        var user = jp.ngt.mccompat.PlayerCompat.unwrap(player);
        this.startCrafting(user != null && user.getAbilities().instabuild);
    }

    /** 25 個の材料と 5 個の道床を画面へ出す */
    public void readItemsFromTile(net.minecraft.world.Container inventory, net.minecraft.world.Container ballast) {
        for (int i = 0; i < this.items.size(); i++) {
            (i < GRID_SIZE ? inventory : ballast).setItem(i < GRID_SIZE ? i : i - GRID_SIZE, this.items.get(i));
        }
    }

    public void writeItemsToTile(net.minecraft.world.Container inventory, net.minecraft.world.Container ballast) {
        for (int i = 0; i < this.items.size(); i++) {
            this.items.set(i, (i < GRID_SIZE ? inventory : ballast).getItem(i < GRID_SIZE ? i : i - GRID_SIZE));
        }
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }
}
