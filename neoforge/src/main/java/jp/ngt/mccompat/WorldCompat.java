package jp.ngt.mccompat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** 旧 World */
@SuppressWarnings("unused")
public class WorldCompat {
    public final Level level;
    public final ProviderCompat field_73011_w;
    public final MapStorageCompat field_72988_C;
    public static final class ProviderCompat {
        public final int field_76574_g;
        private final Level level;
        public Level level() {return level;}
        ProviderCompat(Level level) {this.level=level;field_76574_g=level.dimension().equals(Level.NETHER)?-1:level.dimension().equals(Level.END)?1:0;}
    }
    public static final class MapStorageCompat {
        private final net.minecraft.server.level.ServerLevel level;
        MapStorageCompat(net.minecraft.server.level.ServerLevel level) {this.level=level;}
        public jp.ngt.mccompat.world.MapGenStructureData func_75742_a(Class<?> type,String name) {return level.getDataStorage().get(jp.ngt.mccompat.world.MapGenStructureData.factory(name),name);}
        public void func_75745_a(String name,jp.ngt.mccompat.world.MapGenStructureData data) {level.getDataStorage().set(name,data);data.setDirty();}
    }

    public final java.util.List<jp.ngt.rtm.rail.TileEntityLargeRailCore> field_147482_g=new java.util.AbstractList<>() {
        public jp.ngt.rtm.rail.TileEntityLargeRailCore get(int index) {return jp.ngt.rtm.rail.TileEntityLargeRailCore.getLoadedCores(level).get(index);}
        public int size() {return jp.ngt.rtm.rail.TileEntityLargeRailCore.getLoadedCores(level).size();}
    };
    public boolean func_147437_c(int x,int y,int z) {return level.isEmptyBlock(new BlockPos(x,y,z));}
    public void func_147475_p(int x,int y,int z) {level.removeBlockEntity(new BlockPos(x,y,z));}
    public ChunkProviderCompat func_72863_F() {return new ChunkProviderCompat(level);}
    public static final class ChunkProviderCompat {
        private final Level world;
        public ChunkProviderCompat(Level world) {this.world=world;}
        public Level level() {return world;}
        public boolean func_73149_a(int x,int z) {return world.hasChunk(x,z);}
        /** provideChunk, loadChunk */
        public net.minecraft.world.level.chunk.LevelChunk func_73154_d(int x,int z) {return world.getChunk(x,z);}
        public net.minecraft.world.level.chunk.LevelChunk func_186025_d(int x,int z) {return world.getChunk(x,z);}
        public net.minecraft.world.level.chunk.LevelChunk func_73158_c(int x,int z) {return world.getChunk(x,z);}
        public net.minecraft.world.level.chunk.LevelChunk func_186028_c(int x,int z) {return world.getChunk(x,z);}
        /** getLoadedChunk。読み込んでいなければ null */
        public net.minecraft.world.level.chunk.LevelChunk func_186026_b(int x,int z) {return world.getChunkSource().getChunkNow(x,z);}
        public boolean func_191062_e(int x,int z) {return world.hasChunk(x,z);}
        /** makeString, getLoadedChunkCount */
        public String func_73148_d() {return world.gatherChunkSourceStats();}
        public int func_73152_e() {return world.getChunkSource().getLoadedChunksCount();}
        public boolean func_73157_c() {return true;}
    }

    private static final java.util.Map<Level, java.lang.ref.WeakReference<WorldCompat>> CACHE =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    public static WorldCompat of(Level level) {
        if (level == null) {
            return null;
        }
        var known = CACHE.get(level);
        WorldCompat cached = known == null ? null : known.get();
        if (cached != null) {
            cached.field_73008_k = level.getSkyDarken();
            return cached;
        }
        WorldCompat created = new WorldCompat(level);
        CACHE.put(level, new java.lang.ref.WeakReference<>(created));
        return created;
    }

    /** isRemote */
    public final boolean field_72995_K;
    /** skylightSubtracted */
    public int field_73008_k;

    public WorldCompat(Level level) {
        this.level = level;
        this.field_72995_K = level.isClientSide;
        this.field_73008_k = level.getSkyDarken();
        this.field_73011_w=new ProviderCompat(level);
        this.field_72988_C=level instanceof net.minecraft.server.level.ServerLevel server?new MapStorageCompat(server):null;
    }

