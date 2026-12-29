package com.portofino.realtrainmodunofficial.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * バール (CrowbarItem): 本家 RTM / KaizPatchX と完全同一の連結・連結解除ツール。
 * 実際の連結処理は EntityTrainBase.interactTrain (ボギー右クリック) で行う。
 */
public class CrowbarItem extends Item {
    public CrowbarItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }
}
