package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.LegacyBlockIds;
import jp.ngt.mccompat.MaterialCompat;
import jp.ngt.mccompat.MovingObjectPosition;
import jp.ngt.mccompat.init.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Random;

/** Block・IBlockState・TileEntity・BlockPos・EnumFacing */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyBlockMembers {
    private static final BlockGetter NOWHERE = EmptyBlockGetter.INSTANCE;

    private LegacyBlockMembers() {
    }

    private static AABB bounds(VoxelShape shape) {
        return shape.isEmpty() ? new AABB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D) : shape.bounds();
    }

    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    /** 描かれ方の番号: 液体 4、ブロックの形 0、見えない -1 */
    private static int renderType(BlockState state) {
        return state.getBlock() instanceof LiquidBlock ? 4 : state.getRenderShape() == RenderShape.INVISIBLE ? -1 : 0;
    }

    public static final class OfBlock {
        /** blockMaterial / getMaterial */
        public static Object field_149764_J(Block b) { return MaterialCompat.of(b.defaultBlockState()); }
        public static Object func_149688_o(Block b) { return MaterialCompat.of(b.defaultBlockState()); }
        public static Object func_149688_o(Block b, BlockState state) { return MaterialCompat.of(state); }
        /** slipperiness */
        public static float field_149765_K(Block b) { return b.getFriction(); }
        /** stepSound / getSoundType */
        public static Object field_149762_H(Block b) { return b.defaultBlockState().getSoundType(); }
        public static Object func_185467_w(Block b) { return b.defaultBlockState().getSoundType(); }
        /** isBlockContainer / hasTileEntity */
        public static boolean field_149758_A(Block b) { return b instanceof EntityBlock; }
        public static boolean func_149716_u(Block b) { return Blocks.func_149716_u(b); }
        /** hasTileEntity (Forge) */
        public static boolean hasTileEntity(Block b, Object meta) { return Blocks.func_149716_u(b); }
        /** getBlockHardness */
        public static float func_149712_f(Block b, Level w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).getDestroySpeed(w, at(x, y, z)); }
        public static float func_176195_g(Block b, BlockState s, Level w, BlockPos p) { return s.getDestroySpeed(w, p); }
        public static float field_149782_v(Block b) { return b.defaultDestroyTime(); }
        /** getExplosionResistance */
        public static float func_149638_a(Block b, Entity e) { return b.getExplosionResistance(); }
        public static float field_149781_w(Block b) { return b.getExplosionResistance(); }
        /** getLightValue / getLightOpacity */
        public static int func_149750_m(Block b) { return b.defaultBlockState().getLightEmission(); }
        public static int field_149784_t(Block b) { return b.defaultBlockState().getLightEmission(); }
        public static int func_149750_m(Block b, BlockState s) { return s.getLightEmission(); }
        public static int func_149717_k(Block b) { return b.defaultBlockState().getLightBlock(NOWHERE, BlockPos.ZERO); }
        public static int field_149786_r(Block b) { return func_149717_k(b); }
        public static int func_149717_k(Block b, BlockState s) { return s.getLightBlock(NOWHERE, BlockPos.ZERO); }
        /** isOpaqueCube / renderAsNormalBlock / isFullCube / isNormalCube / isFullBlock */
        public static boolean func_149662_c(Block b) { return b.defaultBlockState().isSolidRender(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149662_c(Block b, BlockState s) { return s.isSolidRender(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149686_d(Block b) { return b.defaultBlockState().isCollisionShapeFullBlock(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149686_d(Block b, BlockState s) { return s.isCollisionShapeFullBlock(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149721_r(Block b) { return b.defaultBlockState().isRedstoneConductor(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149721_r(Block b, BlockState s) { return s.isRedstoneConductor(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149637_q(Block b) { return func_149721_r(b); }
        public static boolean func_149637_q(Block b, BlockState s) { return s.isRedstoneConductor(NOWHERE, BlockPos.ZERO); }
        public static boolean func_149730_j(Block b) { return func_149662_c(b); }
        public static boolean func_149730_j(Block b, BlockState s) { return func_149662_c(b, s); }
        /** getRenderType / getRenderBlockPass */
        public static int func_149645_b(Block b) { return renderType(b.defaultBlockState()); }
        public static Object func_149645_b(Block b, BlockState s) { return s.getRenderShape(); }
        public static int func_149701_w(Block b) { return MaterialCompat.of(b.defaultBlockState()) == MaterialCompat.field_151588_w || b instanceof LiquidBlock ? 1 : 0; }
        /** getBlockBoundsMinX … MaxZ とフィールド */
        public static double func_149704_x(Block b) { return bounds(b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO)).minX; }
        public static double func_149753_y(Block b) { return bounds(b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO)).maxX; }
        public static double func_149665_z(Block b) { return bounds(b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO)).minY; }
        public static double func_149669_A(Block b) { return bounds(b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO)).maxY; }
        public static double func_149706_B(Block b) { return bounds(b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO)).minZ; }
        public static double func_149693_C(Block b) { return bounds(b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO)).maxZ; }
        public static double field_149759_B(Block b) { return func_149704_x(b); }
        public static double field_149755_E(Block b) { return func_149753_y(b); }
        public static double field_149760_C(Block b) { return func_149665_z(b); }
        public static double field_149756_F(Block b) { return func_149669_A(b); }
        public static double field_149754_D(Block b) { return func_149706_B(b); }
        public static double field_149757_G(Block b) { return func_149693_C(b); }
        public static void func_149719_a(Block b, Level w, int x, int y, int z) { }
        public static void func_149683_g(Block b) { }
        /** getCollisionBoundingBoxFromPool / getSelectedBoundingBoxFromPool */
        public static AABB func_149668_a(Block b, Level w, int x, int y, int z) { return moved(w.getBlockState(at(x, y, z)).getCollisionShape(w, at(x, y, z)), at(x, y, z)); }
        public static AABB func_149633_g(Block b, Level w, int x, int y, int z) { return moved(w.getBlockState(at(x, y, z)).getShape(w, at(x, y, z)), at(x, y, z)); }
        public static AABB func_185496_a(Block b, BlockState s, BlockGetter w, BlockPos p) { return bounds(s.getShape(w, p)); }
        public static AABB func_180646_a(Block b, BlockState s, BlockGetter w, BlockPos p) { VoxelShape shape = s.getCollisionShape(w, p); return shape.isEmpty() ? null : shape.bounds(); }
        public static AABB func_180640_a(Block b, BlockState s, Level w, BlockPos p) { return moved(s.getShape(w, p), p); }
        /** collisionRayTrace */
        public static Object func_149731_a(Block b, Level w, int x, int y, int z, Vec3 from, Vec3 to) { return MovingObjectPosition.of(w.getBlockState(at(x, y, z)).getShape(w, at(x, y, z)).clip(from, to, at(x, y, z))); }
        public static Object func_180636_a(Block b, BlockState s, Level w, BlockPos p, Vec3 from, Vec3 to) { return MovingObjectPosition.of(s.getShape(w, p).clip(from, to, p)); }
        /** getMixedBrightnessForBlock */
        public static int func_149677_c(Block b, Level w, int x, int y, int z) { return LegacyWorldMembers.packedLight(w, at(x, y, z), w.getBlockState(at(x, y, z)).getLightEmission()); }
        public static int func_185484_c(Block b, BlockState s, Level w, BlockPos p) { return LegacyWorldMembers.packedLight(w, p, s.getLightEmission()); }
        /** getBlockColor / getRenderColor / colorMultiplier */
        public static int func_149635_D(Block b) { return 0xFFFFFF; }
        public static int func_149741_i(Block b, int meta) { return LegacyClientMembers.blockColor(Blocks.stateFor(b, meta), null, null); }
        public static int func_149720_d(Block b, Level w, int x, int y, int z) { return LegacyClientMembers.blockColor(w.getBlockState(at(x, y, z)), w, at(x, y, z)); }
        /** getMapColor */
        public static Object func_149728_f(Block b, int meta) { return Blocks.stateFor(b, meta).getMapColor(NOWHERE, BlockPos.ZERO); }
        public static Object func_180659_g(Block b, BlockState s, BlockGetter w, BlockPos p) { return s.getMapColor(w, p); }
        /** shouldSideBeRendered */
        public static boolean func_149646_a(Block b, Level w, int x, int y, int z, int side) {
            Direction d = Direction.from3DDataValue(side);
            BlockPos p = at(x, y, z).relative(d.getOpposite());
            return Block.shouldRenderFace(w.getBlockState(p), w, p, d, at(x, y, z));
        }
        /** getUnlocalizedName / getLocalizedName */
        public static String func_149739_a(Block b) { ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b); return "tile." + ("minecraft".equals(id.getNamespace()) ? "" : id.getNamespace() + ".") + id.getPath(); }
        public static String func_149732_F(Block b) { return b.getName().getString(); }
        /** getTextureName */
        public static String func_149641_N(Block b) { return BuiltInRegistries.BLOCK.getKey(b).getPath(); }
        /** getItemDropped / damageDropped / quantityDropped / getItem / getDamageValue */
        public static Item func_149650_a(Block b, int meta, Object random, int fortune) { return Blocks.stateFor(b, meta).getBlock().asItem(); }
        public static Item func_180660_a(Block b, BlockState s, Object random, int fortune) { return s.getBlock().asItem(); }
        public static int func_149692_a(Block b, int meta) { return meta; }
        public static int func_180651_a(Block b, BlockState s) { return LegacyBlockIds.meta(s); }
        public static int func_149745_a(Block b, Object random) { return 1; }
        public static Item func_149694_d(Block b, Level w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).getBlock().asItem(); }
        public static int func_149643_k(Block b, Level w, int x, int y, int z) { return LegacyBlockIds.meta(w.getBlockState(at(x, y, z))); }
        /** dropBlockAsItem */
        public static void func_149697_b(Block b, Level w, int x, int y, int z, int meta, int fortune) { Block.dropResources(Blocks.stateFor(b, meta), w, at(x, y, z)); }
        public static void func_176226_b(Block b, Level w, BlockPos p, BlockState s, int fortune) { Block.dropResources(s, w, p); }
        public static void func_149642_a(Block b, Level w, int x, int y, int z, ItemStack stack) { Block.popResource(w, at(x, y, z), stack); }
        /** canPlaceBlockAt / canPlaceBlockOnSide / canBlockStay / isReplaceable */
        public static boolean func_149742_c(Block b, Level w, int x, int y, int z) { return func_176196_c(b, w, at(x, y, z)); }
        public static boolean func_176196_c(Block b, Level w, BlockPos p) { return w.getBlockState(p).canBeReplaced() && b.defaultBlockState().canSurvive(w, p); }
        public static boolean func_149707_d(Block b, Level w, int x, int y, int z, int side) { return func_176196_c(b, w, at(x, y, z)); }
        public static boolean func_176198_a(Block b, Level w, BlockPos p, Direction side) { return func_176196_c(b, w, p); }
        public static boolean func_149718_j(Block b, Level w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).canSurvive(w, at(x, y, z)); }
        public static boolean func_176200_f(Block b, BlockGetter w, BlockPos p) { return w.getBlockState(p).canBeReplaced(); }
        /** isPassable (getBlocksMovement) */
        public static boolean func_149655_b(Block b, Level w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).getCollisionShape(w, at(x, y, z)).isEmpty(); }
        public static boolean func_176205_b(Block b, BlockGetter w, BlockPos p) { return w.getBlockState(p).getCollisionShape(w, p).isEmpty(); }
        /** isCollidable / canCollideCheck */
        public static boolean func_149703_v(Block b) { return !b.defaultBlockState().getShape(NOWHERE, BlockPos.ZERO).isEmpty(); }
        public static boolean func_149678_a(Block b, int meta, boolean liquid) { return func_149703_v(b) || liquid && b instanceof LiquidBlock; }
        public static boolean func_176209_a(Block b, BlockState s, boolean liquid) { return func_149678_a(b, 0, liquid); }
        /** onBlockActivated: 右クリックした時と同じ */
        public static boolean func_149727_a(Block b, Level w, int x, int y, int z, Player player, int side, float hx, float hy, float hz) { return func_180639_a(b, w, at(x, y, z), w.getBlockState(at(x, y, z)), player, InteractionHand.MAIN_HAND, Direction.from3DDataValue(side), hx, hy, hz); }
        public static boolean func_180639_a(Block b, Level w, BlockPos p, BlockState s, Player player, InteractionHand hand, Direction side, float hx, float hy, float hz) {
            return s.useWithoutItem(w, player, new BlockHitResult(new Vec3(p.getX() + hx, p.getY() + hy, p.getZ() + hz), side, p, false)).consumesAction();
        }
        /** canProvidePower / isProvidingWeakPower / isProvidingStrongPower / getWeakPower / getStrongPower */
        public static boolean func_149744_f(Block b) { return b.defaultBlockState().isSignalSource(); }
        public static boolean func_149744_f(Block b, BlockState s) { return s.isSignalSource(); }
        public static int func_149709_b(Block b, Level w, int x, int y, int z, int side) { return w.getBlockState(at(x, y, z)).getSignal(w, at(x, y, z), Direction.from3DDataValue(side)); }
        public static int func_149748_c(Block b, Level w, int x, int y, int z, int side) { return w.getBlockState(at(x, y, z)).getDirectSignal(w, at(x, y, z), Direction.from3DDataValue(side)); }
        public static int func_180656_a(Block b, BlockState s, BlockGetter w, BlockPos p, Direction side) { return s.getSignal(w, p, side); }
        public static int func_176211_b(Block b, BlockState s, BlockGetter w, BlockPos p, Direction side) { return s.getDirectSignal(w, p, side); }
        /** hasComparatorInputOverride / getComparatorInputOverride */
        public static boolean func_149740_M(Block b) { return b.defaultBlockState().hasAnalogOutputSignal(); }
        public static int func_149736_g(Block b, Level w, int x, int y, int z, int side) { return w.getBlockState(at(x, y, z)).getAnalogOutputSignal(w, at(x, y, z)); }
        public static int func_180641_l(Block b, BlockState s, Level w, BlockPos p) { return s.getAnalogOutputSignal(w, p); }
        /** getMetaFromState / getStateFromMeta / getDefaultState / getBlockState */
        public static int func_176201_c(Block b, BlockState s) { return LegacyBlockIds.meta(s); }
        public static BlockState func_176203_a(Block b, int meta) { return Blocks.stateFor(b, meta); }
        public static BlockState func_176223_P(Block b) { return b.defaultBlockState(); }
        public static Object func_176194_O(Block b) { return b.getStateDefinition(); }
        public static BlockState func_176221_a(Block b, BlockState s, BlockGetter w, BlockPos p) { return s; }
        /** getMobilityFlag */
        public static int func_149656_h(Block b) { return b.defaultBlockState().getPistonPushReaction().ordinal(); }
        /** isAssociatedBlock */
        public static boolean func_149667_c(Block b, Block other) { return b == other || Blocks.canonical(b) == Blocks.canonical(other); }
        /** getAmbientOcclusionLightValue */
        public static float func_149685_I(Block b) { return b.defaultBlockState().getShadeBrightness(NOWHERE, BlockPos.ZERO); }
        /** Forge の isLeaves / isAir / isLadder */
        public static boolean isLeaves(Block b, Object... unused) { return b.defaultBlockState().is(net.minecraft.tags.BlockTags.LEAVES); }
    }

    private static AABB moved(VoxelShape shape, BlockPos pos) {
        return shape.isEmpty() ? null : shape.bounds().move(pos);
    }

    public static final class BlockStatics {
        /** getIdFromBlock / getBlockById / getBlockFromName / getBlockFromItem / isEqualTo */
        public static int func_149682_b(Block b) { return LegacyBlockIds.id(b); }
        public static Block func_149729_e(int id) { return LegacyBlockIds.block(id); }
        public static Block func_149684_b(String name) {
            try {
                return LegacyBlockIds.block(Integer.parseInt(name));
            } catch (NumberFormatException e) {
                ResourceLocation id = ResourceLocation.tryParse(name);
                Block found = id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
                if (found != null) return found;
                String flat = net.minecraft.util.datafix.fixes.BlockStateData.upgradeBlock(name.contains(":") ? name : "minecraft:" + name);
                return flat == null ? null : BuiltInRegistries.BLOCK.getOptional(ResourceLocation.tryParse(flat)).orElse(null);
            }
        }
        public static Block func_149634_a(Item item) { return Block.byItem(item); }
        public static boolean func_149680_a(Block a, Block b) { return a != null && b != null && OfBlock.func_149667_c(a, b); }
        /** getStateId / getStateById (番号 + メタデータ << 12) */
        public static int func_176210_f(BlockState s) { int i = LegacyBlockIds.index(s); return i < 0 ? LegacyBlockIds.id(s.getBlock()) : i >> 4 | (i & 15) << 12; }
        public static BlockState func_176220_d(int id) { BlockState s = LegacyBlockIds.state(id & 4095, id >> 12 & 15); return s == null ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s; }
        /** blockRegistry */
        public static Object field_149771_c() { return BuiltInRegistries.BLOCK; }
        /** FULL_BLOCK_AABB */
        public static AABB field_185505_j() { return new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D); }
        public static AABB field_185506_k() { return null; }
    }

    public static final class OfState {
        /** getValue: 1.12.2 の Property。昔の名前の文字列も受ける */
        public static Object func_177229_b(BlockState s, Object property) {
            Property<?> found = property instanceof Property<?> p ? p : s.getBlock().getStateDefinition().getProperty(String.valueOf(property));
            return found == null || !s.hasProperty(found) ? null : s.getValue(found);
        }
        /** withProperty */
        public static BlockState func_177226_a(BlockState s, Property<?> property, Object value) { return set(s, property, value); }
        /** getPropertyKeys */
        public static Object func_177227_a(BlockState s) { return s.getProperties(); }
        /** cycleProperty */
        public static BlockState func_177231_a(BlockState s, Property<?> property) { return s.cycle(property); }
        /** getMaterial */
        public static Object func_185904_a(BlockState s) { return MaterialCompat.of(s); }
        /** isFullBlock / isOpaqueCube / isFullCube / isNormalCube / isBlockNormalCube */
        public static boolean func_185913_b(BlockState s) { return s.isSolidRender(NOWHERE, BlockPos.ZERO); }
        public static boolean func_185914_p(BlockState s) { return s.isSolidRender(NOWHERE, BlockPos.ZERO); }
        public static boolean func_185917_h(BlockState s) { return s.isCollisionShapeFullBlock(NOWHERE, BlockPos.ZERO); }
        public static boolean func_185915_l(BlockState s) { return s.isRedstoneConductor(NOWHERE, BlockPos.ZERO); }
        public static boolean func_185898_k(BlockState s) { return s.isRedstoneConductor(NOWHERE, BlockPos.ZERO); }
        public static boolean func_185896_q(BlockState s) { return s.isFaceSturdy(NOWHERE, BlockPos.ZERO, Direction.UP); }
        /** getLightOpacity / getAmbientOcclusionLightValue / getPackedLightmapCoords */
        public static int func_185891_c(BlockState s) { return s.getLightBlock(NOWHERE, BlockPos.ZERO); }
        public static float func_185892_j(BlockState s) { return s.getShadeBrightness(NOWHERE, BlockPos.ZERO); }
        public static int func_185889_a(BlockState s, Level w, BlockPos p) { return LegacyWorldMembers.packedLight(w, p, s.getLightEmission()); }
        /** getBoundingBox / getCollisionBoundingBox / getSelectedBoundingBox */
        public static AABB func_185900_c(BlockState s, BlockGetter w, BlockPos p) { return bounds(s.getShape(w, p)); }
        public static AABB func_185890_d(BlockState s, BlockGetter w, BlockPos p) { VoxelShape shape = s.getCollisionShape(w, p); return shape.isEmpty() ? null : shape.bounds(); }
        public static AABB func_185918_c(BlockState s, Level w, BlockPos p) { return moved(s.getShape(w, p), p); }
        /** getActualState / causesSuffocation */
        public static BlockState func_185899_b(BlockState s, BlockGetter w, BlockPos p) { return s; }
        public static boolean func_191058_s(BlockState s) { return s.isSuffocating(NOWHERE, BlockPos.ZERO); }
        /** collisionRayTrace */
        public static Object func_185910_a(BlockState s, Level w, BlockPos p, Vec3 from, Vec3 to) { return MovingObjectPosition.of(s.getShape(w, p).clip(from, to, p)); }

        private static <T extends Comparable<T>> BlockState set(BlockState s, Property<T> property, Object value) {
            for (T candidate : property.getPossibleValues()) {
                if (candidate.equals(value) || property.getName(candidate).equalsIgnoreCase(String.valueOf(value))
                    || candidate instanceof Integer i && value instanceof Number n && i == n.intValue()) {
                    return s.setValue(property, candidate);
                }
            }
            return s;
        }
    }

    public static final class OfBlockEntity {
        /** worldObj / getWorld */
        public static Level field_145850_b(BlockEntity t) { return t.getLevel(); }
        public static Level func_145831_w(BlockEntity t) { return t.getLevel(); }
        /** xCoord / yCoord / zCoord */
        public static int field_145851_c(BlockEntity t) { return t.getBlockPos().getX(); }
        public static int field_145848_d(BlockEntity t) { return t.getBlockPos().getY(); }
        public static int field_145849_e(BlockEntity t) { return t.getBlockPos().getZ(); }
        /** pos / getPos / setPos */
        public static BlockPos field_174879_c(BlockEntity t) { return t.getBlockPos(); }
        public static BlockPos func_174877_v(BlockEntity t) { return t.getBlockPos(); }
        public static void func_174878_a(BlockEntity t, BlockPos p) { }
        /** setWorldObj */
        public static void func_145834_a(BlockEntity t, Level w) { t.setLevel(w); }
        /** hasWorldObj */
        public static boolean func_145830_o(BlockEntity t) { return t.hasLevel(); }
        /** isInvalid / tileEntityInvalid */
        public static boolean func_145837_r(BlockEntity t) { return t.isRemoved(); }
        public static boolean field_145846_f(BlockEntity t) { return t.isRemoved(); }
        /** getBlockMetadata / blockMetadata */
        public static int func_145832_p(BlockEntity t) { return t.getLevel() == null ? 0 : jp.ngt.mccompat.WorldCompat.of(t.getLevel()).func_72805_g(t.getBlockPos().getX(), t.getBlockPos().getY(), t.getBlockPos().getZ()); }
        public static int field_145847_g(BlockEntity t) { return func_145832_p(t); }
        /** getBlockType / blockType */
        public static Block func_145838_q(BlockEntity t) { return Blocks.canonical(t.getBlockState().getBlock()); }
        public static Block field_145854_h(BlockEntity t) { return func_145838_q(t); }
        /** getDistanceSq */
        public static double func_145835_a(BlockEntity t, double x, double y, double z) { return t.getBlockPos().distToCenterSqr(x, y, z); }
        /** getMaxRenderDistanceSquared */
        public static double func_145833_n(BlockEntity t) { return 4096.0D; }
        /** updateContainingBlockInfo / updateEntity */
        public static void func_145836_u(BlockEntity t) { }
        public static void func_145845_h(BlockEntity t) { }
        /** readFromNBT / writeToNBT */
        public static void func_145839_a(BlockEntity t, CompoundTag tag) { jp.ngt.mccompat.tileentity.TileEntityCompat.func_145839_a(t, tag); }
        public static Object func_145841_b(BlockEntity t, CompoundTag tag) { return jp.ngt.mccompat.tileentity.TileEntityCompat.func_145841_b(t, tag); }
        public static Object func_189515_b(BlockEntity t, CompoundTag tag) { return jp.ngt.mccompat.tileentity.TileEntityCompat.func_145841_b(t, tag); }
        /** getDescriptionPacket / getUpdatePacket */
        public static Object func_145844_m(BlockEntity t) { return t.getUpdatePacket(); }
        /** getUpdateTag */
        public static CompoundTag func_189517_E_(BlockEntity t) { return t.getLevel() == null ? new CompoundTag() : t.getUpdateTag(t.getLevel().registryAccess()); }
        /** getRenderBoundingBox (Forge) */
        public static AABB getRenderBoundingBox(BlockEntity t) { return new AABB(t.getBlockPos()); }
    }

    public static final class BlockEntityStatics {
        /** getKey */
        public static Object func_190559_a(Class<?> type) { return null; }
    }

    public static final class OfBlockPos {
        /** toLong */
        public static long func_177986_g(BlockPos p) { return p.asLong(); }
        /** offset */
        public static BlockPos func_177972_a(BlockPos p, Direction d) { return p.relative(d); }
        public static BlockPos func_177967_a(BlockPos p, Direction d, int n) { return p.relative(d, n); }
        /** add */
        public static BlockPos func_177963_a(BlockPos p, double x, double y, double z) { return x == 0.0D && y == 0.0D && z == 0.0D ? p : BlockPos.containing(p.getX() + x, p.getY() + y, p.getZ() + z); }
        /** toImmutable */
        public static BlockPos func_185334_h(BlockPos p) { return p.immutable(); }
    }

    public static final class BlockPosStatics {
        /** fromLong */
        public static BlockPos func_177969_a(long v) { return BlockPos.of(v); }
        /** getAllInBox */
        public static Iterable<BlockPos> func_177980_a(BlockPos a, BlockPos b) { return BlockPos.betweenClosedStream(a, b).map(BlockPos::immutable).toList(); }
        public static Iterable<BlockPos> func_177975_b(BlockPos a, BlockPos b) { return BlockPos.betweenClosed(a, b); }
        public static Iterable<BlockPos> func_191532_a(int x1, int y1, int z1, int x2, int y2, int z2) { return func_177980_a(at(x1, y1, z1), at(x2, y2, z2)); }
        /** ORIGIN */
        public static BlockPos field_177992_a() { return BlockPos.ZERO; }
    }

    public static final class OfVec3i {
        /** getDistance / distanceSq / distanceSqToCenter */
        public static double func_185332_f(Vec3i p, int x, int y, int z) { return Math.sqrt(p.distToLowCornerSqr(x, y, z)); }
        public static double func_177954_c(Vec3i p, double x, double y, double z) { return p.distToLowCornerSqr(x, y, z); }
        public static double func_177957_d(Vec3i p, double x, double y, double z) { return p.distToCenterSqr(x, y, z); }
        public static double func_177951_i(Vec3i p, Vec3i o) { return p.distSqr(o); }
    }

    public static final class OfDirection {
        /** frontOffsetX / Y / Z、getFrontOffsetX … */
        public static int field_82614_i(Direction d) { return d.getStepX(); }
        public static int field_82611_j(Direction d) { return d.getStepY(); }
        public static int field_82612_k(Direction d) { return d.getStepZ(); }
        /** order_a / order_b */
        public static int field_82603_g(Direction d) { return d.get3DDataValue(); }
        public static int field_82613_h(Direction d) { return d.getOpposite().get3DDataValue(); }
        /** rotateX / rotateZ */
        public static Direction func_176744_n(Direction d) { return d.getClockWise(Direction.Axis.X); }
        public static Direction func_176738_p(Direction d) { return d.getClockWise(Direction.Axis.Z); }
        /** getName2 */
        public static String func_176742_j(Direction d) { return d.getName(); }
    }

    public static final class DirectionStatics {
        /** getFront */
        public static Direction func_82600_a(int index) { return Direction.from3DDataValue(index); }
        /** faceList / HORIZONTALS */
        public static Direction[] field_82609_l() { return Direction.values(); }
        public static Direction[] field_176754_o() { return new Direction[]{Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST}; }
        /** getHorizontal */
        public static Direction func_176731_b(int index) { return Direction.from2DDataValue(index); }
        /** getDirectionFromEntityLiving */
        public static Direction func_190914_a(BlockPos p, LivingEntity e) { return e.getDirection().getOpposite(); }
        /** random */
        public static Direction func_176741_a(Random random) { return Direction.values()[random.nextInt(6)]; }
    }
}
