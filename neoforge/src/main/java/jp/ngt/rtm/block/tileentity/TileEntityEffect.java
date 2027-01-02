package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 赤い球を描くためだけの BlockEntity */
public class TileEntityEffect extends BlockEntity implements jp.ngt.mccompat.tileentity.LegacyTile {
    public static final int Phase1 = 40;
    public static final int Phase2 = 400;
    public static final int Phase3 = 800;
    public static final float Scale = 20.0F;
    public static final float Slope1 = 0.03125F;
    public static final float Slope2 = 0.015625F;
    public static final float Radius = 2.0F;
    public static final float MaxDistance = 128.0F;

    public int tickCount;

    /** 先に作って後から置く */
    public TileEntityEffect() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.EFFECT.get().defaultBlockState());
    }

    public TileEntityEffect(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.EFFECT.get(), pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);
        this.tickCount = nbt.getInt("count");
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);
        nbt.putInt("count", this.tickCount);
    }

    /** 本家の nuclearDamage */
    public static net.minecraft.world.damagesource.DamageSource getNuclearDamage() {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : com.portofino.realtrainmodunofficial.registry.RtmDamageTypes.nuclear(server.registryAccess());
    }

    /** 本家でも常に false */
    public boolean shouldUpdateAsAtomicBomb() {
        return false;
    }

    public double getSigmoid(float x, float a) {
        return (1.0D / (1.0D + Math.exp(-x * a)) - 0.5D) * 2.0D;
    }

    public double getLinear(float x) {
        return x * Slope2 * Scale * Radius;
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return INFINITE;
    }

    @Override
    public double func_145833_n() {
        return 32.0D * 32.0D;
    }
}
