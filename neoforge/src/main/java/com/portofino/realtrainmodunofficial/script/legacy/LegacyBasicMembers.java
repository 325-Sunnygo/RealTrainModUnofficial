package com.portofino.realtrainmodunofficial.script.legacy;

import com.portofino.realtrainmodunofficial.mixin.PathRegionAccessor;
import com.portofino.realtrainmodunofficial.script.ScoreCompat;
import jp.ngt.mccompat.WorldCompat;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.IdMapper;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/** よく使う物の残り。ほかの担当に当てはまらない物 */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyBasicMembers {
    private LegacyBasicMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Entity.class, OfEntity.class, null);
        registry.add(net.minecraft.world.entity.animal.horse.AbstractHorse.class, OfChest.class, null);
        registry.add(Zombie.class, OfZombie.class, null);
        registry.add(HangingEntity.class, OfHanging.class, null);
        registry.add(JumpControl.class, OfJump.class, null);
        registry.add(LookControl.class, OfLook.class, null);
        registry.add(MoveControl.class, OfMove.class, null);
        registry.add(PathNavigation.class, OfNavigation.class, null);
        registry.add(FallingBlockEntity.class, OfFalling.class, null);
        registry.add(AbstractMinecart.class, OfMinecart.class, MinecartStatics.class);
        registry.add(Hopper.class, OfHopper.class, null);
        registry.add(Player.class, OfPlayer.class, null);
        registry.add(AreaEffectCloud.class, OfCloud.class, null);
        registry.add(OwnableEntity.class, OfOwnable.class, null);
        registry.add(RangedAttackMob.class, OfRanged.class, null);
        registry.add(Merchant.class, OfMerchant.class, null);
        registry.add(PathNavigationRegion.class, OfAccess.class, null);
        registry.add(LevelReader.class, OfAccess.class, null);
        registry.add(BlockGetter.class, OfAccess.class, null);
        registry.add(Level.class, OfLevel.class, null);
        registry.add(CommandSource.class, OfSender.class, null);
        registry.add(MinecraftServer.class, OfServer.class, null);
        registry.add(CreativeModeTab.class, OfTab.class, null);
        registry.add(Item.class, OfItem.class, ItemStatics.class);
        registry.add(EnchantedBookItem.class, OfBook.class, null);
        registry.add(Recipe.class, OfRecipe.class, null);
        registry.add(ShapedRecipe.class, OfShaped.class, null);
        registry.add(Block.class, OfBlock.class, BlockStatics.class);
        registry.add(DoublePlantBlock.class, OfDoublePlant.class, null);
        registry.add(BannerBlock.class, null, BannerStatics.class);
        registry.add(net.minecraft.world.level.block.AbstractBannerBlock.class, null, BannerStatics.class);
        registry.add(TripWireHookBlock.class, OfHook.class, null);
        registry.add(BannerPattern.class, OfPattern.class, null);
        registry.add(BlockEventData.class, OfEvent.class, null);
        registry.add(LevelChunk.class, OfChunk.class, null);
        registry.add(LevelChunkSection.class, OfSection.class, null);
        registry.add(PalettedContainer.class, OfStates.class, null);
        registry.add(LevelStorageSource.class, OfSave.class, null);
        registry.add(LevelData.class, OfInfo.class, null);
        registry.add(MapDecoration.class, OfDecoration.class, null);
        registry.add(NaturalSpawner.class, OfSpawner.class, null);
        registry.add(IdMapper.class, OfIds.class, null);
        registry.add(Registry.class, OfRegistry.class, null);
        registry.add(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap.class, OfBiMap.class, null);
        registry.add(net.minecraft.locale.Language.class, OfLanguage.class, null);
        registry.add(NbtAccounter.class, OfAccounter.class, null);
        registry.add(Tag.class, OfTag.class, null);
        registry.add(ConnectionProtocol.class, OfProtocol.class, null);
        registry.add(EntityDataAccessor.class, OfAccessor.class, null);
        registry.add(EntityDataSerializer.class, OfSerializer.class, null);
        registry.add(net.minecraft.network.syncher.SynchedEntityData.class, OfWatcher.class, null);
        registry.add(net.minecraft.network.chat.ChatType.class, OfChatType.class, null);
        registry.add(ProgressListener.class, OfProgress.class, ProgressStatics.class);
        registry.add(net.minecraft.network.protocol.handshake.ClientIntentionPacket.class, OfHandshake.class, null);
        registry.add(net.minecraft.server.players.GameProfileCache.class, OfProfiles.class, null);
        registry.add(net.minecraft.util.HttpUtil.class, null, HttpStatics.class);
        registry.add(net.minecraft.CrashReport.class, OfCrash.class, null);
        registry.add(PotionBrewing.class, null, BrewingStatics.class);
        registry.add(Potions.class, null, PotionStatics.class);
        registry.add(DirectionProperty.class, null, DirectionStatics.class);
        registry.add(EnumProperty.class, null, EnumStatics.class);
        registry.add(ScoreCompat.class, OfScore.class, null);
        registry.add(WorldCompat.ChunkProviderCompat.class, OfChunks.class, null);
    }

    private static MinecraftServer server() {
        return net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
    }

    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    public static final class OfEntity {
        /** setDead */
        public static void func_70106_y(Entity e) {
            switch (e) {
                case jp.ngt.rtm.entity.train.EntityTrainBase train -> train.setDead();
                case jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle -> vehicle.setDead();
                default -> e.discard();
            }
        }
        public static void func_70057_ab(Entity e) { e.animateHurt(0.0F); }
        public static void func_145781_i(Entity e, int id) { }
    }

    public static final class OfChest {
        /** setChested */
        public static void func_110207_m(net.minecraft.world.entity.animal.horse.AbstractHorse e, boolean chest) { if (e instanceof net.minecraft.world.entity.animal.horse.AbstractChestedHorse horse) horse.setChest(chest); }
    }

    public static final class OfZombie {
        public static boolean func_82230_o(Zombie z) { return z instanceof ZombieVillager villager && villager.isConverting(); }
    }

    public static final class OfHanging {
        /** onBroken */
        public static void func_110128_b(HangingEntity e, Entity by) { e.dropItem(by); }
    }

    public static final class OfJump {
        public static void func_75661_b(JumpControl c) { c.tick(); }
    }

    public static final class OfLook {
        public static void func_75649_a(LookControl c) { c.tick(); }
    }

    public static final class OfMove {
        public static void func_188487_a(MoveControl c, MoveControl other) { c.setWantedPosition(other.getWantedX(), other.getWantedY(), other.getWantedZ(), other.getSpeedModifier()); }
        public static double func_179917_d(MoveControl c) { return c.getWantedX(); }
        public static double func_179919_e(MoveControl c) { return c.getWantedY(); }
        public static double func_179918_f(MoveControl c) { return c.getWantedZ(); }
    }

    public static final class OfNavigation {
        public static void func_75490_c(PathNavigation n, boolean enter) { if (n instanceof GroundPathNavigation ground) ground.setCanPassDoors(enter); }
        public static void func_75495_e(PathNavigation n, boolean swim) { n.setCanFloat(swim); }
    }

    public static final class OfFalling {
        public static Block func_145805_f(FallingBlockEntity e) { return e.getBlockState().getBlock(); }
        public static BlockState func_175131_l(FallingBlockEntity e) { return e.getBlockState(); }
    }

    public static final class OfMinecart {
        /** killMinecart */
        public static void func_94095_a(AbstractMinecart e, DamageSource source) { e.kill(); if (e.getPickResult() != null) e.spawnAtLocation(e.getPickResult()); }
    }

    public static final class MinecartStatics {
        public static Object func_184263_a(Level w, double x, double y, double z, AbstractMinecart.Type type) {
            return w instanceof ServerLevel level ? AbstractMinecart.createMinecart(level, x, y, z, type, ItemStack.EMPTY, null) : null;
        }
    }

    public static final class OfHopper {
        public static Level func_145831_w(Hopper h) { return h instanceof BlockEntity tile ? tile.getLevel() : h instanceof Entity entity ? entity.level() : null; }
    }

    public static final class OfPlayer {
        /** addMovementStat */
        public static void func_71000_j(Player p, double x, double y, double z) { p.awardStat(net.minecraft.stats.Stats.WALK_ONE_CM, (int) Math.round(Math.sqrt(x * x + z * z) * 100.0D)); }
    }

    public static final class OfCloud {
        /** setColor */
        public static void func_184482_a(AreaEffectCloud e, int color) {
            CompoundTag tag = e.saveWithoutId(new CompoundTag());
            CompoundTag contents = tag.getCompound("potion_contents");
            contents.putInt("custom_color", color);
            tag.put("potion_contents", contents);
            e.load(tag);
        }
    }

    public static final class OfOwnable {
        public static UUID func_184753_b(OwnableEntity e) { return e.getOwnerUUID(); }
    }

    public static final class OfRanged {
        public static void func_184724_a(RangedAttackMob e, boolean swinging) { if (e instanceof Mob mob) mob.setAggressive(swinging); }
    }

    public static final class OfMerchant {
        public static Component func_145748_c_(Merchant m) { return m instanceof Entity e ? e.getDisplayName() : Component.translatable("entity.minecraft.villager"); }
    }

    /** IBlockAccess, ChunkCache */
    public static final class OfAccess {
        private static BlockGetter world(BlockGetter w) { return w instanceof PathNavigationRegion region ? ((PathRegionAccessor) region).rtmu$level() : w; }
        public static Block func_147439_a(BlockGetter w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).getBlock(); }
        public static BlockEntity func_147438_o(BlockGetter w, int x, int y, int z) { return w.getBlockEntity(at(x, y, z)); }
        public static BlockEntity func_190300_a(BlockGetter w, BlockPos p, Object type) { return w.getBlockEntity(p); }
        public static int func_72805_g(BlockGetter w, int x, int y, int z) { return jp.ngt.mccompat.init.Blocks.metaOf(w.getBlockState(at(x, y, z))); }
        public static boolean func_147437_c(BlockGetter w, int x, int y, int z) { return w.getBlockState(at(x, y, z)).isAir(); }
        public static boolean func_175623_d(BlockGetter w, BlockPos p) { return w.getBlockState(p).isAir(); }
        public static int func_72802_i(BlockGetter w, int x, int y, int z, int minimum) { return func_175626_b(w, at(x, y, z), minimum); }
        public static int func_175626_b(BlockGetter w, BlockPos p, int minimum) { return light(w, LightLayer.SKY, p) << 20 | Math.max(light(w, LightLayer.BLOCK, p), minimum) << 4; }
        public static int func_175628_b(BlockGetter w, Object type, BlockPos p) { return light(w, LegacyWorldMembers.layer((jp.ngt.mccompat.EnumSkyBlock) type), p); }
        public static int func_72810_a(BlockGetter w, Object type, int x, int y, int z) { return func_175628_b(w, type, at(x, y, z)); }
        public static int func_72812_b(BlockGetter w, Object type, int x, int y, int z) { return func_175628_b(w, type, at(x, y, z)); }
        private static int light(BlockGetter w, LightLayer layer, BlockPos p) { return world(w) instanceof BlockAndTintGetter lit ? lit.getBrightness(layer, p) : layer == LightLayer.SKY ? 15 : 0; }
        public static Object func_72807_a(BlockGetter w, int x, int z) { return func_180494_b(w, at(x, 64, z)); }
        public static Object func_180494_b(BlockGetter w, BlockPos p) { return world(w) instanceof LevelReader level ? level.getBiome(p).value() : LegacyWorldMembers.OfBiome.registry().get(Biomes.PLAINS); }
        public static int func_72800_K(BlockGetter w) { return w.getMaxBuildHeight(); }
        public static boolean func_72806_N(BlockGetter w) { return false; }
        public static int func_72879_k(BlockGetter w, int x, int y, int z, int side) { return func_175627_a(w, at(x, y, z), Direction.from3DDataValue(side)); }
        public static int func_175627_a(BlockGetter w, BlockPos p, Direction side) { return w.getBlockState(p).getDirectSignal(w, p, side); }
        public static Object func_175624_G(BlockGetter w) { return jp.ngt.mccompat.world.WorldType.current(); }
    }

    public static final class OfLevel {
        public static Object field_147482_g(Level w) { return WorldCompat.of(w).field_147482_g; }
        public static Object field_72988_C(Level w) { return WorldCompat.of(w).field_72988_C; }
        public static void func_72835_b(Level w) { }
        public static long func_72905_C(Level w) { return w instanceof ServerLevel level ? level.getSeed() : 0L; }
        public static void func_72854_c(Level w) { if (w instanceof ServerLevel level) level.updateSleepingPlayerList(); }
        public static boolean func_72806_N(Level w) { return false; }
    }

    /** ICommandSender */
    public static final class OfSender {
        private static net.minecraft.world.level.BaseCommandBlock block(CommandSource s) { return s instanceof net.minecraft.world.level.BaseCommandBlock block ? block : null; }
        public static String func_70005_c_(CommandSource s) { return s instanceof Entity e ? e.getName().getString() : block(s) != null ? block(s).getName().getString() : s instanceof MinecraftServer ? "Server" : "Rcon"; }
        public static Component func_145748_c_(CommandSource s) { return s instanceof Entity e ? e.getDisplayName() : Component.literal(func_70005_c_(s)); }
        public static void func_145747_a(CommandSource s, Component text) { s.sendSystemMessage(text); }
        public static boolean func_70003_b(CommandSource s, int level, String command) { return s instanceof Entity e ? e.hasPermissions(level) : block(s) == null || level <= 2; }
        public static BlockPos func_82114_b(CommandSource s) { return BlockPos.containing(func_174791_d(s)); }
        public static BlockPos func_180425_c(CommandSource s) { return func_82114_b(s); }
        public static Vec3 func_174791_d(CommandSource s) { return s instanceof Entity e ? e.position() : block(s) != null ? block(s).getPosition() : Vec3.ZERO; }
        public static Object func_130014_f_(CommandSource s) { return s instanceof Entity e ? e.level() : block(s) != null ? block(s).getLevel() : server().overworld(); }
        public static Entity func_174793_f(CommandSource s) { return s instanceof Entity e ? e : null; }
        public static boolean func_174792_t_(CommandSource s) { return s.acceptsSuccess(); }
        public static MinecraftServer func_184102_h(CommandSource s) { return server(); }
    }

    public static final class OfServer {
        public static void func_71260_j(MinecraftServer s) { s.halt(false); }
        public static void func_71217_p(MinecraftServer s) { }
        public static boolean func_70002_Q(MinecraftServer s) { return false; }
        public static boolean func_71197_b(MinecraftServer s) { return true; }
        public static void func_71228_a(MinecraftServer s, Object report) { }
        public static boolean func_181035_ah(MinecraftServer s) { return s.isEpollEnabled(); }
    }

    public static final class OfTab {
        private static final List<String> ORDER = List.of("building_blocks", "functional_blocks", "redstone_blocks", "tools_and_utilities", "ingredients", "search", "food_and_drinks", "tools_and_utilities", "combat", "food_and_drinks", "ingredients", "inventory");
        /** getTabIndex */
        public static int func_78021_a(CreativeModeTab t) {
            ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(t);
            int index = id == null ? -1 : ORDER.indexOf(id.getPath());
            return index >= 0 ? index : net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getId(t);
        }
    }

    public static final class OfItem {
        /** ItemArmor.setColor */
        public static void func_82813_b(Item i, ItemStack stack, int color) { stack.set(DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(color, true)); }
    }

    /** ItemDye */
    public static final class ItemStatics {
        private static final int[] COLORS = {1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320};
        public static int[] field_150922_c() { return COLORS; }
        public static boolean func_150919_a(ItemStack stack, Level w, int x, int y, int z) { return BoneMealItem.growCrop(stack, w, at(x, y, z)); }
        public static boolean func_179234_a(ItemStack stack, Level w, BlockPos p) { return BoneMealItem.growCrop(stack, w, p); }
        public static void func_150918_a(Level w, int x, int y, int z, int amount) { BoneMealItem.addGrowthParticles(w, at(x, y, z), amount == 0 ? 15 : amount); }
        public static void func_180617_a(Level w, BlockPos p, int amount) { BoneMealItem.addGrowthParticles(w, p, amount == 0 ? 15 : amount); }
    }

    public static final class OfBook {
        /** getEnchantments: id と lvl の並び */
        public static ListTag func_92110_g(EnchantedBookItem i, ItemStack stack) {
            ListTag result = new ListTag();
            stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).entrySet().forEach(each -> {
                CompoundTag tag = new CompoundTag();
                tag.putShort("id", (short) LegacyMobMembers.EnchantmentStatics.func_185258_b(each.getKey().value()));
                tag.putShort("lvl", (short) each.getIntValue());
                result.add(tag);
            });
            return result;
        }
        public static void func_92115_a(EnchantedBookItem i, ItemStack stack, EnchantmentInstance data) { stack.enchant(data.enchantment, data.level); }
        public static ItemStack func_92111_a(EnchantedBookItem i, EnchantmentInstance data) { return EnchantedBookItem.createForEnchantment(data); }
    }

    public static final class OfRecipe {
        public static ItemStack func_77571_b(Recipe<?> r) { return r.getResultItem(LegacyMobMembers.registries()); }
    }

    public static final class OfShaped {
        public static int func_192403_f(ShapedRecipe r) { return r.getWidth(); }
        public static int func_192404_g(ShapedRecipe r) { return r.getHeight(); }
    }

    public static final class OfBlock {
        public static ItemStack func_185473_a(Block b, Level w, BlockPos p, BlockState state) { return b.getCloneItemStack(w, p, state); }
        public static Object func_149915_a(Block b, Level w, int meta) { return b instanceof net.minecraft.world.level.block.EntityBlock owner ? owner.newBlockEntity(BlockPos.ZERO, b.defaultBlockState()) : null; }
        public static void func_176502_a_(Block b, Level w, BlockPos p, BlockState state, BlockState replaced) { }
    }

    public static final class BlockStatics {
        /** 葉と原木の種類の名前 */
        public static String[] field_150133_O() { return new String[]{"acacia", "big_oak"}; }
        public static String[] field_150131_O() { return new String[]{"oak", "spruce", "birch", "jungle"}; }
        public static String[] field_150096_a() { return new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"}; }
    }

    /** 骨粉で増える */
    public static final class OfDoublePlant {
        private static boolean flower(DoublePlantBlock b) { return b instanceof net.minecraft.world.level.block.TallFlowerBlock; }
        public static boolean func_149851_a(DoublePlantBlock b, Level w, int x, int y, int z, boolean client) { return flower(b); }
        public static boolean func_149852_a(DoublePlantBlock b, Level w, Object random, int x, int y, int z) { return true; }
        public static void func_149853_b(DoublePlantBlock b, Level w, Object random, int x, int y, int z) { Block.popResource(w, at(x, y, z), new ItemStack(b)); }
        public static boolean func_176473_a(DoublePlantBlock b, Level w, BlockPos p, BlockState state, boolean client) { return flower(b); }
        public static boolean func_180670_a(DoublePlantBlock b, Level w, Object random, BlockPos p, BlockState state) { return true; }
        public static void func_176474_b(DoublePlantBlock b, Level w, Object random, BlockPos p, BlockState state) { Block.popResource(w, p, new ItemStack(b)); }
    }

    public static final class BannerStatics {
        public static Object field_176448_b() { return BannerBlock.ROTATION; }
    }

    public static final class OfHook {
        public static void func_176260_a(TripWireHookBlock b, Level w, BlockPos p, BlockState hook, boolean removed, boolean force, int index, BlockState wire) { TripWireHookBlock.calculateState(w, p, hook, removed, force, index, wire); }
    }

    public static final class OfPattern {
        public static String func_190997_a(BannerPattern p) { return p.assetId().getPath(); }
    }

    public static final class OfEvent {
        public static Block func_151337_f(BlockEventData e) { return e.block(); }
    }

    public static final class OfChunk {
        public static int func_76614_a(LevelChunk c, Object type, int x, int y, int z) { return OfAccess.func_175628_b(c.getLevel(), type, c.getPos().getBlockAt(x & 15, y, z & 15)); }
        public static int func_177433_f(LevelChunk c, BlockPos p) { return c.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, p.getX() & 15, p.getZ() & 15) + 1; }
        public static void func_186033_a(LevelChunk c, FriendlyByteBuf buffer, int sections, boolean full) { c.replaceWithPacketData(buffer, new CompoundTag(), output -> { }); }
    }

    public static final class OfSection {
        public static boolean func_76663_a(LevelChunkSection s) { return s.hasOnlyAir(); }
    }

    public static final class OfStates {
        public static void func_186013_a(PalettedContainer<BlockState> c, int x, int y, int z, BlockState state) { c.set(x, y, z, state); }
    }

    public static final class OfSave {
        public static String func_154333_a(LevelStorageSource s) { return "Anvil"; }
    }

    public static final class OfInfo {
        public static void func_76091_d(LevelData d, boolean initialized) { if (d instanceof ServerLevelData level) level.setInitialized(initialized); }
        public static void func_85118_a(LevelData d, net.minecraft.CrashReportCategory category) { category.setDetail("Level time", d.getGameTime()); }
    }

    public static final class OfDecoration {
        public static Object func_191179_b(MapDecoration d) { return d.type().value(); }
        public static byte func_176112_b(MapDecoration d) { return d.x(); }
        public static byte func_176113_c(MapDecoration d) { return d.y(); }
    }

    public static final class OfSpawner {
        /** 今は世界が自分で湧かせる */
        public static int func_77192_a(NaturalSpawner s, Level w, boolean hostile, boolean peaceful, boolean animals) { return 0; }
    }

    public static final class OfIds {
        public static int func_148747_b(IdMapper<Object> m, Object value) { return m.getId(value); }
    }

    public static final class OfRegistry {
        public static Object func_148754_a(Registry<?> r, int id) { return r.byId(id); }
        public static boolean func_148753_b(Registry<?> r, int id) { return r.byId(id) != null; }
        public static String func_148750_c(Registry<Object> r, Object value) { ResourceLocation id = r.getKey(value); return id == null ? null : id.toString(); }
        public static boolean func_148741_d(Registry<?> r, Object key) { ResourceLocation id = key instanceof ResourceLocation known ? known : ResourceLocation.tryParse(String.valueOf(key)); return id != null && r.containsKey(id); }
    }

    public static final class OfBiMap {
        public static int func_186815_a(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap<Object> m, Object value) { return m.getId(value); }
        public static Object func_186813_a(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap<?> m, int id) { return m.byId(id); }
    }

    public static final class OfLanguage {
        public static long func_150510_c(net.minecraft.locale.Language l) { return 0L; }
    }

    public static final class OfAccounter {
        public static void func_152450_a(NbtAccounter a, long bits) { a.accountBytes(bits / 8L); }
    }

    public static final class OfTag {
        public static boolean func_82582_d(Tag t) { return t instanceof CompoundTag compound ? compound.isEmpty() : t instanceof CollectionTag<?> list && list.isEmpty(); }
    }

    public static final class OfProtocol {
        public static int func_150759_c(ConnectionProtocol p) {
            return switch (p) {
                case HANDSHAKING -> -1;
                case STATUS -> 1;
                case LOGIN -> 2;
                default -> 0;
            };
        }
    }

    public static final class OfAccessor {
        public static int func_187155_a(EntityDataAccessor<?> a) { return a.id(); }
    }

    public static final class OfSerializer {
        public static Object func_187159_a(EntityDataSerializer<?> s, FriendlyByteBuf buffer) {
            return s.codec().decode(buffer instanceof RegistryFriendlyByteBuf known ? known : new RegistryFriendlyByteBuf(buffer, LegacyMobMembers.registries()));
        }
    }

    public static final class OfWatcher {
        public static boolean func_187228_d(net.minecraft.network.syncher.SynchedEntityData d) { return false; }
    }

    public static final class OfChatType {
        public static byte func_192583_a(net.minecraft.network.chat.ChatType t) { return (byte) (t == LegacyOddMembers.ChatTypeStatics.func_192582_a(2) ? 2 : t == LegacyOddMembers.ChatTypeStatics.func_192582_a(1) ? 1 : 0); }
    }

    public static final class ProgressStatics {
        /** 探している時の字 */
        public static String[] field_146510_b_() { return new String[]{"oooooo", "Oooooo", "oOoooo", "ooOooo", "oooOoo", "ooooOo", "oooooO"}; }
    }

    public static final class OfHandshake {
        public static Object func_149594_c(net.minecraft.network.protocol.handshake.ClientIntentionPacket p) { return p.intention(); }
        public static int func_149595_d(net.minecraft.network.protocol.handshake.ClientIntentionPacket p) { return p.protocolVersion(); }
    }

    public static final class OfProgress {
        public static void func_73720_a(ProgressListener l, String text) { l.progressStartNoAbort(Component.translatable(text)); }
        public static void func_73721_b(ProgressListener l, String text) { l.progressStart(Component.translatable(text)); }
        public static void func_73719_c(ProgressListener l, String text) { l.progressStage(Component.translatable(text)); }
        public static void func_73718_a(ProgressListener l, int percent) { l.progressStagePercentage(percent); }
        public static void func_146586_a(ProgressListener l) { l.stop(); }
    }

    public static final class OfProfiles {
        public static void func_152657_b(net.minecraft.server.players.GameProfileCache c) { c.load(); }
    }

    public static final class HttpStatics {
        public static String func_152755_a(java.net.URL url) throws java.io.IOException {
            try (java.io.InputStream in = url.openStream()) {
                return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            }
        }
    }

    public static final class OfCrash {
        public static String func_71502_e(net.minecraft.CrashReport r) { return r.getFriendlyReport(net.minecraft.ReportType.CRASH); }
    }

    /** PotionHelper */
    public static final class BrewingStatics {
        public static boolean func_185205_a(ItemStack stack) { return server().potionBrewing().isIngredient(stack); }
        public static boolean func_185208_a(ItemStack potion, ItemStack reagent) { return server().potionBrewing().hasMix(potion, reagent); }
        public static ItemStack func_185212_d(ItemStack reagent, ItemStack potion) { return server().potionBrewing().mix(reagent, potion); }
    }

    public static final class PotionStatics {
        private static final Potion EMPTY = new Potion("empty");
        public static Object field_185229_a() { return EMPTY; }
    }

    public static final class DirectionStatics {
        public static Object func_177714_a(String name) { return DirectionProperty.create(name); }
    }

    public static final class EnumStatics {
        public static Object func_177706_a(String name, Class<?> type, Object... values) { return create(name, type, values); }
        @SuppressWarnings("unchecked")
        private static <T extends Enum<T> & net.minecraft.util.StringRepresentable> Object create(String name, Class<?> type, Object[] values) {
            return values.length == 0 ? EnumProperty.create(name, (Class<T>) type) : EnumProperty.create(name, (Class<T>) type, (java.util.Collection<T>) (Object) java.util.Arrays.asList(values));
        }
    }

    public static final class OfScore {
        public static boolean func_178816_g(ScoreCompat s) { return s.access().locked(); }
        public static void func_178815_a(ScoreCompat s, boolean locked) { if (locked) s.access().lock(); else s.access().unlock(); }
    }

    public static final class OfChunks {
        /** saveChunks */
        public static boolean func_73151_a(WorldCompat.ChunkProviderCompat c, boolean all, Object progress) {
            if (c.level() instanceof ServerLevel level) level.getChunkSource().save(all);
            return true;
        }
    }
}
