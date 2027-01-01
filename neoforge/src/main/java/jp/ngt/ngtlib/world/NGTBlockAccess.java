package jp.ngt.ngtlib.world;

import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.block.NGTOUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

/** NGTObject だけを見る。光は空から */
public class NGTBlockAccess implements IBlockAccessNGT {
    private final Level world;
    private final NGTObject blockObject;

    public NGTBlockAccess(Object world, NGTObject blockObject) {
        this.world = BlockUtil.toLevel(world);
        this.blockObject = blockObject;
    }

    /** 1.7.10 の面の明るさ */
    static float shade(Direction direction, boolean shade) {
        if (!shade) return 1.0F;
        return switch (direction) {
            case DOWN -> 0.5F;
            case UP -> 1.0F;
            case NORTH, SOUTH -> 0.8F;
            default -> 0.6F;
        };
    }

    /** 草や葉は海の色 (本家) */
    static int oceanTint(Level world, BlockPos pos, ColorResolver resolver) {
        return resolver.getColor(ocean(world).value(), pos.getX(), pos.getZ());
    }

    static Holder<Biome> ocean(Level world) {
        return world.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.OCEAN);
    }

    static BlockEntity tile(Level world, BlockSet set, BlockPos pos) {
        try {
            BlockEntity tile = set.state.getBlock() instanceof jp.ngt.rtm.block.BlockInstalled ? jp.ngt.rtm.block.BlockInstalled.createTile(pos, set.state)
                : set.state.getBlock() instanceof EntityBlock block ? block.newBlockEntity(pos, set.state) : null;
            if (tile == null) return null;
            tile.setLevel(world);
            NGTOUtil.place(tile, set.nbt, world);
            return tile;
        } catch (RuntimeException failure) {
            return null;
        }
    }

    @Override
    public BlockSet getBlockSet(int x, int y, int z) {
        return this.blockObject.getBlockSet(x, y, z);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return this.getBlockSet(pos.getX(), pos.getY(), pos.getZ()).state;
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return tile(this.world, this.getBlockSet(pos.getX(), pos.getY(), pos.getZ()), pos.immutable());
    }

    private boolean seesSky(int x, int y, int z) {
        for (int above = y + 1; above < this.blockObject.ySize; above++) {
            if (!this.getBlockSet(x, above, z).state.isAir()) return false;
        }
        return true;
    }

    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        if (layer == LightLayer.BLOCK) return 0;
        int x = pos.getX(), y = Math.max(pos.getY(), 0), z = pos.getZ();
        boolean solid = !this.blockObject.isValidPos(x, y, z) || this.getBlockSet(x, y, z).state.canOcclude();
        return solid || this.seesSky(x, y + 1, z) || this.seesSky(x + 1, y, z) || this.seesSky(x - 1, y, z)
            || this.seesSky(x, y, z + 1) || this.seesSky(x, y, z - 1) ? 15 : 0;
    }

    @Override public int getRawBrightness(BlockPos pos, int amount) { return Math.max(0, this.getBrightness(LightLayer.SKY, pos) - amount); }
    @Override public float getShade(Direction direction, boolean shade) { return shade(direction, shade); }
    @Override public LevelLightEngine getLightEngine() { return this.world.getLightEngine(); }
    @Override public int getBlockTint(BlockPos pos, ColorResolver resolver) { return oceanTint(this.world, pos, resolver); }
    @Override public int getHeight() { return Math.max(64, this.blockObject.ySize); }
    @Override public int getMinBuildHeight() { return 0; }

    /** 旧名 (IBlockAccess) */
    public net.minecraft.world.level.block.Block func_147439_a(int x, int y, int z) { return this.getBlockSet(x, y, z).block; }
    public BlockEntity func_147438_o(int x, int y, int z) { return this.getBlockEntity(new BlockPos(x, y, z)); }
    public int func_72802_i(int x, int y, int z, int light) {
        return this.getBrightness(LightLayer.SKY, new BlockPos(x, y, z)) << 20 | Math.max(0, light) << 4;
    }
    /** 空気のメタは 15 (本家) */
    public int func_72805_g(int x, int y, int z) { return this.func_147437_c(x, y, z) ? 15 : this.getBlockSet(x, y, z).metadata; }
    public int func_72879_k(int x, int y, int z, int side) { return 0; }
    public boolean func_147437_c(int x, int y, int z) { return this.getBlockSet(x, y, z).state.isAir(); }
    public Object func_72807_a(int x, int z) { return ocean(this.world).value(); }
    public int func_72800_K() { return 64; }
    public boolean func_72806_N() { return false; }
    public boolean isSideSolid(int x, int y, int z, Object side, boolean fallback) { return solid(this, x, y, z, side); }

    static boolean solid(IBlockAccessNGT world, int x, int y, int z, Object side) {
        Direction face = jp.ngt.mccompat.forge.ForgeDirection.unwrap(side);
        BlockPos pos = new BlockPos(x, y, z);
        return face != null && world.getBlockState(pos).isFaceSturdy(world, pos, face);
    }
}
