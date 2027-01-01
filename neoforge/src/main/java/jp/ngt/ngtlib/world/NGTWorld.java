package jp.ngt.ngtlib.world;

import com.mojang.serialization.Dynamic;
import jp.ngt.ngtlib.block.BlockSet;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.util.NGTUtil;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** NGTObject の中のワールド。書き換えられない */
public class NGTWorld extends Level implements IBlockAccessNGT {
    public final Level world;
    public final NGTObject blockObject;
    /** 明るさを見る場所。y が負ならいつも最大 */
    public final int posX, posY, posZ;
    public boolean tileEntityLoaded;
    private final List<BlockEntity> tiles = new ArrayList<>();
    private final Map<BlockPos, BlockEntity> tileAt = new HashMap<>();
    private final List<Entity> entities = new ArrayList<>();
    private final Map<Integer, Entity> entityById = new HashMap<>();

    public NGTWorld(Object world, NGTObject blockObject) {
        this(world, blockObject, 0, -1, 0);
    }

    public NGTWorld(Object world, NGTObject blockObject, int x, int y, int z) {
        this(BlockUtil.toLevel(world), blockObject, x, y, z);
    }

    private NGTWorld(Level world, NGTObject blockObject, int x, int y, int z) {
        super((WritableLevelData) world.getLevelData(), world.dimension(), world.registryAccess(), world.dimensionTypeRegistration(),
            world.getProfilerSupplier(), world.isClientSide, false, 0L, 0);
        this.world = world;
        this.blockObject = blockObject;
        this.posX = x;
        this.posY = y;
        this.posZ = z;
        this.loadEntities();
    }

