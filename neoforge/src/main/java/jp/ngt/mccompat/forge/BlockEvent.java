package jp.ngt.mccompat.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** 旧 BlockEvent */
public class BlockEvent extends Event {
    public final int x, y, z;
    public final Level world;
    public final Block block;

    public BlockEvent(Level world, BlockPos pos, Block block) {
        this.world = world;
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
        this.block = block;
    }

    public Level getWorld() {
        return this.world;
    }

    public BlockPos getPos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    /** 壊す前 */
    @Cancelable
    public static class BreakEvent extends BlockEvent {
        private final Player player;

        public BreakEvent(Level world, BlockPos pos, Block block, Player player) {
            super(world, pos, block);
            this.player = player;
        }

        public Player getPlayer() {
            return this.player;
        }
    }
}