    public boolean func_72899_e(int x,int y,int z) {return y>=level.getMinBuildHeight() && y<level.getMaxBuildHeight() && level.hasChunk(x>>4,z>>4);}
    public Level getLevel() {
        return this.level;
    }

    /** getCelestialAngleRadians */
    public float func_72929_e(float partialTick) {
        return this.level.getSunAngle(partialTick);
    }

    public float getCelestialAngle(float partialTick) {
        return this.level.getTimeOfDay(partialTick);
    }

    public float getCelestialAngleRadians(float partialTick) {
        return this.level.getSunAngle(partialTick);
    }

    /** getLightFor */
    public int func_175642_b(Object skyBlock, Object pos) {
        return this.getLight(skyBlock, pos);
    }

    /** getSavedLightValue */
    public int func_72972_b(Object skyBlock, int x, int y, int z) {
        return this.getLight(skyBlock, new BlockPos(x, y, z));
    }

    /** double のまま受ける */
    public int func_72972_b(Object skyBlock, double x, double y, double z) {
        return this.getLight(skyBlock, BlockPos.containing(x, y, z));
    }

    public int getSavedLightValue(Object skyBlock, int x, int y, int z) {
        return this.func_72972_b(skyBlock, x, y, z);
    }

    public int getSavedLightValue(Object skyBlock, double x, double y, double z) {
        return this.func_72972_b(skyBlock, x, y, z);
    }

    private int getLight(Object skyBlock, Object pos) {
        net.minecraft.world.level.LightLayer layer = skyBlock instanceof EnumSkyBlock esb
                ? esb.layer : net.minecraft.world.level.LightLayer.BLOCK;
        BlockPos bp = pos instanceof BlockPos b ? b : BlockPos.ZERO;
        return this.level.getBrightness(layer, bp);
    }

    /** getWorldTime */
    public long func_72820_D() {
        return this.level.getDayTime();
    }

    public long getWorldTime() {
        return this.level.getDayTime();
    }

    public long getTotalWorldTime() {
        return this.level.getGameTime();
    }

    /** getTotalWorldTime */
    public long func_82737_E() {
        return this.level.getGameTime();
    }

    /** getEntitiesWithinAABBExcludingEntity */
    public java.util.List<net.minecraft.world.entity.Entity> func_72839_b(Object exclude, Object aabb) {
        net.minecraft.world.phys.AABB box = AxisAlignedBB.unwrap(aabb);
        if (box == null) {
            return java.util.List.of();
        }
        return this.level.getEntities(EntityCompatUtil.unwrapEntity(exclude), box);
    }

    public Object func_73045_a(int id) {
        return wrapEntity(this.level.getEntity(id));
    }

    public Object func_73045_a(Object id) {
        if (id == null) {
            return null;
        }
        try {
            int i = id instanceof Number n ? n.intValue() : Integer.parseInt(id.toString().trim());
            return wrapEntity(this.level.getEntity(i));
        } catch (Exception e) {
            return null;
        }
    }

    public net.minecraft.world.entity.Entity getEntityByID(int id) {
        return this.level.getEntity(id);
    }

    private static Object wrapEntity(net.minecraft.world.entity.Entity e) {
        if (e instanceof net.minecraft.world.entity.player.Player p) {
            return PlayerCompat.of(p);
        }
        return e;
    }

    /** rayTraceBlocks */
    public MovingObjectPosition func_72901_a(Object start, Object end, boolean flag) {
        net.minecraft.world.phys.Vec3 s = toMcVec(start);
        net.minecraft.world.phys.Vec3 e = toMcVec(end);
        if (s == null || e == null) {
            return null;
        }
        net.minecraft.world.level.ClipContext ctx = new net.minecraft.world.level.ClipContext(
                s, e, net.minecraft.world.level.ClipContext.Block.OUTLINE,
                net.minecraft.world.level.ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty());
        return MovingObjectPosition.of(this.level.clip(ctx));
    }

    private static net.minecraft.world.phys.Vec3 toMcVec(Object v) {
        if (v instanceof jp.ngt.ngtlib.math.Vec3 nv) {
            return new net.minecraft.world.phys.Vec3(nv.getX(), nv.getY(), nv.getZ());
        }
        if (v instanceof net.minecraft.world.phys.Vec3 mc) {
            return mc;
        }
        if (v instanceof MovingObjectPosition.Vec3Compat c) {
            return new net.minecraft.world.phys.Vec3(c.field_72450_a, c.field_72448_b, c.field_72449_c);
        }
        return null;
    }

