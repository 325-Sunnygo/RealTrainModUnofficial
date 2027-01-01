package com.portofino.realtrainmodunofficial.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** バール。連結と連結解除、転炉の建造 */
public class CrowbarItem extends jp.ngt.rtm.item.ItemCrowbar {
    public CrowbarItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }
}
