package jp.ngt.rtm.render;

import net.minecraft.world.level.block.entity.BlockEntity;

/** 設置物の描画 */
public abstract class TileEntityPartsRenderer extends PartsRenderer {

    public TileEntityPartsRenderer(String... par1) {
        super(par1);
    }

    public void render(Object t, int pass, float partialTick) {
        this.currentPass = pass;
        this.execRenderScript(t, pass, partialTick);
    }

    public int getTick(Object tile) {
        if (tile instanceof BlockEntity be && be.getLevel() != null) {
            return (int) be.getLevel().getGameTime();
        }
        return 0;

    }

    public int getMetadata(Object tile) {
        if (tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
                && be.getBlockState() != null
                && be.getBlockState().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE)) {
            return ((net.minecraft.world.level.block.state.properties.RailShape)
                    be.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE)).ordinal();
        }
        return 0;
    }

    @Override
    public net.minecraft.world.level.Level getWorld(Object tile) {
        if (tile instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
            return be.getLevel();
        }
        return null;
    }

    public int getX(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getX() : 0;
    }

    public int getY(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getY() : 0;
    }

    public int getZ(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getZ() : 0;
    }
}
