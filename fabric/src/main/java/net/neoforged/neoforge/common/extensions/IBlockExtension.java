package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** NeoForge が Block に足しているメソッド。呼び出しは BlockLightEngineMixin、ServerPlayerGameModeMixin、BlockSound*Mixin。 */
public interface IBlockExtension {
    default int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getLightEmission();
    }

    default boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                        boolean willHarvest, FluidState fluid) {
        return level.setBlock(pos, fluid.createLegacyBlock(), 3);
    }

    default net.minecraft.world.level.block.SoundType getSoundType(BlockState state, net.minecraft.world.level.LevelReader level,
                                        BlockPos pos, net.minecraft.world.entity.Entity entity) {
        return state.getSoundType();
    }

    default float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        return ((net.minecraft.world.level.block.Block) this).getExplosionResistance();
    }

    default boolean isLadder(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos,
                             net.minecraft.world.entity.LivingEntity entity) {
        return state.is(net.minecraft.tags.BlockTags.CLIMBABLE);
    }

    /** 置いた物だけ場所ごとに決める。ほかのブロックには触らない。 */
    static net.minecraft.world.level.block.SoundType soundTypeAt(net.minecraft.world.level.block.SoundType original, BlockState state,
            net.minecraft.world.level.LevelReader level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
        return level != null && state.getBlock() instanceof com.portofino.realtrainmodunofficial.block.InstalledObjectBlock block
            ? block.getSoundType(state, level, pos, entity) : original;
    }
}
