package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.BiomeGenBase;
import jp.ngt.mccompat.ChunkCoordinates;
import jp.ngt.mccompat.EnumParticleTypes;
import jp.ngt.mccompat.EnumSkyBlock;
import jp.ngt.mccompat.LegacyBlockIds;
import jp.ngt.mccompat.LegacySounds;
import jp.ngt.mccompat.MaterialCompat;
import jp.ngt.mccompat.MovingObjectPosition;
import jp.ngt.mccompat.WorldCompat;
import jp.ngt.mccompat.init.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/** World・Chunk・MinecraftServer と座標の計算 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyWorldMembers {
    private LegacyWorldMembers() {
    }

    static int dimension(Level level) {
        return level.dimension() == Level.NETHER ? -1 : level.dimension() == Level.END ? 1 : 0;
    }

    static ServerLevel level(MinecraftServer server, int dimension) {
        return server.getLevel(dimension == -1 ? Level.NETHER : dimension == 1 ? Level.END : Level.OVERWORLD);
    }

    static LightLayer layer(EnumSkyBlock type) {
        return type == null ? LightLayer.BLOCK : type.layer;
    }

    static int packedLight(Level level, BlockPos pos, int minimum) {
        return level.getBrightness(LightLayer.SKY, pos) << 20 | Math.max(level.getBrightness(LightLayer.BLOCK, pos), minimum) << 4;
    }

    static List<Entity> entities(Level level) {
        List<Entity> result = new ArrayList<>();
        Iterable<Entity> all = level instanceof ServerLevel server ? server.getAllEntities() : LegacyClientMembers.entities(level);
        all.forEach(result::add);
        return result;
    }

    private static boolean powered(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos);
    }

    private static Direction side(int side) {
        return Direction.from3DDataValue(side);
    }

    private static boolean set(Level level, BlockPos pos, BlockState state, int flags) {
        return level.setBlock(pos, state, flags);
    }

    private static BlockState state(Block block, int meta) {
        return Blocks.stateFor(block, meta);
    }

    private static MovingObjectPosition clip(Level level, Vec3 from, Vec3 to, boolean liquid, boolean ignoreNoCollision, boolean returnMiss) {
        if (from == null || to == null) {
            return null;
        }
        HitResult hit = level.clip(new ClipContext(from, to, ignoreNoCollision ? ClipContext.Block.COLLIDER : ClipContext.Block.OUTLINE,
            liquid ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE, CollisionContext.empty()));
        return MovingObjectPosition.of(hit);
    }

    private static Player closest(Level level, double x, double y, double z, double distance, Predicate<Entity> filter) {
        return level.getNearestPlayer(x, y, z, distance, filter);
    }

    private static Entity first(Level level, Class<?> type, AABB box, Entity from) {
        Entity best = null;
        for (Entity entity : level.getEntities(from, box, type::isInstance)) {
            if (best == null || entity.distanceToSqr(from) < best.distanceToSqr(from)) {
                best = entity;
            }
        }
        return best;
    }

    public static final class OfLevel {
        // ---- フィールド
        /** loadedEntityList */
        public static List<Entity> field_72996_f(Level w) { return entities(w); }
        /** playerEntities */
        public static List<?> field_73010_i(Level w) { return w.players(); }
        /** weatherEffects */
        public static List<Entity> field_73007_j(Level w) { return entities(w).stream().filter(e -> e instanceof net.minecraft.world.entity.LightningBolt).toList(); }
        /** skylightSubtracted */
        public static int field_73008_k(Level w) { return w.getSkyDarken(); }
        /** provider */
        public static Object field_73011_w(Level w) { return WorldCompat.of(w).field_73011_w; }
        /** worldInfo */
        public static Object field_72986_A(Level w) { return w.getLevelData(); }
        /** rainingStrength / prevRainingStrength / thunderingStrength */
        public static float field_73004_o(Level w) { return w.getRainLevel(1.0F); }
        public static void field_73004_o(Level w, float v) { w.setRainLevel(v); }
        public static float field_73003_n(Level w) { return w.getRainLevel(0.0F); }
        public static float field_73017_q(Level w) { return w.getThunderLevel(1.0F); }
        public static void field_73017_q(Level w, float v) { w.setThunderLevel(v); }
        public static float field_73018_p(Level w) { return w.getThunderLevel(0.0F); }
        /** difficultySetting */
        public static Object field_73013_u(Level w) { return w.getDifficulty(); }
        /** chunkProvider */
        public static Object field_73020_y(Level w) { return new WorldCompat.ChunkProviderCompat(w); }
        /** worldScoreboard */
        public static Object field_96442_D(Level w) { return w.getScoreboard(); }
        /** theProfiler */
        public static Object field_72984_F(Level w) { return w.getProfiler(); }
        /** worldBorder */
        public static Object field_175728_M(Level w) { return w.getWorldBorder(); }
        /** scheduledUpdatesAreImmediate */
        public static boolean field_72999_e(Level w) { return false; }

        // ---- ブロックを読む
        /** getBlock */
        public static Block func_147439_a(Level w, int x, int y, int z) { return Blocks.canonical(w.getBlockState(new BlockPos(x, y, z)).getBlock()); }
        /** getBlockMetadata */
        public static int func_72805_g(Level w, int x, int y, int z) { return WorldCompat.of(w).func_72805_g(x, y, z); }
        /** getTileEntity */
        public static Object func_147438_o(Level w, int x, int y, int z) { return WorldCompat.of(w).func_147438_o(x, y, z); }
        /** isAirBlock */
        public static boolean func_147437_c(Level w, int x, int y, int z) { return w.isEmptyBlock(new BlockPos(x, y, z)); }
        /** isBlockLoaded / isAreaLoaded / blockExists / chunkExists */
        public static boolean func_175667_e(Level w, BlockPos pos) { return w.isLoaded(pos); }
        public static boolean func_175668_a(Level w, BlockPos pos, boolean allowEmpty) { return w.isLoaded(pos); }
        public static boolean func_72904_c(Level w, int x1, int y1, int z1, int x2, int y2, int z2) { return w.hasChunksAt(x1, y1, z1, x2, y2, z2); }
        public static boolean func_72873_a(Level w, int x, int y, int z, int r) { return w.hasChunksAt(x - r, y - r, z - r, x + r, y + r, z + r); }
        public static boolean func_175707_a(Level w, BlockPos a, BlockPos b) { return w.hasChunksAt(a, b); }
        public static boolean func_175706_a(Level w, BlockPos a, BlockPos b, boolean allowEmpty) { return w.hasChunksAt(a, b); }
        public static boolean func_175697_a(Level w, BlockPos p, int r) { return w.hasChunksAt(p.offset(-r, -r, -r), p.offset(r, r, r)); }
        public static boolean func_175648_a(Level w, BlockPos p, int r, boolean allowEmpty) { return func_175697_a(w, p, r); }
        public static boolean func_72916_c(Level w, int cx, int cz) { return w.hasChunk(cx, cz); }
        public static boolean func_175680_a(Level w, int cx, int cz, boolean allowEmpty) { return w.hasChunk(cx, cz); }
        public static boolean func_190526_b(Level w, int cx, int cz) { return w.hasChunk(cx, cz); }
        /** getTopBlock / getGroundAboveSeaLevel */
        public static Block func_147474_b(Level w, int x, int z) { return Blocks.canonical(func_184141_c(w, new BlockPos(x, 0, z)).getBlock()); }
        public static BlockState func_184141_c(Level w, BlockPos p) {
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(p.getX(), 63, p.getZ());
            while (!w.isEmptyBlock(pos.above())) pos.move(Direction.UP);
            return w.getBlockState(pos);
        }
        /** isBlockNormalCubeDefault / isBlockNormalCube / isBlockFullCube / doesBlockHaveSolidTopSurface */
        public static boolean func_147445_c(Level w, int x, int y, int z, boolean unloaded) { return func_175677_d(w, new BlockPos(x, y, z), unloaded); }
        public static boolean func_175677_d(Level w, BlockPos p, boolean unloaded) { return w.isLoaded(p) ? w.getBlockState(p).isRedstoneConductor(w, p) : unloaded; }
        public static boolean func_147469_q(Level w, int x, int y, int z) { return func_175665_u(w, new BlockPos(x, y, z)); }
        public static boolean func_175665_u(Level w, BlockPos p) { return w.getBlockState(p).isCollisionShapeFullBlock(w, p); }
        /** getChunkFromBlockCoords */
        public static Object func_72938_d(Level w, int x, int z) { return new jp.ngt.mccompat.ChunkCompat(w.getChunk(x >> 4, z >> 4)); }
        /** isOutsideBuildHeight */
        public static boolean func_189509_E(Level w, BlockPos p) { return w.isOutsideBuildHeight(p); }

        // ---- ブロックを置く
        /** setBlock */
        public static boolean func_147465_d(Level w, int x, int y, int z, Block block, int meta, int flags) { return WorldCompat.of(w).func_147465_d(x, y, z, block, meta, flags); }
        public static boolean func_147449_b(Level w, int x, int y, int z, Block block) { return WorldCompat.of(w).func_147465_d(x, y, z, block, 0, 3); }
        /** setBlockMetadataWithNotify */
        public static boolean func_72921_c(Level w, int x, int y, int z, int meta, int flags) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState old = w.getBlockState(pos);
            int index = LegacyBlockIds.index(old);
            if (index < 0) {
                return WorldCompat.of(w).func_147465_d(x, y, z, old.getBlock(), meta, flags);
            }
            BlockState state = LegacyBlockIds.state(index >> 4, meta);
            return state != null && set(w, pos, state, flags);
        }
        /** setBlockToAir */
        public static boolean func_147468_f(Level w, int x, int y, int z) { return w.removeBlock(new BlockPos(x, y, z), false); }
        public static boolean func_175698_g(Level w, BlockPos p) { return w.removeBlock(p, false); }
        /** breakBlock */
        public static boolean func_147480_a(Level w, int x, int y, int z, boolean drop) { return w.destroyBlock(new BlockPos(x, y, z), drop); }
        /** setTileEntity / removeTileEntity */
        public static void func_147455_a(Level w, int x, int y, int z, BlockEntity tile) { if (tile != null) w.setBlockEntity(tile); }
        public static void func_175690_a(Level w, BlockPos p, BlockEntity tile) { if (tile != null) w.setBlockEntity(tile); }
        public static void func_147475_p(Level w, int x, int y, int z) { w.removeBlockEntity(new BlockPos(x, y, z)); }
        public static boolean func_175700_a(Level w, BlockEntity tile) { w.setBlockEntity(tile); return true; }
        /** markTileEntityChunkModified */
        public static void func_147476_b(Level w, int x, int y, int z, BlockEntity tile) { w.blockEntityChanged(new BlockPos(x, y, z)); }
        public static void func_175646_b(Level w, BlockPos p, BlockEntity tile) { w.blockEntityChanged(p); }

        // ---- 更新の知らせ
        /** markBlockForUpdate / notifyBlockUpdate */
        public static void func_147471_g(Level w, int x, int y, int z) { WorldCompat.of(w).func_147471_g(x, y, z); }
        public static void func_147479_m(Level w, int x, int y, int z) { WorldCompat.of(w).func_147471_g(x, y, z); }
        public static void func_184138_a(Level w, BlockPos p, BlockState old, BlockState state, int flags) { w.sendBlockUpdated(p, old, state, flags); }
        /** markBlockRangeForRenderUpdate */
        public static void func_147458_c(Level w, int x1, int y1, int z1, int x2, int y2, int z2) { if (w.isClientSide) LegacyClientMembers.redraw(x1, y1, z1, x2, y2, z2); }
        public static void func_175704_b(Level w, BlockPos a, BlockPos b) { func_147458_c(w, a.getX(), a.getY(), a.getZ(), b.getX(), b.getY(), b.getZ()); }
        /** notifyBlocksOfNeighborChange / notifyNeighborsOfStateChange */
        public static void func_147459_d(Level w, int x, int y, int z, Block block) { w.updateNeighborsAt(new BlockPos(x, y, z), block); }
        public static void func_147444_c(Level w, int x, int y, int z, Block block) { w.updateNeighborsAt(new BlockPos(x, y, z), block); }
        public static void func_175685_c(Level w, BlockPos p, Block block, boolean observers) { w.updateNeighborsAt(p, block); }
        public static void func_175722_b(Level w, BlockPos p, Block block, boolean observers) { w.updateNeighborsAt(p, block); }
        public static void func_147441_b(Level w, int x, int y, int z, Block block, int except) { w.updateNeighborsAtExceptFromFacing(new BlockPos(x, y, z), block, side(except)); }
        /** notifyBlockOfNeighborChange */
        public static void func_147460_e(Level w, int x, int y, int z, Block block) { BlockPos p = new BlockPos(x, y, z); w.neighborChanged(p, block, p); }
        /** updateNeighborsAboutBlockChange / updateComparatorOutputLevel */
        public static void func_147453_f(Level w, int x, int y, int z, Block block) { w.updateNeighbourForOutputSignal(new BlockPos(x, y, z), block); }
        /** scheduleBlockUpdate */
        public static void func_147464_a(Level w, int x, int y, int z, Block block, int delay) { w.scheduleTick(new BlockPos(x, y, z), block, delay); }
        public static void func_147454_a(Level w, int x, int y, int z, Block block, int delay, int priority) { w.scheduleTick(new BlockPos(x, y, z), block, delay); }
        public static void func_175684_a(Level w, BlockPos p, Block block, int delay) { w.scheduleTick(p, block, delay); }
        public static void func_180497_b(Level w, BlockPos p, Block block, int delay, int priority) { w.scheduleTick(p, block, delay); }
        public static boolean func_175691_a(Level w, BlockPos p, Block block) { return w.getBlockTicks().hasScheduledTick(p, block); }
        public static boolean func_147477_a(Level w, int x, int y, int z, Block block) { return w.getBlockTicks().hasScheduledTick(new BlockPos(x, y, z), block); }
        /** addBlockEvent */
        public static void func_147452_c(Level w, int x, int y, int z, Block block, int id, int value) { w.blockEvent(new BlockPos(x, y, z), block, id, value); }
        /** destroyBlockInWorldPartially */
        public static void func_147443_d(Level w, int breaker, int x, int y, int z, int progress) { w.destroyBlockProgress(breaker, new BlockPos(x, y, z), progress); }
        /** updateLightByType など (光は自動で計算される) */
        public static boolean func_147463_c(Level w, EnumSkyBlock type, int x, int y, int z) { w.getChunkSource().getLightEngine().checkBlock(new BlockPos(x, y, z)); return true; }
        public static boolean func_147451_t(Level w, int x, int y, int z) { return func_147463_c(w, null, x, y, z); }
        public static boolean func_175664_x(Level w, BlockPos p) { w.getChunkSource().getLightEngine().checkBlock(p); return true; }
        public static boolean func_180500_c(Level w, EnumSkyBlock type, BlockPos p) { return func_175664_x(w, p); }
        public static void func_72975_g(Level w, int x, int z, int y1, int y2) { }

        // ---- 赤石
        /** isBlockIndirectlyGettingPowered / isBlockPowered */
        public static boolean func_72864_z(Level w, int x, int y, int z) { return powered(w, new BlockPos(x, y, z)); }
        public static boolean func_175640_z(Level w, BlockPos p) { return powered(w, p); }
        /** getStrongestIndirectPower / getRedstonePowerFromNeighbors */
        public static int func_94572_D(Level w, int x, int y, int z) { return w.getBestNeighborSignal(new BlockPos(x, y, z)); }
        public static int func_175687_A(Level w, BlockPos p) { return w.getBestNeighborSignal(p); }
        /** getBlockPowerInput / getStrongPower */
        public static int func_94577_B(Level w, int x, int y, int z) { return w.getDirectSignalTo(new BlockPos(x, y, z)); }
        public static int func_175676_y(Level w, BlockPos p) { return w.getDirectSignalTo(p); }
        /** isBlockProvidingPowerTo / getStrongPower */
        public static int func_72879_k(Level w, int x, int y, int z, int side) { return w.getDirectSignal(new BlockPos(x, y, z), side(side)); }
        public static int func_175627_a(Level w, BlockPos p, Direction side) { return w.getDirectSignal(p, side); }
        /** getIndirectPowerLevelTo / getRedstonePower */
        public static int func_72878_l(Level w, int x, int y, int z, int side) { return w.getSignal(new BlockPos(x, y, z), side(side)); }
        public static int func_175651_c(Level w, BlockPos p, Direction side) { return w.getSignal(p, side); }
        /** getIndirectPowerOutput / isSidePowered */
        public static boolean func_94574_k(Level w, int x, int y, int z, int side) { return w.hasSignal(new BlockPos(x, y, z), side(side)); }
        public static boolean func_175709_b(Level w, BlockPos p, Direction side) { return w.hasSignal(p, side); }

        // ---- 明るさ
        /** getBlockLightValue / getLightFromNeighbors */
        public static int func_72957_l(Level w, int x, int y, int z) { return w.getMaxLocalRawBrightness(new BlockPos(x, y, z)); }
        public static int func_175671_l(Level w, BlockPos p) { return w.getMaxLocalRawBrightness(p); }
        public static int func_72849_a(Level w, int x, int y, int z, boolean neighbors) { return w.getMaxLocalRawBrightness(new BlockPos(x, y, z)); }
        public static int func_175721_c(Level w, BlockPos p, boolean neighbors) { return w.getMaxLocalRawBrightness(p); }
        /** getFullBlockLightValue / getLight */
        public static int func_72883_k(Level w, int x, int y, int z) { return w.getRawBrightness(new BlockPos(x, y, z), 0); }
        public static int func_175699_k(Level w, BlockPos p) { return w.getRawBrightness(p, 0); }
        /** getSavedLightValue / getLightFor */
        public static int func_72972_b(Level w, EnumSkyBlock type, int x, int y, int z) { return w.getBrightness(layer(type), new BlockPos(x, y, z)); }
        public static int func_72925_a(Level w, EnumSkyBlock type, int x, int y, int z) { return w.getBrightness(layer(type), new BlockPos(x, y, z)); }
        public static int func_175642_b(Level w, EnumSkyBlock type, BlockPos p) { return w.getBrightness(layer(type), p); }
        public static int func_175705_a(Level w, EnumSkyBlock type, BlockPos p) { return w.getBrightness(layer(type), p); }
        public static void func_72915_b(Level w, EnumSkyBlock type, int x, int y, int z, int v) { }
        public static void func_175653_a(Level w, EnumSkyBlock type, BlockPos p, int v) { }
        /** getLightBrightnessForSkyBlocks / getCombinedLight */
        public static int func_72802_i(Level w, int x, int y, int z, int minimum) { return packedLight(w, new BlockPos(x, y, z), minimum); }
        public static int func_175626_b(Level w, BlockPos p, int minimum) { return packedLight(w, p, minimum); }
        /** getLightBrightness */
        public static float func_72801_o(Level w, int x, int y, int z) { return w.getLightLevelDependentMagicValue(new BlockPos(x, y, z)); }
        public static float func_175724_o(Level w, BlockPos p) { return w.getLightLevelDependentMagicValue(p); }
        /** canBlockSeeTheSky / canSeeSky */
        public static boolean func_72937_j(Level w, int x, int y, int z) { return w.canSeeSky(new BlockPos(x, y, z)); }
        public static boolean func_175678_i(Level w, BlockPos p) { return w.canSeeSky(p); }

        // ---- 高さ
        /** getHeightValue / getHeight */
        public static int func_72976_f(Level w, int x, int z) { return w.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); }
        public static int func_189649_b(Level w, int x, int z) { return w.getHeight(Heightmap.Types.WORLD_SURFACE, x, z); }
        public static BlockPos func_175645_m(Level w, BlockPos p) { return w.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, p); }
        /** getPrecipitationHeight / getTopSolidOrLiquidBlock */
        public static int func_72874_g(Level w, int x, int z) { return w.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z); }
        public static BlockPos func_175725_q(Level w, BlockPos p) { return w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, p); }
        public static int func_72825_h(Level w, int x, int z) { return w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); }
        public static BlockPos func_175672_r(Level w, BlockPos p) { return w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p); }
        /** getHeight / getActualHeight */
        public static int func_72800_K(Level w) { return w.getMaxBuildHeight(); }
        public static int func_72940_L(Level w) { return w.dimensionType().logicalHeight() + w.getMinBuildHeight(); }
        /** getHorizon */
        public static double func_72919_O(Level w) { return w.getSeaLevel(); }

        // ---- 天気・時刻
        /** isRainingAt / canLightningStrikeAt */
        public static boolean func_72951_B(Level w, int x, int y, int z) { return w.isRainingAt(new BlockPos(x, y, z)); }
        /** getCelestialAngle */
        public static float func_72826_c(Level w, float partialTicks) { return w.getTimeOfDay(partialTicks); }
        /** getMoonPhase / getCurrentMoonPhaseFactor */
        public static int func_72853_d(Level w) { return w.getMoonPhase(); }
        public static float func_130001_d(Level w) { return w.getMoonBrightness(); }
        /** getSunBrightness / getStarBrightness */
        public static float func_72971_b(Level w, float partialTicks) { return w.isClientSide ? LegacyClientMembers.sunBrightness(w, partialTicks) : 1.0F - w.getSkyDarken() / 15.0F; }
        public static float func_72880_h(Level w, float partialTicks) { return w.isClientSide ? LegacyClientMembers.starBrightness(w, partialTicks) : 0.0F; }
        /** getSkyColor / getCloudColour / getFogColor */
        public static Vec3 func_72833_a(Level w, Entity e, float partialTicks) { return LegacyClientMembers.skyColor(w, e, partialTicks); }
        public static Vec3 func_72824_f(Level w, float partialTicks) { return LegacyClientMembers.cloudColor(w, partialTicks); }
        public static Vec3 func_72948_g(Level w, float partialTicks) { return LegacyClientMembers.skyColor(w, null, partialTicks); }
        /** calculateSkylightSubtracted */
        public static int func_72967_a(Level w, float partialTicks) { return w.getSkyDarken(); }
        /** getWorldTime / getTotalWorldTime */
        public static long func_72820_D(Level w) { return w.getDayTime(); }
        public static long func_82737_E(Level w) { return w.getGameTime(); }
        /** setWorldTime */
        public static void func_72877_b(Level w, long time) { if (w instanceof ServerLevel server) server.setDayTime(time); }
        /** getCurrentDate */
        public static java.util.Calendar func_83015_S(Level w) { return java.util.Calendar.getInstance(); }
        /** getWorldInfo */
        public static Object func_72912_H(Level w) { return w.getLevelData(); }
        /** getSpawnPoint / setSpawnLocation */
        public static ChunkCoordinates func_72861_E(Level w) { BlockPos p = w.getSharedSpawnPos(); return new ChunkCoordinates(p.getX(), p.getY(), p.getZ()); }
        public static BlockPos func_175694_M(Level w) { return w.getSharedSpawnPos(); }
        public static void func_72950_A(Level w, int x, int y, int z) { func_175652_B(w, new BlockPos(x, y, z)); }
        public static void func_175652_B(Level w, BlockPos p) { if (w instanceof ServerLevel server) server.setDefaultSpawnPos(p, 0.0F); }
        /** getBiomeGenForCoords / getBiome */
        public static Object func_72807_a(Level w, int x, int z) { return w.getBiome(new BlockPos(x, w.getSeaLevel(), z)).value(); }
        public static Object func_180494_b(Level w, BlockPos p) { return w.getBiome(p).value(); }
        /** getRenderDistanceChunks */
        public static int func_152379_p(Level w) { return w.getServer() == null ? 0 : w.getServer().getPlayerList().getViewDistance(); }

        // ---- Entity
        /** spawnEntityInWorld */
        public static boolean func_72838_d(Level w, Entity e) { return w.addFreshEntity(e); }
        /** addWeatherEffect */
        public static boolean func_72942_c(Level w, Entity e) { return w.addFreshEntity(e); }
        /** removeEntity */
        public static void func_72900_e(Level w, Entity e) { e.discard(); }
        public static void func_72973_f(Level w, Entity e) { e.discard(); }
        /** getLoadedEntityList */
        public static List<Entity> func_72910_y(Level w) { return entities(w); }
        /** getEntitiesWithinAABB */
        public static List<Entity> func_72872_a(Level w, Class<?> type, AABB box) { return w.getEntities((Entity) null, box, type::isInstance); }
        public static List<Entity> func_82733_a(Level w, Class<?> type, AABB box, Object filter) { return func_72872_a(w, type, box); }
        public static List<Entity> func_175647_a(Level w, Class<?> type, AABB box, Predicate<Entity> filter) { return w.getEntities((Entity) null, box, e -> type.isInstance(e) && (filter == null || filter.test(e))); }
        /** getEntitiesWithinAABBExcludingEntity */
        public static List<Entity> func_72839_b(Level w, Entity except, AABB box) { return w.getEntities(except, box); }
        public static List<Entity> func_94576_a(Level w, Entity except, AABB box, Object filter) { return w.getEntities(except, box); }
        /** getEntities / getPlayers */
        public static List<Entity> func_175644_a(Level w, Class<?> type, Predicate<Entity> filter) { return entities(w).stream().filter(e -> type.isInstance(e) && (filter == null || filter.test(e))).toList(); }
        public static List<Entity> func_175661_b(Level w, Class<?> type, Predicate<Entity> filter) { return func_175644_a(w, type, filter); }
        /** countEntities */
        public static int func_72907_a(Level w, Class<?> type) { return (int) entities(w).stream().filter(type::isInstance).count(); }
        /** findNearestEntityWithinAABB */
        public static Entity func_72857_a(Level w, Class<?> type, AABB box, Entity from) { return first(w, type, box, from); }
        /** getClosestPlayer */
        public static Player func_72977_a(Level w, double x, double y, double z, double d) { return closest(w, x, y, z, d, e -> true); }
        public static Player func_184137_a(Level w, double x, double y, double z, double d, boolean spectator) { return closest(w, x, y, z, d, e -> spectator || !e.isSpectator()); }
        public static Player func_72890_a(Level w, Entity e, double d) { return closest(w, e.getX(), e.getY(), e.getZ(), d, p -> true); }
        public static Player func_72846_b(Level w, double x, double y, double z, double d) { return closest(w, x, y, z, d, e -> !e.isInvulnerable()); }
        public static Player func_72856_b(Level w, Entity e, double d) { return func_72846_b(w, e.getX(), e.getY(), e.getZ(), d); }
        public static Player func_184136_b(Level w, Entity e, double d) { return closest(w, e.getX(), e.getY(), e.getZ(), d, p -> !((Player) p).isCreative()); }
        /** isAnyPlayerWithinRangeAt */
        public static boolean func_175636_b(Level w, double x, double y, double z, double d) { return w.hasNearbyAlivePlayer(x, y, z, d); }
        /** getPlayerEntityByName / getPlayerEntityByUUID */
        public static Player func_72924_a(Level w, String name) { for (Player p : w.players()) if (p.getGameProfile().getName().equals(name)) return p; return null; }
        public static Player func_152378_a(Level w, UUID id) { return w.getPlayerByUUID(id); }
        /** updateEntity */
        public static void func_72870_g(Level w, Entity e) { e.tick(); }

        // ---- 当たり判定
        /** rayTraceBlocks */
        public static MovingObjectPosition func_72933_a(Level w, Vec3 a, Vec3 b) { return clip(w, a, b, false, false, false); }
        public static MovingObjectPosition func_72901_a(Level w, Vec3 a, Vec3 b, boolean liquid) { return clip(w, a, b, liquid, false, false); }
        public static MovingObjectPosition func_147447_a(Level w, Vec3 a, Vec3 b, boolean liquid, boolean ignoreNoCollision, boolean miss) { return clip(w, a, b, liquid, ignoreNoCollision, miss); }
        /** getCollidingBoundingBoxes / getCollisionBoxes */
        public static List<AABB> func_72945_a(Level w, Entity e, AABB box) {
            List<AABB> result = new ArrayList<>();
            w.getCollisions(e, box).forEach(shape -> result.addAll(shape.toAabbs()));
            return result;
        }
        public static List<AABB> func_184144_a(Level w, Entity e, AABB box) { return func_72945_a(w, e, box); }
        /** checkBlockCollision / collidesWithAnyBlock */
        public static boolean func_72829_c(Level w, AABB box) { return BlockPos.betweenClosedStream(box).anyMatch(p -> !w.getBlockState(p).isAir()); }
        public static boolean func_184143_b(Level w, AABB box) { return !w.noCollision(box); }
        /** checkNoEntityCollision */
        public static boolean func_72855_b(Level w, AABB box) { return func_72917_a(w, box, null); }
        public static boolean func_72917_a(Level w, AABB box, Entity except) { return w.getEntities(except, box, e -> !e.isRemoved() && e.blocksBuilding).isEmpty(); }
        /** isAnyLiquid / isMaterialInBB / isAABBInMaterial */
        public static boolean func_72953_d(Level w, AABB box) { return w.containsAnyLiquid(box); }
        public static boolean func_72875_a(Level w, AABB box, MaterialCompat material) { return BlockPos.betweenClosedStream(box).anyMatch(p -> MaterialCompat.of(w.getBlockState(p)) == material); }
        public static boolean func_72830_b(Level w, AABB box, MaterialCompat material) { return func_72875_a(w, box, material); }

        // ---- 音・粒子・爆発
        /** playSoundEffect */
        public static void func_72908_a(Level w, double x, double y, double z, String name, float volume, float pitch) {
            SoundEvent sound = LegacySounds.find(name);
            if (sound != null) w.playSound(null, x, y, z, sound, SoundSource.BLOCKS, volume, pitch);
        }
        /** playSoundAtEntity */
        public static void func_72956_a(Level w, Entity e, String name, float volume, float pitch) {
            SoundEvent sound = LegacySounds.find(name);
            if (sound != null) w.playSound(null, e.getX(), e.getY(), e.getZ(), sound, e.getSoundSource(), volume, pitch);
        }
        /** playSoundToNearExcept */
        public static void func_85173_a(Level w, Player except, String name, float volume, float pitch) {
            SoundEvent sound = LegacySounds.find(name);
            if (sound != null) w.playSound(except, except.getX(), except.getY(), except.getZ(), sound, except.getSoundSource(), volume, pitch);
        }
        /** playSound (クライアントだけ) */
        public static void func_72980_b(Level w, double x, double y, double z, String name, float volume, float pitch, boolean delay) {
            SoundEvent sound = LegacySounds.find(name);
            if (sound != null) w.playLocalSound(x, y, z, sound, SoundSource.BLOCKS, volume, pitch, delay);
        }
        /** playAuxSFX / playEvent */
        public static void func_72926_e(Level w, int id, int x, int y, int z, int data) { w.levelEvent(id, new BlockPos(x, y, z), data); }
        public static void func_72889_a(Level w, Player except, int id, int x, int y, int z, int data) { w.levelEvent(except, id, new BlockPos(x, y, z), data); }
        public static void func_175718_b(Level w, int id, BlockPos p, int data) { w.levelEvent(id, p, data); }
        public static void func_180498_a(Level w, Player except, int id, BlockPos p, int data) { w.levelEvent(except, id, p, data); }
        /** spawnParticle */
        public static void func_72869_a(Level w, String name, double x, double y, double z, double vx, double vy, double vz) { WorldCompat.of(w).func_72869_a(name, x, y, z, vx, vy, vz); }
        public static void func_175688_a(Level w, EnumParticleTypes type, double x, double y, double z, double vx, double vy, double vz, int... data) { w.addParticle(type.particle, x, y, z, vx, vy, vz); }
        public static void func_175682_a(Level w, EnumParticleTypes type, boolean far, double x, double y, double z, double vx, double vy, double vz, int... data) { w.addParticle(type.particle, far, x, y, z, vx, vy, vz); }
        /** createExplosion / newExplosion */
        public static Object func_72876_a(Level w, Entity e, double x, double y, double z, float power, boolean smoke) { return w.explode(e, x, y, z, power, smoke ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE); }
        public static Object func_72885_a(Level w, Entity e, double x, double y, double z, float power, boolean fire, boolean smoke) { return w.explode(e, x, y, z, power, fire, smoke ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE); }
        /** extinguishFire */
        public static boolean func_72886_a(Level w, Player player, int x, int y, int z, int side) { return func_175719_a(w, player, new BlockPos(x, y, z), side(side)); }
        public static boolean func_175719_a(Level w, Player player, BlockPos p, Direction side) {
            BlockPos fire = p.relative(side);
            return w.getBlockState(fire).is(net.minecraft.tags.BlockTags.FIRE) && w.removeBlock(fire, false);
        }
        /** canMineBlock */
        public static boolean func_72962_a(Level w, Player player, int x, int y, int z) { return w.mayInteract(player, new BlockPos(x, y, z)); }
        /** canPlaceEntityOnSide / mayPlace */
        public static boolean func_147472_a(Level w, Block block, int x, int y, int z, boolean skipCollision, int side, Entity e, Object stack) {
            BlockPos p = new BlockPos(x, y, z);
            return w.getBlockState(p).canBeReplaced() && block.defaultBlockState().canSurvive(w, p);
        }
        public static boolean func_190527_a(Level w, Block block, BlockPos p, boolean skipCollision, Direction side, Entity e) { return w.getBlockState(p).canBeReplaced() && block.defaultBlockState().canSurvive(w, p); }
        /** setItemData / loadItemData */
        public static Object func_175693_T(Level w) { return WorldCompat.of(w).field_72988_C; }
        /** getStrongestIndirectPower など以外の空の動き */
        public static String func_72981_t(Level w) { return "All: " + entities(w).size(); }
    }

    public static final class LevelStatics {
        /** doesBlockHaveSolidTopSurface */
        public static boolean func_147466_a(Level w, int x, int y, int z) { BlockPos p = new BlockPos(x, y, z); return w.getBlockState(p).isFaceSturdy(w, p, Direction.UP); }
    }

    public static final class OfServerLevel {
        /** mcServer */
        public static Object field_73061_a(ServerLevel w) { return w.getServer(); }
        /** getEntityFromUuid */
        public static Entity func_175733_a(ServerLevel w, UUID id) { return w.getEntity(id); }
        /** addScheduledTask / isCallingFromMinecraftThread */
        public static Object func_152344_a(ServerLevel w, Runnable task) { w.getServer().execute(task); return null; }
        public static boolean func_152345_ab(ServerLevel w) { return w.getServer().isSameThread(); }
        /** spawnParticle (サーバーから送る) */
        public static void func_175739_a(ServerLevel w, EnumParticleTypes type, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int... data) { w.sendParticles(type.particle, x, y, z, count, dx, dy, dz, speed); }
        public static void func_180505_a(ServerLevel w, EnumParticleTypes type, boolean far, double x, double y, double z, int count, double dx, double dy, double dz, double speed, int... data) { w.sendParticles(type.particle, x, y, z, count, dx, dy, dz, speed); }
        public static void func_147487_a(ServerLevel w, String name, double x, double y, double z, int count, double dx, double dy, double dz, double speed) { w.sendParticles(EnumParticleTypes.particleByLegacyName(name), x, y, z, count, dx, dy, dz, speed); }
        /** getSpawnCoordinate */
        public static BlockPos func_180504_m(ServerLevel w) { return w.getSharedSpawnPos(); }
    }

    public static final class OfChunk {
        /** xPosition / zPosition / worldObj */
        public static int field_76635_g(LevelChunk c) { return c.getPos().x; }
        public static int field_76647_h(LevelChunk c) { return c.getPos().z; }
        public static Level field_76637_e(LevelChunk c) { return c.getLevel(); }
        /** chunkTileEntityMap / isChunkLoaded / isModified / inhabitedTime */
        public static Object field_150816_i(LevelChunk c) { return c.getBlockEntities(); }
        public static boolean field_76636_d(LevelChunk c) { return c.getLevel().hasChunk(c.getPos().x, c.getPos().z); }
        public static boolean field_76643_l(LevelChunk c) { return c.isUnsaved(); }
        public static void field_76643_l(LevelChunk c, boolean v) { c.setUnsaved(v); }
        public static long field_111204_q(LevelChunk c) { return c.getInhabitedTime(); }
        /** getBlock / getBlockState */
        public static Block func_150810_a(LevelChunk c, int x, int y, int z) { return Blocks.canonical(func_186032_a(c, x, y, z).getBlock()); }
        public static BlockState func_177435_g(LevelChunk c, BlockPos p) { return c.getBlockState(p); }
        public static BlockState func_186032_a(LevelChunk c, int x, int y, int z) { return c.getBlockState(new BlockPos(c.getPos().getBlockX(x & 15), y, c.getPos().getBlockZ(z & 15))); }
        /** getBlockMetadata */
        public static int func_76628_c(LevelChunk c, int x, int y, int z) { return LegacyBlockIds.meta(func_186032_a(c, x, y, z)); }
        /** getHeightValue */
        public static int func_76611_b(LevelChunk c, int x, int z) { return c.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 1; }
        /** setChunkModified */
        public static void func_76630_e(LevelChunk c) { c.setUnsaved(true); }
        /** getTopFilledSegment */
        public static int func_76625_h(LevelChunk c) { return c.getHighestFilledSectionIndex() * 16 + c.getMinBuildHeight(); }
        /** isAtLocation / isLoaded */
        public static boolean func_76600_a(LevelChunk c, int x, int z) { return c.getPos().x == x && c.getPos().z == z; }
        public static boolean func_177410_o(LevelChunk c) { return field_76636_d(c); }
        /** getLightFor */
        public static int func_177413_a(LevelChunk c, EnumSkyBlock type, BlockPos p) { return c.getLevel().getBrightness(layer(type), p); }
    }

    public static final class OfBiome {
        /** getFloatTemperature / temperature */
        public static float field_76750_F(Biome b) { return b.getBaseTemperature(); }
        public static float func_185353_n(Biome b) { return b.getBaseTemperature(); }
        /** biomeName / getBiomeName */
        public static String field_76791_y(Biome b) { return name(b); }
        public static String func_185359_l(Biome b) { return name(b); }
        /** rainfall */
        public static float field_76751_G(Biome b) { return b.hasPrecipitation() ? 0.5F : 0.0F; }
        /** canRain / getEnableSnow */
        public static boolean func_76738_d(Biome b) { return b.hasPrecipitation(); }
        public static boolean func_76746_c(Biome b) { return b.hasPrecipitation() && b.getBaseTemperature() < 0.15F; }
        /** getBiomeGrassColor / getBiomeFoliageColor / waterColorMultiplier */
        public static int func_150558_b(Biome b, int x, int y, int z) { return b.getGrassColor(x, z); }
        public static int func_150571_c(Biome b, int x, int y, int z) { return b.getFoliageColor(); }
        public static int func_180627_b(Biome b, BlockPos p) { return b.getGrassColor(p.getX(), p.getZ()); }
        public static int func_180625_c(Biome b, BlockPos p) { return b.getFoliageColor(); }
        public static int field_76759_H(Biome b) { return b.getWaterColor(); }

        private static String name(Biome b) {
            MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
            var registry = server != null ? server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME) : LegacyClientMembers.biomes();
            ResourceLocation id = registry.getKey(b);
            return id == null ? "" : id.getPath();
        }
    }

    public static final class OfServer {
        /** worldServers */
        public static Object field_71305_c(MinecraftServer s) { return new WorldCompat[]{WorldCompat.of(level(s, 0)), WorldCompat.of(level(s, -1)), WorldCompat.of(level(s, 1))}; }
        /** worldServerForDimension / getWorld */
        public static Level func_71218_a(MinecraftServer s, int dimension) { return level(s, dimension); }
        /** getEntityWorld */
        public static Level func_130014_f_(MinecraftServer s) { return s.overworld(); }
        /** getConfigurationManager / getPlayerList */
        public static Object func_71203_ab(MinecraftServer s) { return s.getPlayerList(); }
        public static Object func_184103_al(MinecraftServer s) { return s.getPlayerList(); }
        /** getCommandManager */
        public static Object func_71187_D(MinecraftServer s) { return new Commands(s); }
        /** getTickCounter */
        public static int func_71259_af(MinecraftServer s) { return s.getTickCount(); }
        /** addScheduledTask / isCallingFromMinecraftThread */
        public static Object func_152344_a(MinecraftServer s, Runnable task) { s.execute(task); return null; }
        public static boolean func_152345_ab(MinecraftServer s) { return s.isSameThread(); }
        /** getEntityFromUuid */
        public static Entity func_175576_a(MinecraftServer s, UUID id) { for (ServerLevel w : s.getAllLevels()) { Entity e = w.getEntity(id); if (e != null) return e; } return null; }
        /** addChatMessage */
        public static void func_145747_a(MinecraftServer s, Component text) { s.sendSystemMessage(text); }
        /** getFolderName / getWorldName */
        public static String func_71270_I(MinecraftServer s) { return s.getWorldData().getLevelName(); }
        public static String func_71221_J(MinecraftServer s) { return s.getWorldData().getLevelName(); }
        /** getServerOwner */
        public static String func_71214_G(MinecraftServer s) { return s.getSingleplayerProfile() == null ? null : s.getSingleplayerProfile().getName(); }
        /** getDifficulty */
        public static Object func_147135_j(MinecraftServer s) { return s.getWorldData().getDifficulty(); }
        /** serverRunning */
        public static boolean field_71317_u(MinecraftServer s) { return s.isRunning(); }
        /** theProfiler */
        public static Object field_71304_b(MinecraftServer s) { return s.getProfiler(); }
        /** getPlayerProfileCache */
        public static Object func_152358_ax(MinecraftServer s) { return s.getProfileCache(); }
    }

    public static final class ServerStatics {
        /** getServer (1.7.10) */
        public static Object func_71276_C() { return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer(); }
        /** getSystemTimeMillis */
        public static long func_130071_aq() { return System.currentTimeMillis(); }
    }

    /** ICommandManager */
    public record Commands(MinecraftServer server) {
        /** executeCommand */
        public int func_71556_a(Object sender, String command) {
            Entity entity = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(sender);
            this.server.getCommands().performPrefixedCommand(entity == null ? this.server.createCommandSourceStack() : entity.createCommandSourceStack(), command);
            return 1;
        }
    }

    public static final class OfProvider {
        /** worldObj */
        public static Object field_76579_a(WorldCompat.ProviderCompat p) { return WorldCompat.of(p.level()); }
        /** isHellWorld / hasNoSky */
        public static boolean field_76575_d(WorldCompat.ProviderCompat p) { return p.level().dimension() == Level.NETHER; }
        public static boolean func_177495_o(WorldCompat.ProviderCompat p) { return p.level().dimension() == Level.NETHER; }
        public static boolean field_76576_e(WorldCompat.ProviderCompat p) { return !p.level().dimensionType().hasSkyLight(); }
        public static boolean field_191067_f(WorldCompat.ProviderCompat p) { return p.level().dimensionType().hasSkyLight(); }
        public static boolean func_191066_m(WorldCompat.ProviderCompat p) { return p.level().dimensionType().hasSkyLight(); }
        /** isSurfaceWorld / canRespawnHere */
        public static boolean func_76569_d(WorldCompat.ProviderCompat p) { return p.level().dimension() == Level.OVERWORLD; }
        public static boolean func_76567_e(WorldCompat.ProviderCompat p) { return p.level().dimension() == Level.OVERWORLD; }
        /** getDimensionName / getDimensionType */
        public static String func_80007_l(WorldCompat.ProviderCompat p) { return p.field_76574_g == -1 ? "Nether" : p.field_76574_g == 1 ? "The End" : "Overworld"; }
        public static Object func_186058_p(WorldCompat.ProviderCompat p) { return p.level().dimensionType(); }
        /** getDimension (Forge) */
        public static int getDimension(WorldCompat.ProviderCompat p) { return p.field_76574_g; }
        /** getMoonPhase */
        public static int func_76559_b(WorldCompat.ProviderCompat p, long time) { return (int) (time / 24000L % 8L + 8L) % 8; }
        /** calculateCelestialAngle */
        public static float func_76563_a(WorldCompat.ProviderCompat p, long time, float partialTicks) { return p.level().dimensionType().timeOfDay(time); }
        /** getCloudHeight / getAverageGroundLevel */
        public static float func_76571_f(WorldCompat.ProviderCompat p) { return p.field_76574_g == 0 ? 192.0F : p.field_76574_g == 1 ? 8.0F : 128.0F; }
        public static int func_76557_i(WorldCompat.ProviderCompat p) { return p.level().getSeaLevel() + 1; }
        /** lightBrightnessTable */
        public static float[] func_177497_p(WorldCompat.ProviderCompat p) { return field_76573_f(p); }
        public static float[] field_76573_f(WorldCompat.ProviderCompat p) {
            float ambient = p.level().dimensionType().ambientLight();
            float[] table = new float[16];
            for (int i = 0; i < 16; i++) {
                float dark = 1.0F - i / 15.0F;
                table[i] = (1.0F - dark) / (dark * 3.0F + 1.0F) * (1.0F - ambient) + ambient;
            }
            return table;
        }
    }

    public static final class OfVec3 {
        private static Vec3 rotated(Vec3 v, double x, double y, double z) { return new Vec3(x, y, z); }

        /** squareDistanceTo */
        public static double func_72445_d(Vec3 v, double x, double y, double z) { return v.distanceToSqr(x, y, z); }
        /** xCoord / yCoord / zCoord */
        public static double field_72450_a(Vec3 v) { return v.x; }
        public static double field_72448_b(Vec3 v) { return v.y; }
        public static double field_72449_c(Vec3 v) { return v.z; }
    }

    public static final class OfBox {
        /** expand (1.7.10) / grow (1.12.2) */
        public static AABB func_72314_b(AABB b, double x, double y, double z) { return b.inflate(x, y, z); }
        /** addCoord / expand */
        public static AABB func_72321_a(AABB b, double x, double y, double z) { return b.expandTowards(x, y, z); }
        /** contract */
        public static AABB func_72331_e(AABB b, double x, double y, double z) { return b.deflate(x, y, z); }
        /** offset / getOffsetBoundingBox */
        public static AABB func_72317_d(AABB b, double x, double y, double z) { return b.move(x, y, z); }
        public static AABB func_72325_c(AABB b, double x, double y, double z) { return b.move(x, y, z); }
        /** copy */
        public static AABB func_72329_c(AABB b) { return b; }
        /** setMaxY */
        public static AABB func_186666_e(AABB b, double y) { return b.setMaxY(y); }
        /** isVecInYZ / XZ / XY */
        public static boolean func_72333_b(AABB b, Vec3 v) { return v.y >= b.minY && v.y <= b.maxY && v.z >= b.minZ && v.z <= b.maxZ; }
        public static boolean func_72315_c(AABB b, Vec3 v) { return v.x >= b.minX && v.x <= b.maxX && v.z >= b.minZ && v.z <= b.maxZ; }
        public static boolean func_72319_d(AABB b, Vec3 v) { return v.x >= b.minX && v.x <= b.maxX && v.y >= b.minY && v.y <= b.maxY; }
        /** calculateXOffset / Y / Z */
        public static double func_72316_a(AABB b, AABB o, double v) {
            if (o.maxY <= b.minY || o.minY >= b.maxY || o.maxZ <= b.minZ || o.minZ >= b.maxZ) return v;
            return v > 0.0D && o.maxX <= b.minX ? Math.min(v, b.minX - o.maxX) : v < 0.0D && o.minX >= b.maxX ? Math.max(v, b.maxX - o.minX) : v;
        }
        public static double func_72323_b(AABB b, AABB o, double v) {
            if (o.maxX <= b.minX || o.minX >= b.maxX || o.maxZ <= b.minZ || o.minZ >= b.maxZ) return v;
            return v > 0.0D && o.maxY <= b.minY ? Math.min(v, b.minY - o.maxY) : v < 0.0D && o.minY >= b.maxY ? Math.max(v, b.maxY - o.minY) : v;
        }
        public static double func_72322_c(AABB b, AABB o, double v) {
            if (o.maxX <= b.minX || o.minX >= b.maxX || o.maxY <= b.minY || o.minY >= b.maxY) return v;
            return v > 0.0D && o.maxZ <= b.minZ ? Math.min(v, b.minZ - o.maxZ) : v < 0.0D && o.minZ >= b.maxZ ? Math.max(v, b.maxZ - o.minZ) : v;
        }
        /** calculateIntercept: 当たった位置と面 */
        public static Object func_72327_a(AABB b, Vec3 from, Vec3 to) {
            Vec3 hit = b.clip(from, to).orElse(null);
            if (hit == null) return null;
            Direction side = Math.abs(hit.x - b.minX) < 1.0E-6D ? Direction.WEST : Math.abs(hit.x - b.maxX) < 1.0E-6D ? Direction.EAST
                : Math.abs(hit.y - b.minY) < 1.0E-6D ? Direction.DOWN : Math.abs(hit.y - b.maxY) < 1.0E-6D ? Direction.UP
                : Math.abs(hit.z - b.minZ) < 1.0E-6D ? Direction.NORTH : Direction.SOUTH;
            return new MovingObjectPosition(new net.minecraft.world.phys.BlockHitResult(hit, side, BlockPos.ZERO, false));
        }
    }

    public static final class BoxStatics {
        /** getBoundingBox */
        public static AABB func_72330_a(double x1, double y1, double z1, double x2, double y2, double z2) { return new AABB(x1, y1, z1, x2, y2, z2); }
    }

    public static final class MathStatics {
        /** truncateDoubleToInt */
        public static int func_76140_b(double v) { return (int) (v + 1024.0D) - 1024; }
        /** bucketInt */
        public static int func_76137_a(int a, int b) { return Math.floorDiv(a, b); }
        /** sqrt_double */
        public static float func_76133_a(double v) { return (float) Math.sqrt(v); }
        /** average */
        public static double func_76127_a(long[] values) { return java.util.Arrays.stream(values).average().orElse(0.0D); }
        /** stringNullOrLengthZero */
        public static boolean func_76139_a(String text) { return text == null || text.isEmpty(); }
        /** parseDoubleWithDefault */
        public static double func_82712_a(String text, double fallback) { try { return Double.parseDouble(text); } catch (NumberFormatException e) { return fallback; } }
        public static double func_82713_a(String text, double fallback, double min) { return Math.max(min, func_82712_a(text, fallback)); }
        /** pct */
        public static double func_181160_c(double v, double min, double max) { return (v - min) / (max - min); }
        /** multiplyColor */
        public static int func_180188_d(int a, int b) { return net.minecraft.util.FastColor.ARGB32.multiply(a, b); }
        /** wrapDegrees / angle */
        public static float func_76142_g(float v) { return net.minecraft.util.Mth.wrapDegrees(v); }
        /** abs_max */
        public static double func_76132_a(double a, double b) { return Math.max(Math.abs(a), Math.abs(b)); }
    }

    public static final class OfComponent {
        /** getFormattedText / getUnformattedText */
        public static String func_150254_d(Component c) { return c.getString(); }
        public static String func_150260_c(Component c) { return c.getString(); }
    }
}
