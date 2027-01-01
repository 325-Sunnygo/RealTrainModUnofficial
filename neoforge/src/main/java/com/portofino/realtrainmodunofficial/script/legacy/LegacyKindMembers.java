package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.init.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** ブロックの種類ごとと、タイルエンティティの残り */
public final class LegacyKindMembers {
    private LegacyKindMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Block.class, OfBlock.class, BlockStatics.class);
        registry.add(BlockState.class, OfState.class, null);
        registry.add(BonemealableBlock.class, OfGrowable.class, null);
        registry.add(BlockEventData.class, OfEvent.class, null);
        registry.add(MapColor.class, OfMapColor.class, MapColorStatics.class);
        registry.add(BaseCommandBlock.class, OfCommandBlock.class, null);
        registry.add(BaseSpawner.class, OfSpawner.class, null);
        registry.add(BlockEntity.class, OfTile.class, TileStatics.class);
        registry.add(BannerBlockEntity.class, OfBanner.class, BannerStatics.class);
        registry.add(BannerPattern.class, OfPattern.class, PatternStatics.class);
        registry.add(BeaconBlockEntity.class, OfBeacon.class, null);
        registry.add(BedBlockEntity.class, OfBed.class, null);
        registry.add(BrewingStandBlockEntity.class, OfBrewing.class, null);
        registry.add(net.minecraft.world.level.block.entity.BaseContainerBlockEntity.class, OfLocked.class, null);
        registry.add(ChestBlockEntity.class, OfChest.class, null);
        registry.add(DispenserBlockEntity.class, OfDispenser.class, null);
        registry.add(EnchantingTableBlockEntity.class, OfTable.class, null);
        registry.add(EnderChestBlockEntity.class, OfEnderChest.class, null);
        registry.add(AbstractFurnaceBlockEntity.class, OfFurnace.class, FurnaceStatics.class);
        registry.add(HopperBlockEntity.class, OfHopper.class, HopperStatics.class);
        registry.add(RandomizableContainerBlockEntity.class, OfLoot.class, null);
        registry.add(ShulkerBoxBlockEntity.class, OfShulker.class, null);
        registry.add(SignBlockEntity.class, OfSign.class, null);
        registry.add(SkullBlockEntity.class, OfSkull.class, SkullStatics.class);
        registry.add(StructureBlockEntity.class, OfStructure.class, null);
        registry.add(TheEndGatewayBlockEntity.class, OfGateway.class, null);
        registry.add(PistonMovingBlockEntity.class, OfPiston.class, null);
    }

    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    private static Direction side(int side) {
        return Direction.from3DDataValue(side & 7);
    }

    private static int meta(BlockGetter w, int x, int y, int z) {
        return Blocks.metaOf(w.getBlockState(at(x, y, z)));
    }

    private static CompoundTag save(BlockEntity t) {
        return t.saveWithoutMetadata(t.getLevel().registryAccess());
    }

    /** 保存の値を 1 つだけ変える */
    private static void change(BlockEntity t, java.util.function.Consumer<CompoundTag> change) {
        CompoundTag tag = save(t);
        change.accept(tag);
        t.loadWithComponents(tag, t.getLevel().registryAccess());
        t.setChanged();
        t.getLevel().sendBlockUpdated(t.getBlockPos(), t.getBlockState(), t.getBlockState(), 3);
    }

    private static void name(BlockEntity t, String name) {
        change(t, tag -> tag.putString("CustomName", net.minecraft.network.chat.Component.Serializer.toJson(net.minecraft.network.chat.Component.literal(name), t.getLevel().registryAccess())));
    }

    public static final class OfBlock {
        public static boolean func_189872_a(Block b, BlockState s, Entity e) { return s.isValidSpawn(e.level(), e.blockPosition(), e.getType()); }
        public static boolean func_149710_n(Block b, BlockState s) { return s.useShapeForLightOcclusion(); }
        public static boolean func_176214_u(Block b, BlockState s) { return OfState.solid(s); }
        public static String func_193383_a(Block b, BlockGetter w, BlockState s, BlockPos p, Direction side) { return OfState.func_193401_d(s, w, p, side); }
        private static void boxes(Level w, BlockPos p, AABB box, List<Object> out, Entity e) {
            for (AABB part : w.getBlockState(p).getCollisionShape(w, p, e == null ? net.minecraft.world.phys.shapes.CollisionContext.empty() : net.minecraft.world.phys.shapes.CollisionContext.of(e)).toAabbs()) {
                if (part.move(p).intersects(box)) out.add(part.move(p));
            }
        }
        public static void func_185477_a(Block b, BlockState s, Level w, BlockPos p, AABB box, List<Object> out, Entity e, boolean actual) { boxes(w, p, box, out, e); }
        public static void func_149743_a(Block b, Level w, int x, int y, int z, AABB box, List<Object> out, Entity e) { boxes(w, at(x, y, z), box, out, e); }
        private static void place(Level w, BlockPos p) { w.getBlockState(p).onPlace(w, p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), false); }
        public static void func_176213_c(Block b, Level w, BlockPos p, BlockState s) { place(w, p); }
        public static void func_149726_b(Block b, Level w, int x, int y, int z) { place(w, at(x, y, z)); }
        public static void func_180663_b(Block b, Level w, BlockPos p, BlockState s) { s.onRemove(w, p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), false); }
        public static void func_149749_a(Block b, Level w, int x, int y, int z, Block old, int meta) { Blocks.stateFor(b, meta).onRemove(w, at(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), false); }
        public static float func_180647_a(Block b, BlockState s, Player p, Level w, BlockPos pos) { return s.getDestroyProgress(p, w, pos); }
        public static float func_149737_a(Block b, Player p, Level w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).getDestroyProgress(p, w, at(x, y, z)); }
        public static void func_180649_a(Block b, Level w, BlockPos pos, Player p) { w.getBlockState(pos).attack(w, pos, p); }
        public static void func_149699_a(Block b, Level w, int x, int y, int z, Player p) { func_180649_a(b, w, at(x, y, z), p); }
        public static Vec3 func_176197_a(Block b, Level w, BlockPos p, Entity e, Vec3 motion) { return motion.add(w.getFluidState(p).getFlow(w, p)); }
        public static void func_149640_a(Block b, Level w, int x, int y, int z, Entity e, Vec3 motion) { e.setDeltaMovement(func_176197_a(b, w, at(x, y, z), e, e.getDeltaMovement())); }
        public static int func_149679_a(Block b, int fortune, Random random) { return 1; }
        public static boolean func_189539_a(Block b, BlockState s, Level w, BlockPos p, int id, int data) { return s.triggerEvent(w, p, id, data); }
        public static boolean func_149696_a(Block b, Level w, int x, int y, int z, int id, int data) { return w.getBlockState(at(x, y, z)).triggerEvent(w, at(x, y, z), id, data); }
        public static float func_185485_f(Block b, BlockState s) { return OfState.solid(s) ? 0.2F : 1.0F; }
        public static void func_180658_a(Block b, Level w, BlockPos p, Entity e, float distance) { b.fallOn(w, w.getBlockState(p), p, e, distance); }
        public static void func_149746_a(Block b, Level w, int x, int y, int z, Entity e, float distance) { func_180658_a(b, w, at(x, y, z), e, distance); }
        public static String func_176218_Q(Block b) { return b.defaultBlockState().hasOffsetFunction() ? b instanceof TallGrassBlock ? "XYZ" : "XZ" : "NONE"; }
        public static Vec3 func_190949_e(Block b, BlockState s, BlockGetter w, BlockPos p) { return s.getOffset(w, p); }
        public static boolean func_149747_d(Block b, BlockGetter w, int x, int y, int z, int side) { return w.getBlockState(at(x, y, z)).isSolid(); }
        public static void func_149734_b(Block b, Level w, int x, int y, int z, Random random) { b.animateTick(w.getBlockState(at(x, y, z)), w, at(x, y, z), w.random); }
        public static void func_149664_b(Block b, Level w, int x, int y, int z, int meta) { b.destroy(w, at(x, y, z), Blocks.stateFor(b, meta)); }
        public static void func_149723_a(Block b, Level w, int x, int y, int z, Explosion explosion) { b.wasExploded(w, at(x, y, z), explosion); }
        public static boolean func_149705_a(Block b, Level w, int x, int y, int z, int side, ItemStack stack) { return w.getBlockState(at(x, y, z)).canBeReplaced() && b.defaultBlockState().canSurvive(w, at(x, y, z)); }
        public static void func_149724_b(Block b, Level w, int x, int y, int z, Entity e) { b.stepOn(w, at(x, y, z), w.getBlockState(at(x, y, z)), e); }
        public static int func_149660_a(Block b, Level w, int x, int y, int z, int side, float hx, float hy, float hz, int meta) { return meta; }
        public static void func_149670_a(Block b, Level w, int x, int y, int z, Entity e) { w.getBlockState(at(x, y, z)).entityInside(w, at(x, y, z), e); }
        public static void func_149636_a(Block b, Level w, Player p, int x, int y, int z, int meta) { b.playerDestroy(w, p, at(x, y, z), Blocks.stateFor(b, meta), w.getBlockEntity(at(x, y, z)), p.getMainHandItem()); }
        public static void func_149689_a(Block b, Level w, int x, int y, int z, LivingEntity e, ItemStack stack) { b.setPlacedBy(w, at(x, y, z), w.getBlockState(at(x, y, z)), e, stack); }
        public static void func_149714_e(Block b, Level w, int x, int y, int z, int meta) { place(w, at(x, y, z)); }
        public static void func_149681_a(Block b, Level w, int x, int y, int z, int meta, Player p) { b.playerWillDestroy(w, at(x, y, z), Blocks.stateFor(b, meta), p); }
        public static boolean func_149648_K(Block b) { return b instanceof FlowerPotBlock; }
        public static String func_149702_O(Block b) { return LegacyItemMembers.OfItem.func_111208_A(b.asItem()); }

        // 生えている物
        public static boolean func_180671_f(Block b, Level w, BlockPos p, BlockState s) { return s.canSurvive(w, p); }
        public static boolean func_176586_d(Block b, Level w, BlockPos p) { return b.defaultBlockState().canSurvive(w, p); }
        public static boolean func_176354_d(Block b, Level w, BlockPos p) { return b.defaultBlockState().canSurvive(w, p); }
        public static boolean func_176409_d(Block b, Level w, BlockPos p) { return b.defaultBlockState().canSurvive(w, p); }
        public static boolean func_185606_b(Block b, Level w, BlockPos p) { return b.defaultBlockState().canSurvive(w, p); }
        public static boolean func_176499_e(Block b, Level w, BlockPos p, BlockState s) { return s.canSurvive(w, p); }
        private static boolean grow(Level w, BlockPos p) {
            if (!(w instanceof ServerLevel level) || !(w.getBlockState(p).getBlock() instanceof BonemealableBlock plant) || !plant.isValidBonemealTarget(w, p, w.getBlockState(p))) return false;
            plant.performBonemeal(level, w.random, p, w.getBlockState(p));
            return true;
        }
        public static void func_176478_d(Block b, Level w, BlockPos p, BlockState s, Random random) { grow(w, p); }
        public static void func_176476_e(Block b, Level w, BlockPos p, BlockState s, Random random) { if (w instanceof ServerLevel level && b instanceof SaplingBlock sapling) sapling.advanceTree(level, p, s.setValue(SaplingBlock.STAGE, 1), w.random); }
        public static void func_149879_c(Block b, Level w, int x, int y, int z, Random random) { grow(w, at(x, y, z)); }
        public static void func_149878_d(Block b, Level w, int x, int y, int z, Random random) { func_176476_e(b, w, at(x, y, z), w.getBlockState(at(x, y, z)), random); }
        public static boolean func_149880_a(Block b, Level w, int x, int y, int z, int type) { return w.getBlockState(at(x, y, z)).is(b) && (meta(w, x, y, z) & 7) == type; }
        public static boolean func_176477_a(Block b, Level w, BlockPos p, Object type) { return w.getBlockState(p).is(b); }
        public static boolean func_176485_d(Block b, Level w, BlockPos p, BlockState s, Random random) { return b instanceof MushroomBlock mushroom && w instanceof ServerLevel level && mushroom.growMushroom(level, p, s, w.random); }
        public static boolean func_149884_c(Block b, Level w, int x, int y, int z, Random random) { return func_176485_d(b, w, at(x, y, z), w.getBlockState(at(x, y, z)), random); }
        public static void func_176482_g(Block b, Level w, BlockPos p, BlockState s) { grow(w, p); }
        public static void func_149874_m(Block b, Level w, int x, int y, int z) { grow(w, at(x, y, z)); }
        public static void func_149863_m(Block b, Level w, int x, int y, int z) { grow(w, at(x, y, z)); }
        public static int func_149873_e(Block b, BlockGetter w, int x, int y, int z) {
            BlockState s = w.getBlockState(at(x, y, z));
            return s.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? s.getValue(BlockStateProperties.HORIZONTAL_FACING).get3DDataValue() : -1;
        }
        public static void func_176491_a(Block b, Level w, BlockPos p, Object type, int flags) { DoublePlantBlock.placeAt(w, b.defaultBlockState(), p, flags); }
        public static void func_149889_c(Block b, Level w, int x, int y, int z, int type, int flags) { DoublePlantBlock.placeAt(w, Blocks.stateFor(b, type), at(x, y, z), flags); }
        public static int func_149885_e(Block b, BlockGetter w, int x, int y, int z) { int meta = meta(w, x, y, z); return (meta & 8) != 0 ? meta(w, x, y - 1, z) & 7 : meta & 7; }
        public static String func_176495_j(Block b) { return b == net.minecraft.world.level.block.Blocks.DANDELION ? "YELLOW" : "RED"; }
        public static Object func_176494_l(Block b) { return null; }

        // 器・扉・柵
        public static void func_176590_a(Block b, Level w, BlockPos p, BlockState s, int level) {
            int value = Math.clamp(level, 0, 3);
            w.setBlock(p, value == 0 ? net.minecraft.world.level.block.Blocks.CAULDRON.defaultBlockState()
                : net.minecraft.world.level.block.Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, value), 2);
        }
        public static void func_150024_a(Block b, Level w, int x, int y, int z, int level) { func_176590_a(b, w, at(x, y, z), null, level); }
        public static String field_149956_a(Block b) { return b instanceof TrappedChestBlock ? "TRAP" : "BASIC"; }
        public static BlockState func_176455_e(Block b, Level w, BlockPos p, BlockState s) { return s; }
        public static BlockState func_176458_f(Block b, Level w, BlockPos p, BlockState s) { return s; }
        private static Container chest(Block b, Level w, BlockPos p, boolean blocked) { return b instanceof ChestBlock chest ? ChestBlock.getContainer(chest, w.getBlockState(p), w, p, blocked) : w.getBlockEntity(p) instanceof Container c ? c : null; }
        public static Container func_180676_d(Block b, Level w, BlockPos p) { return chest(b, w, p, false); }
        public static Container func_189418_a(Block b, Level w, BlockPos p, boolean blocked) { return chest(b, w, p, blocked); }
        public static Container func_149951_m(Block b, Level w, int x, int y, int z) { return chest(b, w, at(x, y, z), false); }
        public static void func_176512_a(Block b, Level w, BlockPos p, boolean open) { if (b instanceof DoorBlock door) door.setOpen(null, w, w.getBlockState(p), p, open); }
        public static void func_150014_a(Block b, Level w, int x, int y, int z, boolean open) { func_176512_a(b, w, at(x, y, z), open); }
        public static int func_150012_g(Block b, BlockGetter w, int x, int y, int z) { return BlockStatics.func_176515_e(w, at(x, y, z)); }
        public static int func_150013_e(Block b, BlockGetter w, int x, int y, int z) { return func_150012_g(b, w, x, y, z) & 3; }
        public static boolean func_150015_f(Block b, BlockGetter w, int x, int y, int z) { return BlockStatics.func_176514_f(w, at(x, y, z)); }
        public static void func_150120_a(Block b, Level w, int x, int y, int z, boolean open) { w.setBlock(at(x, y, z), w.getBlockState(at(x, y, z)).setValue(BlockStateProperties.OPEN, open), 2); }
        private static boolean connects(Block b, BlockGetter w, BlockPos p, Direction side) {
            BlockState s = w.getBlockState(p);
            return b instanceof FenceBlock fence ? fence.connectsTo(s, s.isFaceSturdy(w, p, side), side) : b instanceof IronBarsBlock pane ? pane.attachsTo(s, s.isFaceSturdy(w, p, side))
                : s.is(BlockTags.WALLS) || s.getBlock() instanceof FenceGateBlock || s.isFaceSturdy(w, p, side);
        }
        public static boolean func_176524_e(Block b, BlockGetter w, BlockPos p, Direction side) { return connects(b, w, p, side); }
        public static boolean func_193393_b(Block b, BlockGetter w, BlockState s, BlockPos p, Direction side) { return connects(b, w, p, side); }
        public static boolean func_149826_e(Block b, BlockGetter w, int x, int y, int z) { return connects(b, w, at(x, y, z), Direction.NORTH); }
        public static boolean func_150091_e(Block b, BlockGetter w, int x, int y, int z) { return connects(b, w, at(x, y, z), Direction.NORTH); }
        public static boolean func_150098_a(Block b, Block other) { return other.defaultBlockState().isSolid() || other instanceof IronBarsBlock || other instanceof TransparentBlock; }
        public static String func_150002_b(Block b, int meta) { return b.getDescriptionId(); }
        public static boolean func_176552_j(Block b) { return b.defaultBlockState().getOptionalValue(BlockStateProperties.SLAB_TYPE).filter(v -> v == net.minecraft.world.level.block.state.properties.SlabType.DOUBLE).isPresent(); }
        public static Object func_176551_l(Block b) { return jp.ngt.mccompat.LegacyProperty.find("field_176556_M"); }
        public static Object func_185674_a(Block b, ItemStack stack) { return stack.getItem().toString(); }

        // 回路・火・水
        private static BlockState diode(BlockGetter w, int x, int y, int z) { return w.getBlockState(at(x, y, z)); }
        public static boolean func_149969_d(Block b, int meta) { return (meta & 8) != 0; }
        public static BlockEntity func_149971_e(Block b, BlockGetter w, int x, int y, int z) { return w.getBlockEntity(at(x, y, z)); }
        public static boolean func_185547_C(Block b, BlockState s) { return s.is(b); }
        public static boolean func_149907_e(Block b, Block other) { return other == b; }
        public static boolean func_149910_g(Block b, BlockGetter w, int x, int y, int z, int meta) { BlockState s = diode(w, x, y, z); return s.getOptionalValue(BlockStateProperties.LOCKED).orElse(false); }
        public static boolean func_149912_i(Block b, Level w, int x, int y, int z, int meta) { BlockState s = diode(w, x, y, z); return b instanceof DiodeBlock d && d.shouldPrioritize(w, at(x, y, z), s); }
        public static boolean func_176535_e(Block b, BlockGetter w, BlockPos p) { return w.getBlockState(p).ignitedByLava(); }
        public static boolean func_149844_e(Block b, BlockGetter w, int x, int y, int z) { return func_176535_e(b, w, at(x, y, z)); }
        public static int func_149846_a(Block b, Level w, int x, int y, int z, int odds) { return Math.max(odds, w.getBlockState(at(x, y, z)).ignitedByLava() ? 5 : 0); }
        public static void func_149842_a(Block b, int id, int encouragement, int flammability) { ((FireBlock) net.minecraft.world.level.block.Blocks.FIRE).setFlammable(LegacyBlockMembers.BlockStatics.func_149729_e(id), encouragement, flammability); }
        public static boolean func_176364_g(Block b, BlockGetter w, BlockPos p) { return true; }
        public static boolean func_176365_e(Block b, Level w, BlockPos p, BlockState s) { s.handleNeighborChanged(w, p, b, p, false); return !w.getBlockState(p).is(b); }
        public static void func_176431_a(Block b, Level w, BlockPos p, BlockState s, ItemStack record) { if (w.getBlockEntity(p) instanceof JukeboxBlockEntity jukebox) jukebox.setTheItem(record.copyWithCount(1)); }
        public static void func_149926_b(Block b, Level w, int x, int y, int z, ItemStack record) { func_176431_a(b, w, at(x, y, z), null, record); }
        public static void func_149925_e(Block b, Level w, int x, int y, int z) { if (w.getBlockEntity(at(x, y, z)) instanceof JukeboxBlockEntity jukebox) jukebox.popOutTheItem(); }
        public static String func_176233_b(Block b, int meta) { return new String[]{"oak", "spruce", "birch", "jungle"}[meta & 3]; }
        public static boolean func_176548_d(Block b, Level w, BlockPos p) {
            var shape = net.minecraft.world.level.portal.PortalShape.findEmptyPortalShape(w, p, Direction.Axis.X);
            shape.ifPresent(net.minecraft.world.level.portal.PortalShape::createPortalBlocks);
            return shape.isPresent();
        }
        public static boolean func_150000_e(Block b, Level w, int x, int y, int z) { return func_176548_d(b, w, at(x, y, z)); }
        public static boolean func_176390_d(Block b, Level w, BlockPos p) { return w.isEmptyBlock(p) && (w.getBlockState(p.below()).is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK) || w.getBlockState(p.below()).is(net.minecraft.world.level.block.Blocks.IRON_BLOCK)); }
        public static boolean func_176415_b(Block b, Level w, BlockPos p, ItemStack stack) { return WitherSkullBlock.canSpawnMob(w, p, stack); }
        public static void func_180679_a(Block b, Level w, BlockPos p, SkullBlockEntity skull) { WitherSkullBlock.checkSpawn(w, p, skull); }
        public static void func_149965_a(Block b, Level w, int x, int y, int z, SkullBlockEntity skull) { WitherSkullBlock.checkSpawn(w, at(x, y, z), skull); }
        public static void func_180692_a(Block b, Level w, BlockPos p, BlockState s, LivingEntity e) { TntBlock.explode(w, p); }
        public static void func_150114_a(Block b, Level w, int x, int y, int z, int meta, LivingEntity e) { if ((meta & 1) != 0) TntBlock.explode(w, at(x, y, z)); }
        public static boolean func_193395_a(Block b, Level w, BlockPos p, Direction side) { return VineBlock.isAcceptableNeighbour(w, p.relative(side.getOpposite()), side.getOpposite()); }
        public static void func_190974_b(Block b, Level w, BlockPos p) { }
        public static void func_149828_a(Block b, Level w, int x, int y, int z, int meta) { }
        public static int func_150162_k(Block b, int meta) { return meta & 3; }
        public static void func_150147_e(Block b, BlockGetter w, int x, int y, int z) { }
        public static boolean func_150145_f(Block b, BlockGetter w, int x, int y, int z) { return true; }
        public static boolean func_150144_g(Block b, BlockGetter w, int x, int y, int z) { return false; }
        public static void func_150136_a(Block b, Level w, int x, int y, int z, boolean broken, int meta, boolean update, int distance, int wire) { TripWireHookBlock.calculateState(w, at(x, y, z), w.getBlockState(at(x, y, z)), broken, update, distance, null); }
        public static AABB func_149964_a(Block b, Level w, int x, int y, int z, Block moving, float progress, int side) { return new AABB(at(x, y, z)).move(Vec3.atLowerCornerOf(side(side).getNormal()).scale(-progress)); }
    }

    /** ブロックのクラスに付いている static。クラスが違っても名前は重ならない */
    public static final class BlockStatics {
        private static Direction horizontal(int value) { return Direction.from2DDataValue(value & 3); }
        public static Property<?> field_176449_a() { return BlockStateProperties.HORIZONTAL_FACING; }
        public static Property<?> field_176447_a() { return BlockStateProperties.HORIZONTAL_FACING; }
        public static Property<?> field_181084_N() { return BlockStateProperties.HORIZONTAL_FACING; }
        public static Property<?> field_176418_a() { return BlockStateProperties.HORIZONTAL_FACING; }
        public static Property<?> field_176483_b() { return BlockStateProperties.HORIZONTAL_FACING; }
        public static Property<?> field_176464_a() { return BlockStateProperties.POWERED; }
        public static Property<?> field_176385_b() { return BlockStateProperties.SNOWY; }
        public static Property<?> field_176498_a() { return BlockStateProperties.SNOWY; }
        public static Property<?> field_176384_a() { return BlockStateProperties.SNOWY; }
        public static Property<?> field_176526_a() { return BlockStateProperties.NORTH; }
        public static Property<?> field_176525_b() { return BlockStateProperties.EAST; }
        public static Property<?> field_176527_M() { return BlockStateProperties.SOUTH; }
        public static Property<?> field_176528_N() { return BlockStateProperties.WEST; }
        public static Property<?> field_176241_b() { return BlockStateProperties.NORTH; }
        public static Property<?> field_176242_M() { return BlockStateProperties.EAST; }
        public static Property<?> field_176243_N() { return BlockStateProperties.SOUTH; }
        public static Property<?> field_176244_O() { return BlockStateProperties.WEST; }
        public static Property<?> field_176254_b() { return BlockStateProperties.NORTH_WALL; }
        public static Property<?> field_176257_M() { return BlockStateProperties.EAST_WALL; }
        public static Property<?> field_176258_N() { return BlockStateProperties.SOUTH_WALL; }
        public static Property<?> field_176259_O() { return BlockStateProperties.WEST_WALL; }
        public static Property<?> field_176246_a() { return BlockStateProperties.UNSTABLE; }
        public static Property<?> field_176426_a() { return BlockStateProperties.FACING; }
        public static Property<?> field_176425_b() { return BlockStateProperties.PISTON_TYPE; }
        public static Object field_176274_P() { return new Property<?>[]{BlockStateProperties.UP, BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST}; }
        public static AABB field_185671_f() { return new AABB(0.375D, 0.0D, 0.375D, 0.625D, 1.5D, 0.625D); }
        public static AABB field_185672_g() { return new AABB(0.375D, 0.0D, 0.625D, 0.625D, 1.5D, 1.0D); }
        public static AABB field_185667_B() { return new AABB(0.0D, 0.0D, 0.375D, 0.375D, 1.5D, 0.625D); }
        public static AABB field_185668_C() { return new AABB(0.375D, 0.0D, 0.0D, 0.625D, 1.5D, 0.375D); }
        public static AABB field_185669_D() { return new AABB(0.625D, 0.0D, 0.375D, 1.0D, 1.5D, 0.625D); }
        public static Object field_149769_e() { return SoundType.STONE; }
        public static Object field_149766_f() { return SoundType.WOOD; }
        public static Object field_149767_g() { return SoundType.GRAVEL; }
        public static Object field_149779_h() { return SoundType.GRASS; }
        public static Object field_149780_i() { return SoundType.STONE; }
        public static Object field_149777_j() { return SoundType.METAL; }
        public static Object field_149778_k() { return SoundType.GLASS; }
        public static Object field_149775_l() { return SoundType.WOOL; }
        public static Object field_149776_m() { return SoundType.SAND; }
        public static Object field_149773_n() { return SoundType.SNOW; }
        public static Object field_149774_o() { return SoundType.LADDER; }
        public static Object field_149788_p() { return SoundType.ANVIL; }
        public static Object field_149981_a() { return new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}}; }
        public static Object field_150001_a() { return new int[][]{new int[0], {3, 1}, {2, 0}}; }
        public static Object field_149973_b() { return new double[]{-0.0625D, 0.0625D, 0.1875D, 0.3125D}; }
        public static Object field_150132_N() { return new String[][]{{"leaves_acacia", "leaves_big_oak"}, {"leaves_acacia_opaque", "leaves_big_oak_opaque"}}; }
        public static Object field_150130_N() { return new String[][]{{"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"}, {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}}; }

        public static void func_176450_d(Level w, BlockPos p) { w.updateNeighborsAt(p, net.minecraft.world.level.block.Blocks.BEACON); }
        public static BlockPos func_176468_a(Level w, BlockPos p, int tries) {
            var facing = w.getBlockState(p).getOptionalValue(BlockStateProperties.HORIZONTAL_FACING).orElse(Direction.NORTH);
            return BedBlock.findStandUpPosition(net.minecraft.world.entity.EntityType.PLAYER, w, p, facing, 0.0F).map(BlockPos::containing).orElse(null);
        }
        public static Object func_149977_a(Level w, int x, int y, int z, int tries) { BlockPos p = func_176468_a(w, at(x, y, z), tries); return p == null ? null : new jp.ngt.mccompat.ChunkCoordinates(p.getX(), p.getY(), p.getZ()); }
        public static boolean func_193385_b(int meta) { return (meta & 8) != 0; }
        public static boolean func_149975_b(int meta) { return (meta & 8) != 0; }
        public static boolean func_149976_c(int meta) { return (meta & 4) != 0; }
        public static void func_149979_a(Level w, int x, int y, int z, boolean occupied) { w.setBlock(at(x, y, z), w.getBlockState(at(x, y, z)).setValue(BedBlock.OCCUPIED, occupied), 4); }
        public static boolean func_176562_d(Level w, BlockPos p) { return BaseRailBlock.isRail(w, p); }
        public static boolean func_176563_d(BlockState s) { return BaseRailBlock.isRail(s); }
        public static boolean func_150049_b_(Level w, int x, int y, int z) { return BaseRailBlock.isRail(w, at(x, y, z)); }
        public static boolean func_150051_a(Block b) { return b instanceof BaseRailBlock; }
        public static int func_150027_b(int meta) { return meta; }
        public static float func_150025_c(int meta) { return (6.0F + 3.0F * Math.clamp(meta, 0, 3)) / 16.0F; }
        public static void func_185603_a(Level w, BlockPos p, Random random, int distance) { ChorusFlowerBlock.generatePlant(w, p, RandomSource.create(random.nextLong()), distance); }
        public static int func_149987_c(int meta) { return (meta & 12) >> 2; }
        public static int func_150032_b(int meta) { return func_150031_c(meta); }
        public static int func_150031_c(int meta) { return ~meta & 15; }
        public static int func_149997_b(int meta) { return ~meta & 15; }
        public static int func_150103_c(int meta) { return meta & 15; }
        public static int func_150165_c(int meta) { return meta & 3; }
        public static boolean func_149909_d(Block b) { return b instanceof DiodeBlock; }
        /** 扉の上下を合わせた、旧メタ値 */
        public static int func_176515_e(BlockGetter w, BlockPos p) {
            BlockState s = w.getBlockState(p);
            if (!(s.getBlock() instanceof DoorBlock)) return 0;
            int facing = s.getValue(DoorBlock.FACING).getCounterClockWise().get2DDataValue();
            return facing + 1 & 3 | (s.getValue(DoorBlock.OPEN) ? 4 : 0) | (s.getValue(DoorBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER ? 8 : 0)
                | (s.getValue(DoorBlock.HINGE) == net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT ? 16 : 0);
        }
        public static boolean func_176514_f(BlockGetter w, BlockPos p) { return w.getBlockState(p).getOptionalValue(DoorBlock.OPEN).orElse(false); }
        public static Direction func_176517_h(BlockGetter w, BlockPos p) { return w.getBlockState(p).getOptionalValue(DoorBlock.FACING).orElse(Direction.NORTH); }
        public static Direction func_176511_f(int meta) { return horizontal(meta).getCounterClockWise(); }
        public static boolean func_149887_c(int meta) { return (meta & 8) != 0; }
        public static int func_149890_d(int meta) { return meta & 7; }
        public static boolean func_149831_e(Level w, int x, int y, int z) { return FallingBlock.isFree(w.getBlockState(at(x, y, z))); }
        public static boolean func_149825_a(Block b) { return b instanceof FenceBlock; }
        public static Block func_149857_e(String name) { int index = func_149856_f(name); return index < 0 ? net.minecraft.world.level.block.Blocks.DANDELION : net.minecraft.world.level.block.Blocks.POPPY; }
        public static int func_149856_f(String name) { return List.of("poppy", "blueOrchid", "allium", "houstonia", "tulipRed", "tulipOrange", "tulipWhite", "tulipPink", "oxeyeDaisy").indexOf(name); }
        public static void func_176446_a(boolean active, Level w, BlockPos p) { BlockState s = w.getBlockState(p); if (s.hasProperty(BlockStateProperties.LIT)) w.setBlock(p, s.setValue(BlockStateProperties.LIT, active), 3); }
        public static void func_149931_a(boolean active, Level w, int x, int y, int z) { func_176446_a(active, w, at(x, y, z)); }
        public static Direction func_176428_b(int meta) { return side(meta); }
        public static int func_149918_b(int meta) { return meta & 7; }
        public static boolean func_149917_c(int meta) { return (meta & 8) != 8; }
        public static BlockEntity func_149920_e(BlockGetter w, int x, int y, int z) { return w.getBlockEntity(at(x, y, z)); }
        public static int func_149819_b(int side) { return switch (side) { case 0 -> 0; case 1 -> 5; case 2 -> 4; case 3 -> 3; case 4 -> 2; case 5 -> 1; default -> -1; }; }
        public static float func_149801_b(int meta) { return ((meta >= 8 ? 0 : meta) + 1) / 9.0F; }
        public static float func_189544_a(BlockGetter w, BlockPos p, Object material, BlockState s) { Vec3 flow = w.getFluidState(p).getFlow(w, p); return flow.x == 0.0D && flow.z == 0.0D ? -1000.0F : (float) Math.atan2(flow.z, flow.x) - (float) (Math.PI / 2.0D); }
        public static double func_149802_a(BlockGetter w, int x, int y, int z, Object material) { return func_189544_a(w, at(x, y, z), material, null); }
        private static Block fluid(Object material) { return material == jp.ngt.mccompat.MaterialCompat.of(net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState()) ? net.minecraft.world.level.block.Blocks.LAVA : net.minecraft.world.level.block.Blocks.WATER; }
        public static Block func_176361_a(Object material) { return fluid(material); }
        public static Block func_176363_b(Object material) { return fluid(material); }
        public static float func_190973_f(BlockState s, BlockGetter w, BlockPos p) { return w.getBlockState(p.above()).getFluidState().getType().isSame(s.getFluidState().getType()) ? 1.0F : func_190972_g(s, w, p); }
        public static float func_190972_g(BlockState s, BlockGetter w, BlockPos p) { return s.getFluidState().getHeight(w, p); }
        public static boolean func_176377_d(BlockState s) { return InfestedBlock.isCompatibleHostBlock(s); }
        public static boolean func_150196_a(Block b) { return InfestedBlock.isCompatibleHostBlock(b.defaultBlockState()); }
        public static int func_150195_a(Block b, int meta) { return b == net.minecraft.world.level.block.Blocks.COBBLESTONE ? 1 : b == net.minecraft.world.level.block.Blocks.STONE ? 0 : 2 + (meta & 3); }
        public static Object func_150197_b(int meta) { return org.apache.commons.lang3.tuple.ImmutablePair.of(meta == 1 ? net.minecraft.world.level.block.Blocks.COBBLESTONE : meta > 1 ? net.minecraft.world.level.block.Blocks.STONE_BRICKS : net.minecraft.world.level.block.Blocks.STONE, Math.max(0, meta - 2)); }
        public static int func_176549_a(Direction.Axis axis) { return axis == Direction.Axis.X ? 1 : axis == Direction.Axis.Z ? 2 : 0; }
        public static int func_149999_b(int meta) { return meta & 3; }
        public static int func_176337_b(int power) {
            float f = power / 15.0F;
            int r = Math.clamp((int) ((power == 0 ? 0.3F : f * 0.6F + 0.4F) * 255.0F), 0, 255), g = Math.clamp((int) ((f * f * 0.7F - 0.5F) * 255.0F), 0, 255), b = Math.clamp((int) ((f * f * 0.6F - 0.7F) * 255.0F), 0, 255);
            return 0xFF000000 | r << 16 | g << 8 | b;
        }
        public static boolean func_150174_f(BlockGetter w, int x, int y, int z, int side) { BlockState s = w.getBlockState(at(x, y, z)); return s.is(net.minecraft.world.level.block.Blocks.REDSTONE_WIRE) || side != -1 && s.isSignalSource(); }
        public static boolean func_150176_g(BlockGetter w, int x, int y, int z, int side) { return func_150174_f(w, x, y, z, side); }
        public static boolean func_150118_d(int meta) { return (meta & 4) != 0; }
        public static boolean func_176287_c(BlockGetter w, BlockPos p, BlockState s, Direction side) { BlockState next = w.getBlockState(p.relative(side)); return next.getBlock() instanceof TripWireHookBlock ? next.getValue(TripWireHookBlock.FACING) == side.getOpposite() : next.getBlock() instanceof TripWireBlock; }
        public static boolean func_150139_a(BlockGetter w, int x, int y, int z, int meta, int side) { return func_176287_c(w, at(x, y, z), null, horizontal(side)); }
        public static int func_176268_d(BlockState s) { return (int) VineBlock.PROPERTY_BY_DIRECTION.values().stream().filter(s::getValue).count(); }
        public static Direction func_176317_b(int meta) { return (meta & 7) > 5 ? null : side(meta); }
        public static Direction func_176322_b(int meta) { return (meta & 7) > 5 ? null : side(meta); }
        public static int func_150076_b(int meta) { return (meta & 7) >= 6 ? 7 : meta & 7; }
        public static int func_150085_b(int meta) { return Math.clamp(meta & 7, 0, 5); }
        public static boolean func_150075_c(int meta) { return (meta & 8) != 0; }
        public static int func_150071_a(Level w, int x, int y, int z, LivingEntity e) { return Direction.orderedByNearest(e)[0].getOpposite().get3DDataValue(); }
        public static BlockEntity func_185588_a(BlockState s, Direction side, boolean extending, boolean source) { return MovingPistonBlock.newMovingBlockEntity(BlockPos.ZERO, net.minecraft.world.level.block.Blocks.MOVING_PISTON.defaultBlockState(), s, side, extending, source); }
        public static BlockEntity func_149962_a(Block b, int meta, int side, boolean extending, boolean source) { return func_185588_a(Blocks.stateFor(b, meta), side(side), extending, source); }
        public static int func_149895_l(int meta) { return meta & 3; }
        public static Direction func_149937_b(int meta) { return side(Math.min(meta & 7, 5)); }
        public static boolean func_150020_b(int meta) { return (meta & 4) != 0; }
        public static boolean func_149896_b(int meta) { return (meta & 4) != 0; }
        public static boolean func_150148_a(Block b) { return b instanceof StairBlock; }
    }

    public static final class OfState {
        static boolean solid(BlockState s) { return s.isCollisionShapeFullBlock(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO); }
        public static boolean func_189884_a(BlockState s, Entity e) { return s.isValidSpawn(e.level(), e.blockPosition(), e.getType()); }
        public static boolean func_185895_e(BlockState s) { return !s.canOcclude(); }
        public static boolean func_185916_f(BlockState s) { return s.useShapeForLightOcclusion(); }
        public static boolean func_191057_i(BlockState s) { return false; }
        public static boolean func_185894_c(BlockState s, BlockGetter w, BlockPos p, Direction side) { return Block.shouldRenderFace(s, w, p, side, p.relative(side)); }
        public static void func_185908_a(BlockState s, Level w, BlockPos p, AABB box, List<Object> out, Entity e, boolean actual) { OfBlock.boxes(w, p, box, out, e); }
        public static String func_193401_d(BlockState s, BlockGetter w, BlockPos p, Direction side) { return s.isFaceSturdy(w, p, side) ? "SOLID" : s.isFaceSturdy(w, p, side, SupportType.CENTER) ? "CENTER" : "UNDEFINED"; }
    }

    public static final class OfGrowable {
        public static boolean func_176473_a(BonemealableBlock b, Level w, BlockPos p, BlockState s, boolean client) { return b.isValidBonemealTarget(w, p, s); }
        public static boolean func_180670_a(BonemealableBlock b, Level w, Random random, BlockPos p, BlockState s) { return b.isBonemealSuccess(w, w.random, p, s); }
        public static void func_176474_b(BonemealableBlock b, Level w, Random random, BlockPos p, BlockState s) { if (w instanceof ServerLevel level) b.performBonemeal(level, w.random, p, s); }
        public static boolean func_149851_a(BonemealableBlock b, Level w, int x, int y, int z, boolean client) { return b.isValidBonemealTarget(w, at(x, y, z), w.getBlockState(at(x, y, z))); }
        public static boolean func_149852_a(BonemealableBlock b, Level w, Random random, int x, int y, int z) { return b.isBonemealSuccess(w, w.random, at(x, y, z), w.getBlockState(at(x, y, z))); }
        public static void func_149853_b(BonemealableBlock b, Level w, Random random, int x, int y, int z) { func_176474_b(b, w, random, at(x, y, z), w.getBlockState(at(x, y, z))); }
    }

    public static final class OfEvent {
        public static BlockPos func_180328_a(BlockEventData e) { return e.pos(); }
        public static int func_151339_d(BlockEventData e) { return e.paramA(); }
        public static int func_151338_e(BlockEventData e) { return e.paramB(); }
        public static int func_151340_a(BlockEventData e) { return e.pos().getX(); }
        public static int func_151342_b(BlockEventData e) { return e.pos().getY(); }
        public static int func_151341_c(BlockEventData e) { return e.pos().getZ(); }
    }

    public static final class OfMapColor {
        public static int field_76291_p(MapColor c) { return c.col; }
        public static int field_76290_q(MapColor c) { return c.id; }
        public static int func_151643_b(MapColor c, int shade) { int k = new int[]{180, 220, 255, 135}[shade & 3]; return 0xFF000000 | (c.col >> 16 & 255) * k / 255 << 16 | (c.col >> 8 & 255) * k / 255 << 8 | (c.col & 255) * k / 255; }
    }

    public static final class MapColorStatics {
        /** 番号順。番号は今も同じ */
        static final String[] FIELDS = ("151660_b 151661_c 151658_d 151659_e 151656_f 151657_g 151668_h 151669_i 151666_j 151667_k 151664_l 151665_m 151662_n 151663_o 151677_p 151676_q 151675_r 151674_s "
            + "151673_t 151672_u 151671_v 151670_w 151680_x 151679_y 151678_z 151649_A 151650_B 151651_C 151645_D 151646_E 151647_F 151648_G 151652_H 151653_I 151654_J 151655_K 193561_M 193562_N 193563_O "
            + "193564_P 193565_Q 193566_R 193567_S 193568_T 193569_U 193570_V 193571_W 193572_X 193573_Y 193574_Z 193559_aa 193560_ab").split(" ");

        public static Object field_76281_a() { MapColor[] result = new MapColor[64]; java.util.Arrays.setAll(result, MapColor::byId); return result; }
        public static Object field_193575_b() { return java.util.Arrays.stream(DyeColor.values()).map(DyeColor::getMapColor).toArray(MapColor[]::new); }
        public static MapColor func_193558_a(DyeColor color) { return color.getMapColor(); }
        public static MapColor func_151644_a(int meta) { return DyeColor.byId(15 - meta).getMapColor(); }
    }

    public static final class OfCommandBlock {
        public static CompoundTag func_189510_a(BaseCommandBlock b, CompoundTag tag) { return b.save(tag, LegacyMobMembers.registries()); }
        public static void func_145759_b(BaseCommandBlock b, CompoundTag tag) { b.load(tag, LegacyMobMembers.registries()); }
        public static void func_145754_b(BaseCommandBlock b, String name) { b.setCustomName(net.minecraft.network.chat.Component.literal(name)); }
    }

    public static final class OfSpawner {
        /** 置いてあるスポナーを逆に引く */
        private static BlockEntity tile(BaseSpawner s) {
            for (ServerLevel w : ServerLifecycleHooks.getCurrentServer().getAllLevels()) {
                for (Object chunk : LegacyLevelMembers.OfChunkProvider.func_152380_a(new jp.ngt.mccompat.WorldCompat.ChunkProviderCompat(w))) {
                    for (BlockEntity t : ((net.minecraft.world.level.chunk.LevelChunk) chunk).getBlockEntities().values()) {
                        if (t instanceof SpawnerBlockEntity spawner && spawner.getSpawner() == s) return t;
                    }
                }
            }
            return null;
        }
        private static CompoundTag tag(BaseSpawner s) { return s.save(new CompoundTag()); }
        private static void change(BaseSpawner s, java.util.function.Consumer<CompoundTag> change) { BlockEntity t = tile(s); CompoundTag tag = tag(s); change.accept(tag); s.load(t == null ? null : t.getLevel(), t == null ? BlockPos.ZERO : t.getBlockPos(), tag); }
        public static void func_190894_a(BaseSpawner s, net.minecraft.resources.ResourceLocation id) { BlockEntity t = tile(s); if (t != null) s.setEntityId(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(id), t.getLevel(), t.getLevel().random, t.getBlockPos()); }
        public static void func_98272_a(BaseSpawner s, String name) { var type = LegacyMobMembers.EntityListStatics.type(name); if (type != null) func_190894_a(s, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type)); }
        public static void func_98278_g(BaseSpawner s) { BlockEntity t = tile(s); if (t != null) s.serverTick((ServerLevel) t.getLevel(), t.getBlockPos()); }
        public static void func_98270_a(BaseSpawner s, CompoundTag tag) { BlockEntity t = tile(s); s.load(t == null ? null : t.getLevel(), t == null ? BlockPos.ZERO : t.getBlockPos(), tag); }
        public static void func_98280_b(BaseSpawner s, CompoundTag tag) { s.save(tag); }
        public static Entity func_184994_d(BaseSpawner s) { BlockEntity t = tile(s); return t == null ? null : s.getOrCreateDisplayEntity(t.getLevel(), t.getBlockPos()); }
        public static Entity func_98281_h(BaseSpawner s) { return func_184994_d(s); }
        public static boolean func_98268_b(BaseSpawner s, int event) { BlockEntity t = tile(s); return t != null && s.onEventTriggered(t.getLevel(), event); }
        public static void func_98267_a(BaseSpawner s, int event) { BlockEntity t = tile(s); if (t != null) s.broadcastEvent(t.getLevel(), t.getBlockPos(), event); }
        public static Level func_98271_a(BaseSpawner s) { BlockEntity t = tile(s); return t == null ? null : t.getLevel(); }
        public static BlockPos func_177221_b(BaseSpawner s) { BlockEntity t = tile(s); return t == null ? BlockPos.ZERO : t.getBlockPos(); }
        public static int field_98286_b(BaseSpawner s) { return tag(s).getShort("Delay"); }
        public static void field_98286_b(BaseSpawner s, int v) { change(s, tag -> tag.putShort("Delay", (short) v)); }
        public static double field_98287_c(BaseSpawner s) { return s.getSpin(); }
        public static double field_98284_d(BaseSpawner s) { return s.getoSpin(); }
        public static String func_98276_e(BaseSpawner s) { Entity e = func_184994_d(s); return e == null ? "Pig" : LegacyMobMembers.EntityListStatics.func_75621_b(e); }
        public static boolean func_98279_f(BaseSpawner s) { BlockPos p = func_177221_b(s); Level w = func_98271_a(s); return w != null && w.hasNearbyAlivePlayer(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D, 16.0D); }
        public static Entity func_98265_a(BaseSpawner s, Entity e) { Level w = func_98271_a(s); if (w != null) w.addFreshEntity(e); return e; }
        public static int func_98275_b(BaseSpawner s) { return func_177221_b(s).getX(); }
        public static int func_98274_c(BaseSpawner s) { return func_177221_b(s).getY(); }
        public static int func_98266_d(BaseSpawner s) { return func_177221_b(s).getZ(); }
    }

    /** 新しい物に無い名前付けや値の読み書き */
    public static final class OfTile {
        public static void func_145937_a(BlockEntity t, String name) { name(t, name); }
        public static void func_145976_a(BlockEntity t, String name) { name(t, name); }
        public static void func_145999_a(BlockEntity t, String name) { name(t, name); }
        public static void func_146018_a(BlockEntity t, String name) { name(t, name); }
        public static void func_145920_a(BlockEntity t, String name) { name(t, name); }
        public static void func_145951_a(BlockEntity t, String name) { name(t, name); }
        public static void func_145886_a(BlockEntity t, String name) { name(t, name); }
        public static void func_190575_a(BlockEntity t, String name) { name(t, name); }
        // 音符・植木鉢は今はブロックだけで、値は BlockState にある
        private static BlockState state(BlockEntity t) { return t.getLevel().getBlockState(t.getBlockPos()); }
        public static byte field_145879_a(BlockEntity t) { return (byte) (int) state(t).getOptionalValue(BlockStateProperties.NOTE).orElse(0); }
        public static boolean field_145880_i(BlockEntity t) { return state(t).getOptionalValue(BlockStateProperties.POWERED).orElse(false); }
        public static void func_145877_a(BlockEntity t) { if (state(t).hasProperty(BlockStateProperties.NOTE)) t.getLevel().setBlock(t.getBlockPos(), state(t).cycle(BlockStateProperties.NOTE), 3); }
        public static void func_175108_a(BlockEntity t, Level w, BlockPos p) { w.blockEvent(p, net.minecraft.world.level.block.Blocks.NOTE_BLOCK, 0, 0); }
        public static void func_145878_a(BlockEntity t, Level w, int x, int y, int z) { func_175108_a(t, w, at(x, y, z)); }
        private static void plant(BlockEntity t, Item item) {
            BlockState pot = item instanceof net.minecraft.world.item.BlockItem held ? net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream()
                .filter(b -> b instanceof FlowerPotBlock full && full.getPotted() == held.getBlock()).findFirst().orElse(net.minecraft.world.level.block.Blocks.FLOWER_POT).defaultBlockState() : net.minecraft.world.level.block.Blocks.FLOWER_POT.defaultBlockState();
            t.getLevel().setBlock(t.getBlockPos(), pot, 3);
        }
        public static void func_190614_a(BlockEntity t, ItemStack stack) { plant(t, stack.getItem()); }
        public static void func_145964_a(BlockEntity t, Item item, int meta) { plant(t, item); }
        public static ItemStack func_184403_b(BlockEntity t) { return state(t).getBlock() instanceof FlowerPotBlock pot ? new ItemStack(pot.getPotted()) : ItemStack.EMPTY; }
        public static Item func_145965_a(BlockEntity t) { return func_184403_b(t).getItem(); }
        public static int func_145966_b(BlockEntity t) { return 0; }
    }

    public static final class TileStatics {
        public static BlockEntity func_145827_c(CompoundTag tag) {
            var type = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.tryParse(tag.getString("id")));
            Block block = type == null ? null : net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream().filter(b -> type.isValid(b.defaultBlockState())).findFirst().orElse(null);
            return block == null ? null : BlockEntity.loadStatic(new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")), block.defaultBlockState(), tag, LegacyMobMembers.registries());
        }
    }

    public static final class OfBanner {
        public static void func_175112_a(BannerBlockEntity t, ItemStack stack, boolean unused) { t.fromItem(stack, BannerStatics.func_190616_d(stack)); }
        public static List<DyeColor> func_175110_d(BannerBlockEntity t) { List<DyeColor> result = new ArrayList<>(List.of(t.getBaseColor())); t.getPatterns().layers().forEach(layer -> result.add(layer.color())); return result; }
        public static String func_175116_e(BannerBlockEntity t) { StringBuilder result = new StringBuilder("b" + t.getBaseColor().getId()); t.getPatterns().layers().forEach(layer -> result.append(layer.pattern().value().assetId().getPath()).append(layer.color().getId())); return result.toString(); }
    }

    public static final class BannerStatics {
        public static int func_175113_c(ItemStack stack) { return stack.getOrDefault(net.minecraft.core.component.DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size(); }
        public static void func_175117_e(ItemStack stack) { var layers = stack.get(net.minecraft.core.component.DataComponents.BANNER_PATTERNS); if (layers != null && !layers.layers().isEmpty()) stack.set(net.minecraft.core.component.DataComponents.BANNER_PATTERNS, layers.removeLast()); }
        public static DyeColor func_190616_d(ItemStack stack) { return stack.getItem() instanceof net.minecraft.world.item.BannerItem banner ? banner.getColor() : DyeColor.BLACK; }
    }

    public static final class OfPattern {
        public static String func_190993_b(BannerPattern p) { return p.assetId().getPath(); }
        public static String[] func_190996_c(BannerPattern p) { return new String[3]; }
        public static boolean func_191000_d(BannerPattern p) { return func_190999_e(p); }
        public static boolean func_190999_e(BannerPattern p) { return List.of("creeper", "skull", "flower", "mojang").contains(func_190993_b(p)); }
        public static ItemStack func_190998_f(BannerPattern p) { return switch (func_190993_b(p)) { case "creeper" -> new ItemStack(net.minecraft.world.item.Items.CREEPER_HEAD); case "skull" -> new ItemStack(net.minecraft.world.item.Items.WITHER_SKELETON_SKULL); case "flower" -> new ItemStack(net.minecraft.world.item.Items.OXEYE_DAISY); case "mojang" -> new ItemStack(net.minecraft.world.item.Items.ENCHANTED_GOLDEN_APPLE); default -> ItemStack.EMPTY; }; }
    }

    public static final class PatternStatics {
        public static BannerPattern func_190994_a(String id) { return LegacyMobMembers.registries().registryOrThrow(net.minecraft.core.registries.Registries.BANNER_PATTERN).get(net.minecraft.resources.ResourceLocation.parse(id)); }
    }

    public static final class OfBeacon {
        private static int effect(BeaconBlockEntity t, String key) { String id = save(t).getString(key); return id.isEmpty() ? 0 : LegacyMobMembers.PotionStatics.func_188409_a(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.get(net.minecraft.resources.ResourceLocation.parse(id))); }
        private static void effect(BeaconBlockEntity t, String key, int id) { var found = LegacyMobMembers.PotionStatics.func_188412_a(id); change(t, tag -> { if (found == null) tag.remove(key); else tag.putString(key, net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(found).toString()); }); }
        public static void func_174908_m(BeaconBlockEntity t) { BeaconBlockEntity.tick(t.getLevel(), t.getBlockPos(), t.getBlockState(), t); }
        public static float func_146002_i(BeaconBlockEntity t) { return t.getBeamSections().isEmpty() ? 0.0F : 1.0F; }
        public static int func_191979_s(BeaconBlockEntity t) { return save(t).getInt("Levels"); }
        public static int func_145998_l(BeaconBlockEntity t) { return func_191979_s(t); }
        public static int func_146007_j(BeaconBlockEntity t) { return effect(t, "primary_effect"); }
        public static int func_146006_k(BeaconBlockEntity t) { return effect(t, "secondary_effect"); }
        public static void func_146005_c(BeaconBlockEntity t, int levels) { change(t, tag -> tag.putInt("Levels", levels)); }
        public static void func_146001_d(BeaconBlockEntity t, int id) { effect(t, "primary_effect", id); }
        public static void func_146004_e(BeaconBlockEntity t, int id) { effect(t, "secondary_effect", id); }
    }

    public static final class OfBed {
        public static void func_193051_a(BedBlockEntity t, ItemStack stack) { if (stack.getItem() instanceof net.minecraft.world.item.BedItem bed) t.setColor(((BedBlock) bed.getBlock()).getColor()); }
        public static boolean func_193050_e(BedBlockEntity t) { return t.getBlockState().getValue(BedBlock.PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD; }
        public static ItemStack func_193049_f(BedBlockEntity t) { return new ItemStack(t.getBlockState().getBlock()); }
    }

    public static final class OfBrewing {
        public static boolean[] func_174902_m(BrewingStandBlockEntity t) { return new boolean[]{!t.getItem(0).isEmpty(), !t.getItem(1).isEmpty(), !t.getItem(2).isEmpty()}; }
        /** getField, setField, getFieldCount: 残り, 燃料 */
        public static int func_174887_a_(BrewingStandBlockEntity t, int index) { return index == 0 ? save(t).getShort("BrewTime") : save(t).getByte("Fuel"); }
        public static void func_174885_b(BrewingStandBlockEntity t, int index, int v) {
            change(t, tag -> {
                if (index == 0) tag.putShort("BrewTime", (short) v);
                else tag.putByte("Fuel", (byte) v);
            });
        }
        public static int func_174890_g(BrewingStandBlockEntity t) { return 2; }
        public static int func_145935_i(BrewingStandBlockEntity t) { return save(t).getShort("BrewTime"); }
        public static void func_145938_d(BrewingStandBlockEntity t, int v) { change(t, tag -> tag.putShort("BrewTime", (short) v)); }
        public static int func_145939_j(BrewingStandBlockEntity t) { boolean[] filled = func_174902_m(t); return (filled[0] ? 1 : 0) | (filled[1] ? 2 : 0) | (filled[2] ? 4 : 0); }
    }

    public static final class OfChest {
        private static BlockEntity next(ChestBlockEntity t, Direction side) {
            BlockState s = t.getBlockState();
            return s.hasProperty(ChestBlock.TYPE) && s.getValue(ChestBlock.TYPE) != ChestType.SINGLE && ChestBlock.getConnectedDirection(s) == side ? t.getLevel().getBlockEntity(t.getBlockPos().relative(side)) : null;
        }
        public static BlockEntity field_145992_i(ChestBlockEntity t) { return next(t, Direction.NORTH); }
        public static BlockEntity field_145990_j(ChestBlockEntity t) { return next(t, Direction.EAST); }
        public static BlockEntity field_145991_k(ChestBlockEntity t) { return next(t, Direction.WEST); }
        public static BlockEntity field_145988_l(ChestBlockEntity t) { return next(t, Direction.SOUTH); }
        public static String func_145980_j(ChestBlockEntity t) { return t instanceof TrappedChestBlockEntity ? "TRAP" : "BASIC"; }
    }

    public static final class OfDispenser {
        public static int func_146017_i(DispenserBlockEntity t) { return t.getRandomSlot(t.getLevel().random); }
        public static int func_146019_a(DispenserBlockEntity t, ItemStack stack) { for (int i = 0; i < t.getContainerSize(); i++) if (t.getItem(i).isEmpty()) { t.setItem(i, stack); return i; } return -1; }
    }

    public static final class OfTable {
        public static int field_145926_a(EnchantingTableBlockEntity t) { return t.time; }
        public static float field_145933_i(EnchantingTableBlockEntity t) { return t.flip; }
        public static float field_145931_j(EnchantingTableBlockEntity t) { return t.oFlip; }
        public static float field_145932_k(EnchantingTableBlockEntity t) { return t.flipT; }
        public static float field_145929_l(EnchantingTableBlockEntity t) { return t.flipA; }
        public static float field_145930_m(EnchantingTableBlockEntity t) { return t.open; }
        public static float field_145927_n(EnchantingTableBlockEntity t) { return t.oOpen; }
        public static float field_145928_o(EnchantingTableBlockEntity t) { return t.rot; }
        public static float field_145925_p(EnchantingTableBlockEntity t) { return t.oRot; }
        public static float field_145924_q(EnchantingTableBlockEntity t) { return t.tRot; }
        public static String func_145919_a(EnchantingTableBlockEntity t) { return func_145921_b(t) ? t.getCustomName().getString() : "container.enchant"; }
        public static boolean func_145921_b(EnchantingTableBlockEntity t) { return t.getCustomName() != null; }
    }

    public static final class OfEnderChest {
        public static float field_145972_a(EnderChestBlockEntity t) { return t.getOpenNess(1.0F); }
        public static float field_145975_i(EnderChestBlockEntity t) { return t.getOpenNess(0.0F); }
        public static int field_145973_j(EnderChestBlockEntity t) { return t.getOpenNess(1.0F) > 0.0F ? 1 : 0; }
        public static void func_145969_a(EnderChestBlockEntity t) { t.getLevel().blockEvent(t.getBlockPos(), t.getBlockState().getBlock(), 1, 1); }
        public static void func_145970_b(EnderChestBlockEntity t) { t.getLevel().blockEvent(t.getBlockPos(), t.getBlockState().getBlock(), 1, 0); }
    }

    public static final class OfFurnace {
        private static int value(AbstractFurnaceBlockEntity t, String key) { return save(t).getShort(key); }
        private static final String[] FIELDS = {"BurnTime", null, "CookTime", "CookTimeTotal"};
        /** getField, setField, getFieldCount: 残り, 今の燃料の長さ, 焼けた分, 焼ける長さ */
        public static int func_174887_a_(AbstractFurnaceBlockEntity t, int index) { return index == 1 ? LegacyMiscMembers.OfFurnace.field_145963_i(t) : value(t, FIELDS[index]); }
        public static void func_174885_b(AbstractFurnaceBlockEntity t, int index, int v) { if (index != 1) change(t, tag -> tag.putShort(FIELDS[index], (short) v)); }
        public static int func_174890_g(AbstractFurnaceBlockEntity t) { return 4; }
        public static int func_174904_a(AbstractFurnaceBlockEntity t, ItemStack stack) { return 200; }
        public static int field_145961_j(AbstractFurnaceBlockEntity t) { return value(t, "CookTime"); }
        public static void field_145961_j(AbstractFurnaceBlockEntity t, int v) { change(t, tag -> tag.putShort("CookTime", (short) v)); }
        public static int func_145953_d(AbstractFurnaceBlockEntity t, int scale) { return value(t, "CookTime") * scale / 200; }
        public static int func_145955_e(AbstractFurnaceBlockEntity t, int scale) { int total = FurnaceStatics.fuel(t.getItem(1)); return value(t, "BurnTime") * scale / Math.max(200, total); }
        public static void func_145949_j(AbstractFurnaceBlockEntity t) {
            ItemStack input = t.getItem(0), result = jp.ngt.mccompat.world.FurnaceRecipes.func_77602_a().func_151395_a(input), output = t.getItem(2);
            if (result.isEmpty() || !output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, result) || output.getCount() + result.getCount() > output.getMaxStackSize())) return;
            if (output.isEmpty()) t.setItem(2, result); else output.grow(result.getCount());
            input.shrink(1);
            t.setChanged();
        }
    }

    public static final class FurnaceStatics {
        static int fuel(ItemStack stack) { return AbstractFurnaceBlockEntity.getFuel().getOrDefault(stack.getItem(), 0); }
        public static boolean func_174903_a(Container c) { return c instanceof AbstractFurnaceBlockEntity t && OfFurnace.value(t, "BurnTime") > 0; }
    }

    public static final class OfHopper {
        public static int cooldown(HopperBlockEntity t) { return save(t).getInt("TransferCooldown"); }
        public static void func_145896_c(HopperBlockEntity t, int v) { change(t, tag -> tag.putInt("TransferCooldown", v)); }
        public static boolean func_145888_j(HopperBlockEntity t) { return cooldown(t) > 0; }
        public static boolean func_145887_i(HopperBlockEntity t) { BlockState before = t.getBlockState(); HopperBlockEntity.pushItemsTick(t.getLevel(), t.getBlockPos(), before, t); return func_145888_j(t); }
    }

    public static final class HopperStatics {
        public static boolean func_145891_a(Hopper h) { Level w = h instanceof BlockEntity t ? t.getLevel() : ((Entity) h).level(); return HopperBlockEntity.suckInItems(w, h); }
        public static boolean func_145898_a(Container from, Container to, ItemEntity item) { return HopperBlockEntity.addItem(to, item); }
        public static Container func_145884_b(Hopper h) { return func_145893_b(h instanceof BlockEntity t ? t.getLevel() : ((Entity) h).level(), h.getLevelX(), h.getLevelY() + 1.0D, h.getLevelZ()); }
        public static List<ItemEntity> func_184292_a(Level w, double x, double y, double z) { return w.getEntitiesOfClass(ItemEntity.class, new AABB(x - 0.5D, y, z - 0.5D, x + 0.5D, y + 1.5D, z + 0.5D), Entity::isAlive); }
        public static ItemEntity func_145897_a(Level w, double x, double y, double z) { return func_184292_a(w, x, y, z).stream().findFirst().orElse(null); }
        public static Container func_145893_b(Level w, double x, double y, double z) { return HopperBlockEntity.getContainerAt(w, BlockPos.containing(x, y, z)); }
        public static ItemStack func_145889_a(Container to, ItemStack stack, int side) { return HopperBlockEntity.addItem(null, to, stack, side < 0 ? null : side(side)); }
    }

    public static final class OfLoot {
        public static void func_184281_d(RandomizableContainerBlockEntity t, Player p) { t.unpackLootTable(p); }
        public static void func_189404_a(RandomizableContainerBlockEntity t, net.minecraft.resources.ResourceLocation id, long seed) { t.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, id), seed); }
    }

    public static final class OfShulker {
        public static AABB func_190587_b(ShulkerBoxBlockEntity t, Direction side) { return t.getBoundingBox(t.getBlockState()); }
        public static void func_190586_e(ShulkerBoxBlockEntity t, CompoundTag tag) { t.loadFromTag(tag, t.getLevel().registryAccess()); }
        public static CompoundTag func_190580_f(ShulkerBoxBlockEntity t, CompoundTag tag) { return tag.merge(save(t)); }
        public static boolean func_190590_r(ShulkerBoxBlockEntity t) { return t.isEmpty(); }
        public static boolean func_190581_E(ShulkerBoxBlockEntity t) { return false; }
        public static void func_190579_a(ShulkerBoxBlockEntity t, boolean v) { }
        public static boolean func_190582_F(ShulkerBoxBlockEntity t) { return !t.isEmpty(); }
    }

    public static final class OfSign {
        public static void func_145912_a(SignBlockEntity t, Player p) { t.setAllowedPlayerEditor(p == null ? null : p.getUUID()); }
        public static boolean func_174882_b(SignBlockEntity t, Player p) { return t.executeClickCommandsIfPresent(p, t.getLevel(), t.getBlockPos(), t.isFacingFrontText(p)); }
    }

    public static final class OfSkull {
        public static float func_184295_a(SkullBlockEntity t, float partial) { return t.getAnimation(partial); }
        public static int func_145904_a(SkullBlockEntity t) { return t.getBlockState().getBlock() instanceof AbstractSkullBlock skull && skull.getType() instanceof SkullBlock.Types type ? switch (type) { case SKELETON -> 0; case WITHER_SKELETON -> 1; case ZOMBIE -> 2; case PLAYER -> 3; case CREEPER -> 4; default -> 5; } : 0; }
        public static void func_152107_a(SkullBlockEntity t, int type) {
            Block[] floor = {net.minecraft.world.level.block.Blocks.SKELETON_SKULL, net.minecraft.world.level.block.Blocks.WITHER_SKELETON_SKULL, net.minecraft.world.level.block.Blocks.ZOMBIE_HEAD, net.minecraft.world.level.block.Blocks.PLAYER_HEAD, net.minecraft.world.level.block.Blocks.CREEPER_HEAD, net.minecraft.world.level.block.Blocks.DRAGON_HEAD};
            if (t.getBlockState().hasProperty(SkullBlock.ROTATION)) t.getLevel().setBlock(t.getBlockPos(), floor[Math.clamp(type, 0, 5)].defaultBlockState().setValue(SkullBlock.ROTATION, t.getBlockState().getValue(SkullBlock.ROTATION)), 3);
        }
        public static void func_152106_a(SkullBlockEntity t, com.mojang.authlib.GameProfile profile) { func_152107_a(t, 3); if (t.getLevel().getBlockEntity(t.getBlockPos()) instanceof SkullBlockEntity skull) skull.setOwner(profile == null ? null : new net.minecraft.world.item.component.ResolvableProfile(profile)); }
        public static void func_145903_a(SkullBlockEntity t, int rotation) { if (t.getBlockState().hasProperty(SkullBlock.ROTATION)) t.getLevel().setBlock(t.getBlockPos(), t.getBlockState().setValue(SkullBlock.ROTATION, rotation & 15), 3); }
    }

    public static final class SkullStatics {
        public static com.mojang.authlib.GameProfile func_174884_b(com.mojang.authlib.GameProfile profile) { return profile; }
    }

    public static final class OfStructure {
        public static void func_184409_c(StructureBlockEntity t, BlockPos size) { t.setStructureSize(size); }
        public static void func_189724_l(StructureBlockEntity t) { var modes = net.minecraft.world.level.block.state.properties.StructureMode.values(); t.setMode(modes[(t.getMode().ordinal() + 1) % modes.length]); }
    }

    public static final class OfGateway {
        public static boolean func_184309_b(TheEndGatewayBlockEntity t) { return t.isSpawning(); }
        public static boolean func_184310_d(TheEndGatewayBlockEntity t) { return t.isCoolingDown(); }
        public static float func_184302_e(TheEndGatewayBlockEntity t, float partial) { return t.getSpawnPercent(partial); }
        public static float func_184305_g(TheEndGatewayBlockEntity t, float partial) { return t.getCooldownPercent(partial); }
        public static void func_184300_h(TheEndGatewayBlockEntity t) { TheEndGatewayBlockEntity.triggerCooldown(t.getLevel(), t.getBlockPos(), t.getBlockState(), t); }
        public static void func_184306_a(TheEndGatewayBlockEntity t, Entity e) { Vec3 to = t.getLevel() instanceof ServerLevel w ? t.getPortalPosition(w, t.getBlockPos()) : null; if (to != null) e.teleportTo(to.x, to.y, to.z); }
        public static int func_184304_i(TheEndGatewayBlockEntity t) { return t.getParticleAmount(); }
        public static void func_190603_b(TheEndGatewayBlockEntity t, BlockPos p) { t.setExitPosition(p, true); }
    }

    public static final class OfPiston {
        public static BlockState func_174927_b(PistonMovingBlockEntity t) { return t.getMovedState(); }
        public static Block func_145861_a(PistonMovingBlockEntity t) { return t.getMovedState().getBlock(); }
        public static Direction func_174930_e(PistonMovingBlockEntity t) { return t.getDirection(); }
        public static int func_145864_c(PistonMovingBlockEntity t) { return t.getDirection().get3DDataValue(); }
        public static AABB func_184321_a(PistonMovingBlockEntity t, BlockGetter w, BlockPos p) { var shape = t.getCollisionShape(w, p); return shape.isEmpty() ? null : shape.bounds(); }
        public static AABB func_184319_a(PistonMovingBlockEntity t, BlockGetter w, BlockPos p, float progress) { return func_184321_a(t, w, p); }
        public static void func_190609_a(PistonMovingBlockEntity t, Level w, BlockPos p, AABB box, List<Object> out, Entity e) { t.getCollisionShape(w, p).toAabbs().forEach(part -> { if (part.move(p).intersects(box)) out.add(part.move(p)); }); }
        public static float func_145865_b(PistonMovingBlockEntity t, float partial) { return t.getXOff(partial); }
        public static float func_145862_c(PistonMovingBlockEntity t, float partial) { return t.getYOff(partial); }
        public static float func_145859_d(PistonMovingBlockEntity t, float partial) { return t.getZOff(partial); }
    }

    public static final class OfLocked {
        /** getLockCode, setLockCode, isLocked */
        public static net.minecraft.world.LockCode func_174891_i(BlockEntity t) { return net.minecraft.world.LockCode.fromTag(save(t)); }
        public static void func_174892_a(BlockEntity t, net.minecraft.world.LockCode lock) {
            change(t, tag -> {
                tag.remove(net.minecraft.world.LockCode.TAG_LOCK);
                lock.addToTag(tag);
            });
        }
        public static boolean func_174893_q_(BlockEntity t) { return !func_174891_i(t).key().isEmpty(); }
    }
}