    /** getChunkFromChunkCoords */
    public net.minecraft.world.level.chunk.LevelChunk func_72964_e(int chunkX, int chunkZ) {
        return this.level.getChunk(chunkX, chunkZ);
    }

    /** playerEntities */
    public final java.util.List<PlayerCompat> field_73010_i = new java.util.AbstractList<PlayerCompat>() {
        @Override
        public PlayerCompat get(int i) {
            return PlayerCompat.of(level.players().get(i));
        }

        @Override
        public int size() {
            return level.players().size();
        }
    };

    /** setBlock */
    public boolean func_147465_d(double x, double y, double z, Object block, int meta, int flag) {
        net.minecraft.world.level.block.Block b = asBlock(block);
        if (b == null) {
            return false;
        }
        BlockPos pos = new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        return LegacyBlockNames.place(this.level, pos, jp.ngt.mccompat.init.Blocks.stateFor(b, meta), flag);
    }

    /** setBlockToAir */
    public boolean func_147468_f(double x, double y, double z) {
        BlockPos pos = new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        return this.level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    }

    /** getTileEntity */
    public Object func_147438_o(double x, double y, double z) {
        return wrapBlockEntity(this.level.getBlockEntity(new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z))));
    }

    private static Object wrapBlockEntity(net.minecraft.world.level.block.entity.BlockEntity be) {
        if (be instanceof net.minecraft.world.level.block.entity.CommandBlockEntity cb) {
            return new jp.ngt.mccompat.tileentity.TileEntityCommandBlock(cb);
        }
        return be;
    }

    /** getTileEntity */
    public net.minecraft.world.level.block.entity.BlockEntity func_175625_s(BlockPos pos) {
        return pos != null ? this.level.getBlockEntity(pos) : null;
    }

    /** getBlock */
    public net.minecraft.world.level.block.Block func_147439_a(double x, double y, double z) {
        BlockPos pos = new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        return jp.ngt.mccompat.init.Blocks.canonical(LegacyBlockNames.view(this.level, pos).getBlock());
    }

    /** getBlockMetadata */
    public int func_72805_g(double x, double y, double z) {
        BlockPos pos = new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        return jp.ngt.mccompat.init.Blocks.metaOf(LegacyBlockNames.view(this.level, pos));
    }

    /** markBlockForUpdate */
    public void func_147471_g(double x, double y, double z) {
        BlockPos pos = new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        net.minecraft.world.level.block.state.BlockState st = this.level.getBlockState(pos);
        this.level.sendBlockUpdated(pos, st, st, 3);
    }

    /** getBlockState */
    public BlockStateCompat func_180495_p(BlockPos pos) {
        return pos != null ? new BlockStateCompat(LegacyBlockNames.view(this.level, pos)) : null;
    }

    /** getBlockState */
    public BlockStateCompat func_180495_p(double x, double y, double z) {
        return new BlockStateCompat(LegacyBlockNames.view(this.level, new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z))));
    }

    private static net.minecraft.world.level.block.Block asBlock(Object block) {
        if (block instanceof net.minecraft.world.level.block.Block b) {
            return b;
        }
        return null;
    }

    public boolean isRemote() {
        return this.level.isClientSide;
    }

    /** spawnParticle */
    public void func_175688_a(Object particleType, double x, double y, double z,
                             double vx, double vy, double vz, int... params) {
        if (this.level == null || !this.level.isClientSide) {
            return;
        }
        if (particleType instanceof EnumParticleTypes type) {
            EnumParticleTypes.spawn(this.level, type, false, x, y, z, vx, vy, vz, params);
        } else if (particleType instanceof net.minecraft.core.particles.ParticleOptions options) {
            this.level.addParticle(options, x, y, z, vx, vy, vz);
        }
    }

    /** spawnParticle */
    public void func_72869_a(String name, double x, double y, double z, double vx, double vy, double vz) {
        EnumParticleTypes.Named found = EnumParticleTypes.named(name);
        if (found != null) {
            this.func_175688_a(found.type(), x, y, z, vx, vy, vz, found.data());
        }
    }

    public final java.util.Random rand = new java.util.Random();
}
