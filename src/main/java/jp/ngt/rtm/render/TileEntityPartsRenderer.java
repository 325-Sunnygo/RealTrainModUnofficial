package jp.ngt.rtm.render;

import jp.ngt.ngtlib.io.ScriptUtil;
import net.minecraft.world.level.block.entity.BlockEntity;

/** jp.ngt.rtm.render.TileEntityPartsRenderer */
public abstract class TileEntityPartsRenderer extends PartsRenderer {

    public TileEntityPartsRenderer(String... par1) {
        super(par1);
    }

    /** render: script render(tileEntity, pass, partia */
    public void render(Object t, int pass, float partialTick) {
        this.currentPass = pass;
        // script flag (call modelrendering )
        this.execRenderScript(t, pass, partialTick);
    }

    public int getTick(Object tile) {
        if (tile instanceof BlockEntity be && be.getLevel() != null) {
            return (int) be.getLevel().getGameTime();
        }
        return 0;

    }
    // ---- original KaizPatchX TileEntityPartsRenderer.java:15-35 script API ----

    /** getMetadata: 1.7.10 numeric 1.21 blockstate from * (rail RailShape = 1.7.10 0... */
    public int getMetadata(Object tile) {
        if (tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
                && be.getBlockState() != null
                && be.getBlockState().hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE)) {
            return ((net.minecraft.world.level.block.state.properties.RailShape)
                    be.getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.RAIL_SHAPE)).ordinal();
        }
        return 0;
    }

    /** getWorld: entity.getWorldObj() */
    @Override
    public net.minecraft.world.level.Level getWorld(Object tile) {
        if (tile instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
            return be.getLevel();
        }
        return null;
    }

    /** getX: entity.xCoord */
    public int getX(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getX() : 0;
    }

    /** getY: entity.yCoord */
    public int getY(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getY() : 0;
    }

    /** getZ: entity.zCoord */
    public int getZ(Object tile) {
        return tile instanceof net.minecraft.world.level.block.entity.BlockEntity be
            ? be.getBlockPos().getZ() : 0;
    }


    // ==== ★GraalJS compatibility (tools/generate_graaljs_overloads.py generate) ====
    /** ★GraalJS compatibility (generate) */
    public void render(Object t, double pass, double partialTick) {
    this.render(t, (int) pass, (float) partialTick);
    }

}