    private void loadEntities() {
        ListTag list = this.blockObject.getEntityList().list;
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            try {
                int now = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
                int saved = tag.contains("DataVersion") ? tag.getInt("DataVersion") : 100;
                CompoundTag fixed = saved >= now ? tag : (CompoundTag) DataFixers.getDataFixer()
                    .update(References.ENTITY, new Dynamic<>(NbtOps.INSTANCE, tag), saved, now).getValue();
                Entity entity = EntityType.loadEntityRecursive(fixed, this, loaded -> loaded);
                if (entity != null) entity.getSelfAndPassengers().forEach(this::place);
            } catch (RuntimeException failure) {
                NGTLog.debug("[NGTWorld] entity skipped: " + failure);
            }
        }
    }

    private void place(Entity entity) {
        entity.moveTo(entity.getX() - this.blockObject.origX, entity.getY() - this.blockObject.origY,
            entity.getZ() - this.blockObject.origZ, entity.getYRot(), entity.getXRot());
        entity.setId(this.entities.size() + 1);
        this.addFreshEntity(entity);
    }

    public static jp.ngt.mccompat.nbt.NBTTagList writeEntitiesToNBT(List<Entity> list) {
        ListTag tags = new ListTag();
        for (Entity entity : list) {
            CompoundTag tag = new CompoundTag();
            try {
                if (!entity.save(tag)) continue;
                tag.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
                tags.add(tag);
            } catch (RuntimeException failure) {
                NGTLog.debug("[NGTWorld] entity not written: " + failure);
            }
        }
        return new jp.ngt.mccompat.nbt.NBTTagList(tags);
    }

    public List<BlockEntity> getTileEntityList() {
        return this.tiles;
    }

    public void setTileEntityList(List<BlockEntity> list) {
        this.tiles.addAll(list);
    }

    public List<Entity> getEntityList() {
        return this.entities;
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
        BlockEntity known = this.tileAt.get(pos);
        if (known != null) return known;
        BlockPos at = pos.immutable();
        BlockEntity made = NGTBlockAccess.tile(this, this.getBlockSet(pos.getX(), pos.getY(), pos.getZ()), at);
        if (made != null) this.tileAt.put(at, made);
        return made;
    }

    /** 本家 getSkyBlockTypeBrightness */
    @Override
    public int getBrightness(LightLayer layer, BlockPos pos) {
        if (this.posY < 0) return 15;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        int light;
        if (this.blockObject.isValidPos(x, y, z) && this.getBlockState(pos).canOcclude()) {
            light = this.getBlockState(pos).getLightEmission();
        } else {
            light = Math.max(this.special(layer, x, y + 1, z), Math.max(
                Math.max(this.special(layer, x + 1, y, z), this.special(layer, x - 1, y, z)),
                Math.max(this.special(layer, x, y, z + 1), this.special(layer, x, y, z - 1))));
        }
        return layer == LightLayer.SKY ? light : Math.max(light, NGTUtil.getLightValue(this.world, this.posX, this.posY, this.posZ));
    }

    private int special(LightLayer layer, int x, int y, int z) {
        return layer == LightLayer.BLOCK ? this.getBlockSet(x, y, z).state.getLightEmission() : this.canSeeSky(new BlockPos(x, y, z)) ? 15 : 0;
    }

    @Override
    public int getRawBrightness(BlockPos pos, int amount) {
        return Math.max(this.getBrightness(LightLayer.SKY, pos) - amount, this.getBrightness(LightLayer.BLOCK, pos));
    }

    @Override
    public boolean canSeeSky(BlockPos pos) {
        for (int y = pos.getY() + 1; y < this.blockObject.ySize; y++) {
            if (!this.getBlockSet(pos.getX(), y, pos.getZ()).state.isAir()) return false;
        }
        return true;
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        this.entities.add(entity);
        this.entityById.put(entity.getId(), entity);
        return true;
    }

    @Override public Entity getEntity(int id) { return this.entityById.get(id); }
    @Override public boolean setBlock(BlockPos pos, BlockState state, int flags, int depth) { return false; }
    @Override public void setBlockEntity(BlockEntity tile) { }
    @Override public void removeBlockEntity(BlockPos pos) { }
    @Override public void blockEntityChanged(BlockPos pos) { }
    @Override public boolean isLoaded(BlockPos pos) { return true; }
    @Override public boolean hasChunk(int x, int z) { return true; }
    @Override public int getHeight() { return Math.max(64, this.blockObject.ySize); }
    @Override public int getMinBuildHeight() { return 0; }
    @Override public float getShade(Direction direction, boolean shade) { return NGTBlockAccess.shade(direction, shade); }
    @Override public int getBlockTint(BlockPos pos, ColorResolver resolver) { return NGTBlockAccess.oceanTint(this.world, pos, resolver); }
    public boolean isSideSolid(int x, int y, int z, Object side, boolean fallback) {
        return this.blockObject.isValidPos(x, y, z) ? NGTBlockAccess.solid(this, x, y, z, side) : fallback;
    }

    @Override public void sendBlockUpdated(BlockPos pos, BlockState before, BlockState after, int flags) { }
    @Override public void playSeededSound(Player player, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) { }
    @Override public void playSeededSound(Player player, Entity entity, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed) { }
    @Override public void levelEvent(Player player, int type, BlockPos pos, int data) { }
    @Override public void gameEvent(Holder<GameEvent> event, Vec3 pos, GameEvent.Context context) { }
    @Override public void destroyBlockProgress(int breaker, BlockPos pos, int progress) { }
    @Override public String gatherChunkSourceStats() { return "NGT"; }
    @Override public TickRateManager tickRateManager() { return this.world.tickRateManager(); }
    @Override public MapItemSavedData getMapData(MapId id) { return this.world.getMapData(id); }
    @Override public void setMapData(MapId id, MapItemSavedData data) { }
    @Override public MapId getFreeMapId() { return new MapId(0); }
    @Override public Scoreboard getScoreboard() { return this.world.getScoreboard(); }
    @Override public RecipeManager getRecipeManager() { return this.world.getRecipeManager(); }
    @Override public PotionBrewing potionBrewing() { return this.world.potionBrewing(); }
    @Override public LevelTickAccess<Block> getBlockTicks() { return BlackholeTickAccess.emptyLevelList(); }
    @Override public LevelTickAccess<Fluid> getFluidTicks() { return BlackholeTickAccess.emptyLevelList(); }
    @Override public ChunkSource getChunkSource() { return this.world.getChunkSource(); }
    @Override public Holder<Biome> getUncachedNoiseBiome(int x, int y, int z) { return this.world.getUncachedNoiseBiome(x, y, z); }
    @Override public Holder<Biome> getBiome(BlockPos pos) { return NGTBlockAccess.ocean(this.world); }
    @Override public FeatureFlagSet enabledFeatures() { return this.world.enabledFeatures(); }
    @Override public List<? extends Player> players() { return List.of(); }
    /** NeoForge だけにある */
    public void setDayTimeFraction(float value) { }
    public float getDayTimeFraction() { return 0.0F; }
    public float getDayTimePerTick() { return -1.0F; }
    public void setDayTimePerTick(float value) { }

    /** 範囲で探しても何も無い (本家) */
    @Override
    protected LevelEntityGetter<Entity> getEntities() {
        return new LevelEntityGetter<>() {
            @Override public Entity get(int id) { return NGTWorld.this.getEntity(id); }
            @Override public Entity get(UUID id) { return NGTWorld.this.entities.stream().filter(entity -> entity.getUUID().equals(id)).findFirst().orElse(null); }
            @Override public Iterable<Entity> getAll() { return NGTWorld.this.entities; }
            @Override public <U extends Entity> void get(EntityTypeTest<Entity, U> test, AbortableIterationConsumer<U> consumer) { }
            @Override public void get(AABB box, Consumer<Entity> consumer) { }
            @Override public <U extends Entity> void get(EntityTypeTest<Entity, U> test, AABB box, AbortableIterationConsumer<U> consumer) { }
        };
    }

    /** 1.12.2 */
    public boolean isSideSolid(BlockPos pos, Object side, boolean fallback) {
        return this.isSideSolid(pos.getX(), pos.getY(), pos.getZ(), side, fallback);
    }

    public Biome getBiomeForCoordsBody(BlockPos pos) {
        return this.getBiome(pos).value();
    }
}
