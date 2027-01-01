package com.portofino.realtrainmodunofficial.script.legacy;

import jp.ngt.mccompat.BiomeGenBase;
import jp.ngt.mccompat.BlockRenderLayer;
import jp.ngt.mccompat.init.Blocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.Heightmap;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.List;

/** 文字・染料・看板・チャンク・ブロックとアイテムの残り */
@SuppressWarnings({"unused", "deprecation"})
public final class LegacyMiscMembers {
    private LegacyMiscMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(Language.class, OfLanguage.class, LanguageStatics.class);
        registry.add(ChatFormatting.class, OfFormat.class, FormatStatics.class);
        registry.add(DyeColor.class, OfDye.class, DyeStatics.class);
        registry.add(SignBlockEntity.class, OfSign.class, null);
        registry.add(ChestBlockEntity.class, OfChest.class, null);
        registry.add(AbstractFurnaceBlockEntity.class, OfFurnace.class, FurnaceStatics.class);
        registry.add(SkullBlockEntity.class, OfSkull.class, null);
        registry.add(LevelChunk.class, OfChunk.class, null);
        registry.add(Biome.class, OfBiome.class, BiomeStatics.class);
        registry.add(NbtIo.class, null, NbtIoStatics.class);
        registry.add(NbtUtils.class, null, NbtUtilStatics.class);
        registry.add(ItemStack.class, OfStack.class, null);
        registry.add(Item.class, OfItem.class, null);
        registry.add(Block.class, OfBlock.class, null);
    }

    /** StatCollector と text.translation.I18n */
    public static final class LanguageStatics {
        public static Language func_74808_a() { return Language.getInstance(); }
        /** translateToLocal */
        public static String func_74838_a(String key) { return Language.getInstance().getOrDefault(key); }
        public static String func_74837_a(String key, Object... arguments) { return Component.translatable(key, arguments).getString(); }
        public static String func_150826_b(String key) { return Language.getInstance().getOrDefault(key); }
        public static boolean func_94522_b(String key) { return Language.getInstance().has(key); }
        public static long func_150827_a() { return 0L; }
    }

    public static final class OfLanguage {
        public static String func_74805_b(Language l, String key) { return l.getOrDefault(key); }
        public static String func_74803_a(Language l, String key, Object... arguments) { return LanguageStatics.func_74837_a(key, arguments); }
        public static boolean func_94520_b(Language l, String key) { return l.has(key); }
    }

    public static final class OfFormat {
        public static char func_96298_a(ChatFormatting f) { return f.getChar(); }
        public static char field_96329_z(ChatFormatting f) { return f.getChar(); }
        public static String field_96304_B(ChatFormatting f) { return f.toString(); }
        public static String func_96297_d(ChatFormatting f) { return f.getName(); }
        public static int func_175746_b(ChatFormatting f) { return f.getId(); }
    }

    public static final class FormatStatics {
        /** getTextWithoutFormattingCodes, getValueByName */
        public static String func_110646_a(String text) { return ChatFormatting.stripFormatting(text); }
        public static ChatFormatting func_96300_b(String name) { return ChatFormatting.getByName(name); }
    }

    public static final class OfDye {
        /** getMetadata, getDyeDamage */
        public static int func_176765_a(DyeColor c) { return c.getId(); }
        public static int func_176767_b(DyeColor c) { return 15 - c.getId(); }
        public static String func_192396_c(DyeColor c) { return c == DyeColor.LIGHT_GRAY ? "silver" : c.getName(); }
        public static String func_176762_d(DyeColor c) { return c.getName(); }
        /** getColorValue */
        public static int func_193350_e(DyeColor c) { return c.getTextureDiffuseColor() & 0xFFFFFF; }
        public static float[] func_193349_f(DyeColor c) { int v = c.getTextureDiffuseColor(); return new float[]{(v >> 16 & 255) / 255.0F, (v >> 8 & 255) / 255.0F, (v & 255) / 255.0F}; }
    }

    public static final class DyeStatics {
        public static DyeColor func_176764_b(int meta) { return DyeColor.byId(meta); }
        public static DyeColor func_176766_a(int damage) { return DyeColor.byId(15 - damage); }
    }

    public static final class OfSign {
        /** signText。1.7.10 と同じ文字列 */
        public static String[] field_145915_a(SignBlockEntity t) {
            return java.util.Arrays.stream(t.getFrontText().getMessages(false)).map(Component::getString).toArray(String[]::new);
        }
        public static void field_145915_a(SignBlockEntity t, String[] lines) {
            for (int i = 0; i < Math.min(4, lines.length); i++) {
                String line = lines[i] == null ? "" : lines[i];
                int index = i;
                t.updateText(text -> text.setMessage(index, Component.literal(line)), true);
            }
        }
        /** getIsEditable */
        public static boolean func_145914_a(SignBlockEntity t) { return !t.isWaxed(); }
        public static void func_145913_a(SignBlockEntity t, boolean v) { t.setWaxed(!v); }
    }

    public static final class OfChest {
        /** lidAngle, prevLidAngle, numPlayersUsing */
        public static float field_145989_m(ChestBlockEntity t) { return t.getOpenNess(1.0F); }
        public static float field_145986_n(ChestBlockEntity t) { return t.getOpenNess(0.0F); }
        public static int field_145987_o(ChestBlockEntity t) { return t.getLevel() == null ? 0 : ChestBlockEntity.getOpenCount(t.getLevel(), t.getBlockPos()); }
    }

    public static final class OfFurnace {
        private static int data(AbstractFurnaceBlockEntity t, String key) {
            return t.getLevel() == null ? 0 : t.saveWithoutMetadata(t.getLevel().registryAccess()).getInt(key);
        }
        /** furnaceBurnTime, currentItemBurnTime, cookTime, totalCookTime */
        public static int field_145956_a(AbstractFurnaceBlockEntity t) { return data(t, "BurnTime"); }
        public static int field_145963_i(AbstractFurnaceBlockEntity t) { return FurnaceStatics.func_145952_a(t.getItem(1)); }
        public static int field_174906_k(AbstractFurnaceBlockEntity t) { return data(t, "CookTime"); }
        public static int field_174905_l(AbstractFurnaceBlockEntity t) { return data(t, "CookTimeTotal"); }
        public static boolean func_145950_i(AbstractFurnaceBlockEntity t) { return t.getBlockState().getValue(BlockStateProperties.LIT); }
    }

    public static final class FurnaceStatics {
        /** getItemBurnTime */
        public static int func_145952_a(ItemStack stack) { return stack == null ? 0 : AbstractFurnaceBlockEntity.getFuel().getOrDefault(stack.getItem(), 0); }
        public static boolean func_145954_b(ItemStack stack) { return func_145952_a(stack) > 0; }
    }

    public static final class OfSkull {
        /** getSkullRotation */
        public static int func_145906_b(SkullBlockEntity t) { return t.getBlockState().getOptionalValue(BlockStateProperties.ROTATION_16).orElse(0); }
        public static Object func_152108_a(SkullBlockEntity t) { return t.getOwnerProfile() == null ? null : t.getOwnerProfile().gameProfile(); }
    }

    public static final class OfChunk {
        /** getBiomeArray。番号は 1.12.2 の物 */
        public static int[] func_76605_m(LevelChunk c) {
            int[] result = new int[256];
            int top = Math.max(0, c.getSections().length * 4 - 1);
            for (int i = 0; i < 256; i++) {
                result[i] = BiomeGenBase.idOf(c.getNoiseBiome((i & 15) >> 2, top, (i >> 4) >> 2));
            }
            return result;
        }
        /** setBiomeArray。今は 4 ブロック単位 */
        @SuppressWarnings("unchecked")
        public static void func_76616_a(LevelChunk c, Object ids) {
            var registry = c.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
            for (int z = 0; z < 4; z++) {
                for (int x = 0; x < 4; x++) {
                    int id = ((Number) Array.get(ids, z * 4 + 2 << 4 | x * 4 + 2)).intValue() & 255;
                    Holder<Biome> biome = registry.getHolderOrThrow(BiomeGenBase.keyOf(id));
                    for (LevelChunkSection section : c.getSections()) {
                        if (section.getBiomes() instanceof PalettedContainer<?> container) {
                            for (int y = 0; y < 4; y++) {
                                ((PalettedContainer<Holder<Biome>>) container).set(x, y, z, biome);
                            }
                        }
                    }
                }
            }
            c.setUnsaved(true);
            if (c.getLevel() instanceof ServerLevel w) {
                w.getChunkSource().chunkMap.resendBiomesForChunks(List.of(c));
            }
        }
        public static Biome func_177411_a(LevelChunk c, BlockPos p, Object provider) { return c.getLevel().getBiome(p).value(); }
        public static boolean func_177444_d(LevelChunk c, BlockPos p) { return c.getLevel().canSeeSky(p); }
        public static int func_177443_a(LevelChunk c, BlockPos p, int amount) { return c.getLevel().getRawBrightness(p, amount); }
        public static BlockPos func_177440_h(LevelChunk c, BlockPos p) { return c.getLevel().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, p); }
        /** heightMap, getHeightMap */
        public static int[] field_76634_f(LevelChunk c) { return func_177445_q(c); }
        public static int[] func_177445_q(LevelChunk c) {
            int[] result = new int[256];
            for (int i = 0; i < 256; i++) result[i] = c.getHeight(Heightmap.Types.WORLD_SURFACE, i & 15, i >> 4) + 1;
            return result;
        }
        public static int func_177442_v(LevelChunk c) { return java.util.Arrays.stream(func_177445_q(c)).min().orElse(0); }
        public static boolean field_76646_k(LevelChunk c) { return true; }
        public static boolean func_177419_t(LevelChunk c) { return true; }
        public static boolean func_150802_k(LevelChunk c) { return true; }
        public static boolean func_177423_u(LevelChunk c) { return c.isLightCorrect(); }
        /** addTileEntity, createNewTileEntity */
        public static void func_150813_a(LevelChunk c, net.minecraft.world.level.block.entity.BlockEntity tile) { c.addAndRegisterBlockEntity(tile); }
        public static void func_177426_a(LevelChunk c, BlockPos p, net.minecraft.world.level.block.entity.BlockEntity tile) { c.addAndRegisterBlockEntity(tile); }
        public static boolean func_76601_a(LevelChunk c, boolean all) { return c.isUnsaved(); }
        public static int func_177437_b(LevelChunk c, BlockPos p) { return c.getBlockState(p).getLightBlock(c, p); }
        public static int func_150808_b(LevelChunk c, int x, int y, int z) { return func_177437_b(c, new BlockPos(c.getPos().getBlockX(x & 15), y, c.getPos().getBlockZ(z & 15))); }
    }

    public static final class OfBiome {
        /** biomeID (1.7.10) */
        public static int field_76756_M(Biome b) { return BiomeStatics.func_185362_a(b); }
        public static float func_180626_a(Biome b, BlockPos p) { return b.getBaseTemperature(); }
        public static int func_76731_a(Biome b, float temperature) { return b.getSkyColor(); }
        public static boolean func_150559_j(Biome b) { return b.getBaseTemperature() < 0.15F; }
        public static float field_76750_F(Biome b) { return b.getBaseTemperature(); }
    }

    public static final class BiomeStatics {
        /** getIdForBiome */
        public static int func_185362_a(Object biome) {
            Object raw = LegacyValues.unwrap(biome);
            return raw instanceof Biome b ? BiomeGenBase.idOf(LegacyWorldMembers.OfBiome.key(b))
                : raw instanceof ResourceKey<?> key ? BiomeGenBase.idOf(ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, key.location())) : 1;
        }
        /** getBiome, getBiomeForId */
        public static Object func_150568_d(int id) { return LegacyWorldMembers.OfBiome.registry().get(BiomeGenBase.keyOf(id)); }
        public static Object func_185357_a(int id) { return func_150568_d(id); }
        public static Object func_180276_a(int id, Object other) { return func_150568_d(id); }
    }

    public static final class NbtIoStatics {
        /** readCompressed */
        public static CompoundTag func_74796_a(java.io.InputStream stream) throws IOException { return NbtIo.readCompressed(stream, net.minecraft.nbt.NbtAccounter.unlimitedHeap()); }
        public static void func_74799_a(CompoundTag tag, java.io.OutputStream stream) throws IOException { NbtIo.writeCompressed(tag, stream); }
        public static CompoundTag func_74797_a(File file) throws IOException { return NbtIo.read(file.toPath()); }
        public static void func_74795_b(CompoundTag tag, File file) throws IOException { NbtIo.write(tag, file.toPath()); }
        public static void func_74793_a(CompoundTag tag, File file) throws IOException { NbtIo.write(tag, file.toPath()); }
    }

    public static final class NbtUtilStatics {
        /** createPosTag, getPosFromTag */
        public static CompoundTag func_186859_a(BlockPos p) { CompoundTag tag = new CompoundTag(); tag.putInt("X", p.getX()); tag.putInt("Y", p.getY()); tag.putInt("Z", p.getZ()); return tag; }
        public static BlockPos func_186861_c(CompoundTag tag) { return new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z")); }
        /** createUUIDTag, getUUIDFromTag */
        public static CompoundTag func_186862_a(java.util.UUID id) { CompoundTag tag = new CompoundTag(); tag.putLong("M", id.getMostSignificantBits()); tag.putLong("L", id.getLeastSignificantBits()); return tag; }
        public static java.util.UUID func_186860_b(CompoundTag tag) { return new java.util.UUID(tag.getLong("M"), tag.getLong("L")); }
        public static BlockState func_190008_d(CompoundTag tag) { return NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), tag); }
    }

    public static final class OfStack {
        /** addEnchantment */
        public static void func_77966_a(ItemStack s, Object enchantment, int level) { LegacyMobMembers.enchant(s, enchantment, level); }
        public static List<String> func_82840_a(ItemStack s, Player player, Object advanced) {
            TooltipFlag flag = Boolean.TRUE.equals(advanced) ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
            return s.getTooltipLines(player == null ? Item.TooltipContext.EMPTY : Item.TooltipContext.of(player.level()), player, flag).stream().map(Component::getString).toList();
        }
        /** getMaxItemUseDuration */
        public static int func_77988_m(ItemStack s) { return s.getUseDuration(null); }
        public static boolean func_77959_d(ItemStack s, ItemStack other) { return ItemStack.matches(s, other == null ? ItemStack.EMPTY : other); }
        public static boolean func_82835_x(ItemStack s) { return true; }
        public static boolean func_111282_a(ItemStack s, Player player, LivingEntity target, net.minecraft.world.InteractionHand hand) { return s.interactLivingEntity(player, target, hand).consumesAction(); }
        public static Object field_77990_d(ItemStack s) { return s.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) ? s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag() : null; }
        public static Object field_151002_e(ItemStack s) { return LegacyItemMembers.OfStack.func_77973_b(s); }
        public static int field_77991_e(ItemStack s) { return LegacyItemMembers.OfStack.func_77960_j(s); }
    }

    public static final class OfItem {
        public static int func_77626_a(Item i, ItemStack stack) { return i.getUseDuration(stack, null); }
        public static String func_77657_g(Item i, ItemStack stack) { return i.getDescriptionId(stack); }
        public static int field_77777_bU(Item i) { return i.getDefaultMaxStackSize(); }
        public static int field_77699_b(Item i) { return LegacyItemMembers.OfItem.func_77612_l(i); }
        public static Object field_77700_c(Item i) { return i.getCraftingRemainingItem(); }
        public static boolean func_77662_d(Item i) { return i instanceof net.minecraft.world.item.TieredItem; }
    }

    public static final class OfBlock {
        /** tickRate */
        public static int func_149738_a(Block b, Level w) { return 10; }
        public static boolean func_149653_t(Block b) { return b.defaultBlockState().isRandomlyTicking(); }
        public static boolean func_149751_l(Block b, BlockState s) { return !s.canOcclude(); }
        public static boolean func_185481_k(Block b, BlockState s) { return s.isFaceSturdy(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP); }
        public static BlockRenderLayer func_180664_k(Block b) { return net.neoforged.fml.loading.FMLEnvironment.dist.isClient() ? LegacyRenderMembers.layer(b) : BlockRenderLayer.SOLID; }
        /** withRotation, withMirror */
        public static BlockState func_185499_a(Block b, BlockState s, Rotation rotation) { return s.rotate(rotation); }
        public static BlockState func_185471_a(Block b, BlockState s, Mirror mirror) { return s.mirror(mirror); }
        public static boolean func_176225_a(Block b, BlockState s, net.minecraft.world.level.BlockGetter w, BlockPos p, Direction side) { return Block.shouldRenderFace(s, w, p, side, p.relative(side)); }
        /** getStateForPlacement */
        public static BlockState func_180642_a(Block b, Level w, BlockPos p, Direction side, float x, float y, float z, int meta, LivingEntity entity) { return Blocks.stateFor(b, meta); }
        /** updateTick, randomTick, randomDisplayTick */
        public static void func_180650_b(Block b, Level w, BlockPos p, BlockState s, Object random) { if (w instanceof ServerLevel server) s.tick(server, p, server.random); }
        public static void func_149674_a(Block b, Level w, int x, int y, int z, Object random) { BlockPos p = new BlockPos(x, y, z); func_180650_b(b, w, p, w.getBlockState(p), random); }
        public static void func_180645_a(Block b, Level w, BlockPos p, BlockState s, Object random) { if (w instanceof ServerLevel server) s.randomTick(server, p, server.random); }
        public static void func_180655_c(Block b, BlockState s, Level w, BlockPos p, Object random) { b.animateTick(s, w, p, RandomSource.create()); }
        /** neighborChanged, onNeighborBlockChange */
        public static void func_189540_a(Block b, BlockState s, Level w, BlockPos p, Block from, BlockPos fromPos) { w.neighborChanged(s, p, from, fromPos, false); }
        public static void func_149695_a(Block b, Level w, int x, int y, int z, Block from) { BlockPos p = new BlockPos(x, y, z); w.neighborChanged(p, from, p); }
        /** dropBlockAsItemWithChance */
        public static void func_180653_a(Block b, Level w, BlockPos p, BlockState s, float chance, int fortune) { if (w.random.nextFloat() <= chance) Block.dropResources(s, w, p); }
        public static void func_149690_a(Block b, Level w, int x, int y, int z, int meta, float chance, int fortune) { func_180653_a(b, w, new BlockPos(x, y, z), Blocks.stateFor(b, meta), chance, fortune); }
        /** getSilkTouchDrop, createStackedBlock */
        public static ItemStack func_180643_i(Block b, BlockState s) { return new ItemStack(s.getBlock()); }
        public static ItemStack func_149644_j(Block b, int meta) { return new ItemStack(Blocks.stateFor(b, meta).getBlock()); }
        public static boolean func_181623_g(Block b) { return !b.defaultBlockState().blocksMotion(); }
        public static void func_176199_a(Block b, Level w, BlockPos p, Entity e) { b.stepOn(w, p, w.getBlockState(p), e); }
        public static void func_180634_a(Block b, Level w, BlockPos p, BlockState s, Entity e) { s.entityInside(w, p, e); }
    }
}
