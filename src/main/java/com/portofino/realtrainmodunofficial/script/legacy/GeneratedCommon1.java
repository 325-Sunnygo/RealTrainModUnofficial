package com.portofino.realtrainmodunofficial.script.legacy;

/** SRG 名 → 1.21.1 の同じ処理。自動生成。手で直す物は Legacy*Members に書く (そちらが優先)。 */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedCommon1 {
    private GeneratedCommon1() {
    }

    public static final class sounds_SoundSource {
        public static java.lang.String func_187948_a(net.minecraft.sounds.SoundSource o) throws Throwable {return o.getName();}
    }

    public static final class stats_RecipeBook {
        public static void func_193824_a(net.minecraft.stats.RecipeBook o, net.minecraft.stats.RecipeBook a0) throws Throwable {o.copyOverData(a0);}
    }

    public static final class stats_ServerRecipeBook {
        public static void func_192826_c(net.minecraft.stats.ServerRecipeBook o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.sendInitialRecipeBook(a0);}
        public static void func_192825_a(net.minecraft.stats.ServerRecipeBook o, net.minecraft.nbt.CompoundTag a0, net.minecraft.world.item.crafting.RecipeManager a1) throws Throwable {o.fromNbt(a0, a1);}
        public static net.minecraft.nbt.CompoundTag func_192824_e(net.minecraft.stats.ServerRecipeBook o) throws Throwable {return o.toNbt();}
    }

    public static final class stats_ServerStatsCounter {
        public static void func_150883_b(net.minecraft.stats.ServerStatsCounter o) throws Throwable {o.save();}
        public static void func_150876_a(net.minecraft.stats.ServerStatsCounter o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.sendStats(a0);}
        public static void func_150873_a(net.minecraft.stats.ServerStatsCounter o, net.minecraft.world.entity.player.Player a0, net.minecraft.stats.Stat a1, int a2) throws Throwable {o.setValue(a0, a1, a2);}
        public static void func_150877_d(net.minecraft.stats.ServerStatsCounter o) throws Throwable {o.markAllDirty();}
    }

    public static final class stats_Stat {
        public static java.lang.String func_75968_a(net.minecraft.stats.Stat o, int a0) throws Throwable {return o.format(a0);}
    }

    public static final class stats_Stats_S {
        public static net.minecraft.stats.StatType field_188065_ae() {return net.minecraft.stats.Stats.BLOCK_MINED;}
        public static net.minecraft.stats.StatType field_188066_af() {return net.minecraft.stats.Stats.ITEM_CRAFTED;}
        public static net.minecraft.stats.StatType field_75929_E() {return net.minecraft.stats.Stats.ITEM_USED;}
        public static net.minecraft.stats.StatType field_188068_aj() {return net.minecraft.stats.Stats.ITEM_DROPPED;}
        public static net.minecraft.resources.ResourceLocation field_75947_j() {return net.minecraft.stats.Stats.LEAVE_GAME;}
        public static net.minecraft.resources.ResourceLocation field_188098_h() {return net.minecraft.stats.Stats.TIME_SINCE_DEATH;}
        public static net.minecraft.resources.ResourceLocation field_188100_j() {return net.minecraft.stats.Stats.WALK_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188101_k() {return net.minecraft.stats.Stats.CROUCH_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188102_l() {return net.minecraft.stats.Stats.SPRINT_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_75943_n() {return net.minecraft.stats.Stats.FALL_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188103_o() {return net.minecraft.stats.Stats.CLIMB_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188104_p() {return net.minecraft.stats.Stats.FLY_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188106_r() {return net.minecraft.stats.Stats.MINECART_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188107_s() {return net.minecraft.stats.Stats.BOAT_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188108_t() {return net.minecraft.stats.Stats.PIG_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188109_u() {return net.minecraft.stats.Stats.HORSE_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_188110_v() {return net.minecraft.stats.Stats.AVIATE_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_75946_m() {return net.minecraft.stats.Stats.SWIM_ONE_CM;}
        public static net.minecraft.resources.ResourceLocation field_75953_u() {return net.minecraft.stats.Stats.JUMP;}
        public static net.minecraft.resources.ResourceLocation field_75952_v() {return net.minecraft.stats.Stats.DROP;}
        public static net.minecraft.resources.ResourceLocation field_188111_y() {return net.minecraft.stats.Stats.DAMAGE_DEALT;}
        public static net.minecraft.resources.ResourceLocation field_188112_z() {return net.minecraft.stats.Stats.DAMAGE_TAKEN;}
        public static net.minecraft.resources.ResourceLocation field_188069_A() {return net.minecraft.stats.Stats.DEATHS;}
        public static net.minecraft.resources.ResourceLocation field_188070_B() {return net.minecraft.stats.Stats.MOB_KILLS;}
        public static net.minecraft.resources.ResourceLocation field_151186_x() {return net.minecraft.stats.Stats.ANIMALS_BRED;}
        public static net.minecraft.resources.ResourceLocation field_75932_A() {return net.minecraft.stats.Stats.PLAYER_KILLS;}
        public static net.minecraft.resources.ResourceLocation field_188071_E() {return net.minecraft.stats.Stats.FISH_CAUGHT;}
        public static net.minecraft.resources.ResourceLocation field_188074_H() {return net.minecraft.stats.Stats.TALKED_TO_VILLAGER;}
        public static net.minecraft.resources.ResourceLocation field_188075_I() {return net.minecraft.stats.Stats.TRADED_WITH_VILLAGER;}
        public static net.minecraft.resources.ResourceLocation field_188076_J() {return net.minecraft.stats.Stats.EAT_CAKE_SLICE;}
        public static net.minecraft.resources.ResourceLocation field_188077_K() {return net.minecraft.stats.Stats.FILL_CAULDRON;}
        public static net.minecraft.resources.ResourceLocation field_188078_L() {return net.minecraft.stats.Stats.USE_CAULDRON;}
        public static net.minecraft.resources.ResourceLocation field_188079_M() {return net.minecraft.stats.Stats.CLEAN_ARMOR;}
        public static net.minecraft.resources.ResourceLocation field_188080_N() {return net.minecraft.stats.Stats.CLEAN_BANNER;}
        public static net.minecraft.resources.ResourceLocation field_188081_O() {return net.minecraft.stats.Stats.INTERACT_WITH_BREWINGSTAND;}
        public static net.minecraft.resources.ResourceLocation field_188082_P() {return net.minecraft.stats.Stats.INTERACT_WITH_BEACON;}
        public static net.minecraft.resources.ResourceLocation field_188083_Q() {return net.minecraft.stats.Stats.INSPECT_DROPPER;}
        public static net.minecraft.resources.ResourceLocation field_188084_R() {return net.minecraft.stats.Stats.INSPECT_HOPPER;}
        public static net.minecraft.resources.ResourceLocation field_188085_S() {return net.minecraft.stats.Stats.INSPECT_DISPENSER;}
        public static net.minecraft.resources.ResourceLocation field_188086_T() {return net.minecraft.stats.Stats.PLAY_NOTEBLOCK;}
        public static net.minecraft.resources.ResourceLocation field_188087_U() {return net.minecraft.stats.Stats.TUNE_NOTEBLOCK;}
        public static net.minecraft.resources.ResourceLocation field_188088_V() {return net.minecraft.stats.Stats.POT_FLOWER;}
        public static net.minecraft.resources.ResourceLocation field_188089_W() {return net.minecraft.stats.Stats.TRIGGER_TRAPPED_CHEST;}
        public static net.minecraft.resources.ResourceLocation field_188090_X() {return net.minecraft.stats.Stats.OPEN_ENDERCHEST;}
        public static net.minecraft.resources.ResourceLocation field_188091_Y() {return net.minecraft.stats.Stats.ENCHANT_ITEM;}
        public static net.minecraft.resources.ResourceLocation field_188092_Z() {return net.minecraft.stats.Stats.PLAY_RECORD;}
        public static net.minecraft.resources.ResourceLocation field_188061_aa() {return net.minecraft.stats.Stats.INTERACT_WITH_FURNACE;}
        public static net.minecraft.resources.ResourceLocation field_188062_ab() {return net.minecraft.stats.Stats.INTERACT_WITH_CRAFTING_TABLE;}
        public static net.minecraft.resources.ResourceLocation field_188063_ac() {return net.minecraft.stats.Stats.OPEN_CHEST;}
        public static net.minecraft.resources.ResourceLocation field_188064_ad() {return net.minecraft.stats.Stats.SLEEP_IN_BED;}
        public static net.minecraft.resources.ResourceLocation field_191272_ae() {return net.minecraft.stats.Stats.OPEN_SHULKER_BOX;}
    }

    public static final class stats_StatsCounter {
        public static int func_77444_a(net.minecraft.stats.StatsCounter o, net.minecraft.stats.Stat a0) throws Throwable {return o.getValue(a0);}
        public static void func_150873_a(net.minecraft.stats.StatsCounter o, net.minecraft.world.entity.player.Player a0, net.minecraft.stats.Stat a1, int a2) throws Throwable {o.setValue(a0, a1, a2);}
        public static void func_150871_b(net.minecraft.stats.StatsCounter o, net.minecraft.world.entity.player.Player a0, net.minecraft.stats.Stat a1, int a2) throws Throwable {o.increment(a0, a1, a2);}
    }

    public static final class util_BitStorage {
        public static long[] func_188143_a(net.minecraft.util.BitStorage o) throws Throwable {return o.getRaw();}
        public static int func_188142_a(net.minecraft.util.BitStorage o, int a0) throws Throwable {return o.get(a0);}
        public static int func_188144_b(net.minecraft.util.BitStorage o) throws Throwable {return o.getSize();}
        public static void func_188141_a(net.minecraft.util.BitStorage o, int a0, int a1) throws Throwable {o.set(a0, a1);}
    }

    public static final class util_CrudeIncrementalIntIdentityHashBiMap {
        public static void func_186812_a(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap o) throws Throwable {o.clear();}
        public static java.lang.Object func_148745_a(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap o, int a0) throws Throwable {return o.byId(a0);}
        public static int func_148757_b(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap o, java.lang.Object a0) throws Throwable {return o.getId(a0);}
        public static void func_186814_a(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap o, java.lang.Object a0, int a1) throws Throwable {o.addMapping(a0, a1);}
        public static int func_186810_b(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap o) throws Throwable {return o.size();}
        public static int func_186808_c(net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap o, java.lang.Object a0) throws Throwable {return o.add(a0);}
    }

    public static final class util_Crypt_S {
        public static javax.crypto.SecretKey func_75890_a() throws Throwable {return net.minecraft.util.Crypt.generateSecretKey();}
        public static javax.crypto.Cipher func_151229_a(int a0, java.security.Key a1) throws Throwable {return net.minecraft.util.Crypt.getCipher(a0, a1);}
        public static byte[] func_75895_a(java.lang.String a0, java.security.PublicKey a1, javax.crypto.SecretKey a2) throws Throwable {return net.minecraft.util.Crypt.digestData(a0, a1, a2);}
        public static byte[] func_75894_a(java.security.Key a0, byte[] a1) throws Throwable {return net.minecraft.util.Crypt.encryptUsingKey(a0, a1);}
        public static javax.crypto.SecretKey func_75887_a(java.security.PrivateKey a0, byte[] a1) throws Throwable {return net.minecraft.util.Crypt.decryptByteToSecretKey(a0, a1);}
        public static java.security.PublicKey func_75896_a(byte[] a0) throws Throwable {return net.minecraft.util.Crypt.byteToPublicKey(a0);}
        public static java.security.KeyPair func_75891_b() throws Throwable {return net.minecraft.util.Crypt.generateKeyPair();}
        public static byte[] func_75889_b(java.security.Key a0, byte[] a1) throws Throwable {return net.minecraft.util.Crypt.decryptUsingKey(a0, a1);}
    }

    public static final class util_GsonHelper_S {
        public static java.lang.Object func_193839_a(com.google.gson.Gson a0, java.io.Reader a1, java.lang.Class a2) throws Throwable {return net.minecraft.util.GsonHelper.fromJson(a0, a1, a2);}
        public static java.lang.Object func_188173_a(com.google.gson.Gson a0, java.io.Reader a1, java.lang.Class a2, boolean a3) throws Throwable {return net.minecraft.util.GsonHelper.fromJson(a0, a1, a2, a3);}
        public static java.lang.Object func_188178_a(com.google.gson.Gson a0, java.lang.String a1, java.lang.Class a2) throws Throwable {return net.minecraft.util.GsonHelper.fromJson(a0, a1, a2);}
        public static java.lang.Object func_188176_a(com.google.gson.Gson a0, java.lang.String a1, java.lang.Class a2, boolean a3) throws Throwable {return net.minecraft.util.GsonHelper.fromJson(a0, a1, a2, a3);}
        public static boolean func_151211_a(com.google.gson.JsonElement a0) throws Throwable {return net.minecraft.util.GsonHelper.isStringValue(a0);}
        public static java.lang.String func_151206_a(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToString(a0, a1);}
        public static java.lang.Object func_188179_a(com.google.gson.JsonElement a0, java.lang.String a1, com.google.gson.JsonDeserializationContext a2, java.lang.Class a3) throws Throwable {return net.minecraft.util.GsonHelper.convertToObject(a0, a1, a2, a3);}
        public static boolean func_151205_a(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.isStringValue(a0, a1);}
        public static float func_151221_a(com.google.gson.JsonObject a0, java.lang.String a1, float a2) throws Throwable {return net.minecraft.util.GsonHelper.getAsFloat(a0, a1, a2);}
        public static int func_151208_a(com.google.gson.JsonObject a0, java.lang.String a1, int a2) throws Throwable {return net.minecraft.util.GsonHelper.getAsInt(a0, a1, a2);}
        public static com.google.gson.JsonArray func_151213_a(com.google.gson.JsonObject a0, java.lang.String a1, com.google.gson.JsonArray a2) throws Throwable {return net.minecraft.util.GsonHelper.getAsJsonArray(a0, a1, a2);}
        public static java.lang.Object func_188174_a(com.google.gson.JsonObject a0, java.lang.String a1, com.google.gson.JsonDeserializationContext a2, java.lang.Class a3) throws Throwable {return net.minecraft.util.GsonHelper.getAsObject(a0, a1, a2, a3);}
        public static com.google.gson.JsonObject func_151218_a(com.google.gson.JsonObject a0, java.lang.String a1, com.google.gson.JsonObject a2) throws Throwable {return net.minecraft.util.GsonHelper.getAsJsonObject(a0, a1, a2);}
        public static java.lang.Object func_188177_a(com.google.gson.JsonObject a0, java.lang.String a1, java.lang.Object a2, com.google.gson.JsonDeserializationContext a3, java.lang.Class a4) throws Throwable {return net.minecraft.util.GsonHelper.getAsObject(a0, a1, a2, a3, a4);}
        public static java.lang.String func_151219_a(com.google.gson.JsonObject a0, java.lang.String a1, java.lang.String a2) throws Throwable {return net.minecraft.util.GsonHelper.getAsString(a0, a1, a2);}
        public static boolean func_151209_a(com.google.gson.JsonObject a0, java.lang.String a1, boolean a2) throws Throwable {return net.minecraft.util.GsonHelper.getAsBoolean(a0, a1, a2);}
        public static boolean func_188175_b(com.google.gson.JsonElement a0) throws Throwable {return net.minecraft.util.GsonHelper.isNumberValue(a0);}
        public static net.minecraft.core.Holder func_188172_b(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToItem(a0, a1);}
        public static boolean func_151216_b(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToBoolean(a0, a1);}
        public static boolean func_180199_c(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.isBooleanValue(a0, a1);}
        public static java.lang.String func_151222_d(com.google.gson.JsonElement a0) throws Throwable {return net.minecraft.util.GsonHelper.getType(a0);}
        public static boolean func_151202_d(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.isArrayNode(a0, a1);}
        public static float func_151220_d(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToFloat(a0, a1);}
        public static boolean func_151201_f(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.isValidPrimitive(a0, a1);}
        public static int func_151215_f(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToInt(a0, a1);}
        public static boolean func_151204_g(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.isValidNode(a0, a1);}
        public static java.lang.String func_151200_h(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsString(a0, a1);}
        public static net.minecraft.core.Holder func_188180_i(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsItem(a0, a1);}
        public static boolean func_151212_i(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsBoolean(a0, a1);}
        public static float func_151217_k(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsFloat(a0, a1);}
        public static com.google.gson.JsonObject func_151210_l(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToJsonObject(a0, a1);}
        public static com.google.gson.JsonArray func_151207_m(com.google.gson.JsonElement a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.convertToJsonArray(a0, a1);}
        public static int func_151203_m(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsInt(a0, a1);}
        public static com.google.gson.JsonObject func_152754_s(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsJsonObject(a0, a1);}
        public static com.google.gson.JsonArray func_151214_t(com.google.gson.JsonObject a0, java.lang.String a1) throws Throwable {return net.minecraft.util.GsonHelper.getAsJsonArray(a0, a1);}
    }

    public static final class util_HttpUtil_S {
        public static int func_76181_a() throws Throwable {return net.minecraft.util.HttpUtil.getAvailablePort();}
    }

    public static final class util_LazyLoadedValue {
        public static java.lang.Object func_179281_c(net.minecraft.util.LazyLoadedValue o) throws Throwable {return o.get();}
    }

    public static final class util_Mth_S {
        public static float field_180189_a() {return net.minecraft.util.Mth.SQRT_OF_TWO;}
        public static java.util.UUID func_188210_a() throws Throwable {return net.minecraft.util.Mth.createInsecureUUID();}
        public static double func_76132_a(double a0, double a1) throws Throwable {return net.minecraft.util.Mth.absMax(a0, a1);}
        public static double func_151237_a(double a0, double a1, double a2) throws Throwable {return net.minecraft.util.Mth.clamp(a0, a1, a2);}
        public static float func_76126_a(float a0) throws Throwable {return net.minecraft.util.Mth.sin(a0);}
        public static boolean func_180185_a(float a0, float a1) throws Throwable {return net.minecraft.util.Mth.equal(a0, a1);}
        public static float func_76131_a(float a0, float a1, float a2) throws Throwable {return net.minecraft.util.Mth.clamp(a0, a1, a2);}
        public static int func_76130_a(int a0) throws Throwable {return net.minecraft.util.Mth.abs(a0);}
        public static int func_76125_a(int a0, int a1, int a2) throws Throwable {return net.minecraft.util.Mth.clamp(a0, a1, a2);}
        public static long func_180186_a(net.minecraft.core.Vec3i a0) throws Throwable {return net.minecraft.util.Mth.getSeed(a0);}
        public static int func_82715_a(java.lang.String a0, int a1) throws Throwable {return net.minecraft.util.Mth.getInt(a0, a1);}
        public static double func_151238_b(double a0, double a1, double a2) throws Throwable {return net.minecraft.util.Mth.clampedLerp(a0, a1, a2);}
        public static float func_76134_b(float a0) throws Throwable {return net.minecraft.util.Mth.cos(a0);}
        public static float func_188207_b(float a0, float a1) throws Throwable {return net.minecraft.util.Mth.positiveModulo(a0, a1);}
        public static int func_188209_b(int a0) throws Throwable {return net.minecraft.util.Mth.wrapDegrees(a0);}
        public static int func_180184_b(int a0, int a1) throws Throwable {return net.minecraft.util.Mth.positiveModulo(a0, a1);}
        public static int func_76128_c(double a0) throws Throwable {return net.minecraft.util.Mth.floor(a0);}
        public static double func_191273_b(double a0, double a1) throws Throwable {return net.minecraft.util.Mth.positiveModulo(a0, a1);}
        public static float func_76129_c(float a0) throws Throwable {return net.minecraft.util.Mth.sqrt(a0);}
        public static int func_151236_b(int a0) throws Throwable {return net.minecraft.util.Mth.smallestEncompassingPowerOfTwo(a0);}
        public static long func_180187_c(int a0, int a1, int a2) throws Throwable {return net.minecraft.util.Mth.getSeed(a0, a1, a2);}
        public static long func_76124_d(double a0) throws Throwable {return net.minecraft.util.Mth.lfloor(a0);}
        public static double func_181159_b(double a0, double a1) throws Throwable {return net.minecraft.util.Mth.atan2(a0, a1);}
        public static int func_76141_d(float a0) throws Throwable {return net.minecraft.util.Mth.floor(a0);}
        public static boolean func_151235_d(int a0) throws Throwable {return net.minecraft.util.Mth.isPowerOfTwo(a0);}
        public static float func_76135_e(float a0) throws Throwable {return net.minecraft.util.Mth.abs(a0);}
        public static int func_180183_b(float a0, float a1, float a2) throws Throwable {return net.minecraft.util.Mth.color(a0, a1, a2);}
        public static int func_151241_e(int a0) throws Throwable {return net.minecraft.util.Mth.ceillog2(a0);}
        public static int func_76143_f(double a0) throws Throwable {return net.minecraft.util.Mth.ceil(a0);}
        public static int func_76123_f(float a0) throws Throwable {return net.minecraft.util.Mth.ceil(a0);}
        public static int func_181758_c(float a0, float a1, float a2) throws Throwable {return net.minecraft.util.Mth.hsvToRgb(a0, a1, a2);}
        public static int func_151239_c(int a0) throws Throwable {return net.minecraft.util.Mth.log2(a0);}
        public static double func_76138_g(double a0) throws Throwable {return net.minecraft.util.Mth.wrapDegrees(a0);}
        public static float func_76142_g(float a0) throws Throwable {return net.minecraft.util.Mth.wrapDegrees(a0);}
        public static int func_188208_f(int a0) throws Throwable {return net.minecraft.util.Mth.murmurHash3Mixer(a0);}
        public static double func_181162_h(double a0) throws Throwable {return net.minecraft.util.Mth.frac(a0);}
        public static double func_181161_i(double a0) throws Throwable {return net.minecraft.util.Mth.fastInvSqrt(a0);}
    }

    public static final class util_ProgressListener {
        public static void func_146586_a(net.minecraft.util.ProgressListener o) throws Throwable {o.stop();}
        public static void func_73718_a(net.minecraft.util.ProgressListener o, int a0) throws Throwable {o.progressStagePercentage(a0);}
    }

    public static final class util_StringRepresentable {
        public static java.lang.String func_176610_l(net.minecraft.util.StringRepresentable o) throws Throwable {return o.getSerializedName();}
    }

    public static final class util_StringUtil_S {
        public static java.lang.String func_76338_a(java.lang.String a0) throws Throwable {return net.minecraft.util.StringUtil.stripColor(a0);}
        public static boolean func_151246_b(java.lang.String a0) throws Throwable {return net.minecraft.util.StringUtil.isNullOrEmpty(a0);}
    }

    public static final class util_Tuple {
        public static java.lang.Object func_76341_a(net.minecraft.util.Tuple o) throws Throwable {return o.getA();}
        public static java.lang.Object func_76340_b(net.minecraft.util.Tuple o) throws Throwable {return o.getB();}
    }

    public static final class util_profiling_ActiveProfiler {
        public static void func_76320_a(net.minecraft.util.profiling.ActiveProfiler o, java.lang.String a0) throws Throwable {o.push(a0);}
        public static void func_194340_a(net.minecraft.util.profiling.ActiveProfiler o, java.util.function.Supplier a0) throws Throwable {o.push(a0);}
        public static void func_194339_b(net.minecraft.util.profiling.ActiveProfiler o, java.util.function.Supplier a0) throws Throwable {o.popPush(a0);}
        public static void func_76319_b(net.minecraft.util.profiling.ActiveProfiler o) throws Throwable {o.pop();}
    }

    public static final class util_profiling_InactiveProfiler {
        public static void func_76320_a(net.minecraft.util.profiling.InactiveProfiler o, java.lang.String a0) throws Throwable {o.push(a0);}
        public static void func_194340_a(net.minecraft.util.profiling.InactiveProfiler o, java.util.function.Supplier a0) throws Throwable {o.push(a0);}
        public static void func_194339_b(net.minecraft.util.profiling.InactiveProfiler o, java.util.function.Supplier a0) throws Throwable {o.popPush(a0);}
        public static void func_76319_b(net.minecraft.util.profiling.InactiveProfiler o) throws Throwable {o.pop();}
    }

    public static final class util_profiling_ProfilerFiller {
        public static void func_76320_a(net.minecraft.util.profiling.ProfilerFiller o, java.lang.String a0) throws Throwable {o.push(a0);}
        public static void func_194340_a(net.minecraft.util.profiling.ProfilerFiller o, java.util.function.Supplier a0) throws Throwable {o.push(a0);}
        public static void func_194339_b(net.minecraft.util.profiling.ProfilerFiller o, java.util.function.Supplier a0) throws Throwable {o.popPush(a0);}
        public static void func_76319_b(net.minecraft.util.profiling.ProfilerFiller o) throws Throwable {o.pop();}
    }

    public static final class world_BossEvent {
        public static void func_186745_a(net.minecraft.world.BossEvent o, net.minecraft.world.BossEvent.BossBarColor a0) throws Throwable {o.setColor(a0);}
        public static void func_186746_a(net.minecraft.world.BossEvent o, net.minecraft.world.BossEvent.BossBarOverlay a0) throws Throwable {o.setOverlay(a0);}
        public static void func_186739_a(net.minecraft.world.BossEvent o, net.minecraft.network.chat.Component a0) throws Throwable {o.setName(a0);}
        public static net.minecraft.world.BossEvent func_186741_a(net.minecraft.world.BossEvent o, boolean a0) throws Throwable {return o.setDarkenScreen(a0);}
        public static net.minecraft.world.BossEvent func_186742_b(net.minecraft.world.BossEvent o, boolean a0) throws Throwable {return o.setPlayBossMusic(a0);}
        public static net.minecraft.world.BossEvent func_186743_c(net.minecraft.world.BossEvent o, boolean a0) throws Throwable {return o.setCreateWorldFog(a0);}
        public static java.util.UUID func_186737_d(net.minecraft.world.BossEvent o) throws Throwable {return o.getId();}
        public static net.minecraft.network.chat.Component func_186744_e(net.minecraft.world.BossEvent o) throws Throwable {return o.getName();}
        public static net.minecraft.world.BossEvent.BossBarColor func_186736_g(net.minecraft.world.BossEvent o) throws Throwable {return o.getColor();}
        public static net.minecraft.world.BossEvent.BossBarOverlay func_186740_h(net.minecraft.world.BossEvent o) throws Throwable {return o.getOverlay();}
        public static boolean func_186734_i(net.minecraft.world.BossEvent o) throws Throwable {return o.shouldDarkenScreen();}
        public static boolean func_186747_j(net.minecraft.world.BossEvent o) throws Throwable {return o.shouldPlayBossMusic();}
        public static boolean func_186748_k(net.minecraft.world.BossEvent o) throws Throwable {return o.shouldCreateWorldFog();}
    }

    public static final class world_Clearable {
        public static void func_174888_l(net.minecraft.world.Clearable o) throws Throwable {o.clearContent();}
    }

    public static final class world_CompoundContainer {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.CompoundContainer o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.CompoundContainer o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.CompoundContainer o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static boolean func_90010_a(net.minecraft.world.CompoundContainer o, net.minecraft.world.Container a0) throws Throwable {return o.contains(a0);}
        public static boolean func_70300_a(net.minecraft.world.CompoundContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.CompoundContainer o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static boolean func_94041_b(net.minecraft.world.CompoundContainer o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.canPlaceItem(a0, a1);}
        public static boolean func_191420_l(net.minecraft.world.CompoundContainer o) throws Throwable {return o.isEmpty();}
        public static void func_174886_c(net.minecraft.world.CompoundContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.stopOpen(a0);}
        public static void func_174889_b(net.minecraft.world.CompoundContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.startOpen(a0);}
        public static int func_70297_j_(net.minecraft.world.CompoundContainer o) throws Throwable {return o.getMaxStackSize();}
        public static void func_70296_d(net.minecraft.world.CompoundContainer o) throws Throwable {o.setChanged();}
        public static void func_174888_l(net.minecraft.world.CompoundContainer o) throws Throwable {o.clearContent();}
        public static int func_70302_i_(net.minecraft.world.CompoundContainer o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_Container {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.Container o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.Container o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.Container o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static boolean func_70300_a(net.minecraft.world.Container o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.Container o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static boolean func_94041_b(net.minecraft.world.Container o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.canPlaceItem(a0, a1);}
        public static boolean func_191420_l(net.minecraft.world.Container o) throws Throwable {return o.isEmpty();}
        public static void func_174886_c(net.minecraft.world.Container o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.stopOpen(a0);}
        public static void func_174889_b(net.minecraft.world.Container o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.startOpen(a0);}
        public static int func_70297_j_(net.minecraft.world.Container o) throws Throwable {return o.getMaxStackSize();}
        public static void func_70296_d(net.minecraft.world.Container o) throws Throwable {o.setChanged();}
        public static int func_70302_i_(net.minecraft.world.Container o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_ContainerHelper_S {
        public static net.minecraft.world.item.ItemStack func_188383_a(java.util.List a0, int a1) throws Throwable {return net.minecraft.world.ContainerHelper.takeItem(a0, a1);}
        public static net.minecraft.world.item.ItemStack func_188382_a(java.util.List a0, int a1, int a2) throws Throwable {return net.minecraft.world.ContainerHelper.removeItem(a0, a1, a2);}
    }

    public static final class world_ContainerListener {
        public static void func_76316_a(net.minecraft.world.ContainerListener o, net.minecraft.world.Container a0) throws Throwable {o.containerChanged(a0);}
    }

    public static final class world_Containers_S {
        public static void func_180173_a(net.minecraft.world.level.Level a0, double a1, double a2, double a3, net.minecraft.world.item.ItemStack a4) throws Throwable {net.minecraft.world.Containers.dropItemStack(a0, a1, a2, a3, a4);}
        public static void func_180176_a(net.minecraft.world.level.Level a0, net.minecraft.world.entity.Entity a1, net.minecraft.world.Container a2) throws Throwable {net.minecraft.world.Containers.dropContents(a0, a1, a2);}
        public static void func_180175_a(net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.Container a2) throws Throwable {net.minecraft.world.Containers.dropContents(a0, a1, a2);}
    }

    public static final class world_Difficulty {
        public static int func_151525_a(net.minecraft.world.Difficulty o) throws Throwable {return o.getId();}
        public static java.lang.String func_151526_b(net.minecraft.world.Difficulty o) throws Throwable {return o.getKey();}
    }

    public static final class world_Difficulty_S {
        public static net.minecraft.world.Difficulty func_151523_a(int a0) throws Throwable {return net.minecraft.world.Difficulty.byId(a0);}
    }

    public static final class world_DifficultyInstance {
        public static boolean func_193845_a(net.minecraft.world.DifficultyInstance o, float a0) throws Throwable {return o.isHarderThan(a0);}
        public static float func_180168_b(net.minecraft.world.DifficultyInstance o) throws Throwable {return o.getEffectiveDifficulty();}
        public static float func_180170_c(net.minecraft.world.DifficultyInstance o) throws Throwable {return o.getSpecialMultiplier();}
    }

    public static final class world_InteractionResultHolder {
        public static net.minecraft.world.InteractionResult func_188397_a(net.minecraft.world.InteractionResultHolder o) throws Throwable {return o.getResult();}
        public static java.lang.Object func_188398_b(net.minecraft.world.InteractionResultHolder o) throws Throwable {return o.getObject();}
    }

    public static final class world_LockCode {
        public static void func_180157_a(net.minecraft.world.LockCode o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.addToTag(a0);}
    }

    public static final class world_LockCode_S {
        public static net.minecraft.world.LockCode field_180162_a() {return net.minecraft.world.LockCode.NO_LOCK;}
        public static net.minecraft.world.LockCode func_180158_b(net.minecraft.nbt.CompoundTag a0) throws Throwable {return net.minecraft.world.LockCode.fromTag(a0);}
    }

    public static final class world_MenuProvider {
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.MenuProvider o) throws Throwable {return o.getDisplayName();}
    }

    public static final class world_Nameable {
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.Nameable o) throws Throwable {return o.getDisplayName();}
        public static boolean func_145818_k_(net.minecraft.world.Nameable o) throws Throwable {return o.hasCustomName();}
    }

    public static final class world_SimpleContainer {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.SimpleContainer o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.SimpleContainer o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.SimpleContainer o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static void func_110134_a(net.minecraft.world.SimpleContainer o, net.minecraft.world.ContainerListener a0) throws Throwable {o.addListener(a0);}
        public static boolean func_70300_a(net.minecraft.world.SimpleContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_194018_a(net.minecraft.world.SimpleContainer o, net.minecraft.world.entity.player.StackedContents a0) throws Throwable {o.fillStackedContents(a0);}
        public static net.minecraft.world.item.ItemStack func_174894_a(net.minecraft.world.SimpleContainer o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.addItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.SimpleContainer o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static void func_110132_b(net.minecraft.world.SimpleContainer o, net.minecraft.world.ContainerListener a0) throws Throwable {o.removeListener(a0);}
        public static boolean func_191420_l(net.minecraft.world.SimpleContainer o) throws Throwable {return o.isEmpty();}
        public static void func_70296_d(net.minecraft.world.SimpleContainer o) throws Throwable {o.setChanged();}
        public static void func_174888_l(net.minecraft.world.SimpleContainer o) throws Throwable {o.clearContent();}
        public static int func_70302_i_(net.minecraft.world.SimpleContainer o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_SimpleMenuProvider {
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.SimpleMenuProvider o) throws Throwable {return o.getDisplayName();}
    }

    public static final class world_WorldlyContainer {
        public static boolean func_180462_a(net.minecraft.world.WorldlyContainer o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canPlaceItemThroughFace(a0, a1, a2);}
        public static int[] func_180463_a(net.minecraft.world.WorldlyContainer o, net.minecraft.core.Direction a0) throws Throwable {return o.getSlotsForFace(a0);}
        public static boolean func_180461_b(net.minecraft.world.WorldlyContainer o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canTakeItemThroughFace(a0, a1, a2);}
    }

    public static final class world_damagesource_CombatRules_S {
        public static float func_188401_b(float a0, float a1) throws Throwable {return net.minecraft.world.damagesource.CombatRules.getDamageAfterMagicAbsorb(a0, a1);}
    }

    public static final class world_damagesource_CombatTracker {
        public static net.minecraft.network.chat.Component func_151521_b(net.minecraft.world.damagesource.CombatTracker o) throws Throwable {return o.getDeathMessage();}
        public static int func_180134_f(net.minecraft.world.damagesource.CombatTracker o) throws Throwable {return o.getCombatDuration();}
        public static void func_94549_h(net.minecraft.world.damagesource.CombatTracker o) throws Throwable {o.recheckStatus();}
    }

    public static final class world_damagesource_DamageSource {
        public static net.minecraft.network.chat.Component func_151519_b(net.minecraft.world.damagesource.DamageSource o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {return o.getLocalizedDeathMessage(a0);}
        public static float func_76345_d(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.getFoodExhaustion();}
        public static net.minecraft.world.entity.Entity func_76364_f(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.getDirectEntity();}
        public static net.minecraft.world.entity.Entity func_76346_g(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.getEntity();}
        public static java.lang.String func_76355_l(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.getMsgId();}
        public static boolean func_76350_n(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.scalesWithDifficulty();}
        public static boolean func_180136_u(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.isCreativePlayer();}
        public static net.minecraft.world.phys.Vec3 func_188404_v(net.minecraft.world.damagesource.DamageSource o) throws Throwable {return o.getSourcePosition();}
    }

    public static final class world_effect_InstantenousMobEffect {
        public static boolean func_76403_b(net.minecraft.world.effect.InstantenousMobEffect o) throws Throwable {return o.isInstantenous();}
    }

    public static final class world_effect_MobEffect {
        public static boolean func_76403_b(net.minecraft.world.effect.MobEffect o) throws Throwable {return o.isInstantenous();}
        public static void func_180793_a(net.minecraft.world.effect.MobEffect o, net.minecraft.world.entity.Entity a0, net.minecraft.world.entity.Entity a1, net.minecraft.world.entity.LivingEntity a2, int a3, double a4) throws Throwable {o.applyInstantenousEffect(a0, a1, a2, a3, a4);}
        public static boolean func_76394_a(net.minecraft.world.effect.MobEffect o, net.minecraft.world.entity.LivingEntity a0, int a1) throws Throwable {return o.applyEffectTick(a0, a1);}
        public static java.lang.String func_76393_a(net.minecraft.world.effect.MobEffect o) throws Throwable {return o.getDescriptionId();}
        public static int func_76401_j(net.minecraft.world.effect.MobEffect o) throws Throwable {return o.getColor();}
        public static boolean func_188408_i(net.minecraft.world.effect.MobEffect o) throws Throwable {return o.isBeneficial();}
    }

    public static final class world_effect_MobEffectInstance {
        public static net.minecraft.core.Holder func_188419_a(net.minecraft.world.effect.MobEffectInstance o) throws Throwable {return o.getEffect();}
        public static boolean func_76455_a(net.minecraft.world.effect.MobEffectInstance o, net.minecraft.world.entity.LivingEntity a0, java.lang.Runnable a1) throws Throwable {return o.tick(a0, a1);}
        public static int func_76459_b(net.minecraft.world.effect.MobEffectInstance o) throws Throwable {return o.getDuration();}
        public static int func_76458_c(net.minecraft.world.effect.MobEffectInstance o) throws Throwable {return o.getAmplifier();}
        public static boolean func_82720_e(net.minecraft.world.effect.MobEffectInstance o) throws Throwable {return o.isAmbient();}
        public static boolean func_188418_e(net.minecraft.world.effect.MobEffectInstance o) throws Throwable {return o.isVisible();}
        public static java.lang.String func_76453_d(net.minecraft.world.effect.MobEffectInstance o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_effect_MobEffectInstance_S {
        public static net.minecraft.world.effect.MobEffectInstance func_82722_b(net.minecraft.nbt.CompoundTag a0) throws Throwable {return net.minecraft.world.effect.MobEffectInstance.load(a0);}
    }

    public static final class world_effect_MobEffects_S {
        public static net.minecraft.core.Holder field_76424_c() {return net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED;}
        public static net.minecraft.core.Holder field_76421_d() {return net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;}
        public static net.minecraft.core.Holder field_76422_e() {return net.minecraft.world.effect.MobEffects.DIG_SPEED;}
        public static net.minecraft.core.Holder field_76419_f() {return net.minecraft.world.effect.MobEffects.DIG_SLOWDOWN;}
        public static net.minecraft.core.Holder field_76420_g() {return net.minecraft.world.effect.MobEffects.DAMAGE_BOOST;}
        public static net.minecraft.core.Holder field_76432_h() {return net.minecraft.world.effect.MobEffects.HEAL;}
        public static net.minecraft.core.Holder field_76433_i() {return net.minecraft.world.effect.MobEffects.HARM;}
        public static net.minecraft.core.Holder field_76430_j() {return net.minecraft.world.effect.MobEffects.JUMP;}
        public static net.minecraft.core.Holder field_76431_k() {return net.minecraft.world.effect.MobEffects.CONFUSION;}
        public static net.minecraft.core.Holder field_76428_l() {return net.minecraft.world.effect.MobEffects.REGENERATION;}
        public static net.minecraft.core.Holder field_76429_m() {return net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE;}
        public static net.minecraft.core.Holder field_76426_n() {return net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE;}
        public static net.minecraft.core.Holder field_76427_o() {return net.minecraft.world.effect.MobEffects.WATER_BREATHING;}
        public static net.minecraft.core.Holder field_76441_p() {return net.minecraft.world.effect.MobEffects.INVISIBILITY;}
        public static net.minecraft.core.Holder field_76440_q() {return net.minecraft.world.effect.MobEffects.BLINDNESS;}
        public static net.minecraft.core.Holder field_76439_r() {return net.minecraft.world.effect.MobEffects.NIGHT_VISION;}
        public static net.minecraft.core.Holder field_76438_s() {return net.minecraft.world.effect.MobEffects.HUNGER;}
        public static net.minecraft.core.Holder field_76437_t() {return net.minecraft.world.effect.MobEffects.WEAKNESS;}
        public static net.minecraft.core.Holder field_76436_u() {return net.minecraft.world.effect.MobEffects.POISON;}
        public static net.minecraft.core.Holder field_82731_v() {return net.minecraft.world.effect.MobEffects.WITHER;}
        public static net.minecraft.core.Holder field_180152_w() {return net.minecraft.world.effect.MobEffects.HEALTH_BOOST;}
        public static net.minecraft.core.Holder field_76444_x() {return net.minecraft.world.effect.MobEffects.ABSORPTION;}
        public static net.minecraft.core.Holder field_76443_y() {return net.minecraft.world.effect.MobEffects.SATURATION;}
        public static net.minecraft.core.Holder field_188423_x() {return net.minecraft.world.effect.MobEffects.GLOWING;}
        public static net.minecraft.core.Holder field_188424_y() {return net.minecraft.world.effect.MobEffects.LEVITATION;}
        public static net.minecraft.core.Holder field_188425_z() {return net.minecraft.world.effect.MobEffects.LUCK;}
        public static net.minecraft.core.Holder field_189112_A() {return net.minecraft.world.effect.MobEffects.UNLUCK;}
    }

    public static final class world_entity_AreaEffectCloud {
        public static void func_184483_a(net.minecraft.world.entity.AreaEffectCloud o, float a0) throws Throwable {o.setRadius(a0);}
        public static void func_184496_a(net.minecraft.world.entity.AreaEffectCloud o, net.minecraft.world.effect.MobEffectInstance a0) throws Throwable {o.addEffect(a0);}
        public static void func_184481_a(net.minecraft.world.entity.AreaEffectCloud o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setOwner(a0);}
        public static void func_184206_a(net.minecraft.world.entity.AreaEffectCloud o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_184495_b(net.minecraft.world.entity.AreaEffectCloud o, float a0) throws Throwable {o.setRadiusOnUse(a0);}
        public static void func_184486_b(net.minecraft.world.entity.AreaEffectCloud o, int a0) throws Throwable {o.setDuration(a0);}
        public static void func_184487_c(net.minecraft.world.entity.AreaEffectCloud o, float a0) throws Throwable {o.setRadiusPerTick(a0);}
        public static void func_184485_d(net.minecraft.world.entity.AreaEffectCloud o, int a0) throws Throwable {o.setWaitTime(a0);}
        public static float func_184490_j(net.minecraft.world.entity.AreaEffectCloud o) throws Throwable {return o.getRadius();}
        public static void func_70071_h_(net.minecraft.world.entity.AreaEffectCloud o) throws Throwable {o.tick();}
        public static boolean func_184497_n(net.minecraft.world.entity.AreaEffectCloud o) throws Throwable {return o.isWaiting();}
        public static int func_184489_o(net.minecraft.world.entity.AreaEffectCloud o) throws Throwable {return o.getDuration();}
        public static net.minecraft.world.entity.LivingEntity func_184494_w(net.minecraft.world.entity.AreaEffectCloud o) throws Throwable {return o.getOwner();}
        public static net.minecraft.world.level.material.PushReaction func_184192_z(net.minecraft.world.entity.AreaEffectCloud o) throws Throwable {return o.getPistonPushReaction();}
    }

    public static final class world_entity_Entity {
        public static boolean field_70156_m(net.minecraft.world.entity.Entity o) {return o.blocksBuilding;}
        public static void field_70156_m(net.minecraft.world.entity.Entity o, boolean v) {o.blocksBuilding = v;}
        public static double field_70169_q(net.minecraft.world.entity.Entity o) {return o.xo;}
        public static void field_70169_q(net.minecraft.world.entity.Entity o, double v) {o.xo = v;}
        public static double field_70167_r(net.minecraft.world.entity.Entity o) {return o.yo;}
        public static void field_70167_r(net.minecraft.world.entity.Entity o, double v) {o.yo = v;}
        public static double field_70166_s(net.minecraft.world.entity.Entity o) {return o.zo;}
        public static void field_70166_s(net.minecraft.world.entity.Entity o, double v) {o.zo = v;}
        public static float field_70126_B(net.minecraft.world.entity.Entity o) {return o.yRotO;}
        public static void field_70126_B(net.minecraft.world.entity.Entity o, float v) {o.yRotO = v;}
        public static float field_70127_C(net.minecraft.world.entity.Entity o) {return o.xRotO;}
        public static void field_70127_C(net.minecraft.world.entity.Entity o, float v) {o.xRotO = v;}
        public static boolean field_70123_F(net.minecraft.world.entity.Entity o) {return o.horizontalCollision;}
        public static void field_70123_F(net.minecraft.world.entity.Entity o, boolean v) {o.horizontalCollision = v;}
        public static boolean field_70124_G(net.minecraft.world.entity.Entity o) {return o.verticalCollision;}
        public static void field_70124_G(net.minecraft.world.entity.Entity o, boolean v) {o.verticalCollision = v;}
        public static boolean field_70133_I(net.minecraft.world.entity.Entity o) {return o.hurtMarked;}
        public static void field_70133_I(net.minecraft.world.entity.Entity o, boolean v) {o.hurtMarked = v;}
        public static float field_70141_P(net.minecraft.world.entity.Entity o) {return o.walkDistO;}
        public static void field_70141_P(net.minecraft.world.entity.Entity o, float v) {o.walkDistO = v;}
        public static float field_70140_Q(net.minecraft.world.entity.Entity o) {return o.walkDist;}
        public static void field_70140_Q(net.minecraft.world.entity.Entity o, float v) {o.walkDist = v;}
        public static float field_82151_R(net.minecraft.world.entity.Entity o) {return o.moveDist;}
        public static void field_82151_R(net.minecraft.world.entity.Entity o, float v) {o.moveDist = v;}
        public static float field_70143_R(net.minecraft.world.entity.Entity o) {return o.fallDistance;}
        public static void field_70143_R(net.minecraft.world.entity.Entity o, float v) {o.fallDistance = v;}
        public static double field_70142_S(net.minecraft.world.entity.Entity o) {return o.xOld;}
        public static void field_70142_S(net.minecraft.world.entity.Entity o, double v) {o.xOld = v;}
        public static double field_70137_T(net.minecraft.world.entity.Entity o) {return o.yOld;}
        public static void field_70137_T(net.minecraft.world.entity.Entity o, double v) {o.yOld = v;}
        public static double field_70136_U(net.minecraft.world.entity.Entity o) {return o.zOld;}
        public static void field_70136_U(net.minecraft.world.entity.Entity o, double v) {o.zOld = v;}
        public static boolean field_70145_X(net.minecraft.world.entity.Entity o) {return o.noPhysics;}
        public static void field_70145_X(net.minecraft.world.entity.Entity o, boolean v) {o.noPhysics = v;}
        public static int field_70173_aa(net.minecraft.world.entity.Entity o) {return o.tickCount;}
        public static void field_70173_aa(net.minecraft.world.entity.Entity o, int v) {o.tickCount = v;}
        public static int field_70172_ad(net.minecraft.world.entity.Entity o) {return o.invulnerableTime;}
        public static void field_70172_ad(net.minecraft.world.entity.Entity o, int v) {o.invulnerableTime = v;}
        public static boolean field_70158_ak(net.minecraft.world.entity.Entity o) {return o.noCulling;}
        public static void field_70158_ak(net.minecraft.world.entity.Entity o, boolean v) {o.noCulling = v;}
        public static boolean field_70160_al(net.minecraft.world.entity.Entity o) {return o.hasImpulse;}
        public static void field_70160_al(net.minecraft.world.entity.Entity o, boolean v) {o.hasImpulse = v;}
        public static void func_70103_a(net.minecraft.world.entity.Entity o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70112_a(net.minecraft.world.entity.Entity o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70634_a(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {o.teleportTo(a0, a1, a2);}
        public static void func_70080_a(net.minecraft.world.entity.Entity o, double a0, double a1, double a2, float a3, float a4) throws Throwable {o.absMoveTo(a0, a1, a2, a3, a4);}
        public static boolean func_174827_a(net.minecraft.world.entity.Entity o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {return o.broadcastToPlayer(a0);}
        public static void func_184185_a(net.minecraft.world.entity.Entity o, net.minecraft.sounds.SoundEvent a0, float a1, float a2) throws Throwable {o.playSound(a0, a1, a2);}
        public static boolean func_70097_a(net.minecraft.world.entity.Entity o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_191956_a(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0, int a1, net.minecraft.world.damagesource.DamageSource a2) throws Throwable {o.awardKillScore(a0, a1, a2);}
        public static boolean func_184205_a(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0, boolean a1) throws Throwable {return o.startRiding(a0, a1);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static net.minecraft.world.InteractionResult func_184199_a(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.phys.Vec3 a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.interactAt(a0, a1, a2);}
        public static net.minecraft.world.entity.item.ItemEntity func_70099_a(net.minecraft.world.entity.Entity o, net.minecraft.world.item.ItemStack a0, float a1) throws Throwable {return o.spawnAtLocation(a0, a1);}
        public static boolean func_174816_a(net.minecraft.world.entity.Entity o, net.minecraft.world.level.Explosion a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, float a4) throws Throwable {return o.shouldBlockExplode(a0, a1, a2, a3, a4);}
        public static float func_180428_a(net.minecraft.world.entity.Entity o, net.minecraft.world.level.Explosion a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.material.FluidState a4, float a5) throws Throwable {return o.getBlockExplosionResistance(a0, a1, a2, a3, a4, a5);}
        public static float func_184217_a(net.minecraft.world.entity.Entity o, net.minecraft.world.level.block.Mirror a0) throws Throwable {return o.mirror(a0);}
        public static float func_184229_a(net.minecraft.world.entity.Entity o, net.minecraft.world.level.block.Rotation a0) throws Throwable {return o.rotate(a0);}
        public static void func_174826_a(net.minecraft.world.entity.Entity o, net.minecraft.world.phys.AABB a0) throws Throwable {o.setBoundingBox(a0);}
        public static boolean func_184194_a(net.minecraft.world.entity.Entity o, net.minecraft.world.scores.Team a0) throws Throwable {return o.isAlliedTo(a0);}
        public static void func_174828_a(net.minecraft.world.entity.Entity o, net.minecraft.core.BlockPos a0, float a1, float a2) throws Throwable {o.moveTo(a0, a1, a2);}
        public static boolean func_184211_a(net.minecraft.world.entity.Entity o, java.lang.String a0) throws Throwable {return o.addTag(a0);}
        public static void func_85029_a(net.minecraft.world.entity.Entity o, net.minecraft.CrashReportCategory a0) throws Throwable {o.fillCrashReportCategory(a0);}
        public static void func_184206_a(net.minecraft.world.entity.Entity o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70012_b(net.minecraft.world.entity.Entity o, double a0, double a1, double a2, float a3, float a4) throws Throwable {o.moveTo(a0, a1, a2, a3, a4);}
        public static void func_184178_b(net.minecraft.world.entity.Entity o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.startSeenByPlayer(a0);}
        public static boolean func_180431_b(net.minecraft.world.entity.Entity o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {return o.isInvulnerableTo(a0);}
        public static boolean func_184197_b(net.minecraft.world.entity.Entity o, java.lang.String a0) throws Throwable {return o.removeTag(a0);}
        public static net.minecraft.world.phys.Vec3 func_174806_f(net.minecraft.world.entity.Entity o, float a0, float a1) throws Throwable {return o.calculateViewVector(a0, a1);}
        public static void func_184203_c(net.minecraft.world.entity.Entity o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.stopSeenByPlayer(a0);}
        public static boolean func_98034_c(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.isInvisibleTo(a0);}
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.entity.Entity o) throws Throwable {return o.getDisplayName();}
        public static void func_70107_b(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {o.setPos(a0, a1, a2);}
        public static boolean func_70039_c(net.minecraft.world.entity.Entity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {return o.save(a0);}
        public static void func_174810_b(net.minecraft.world.entity.Entity o, boolean a0) throws Throwable {o.setSilent(a0);}
        public static boolean func_70038_c(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {return o.isFree(a0, a1, a2);}
        public static void func_145769_d(net.minecraft.world.entity.Entity o, int a0) throws Throwable {o.setId(a0);}
        public static net.minecraft.nbt.CompoundTag func_189511_e(net.minecraft.world.entity.Entity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {return o.saveWithoutId(a0);}
        public static void func_189654_d(net.minecraft.world.entity.Entity o, boolean a0) throws Throwable {o.setNoGravity(a0);}
        public static net.minecraft.world.phys.Vec3 func_70676_i(net.minecraft.world.entity.Entity o, float a0) throws Throwable {return o.getViewVector(a0);}
        public static void func_70020_e(net.minecraft.world.entity.Entity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.load(a0);}
        public static float func_70032_d(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.distanceTo(a0);}
        public static void func_70031_b(net.minecraft.world.entity.Entity o, boolean a0) throws Throwable {o.setSprinting(a0);}
        public static double func_70092_e(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {return o.distanceToSqr(a0, a1, a2);}
        public static double func_70068_e(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.distanceToSqr(a0);}
        public static void func_70024_g(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {o.push(a0, a1, a2);}
        public static void func_70108_f(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.push(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.Entity o) throws Throwable {o.tick();}
        public static boolean func_145770_h(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {return o.shouldRender(a0, a1, a2);}
        public static net.minecraft.world.phys.Vec3 func_174824_e(net.minecraft.world.entity.Entity o, float a0) throws Throwable {return o.getEyePosition(a0);}
        public static void func_70050_g(net.minecraft.world.entity.Entity o, int a0) throws Throwable {o.setAirSupply(a0);}
        public static void func_82142_c(net.minecraft.world.entity.Entity o, boolean a0) throws Throwable {o.setInvisible(a0);}
        public static void func_70016_h(net.minecraft.world.entity.Entity o, double a0, double a1, double a2) throws Throwable {o.lerpMotion(a0, a1, a2);}
        public static void func_184232_k(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.positionRider(a0);}
        public static void func_184210_p(net.minecraft.world.entity.Entity o) throws Throwable {o.stopRiding();}
        public static void func_184190_l(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.onPassengerTurned(a0);}
        public static void func_70034_d(net.minecraft.world.entity.Entity o, float a0) throws Throwable {o.setYHeadRot(a0);}
        public static boolean func_184220_m(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.startRiding(a0);}
        public static void func_184224_h(net.minecraft.world.entity.Entity o, boolean a0) throws Throwable {o.setInvulnerable(a0);}
        public static void func_181013_g(net.minecraft.world.entity.Entity o, float a0) throws Throwable {o.setYBodyRot(a0);}
        public static void func_174805_g(net.minecraft.world.entity.Entity o, boolean a0) throws Throwable {o.setCustomNameVisible(a0);}
        public static boolean func_184191_r(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.isAlliedTo(a0);}
        public static boolean func_70028_i(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.is(a0);}
        public static boolean func_85031_j(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.skipAttackInteraction(a0);}
        public static void func_82149_j(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.copyPosition(a0);}
        public static void func_180432_n(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.restoreFrom(a0);}
        public static boolean func_184196_w(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.hasPassenger(a0);}
        public static boolean func_184223_x(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.isPassengerOfSameVehicle(a0);}
        public static boolean func_184215_y(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.hasIndirectPassenger(a0);}
        public static boolean func_145818_k_(net.minecraft.world.entity.Entity o) throws Throwable {return o.hasCustomName();}
        public static int func_145782_y(net.minecraft.world.entity.Entity o) throws Throwable {return o.getId();}
        public static java.util.Set func_184216_O(net.minecraft.world.entity.Entity o) throws Throwable {return o.getTags();}
        public static void func_174812_G(net.minecraft.world.entity.Entity o) throws Throwable {o.kill();}
        public static net.minecraft.network.syncher.SynchedEntityData func_184212_Q(net.minecraft.world.entity.Entity o) throws Throwable {return o.getEntityData();}
        public static void func_70030_z(net.minecraft.world.entity.Entity o) throws Throwable {o.baseTick();}
        public static void func_70044_A(net.minecraft.world.entity.Entity o) throws Throwable {o.lavaHurt();}
        public static void func_70066_B(net.minecraft.world.entity.Entity o) throws Throwable {o.clearFire();}
        public static boolean func_175149_v(net.minecraft.world.entity.Entity o) throws Throwable {return o.isSpectator();}
        public static void func_70100_b_(net.minecraft.world.entity.Entity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
        public static void func_184221_a(net.minecraft.world.entity.Entity o, java.util.UUID a0) throws Throwable {o.setUUID(a0);}
        public static boolean func_184198_c(net.minecraft.world.entity.Entity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {return o.saveAsPassenger(a0);}
        public static boolean func_174814_R(net.minecraft.world.entity.Entity o) throws Throwable {return o.isSilent();}
        public static boolean func_189652_ae(net.minecraft.world.entity.Entity o) throws Throwable {return o.isNoGravity();}
        public static boolean func_70090_H(net.minecraft.world.entity.Entity o) throws Throwable {return o.isInWater();}
        public static boolean func_70026_G(net.minecraft.world.entity.Entity o) throws Throwable {return o.isInWaterOrRain();}
        public static boolean func_180799_ab(net.minecraft.world.entity.Entity o) throws Throwable {return o.isInLava();}
        public static boolean func_70067_L(net.minecraft.world.entity.Entity o) throws Throwable {return o.isPickable();}
        public static boolean func_70104_M(net.minecraft.world.entity.Entity o) throws Throwable {return o.isPushable();}
        public static boolean func_70089_S(net.minecraft.world.entity.Entity o) throws Throwable {return o.isAlive();}
        public static boolean func_70094_T(net.minecraft.world.entity.Entity o) throws Throwable {return o.isInWall();}
        public static void func_70098_U(net.minecraft.world.entity.Entity o) throws Throwable {o.rideTick();}
        public static void func_184226_ay(net.minecraft.world.entity.Entity o) throws Throwable {o.ejectPassengers();}
        public static float func_70111_Y(net.minecraft.world.entity.Entity o) throws Throwable {return o.getPickRadius();}
        public static net.minecraft.world.phys.Vec3 func_70040_Z(net.minecraft.world.entity.Entity o) throws Throwable {return o.getLookAngle();}
        public static net.minecraft.world.phys.Vec2 func_189653_aC(net.minecraft.world.entity.Entity o) throws Throwable {return o.getRotationVector();}
        public static net.minecraft.world.phys.Vec3 func_189651_aD(net.minecraft.world.entity.Entity o) throws Throwable {return o.getForward();}
        public static int func_82147_ab(net.minecraft.world.entity.Entity o) throws Throwable {return o.getDimensionChangingDelay();}
        public static boolean func_70027_ad(net.minecraft.world.entity.Entity o) throws Throwable {return o.isOnFire();}
        public static boolean func_184218_aH(net.minecraft.world.entity.Entity o) throws Throwable {return o.isPassenger();}
        public static boolean func_184207_aI(net.minecraft.world.entity.Entity o) throws Throwable {return o.isVehicle();}
        public static boolean func_70051_ag(net.minecraft.world.entity.Entity o) throws Throwable {return o.isSprinting();}
        public static boolean func_82150_aj(net.minecraft.world.entity.Entity o) throws Throwable {return o.isInvisible();}
        public static net.minecraft.world.scores.PlayerTeam func_96124_cp(net.minecraft.world.entity.Entity o) throws Throwable {return o.getTeam();}
        public static int func_70086_ai(net.minecraft.world.entity.Entity o) throws Throwable {return o.getAirSupply();}
        public static float func_70079_am(net.minecraft.world.entity.Entity o) throws Throwable {return o.getYHeadRot();}
        public static boolean func_70075_an(net.minecraft.world.entity.Entity o) throws Throwable {return o.isAttackable();}
        public static boolean func_190530_aW(net.minecraft.world.entity.Entity o) throws Throwable {return o.isInvulnerable();}
        public static int func_82143_as(net.minecraft.world.entity.Entity o) throws Throwable {return o.getMaxFallDistance();}
        public static boolean func_145773_az(net.minecraft.world.entity.Entity o) throws Throwable {return o.isIgnoringBlockTriggers();}
        public static boolean func_90999_ad(net.minecraft.world.entity.Entity o) throws Throwable {return o.displayFireAnimation();}
        public static java.util.UUID func_110124_au(net.minecraft.world.entity.Entity o) throws Throwable {return o.getUUID();}
        public static java.lang.String func_189512_bd(net.minecraft.world.entity.Entity o) throws Throwable {return o.getStringUUID();}
        public static boolean func_96092_aw(net.minecraft.world.entity.Entity o) throws Throwable {return o.isPushedByFluid();}
        public static boolean func_174833_aM(net.minecraft.world.entity.Entity o) throws Throwable {return o.isCustomNameVisible();}
        public static boolean func_94059_bO(net.minecraft.world.entity.Entity o) throws Throwable {return o.shouldShowName();}
        public static net.minecraft.core.Direction func_174811_aO(net.minecraft.world.entity.Entity o) throws Throwable {return o.getDirection();}
        public static net.minecraft.core.Direction func_184172_bi(net.minecraft.world.entity.Entity o) throws Throwable {return o.getMotionDirection();}
        public static net.minecraft.world.phys.AABB func_174813_aQ(net.minecraft.world.entity.Entity o) throws Throwable {return o.getBoundingBox();}
        public static net.minecraft.world.phys.AABB func_184177_bl(net.minecraft.world.entity.Entity o) throws Throwable {return o.getBoundingBoxForCulling();}
        public static float func_70047_e(net.minecraft.world.entity.Entity o) throws Throwable {return o.getEyeHeight();}
        public static net.minecraft.world.level.Level func_130014_f_(net.minecraft.world.entity.Entity o) throws Throwable {return o.getCommandSenderWorld();}
        public static net.minecraft.server.MinecraftServer func_184102_h(net.minecraft.world.entity.Entity o) throws Throwable {return o.getServer();}
        public static boolean func_184213_bq(net.minecraft.world.entity.Entity o) throws Throwable {return o.onlyOpCanSetNbt();}
        public static net.minecraft.world.entity.LivingEntity func_184179_bs(net.minecraft.world.entity.Entity o) throws Throwable {return o.getControllingPassenger();}
        public static java.util.List func_184188_bt(net.minecraft.world.entity.Entity o) throws Throwable {return o.getPassengers();}
        public static java.lang.Iterable func_184182_bu(net.minecraft.world.entity.Entity o) throws Throwable {return o.getIndirectPassengers();}
        public static net.minecraft.world.entity.Entity func_184208_bv(net.minecraft.world.entity.Entity o) throws Throwable {return o.getRootVehicle();}
        public static boolean func_184186_bw(net.minecraft.world.entity.Entity o) throws Throwable {return o.isControlledByLocalInstance();}
        public static net.minecraft.world.entity.Entity func_184187_bx(net.minecraft.world.entity.Entity o) throws Throwable {return o.getVehicle();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.Entity o) throws Throwable {return o.getSoundSource();}
        public static void func_70623_bb(net.minecraft.world.entity.Entity o) throws Throwable {o.checkDespawn();}
        public static net.minecraft.world.level.material.PushReaction func_184192_z(net.minecraft.world.entity.Entity o) throws Throwable {return o.getPistonPushReaction();}
    }

    public static final class world_entity_Entity_S {
        public static void func_184227_b(double a0) throws Throwable {net.minecraft.world.entity.Entity.setViewScale(a0);}
        public static double func_184183_bd() throws Throwable {return net.minecraft.world.entity.Entity.getViewScale();}
    }

    public static final class world_entity_EntitySelector_S {
        public static java.util.function.Predicate field_94557_a() {return net.minecraft.world.entity.EntitySelector.ENTITY_STILL_ALIVE;}
        public static java.util.function.Predicate field_152785_b() {return net.minecraft.world.entity.EntitySelector.ENTITY_NOT_BEING_RIDDEN;}
        public static java.util.function.Predicate field_96566_b() {return net.minecraft.world.entity.EntitySelector.CONTAINER_ENTITY_SELECTOR;}
        public static java.util.function.Predicate field_188444_d() {return net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR;}
        public static java.util.function.Predicate field_180132_d() {return net.minecraft.world.entity.EntitySelector.NO_SPECTATORS;}
        public static java.util.function.Predicate func_188443_a(double a0, double a1, double a2, double a3) throws Throwable {return net.minecraft.world.entity.EntitySelector.withinDistance(a0, a1, a2, a3);}
    }

    public static final class world_entity_EquipmentSlot {
        public static net.minecraft.world.entity.EquipmentSlot.Type func_188453_a(net.minecraft.world.entity.EquipmentSlot o) throws Throwable {return o.getType();}
        public static int func_188454_b(net.minecraft.world.entity.EquipmentSlot o) throws Throwable {return o.getIndex();}
        public static int func_188452_c(net.minecraft.world.entity.EquipmentSlot o) throws Throwable {return o.getFilterFlag();}
        public static java.lang.String func_188450_d(net.minecraft.world.entity.EquipmentSlot o) throws Throwable {return o.getName();}
    }

    public static final class world_entity_EquipmentSlot_S {
        public static net.minecraft.world.entity.EquipmentSlot func_188451_a(java.lang.String a0) throws Throwable {return net.minecraft.world.entity.EquipmentSlot.byName(a0);}
    }

    public static final class world_entity_ExperienceOrb {
        public static boolean func_70097_a(net.minecraft.world.entity.ExperienceOrb o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.ExperienceOrb o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static int func_70526_d(net.minecraft.world.entity.ExperienceOrb o) throws Throwable {return o.getValue();}
        public static int func_70528_g(net.minecraft.world.entity.ExperienceOrb o) throws Throwable {return o.getIcon();}
        public static void func_70071_h_(net.minecraft.world.entity.ExperienceOrb o) throws Throwable {o.tick();}
        public static void func_70100_b_(net.minecraft.world.entity.ExperienceOrb o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
        public static boolean func_70075_an(net.minecraft.world.entity.ExperienceOrb o) throws Throwable {return o.isAttackable();}
    }

    public static final class world_entity_ExperienceOrb_S {
        public static int func_70527_a(int a0) throws Throwable {return net.minecraft.world.entity.ExperienceOrb.getExperienceValue(a0);}
    }

    public static final class world_entity_FlyingMob {
        public static boolean func_70617_f_(net.minecraft.world.entity.FlyingMob o) throws Throwable {return o.onClimbable();}
    }

    public static final class world_entity_HumanoidArm {
        public static net.minecraft.world.entity.HumanoidArm func_188468_a(net.minecraft.world.entity.HumanoidArm o) throws Throwable {return o.getOpposite();}
    }

    public static final class world_entity_ItemSteerable {
        public static boolean func_184762_da(net.minecraft.world.entity.ItemSteerable o) throws Throwable {return o.boost();}
    }

    public static final class world_entity_LightningBolt {
        public static long field_70264_a(net.minecraft.world.entity.LightningBolt o) {return o.seed;}
        public static void field_70264_a(net.minecraft.world.entity.LightningBolt o, long v) {o.seed = v;}
        public static boolean func_70112_a(net.minecraft.world.entity.LightningBolt o, double a0) throws Throwable {return o.shouldRenderAtSqrDistance(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.LightningBolt o) throws Throwable {o.tick();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.LightningBolt o) throws Throwable {return o.getSoundSource();}
    }

    public static final class world_entity_LivingEntity {
        public static boolean field_82175_bq(net.minecraft.world.entity.LivingEntity o) {return o.swinging;}
        public static void field_82175_bq(net.minecraft.world.entity.LivingEntity o, boolean v) {o.swinging = v;}
        public static net.minecraft.world.InteractionHand field_184622_au(net.minecraft.world.entity.LivingEntity o) {return o.swingingArm;}
        public static void field_184622_au(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.InteractionHand v) {o.swingingArm = v;}
        public static int field_110158_av(net.minecraft.world.entity.LivingEntity o) {return o.swingTime;}
        public static void field_110158_av(net.minecraft.world.entity.LivingEntity o, int v) {o.swingTime = v;}
        public static int field_70720_be(net.minecraft.world.entity.LivingEntity o) {return o.removeArrowTime;}
        public static void field_70720_be(net.minecraft.world.entity.LivingEntity o, int v) {o.removeArrowTime = v;}
        public static int field_70737_aN(net.minecraft.world.entity.LivingEntity o) {return o.hurtTime;}
        public static void field_70737_aN(net.minecraft.world.entity.LivingEntity o, int v) {o.hurtTime = v;}
        public static int field_70738_aO(net.minecraft.world.entity.LivingEntity o) {return o.hurtDuration;}
        public static void field_70738_aO(net.minecraft.world.entity.LivingEntity o, int v) {o.hurtDuration = v;}
        public static int field_70725_aQ(net.minecraft.world.entity.LivingEntity o) {return o.deathTime;}
        public static void field_70725_aQ(net.minecraft.world.entity.LivingEntity o, int v) {o.deathTime = v;}
        public static float field_70732_aI(net.minecraft.world.entity.LivingEntity o) {return o.oAttackAnim;}
        public static void field_70732_aI(net.minecraft.world.entity.LivingEntity o, float v) {o.oAttackAnim = v;}
        public static float field_70733_aJ(net.minecraft.world.entity.LivingEntity o) {return o.attackAnim;}
        public static void field_70733_aJ(net.minecraft.world.entity.LivingEntity o, float v) {o.attackAnim = v;}
        public static int field_70771_an(net.minecraft.world.entity.LivingEntity o) {return o.invulnerableDuration;}
        public static float field_70769_ao(net.minecraft.world.entity.LivingEntity o) {return o.timeOffs;}
        public static float field_70770_ap(net.minecraft.world.entity.LivingEntity o) {return o.rotA;}
        public static float field_70761_aq(net.minecraft.world.entity.LivingEntity o) {return o.yBodyRot;}
        public static void field_70761_aq(net.minecraft.world.entity.LivingEntity o, float v) {o.yBodyRot = v;}
        public static float field_70760_ar(net.minecraft.world.entity.LivingEntity o) {return o.yBodyRotO;}
        public static void field_70760_ar(net.minecraft.world.entity.LivingEntity o, float v) {o.yBodyRotO = v;}
        public static float field_70759_as(net.minecraft.world.entity.LivingEntity o) {return o.yHeadRot;}
        public static void field_70759_as(net.minecraft.world.entity.LivingEntity o, float v) {o.yHeadRot = v;}
        public static float field_70758_at(net.minecraft.world.entity.LivingEntity o) {return o.yHeadRotO;}
        public static void field_70758_at(net.minecraft.world.entity.LivingEntity o, float v) {o.yHeadRotO = v;}
        public static float field_70702_br(net.minecraft.world.entity.LivingEntity o) {return o.xxa;}
        public static void field_70702_br(net.minecraft.world.entity.LivingEntity o, float v) {o.xxa = v;}
        public static float field_70701_bs(net.minecraft.world.entity.LivingEntity o) {return o.yya;}
        public static void field_70701_bs(net.minecraft.world.entity.LivingEntity o, float v) {o.yya = v;}
        public static float field_191988_bg(net.minecraft.world.entity.LivingEntity o) {return o.zza;}
        public static void field_191988_bg(net.minecraft.world.entity.LivingEntity o, float v) {o.zza = v;}
        public static void func_70103_a(net.minecraft.world.entity.LivingEntity o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_184609_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.InteractionHand a0) throws Throwable {o.swing(a0);}
        public static void func_184611_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.InteractionHand a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItemInHand(a0, a1);}
        public static void func_70645_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_71001_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.Entity a0, int a1) throws Throwable {o.take(a0, a1);}
        public static boolean func_190630_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.EquipmentSlot a0) throws Throwable {return o.hasItemInSlot(a0);}
        public static void func_184201_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.EquipmentSlot a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItemSlot(a0, a1);}
        public static void func_70604_c(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setLastHurtByMob(a0);}
        public static void func_191987_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.core.BlockPos a0, boolean a1) throws Throwable {o.setRecordPlayingNearby(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70691_i(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {o.heal(a0);}
        public static net.minecraft.world.item.ItemStack func_184586_b(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.InteractionHand a0) throws Throwable {return o.getItemInHand(a0);}
        public static net.minecraft.world.item.ItemStack func_184582_a(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.EquipmentSlot a0) throws Throwable {return o.getItemBySlot(a0);}
        public static void func_70606_j(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {o.setHealth(a0);}
        public static void func_184598_c(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.InteractionHand a0) throws Throwable {o.startUsingItem(a0);}
        public static boolean func_70687_e(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.effect.MobEffectInstance a0) throws Throwable {return o.canBeAffected(a0);}
        public static void func_152111_bt(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.onEnterCombat();}
        public static boolean func_184583_d(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {return o.isDamageSourceBlocked(a0);}
        public static void func_70031_b(net.minecraft.world.entity.LivingEntity o, boolean a0) throws Throwable {o.setSprinting(a0);}
        public static void func_152112_bu(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.onLeaveCombat();}
        public static void func_70108_f(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.push(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.aiStep();}
        public static void func_184210_p(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.stopRiding();}
        public static void func_70034_d(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {o.setYHeadRot(a0);}
        public static void func_181013_g(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {o.setYBodyRot(a0);}
        public static void func_70637_d(net.minecraft.world.entity.LivingEntity o, boolean a0) throws Throwable {o.setJumping(a0);}
        public static void func_85034_r(net.minecraft.world.entity.LivingEntity o, int a0) throws Throwable {o.setArrowCount(a0);}
        public static void func_70659_e(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {o.setSpeed(a0);}
        public static float func_70678_g(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {return o.getAttackAnim(a0);}
        public static void func_110149_m(net.minecraft.world.entity.LivingEntity o, float a0) throws Throwable {o.setAbsorptionAmount(a0);}
        public static void func_130011_c(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.Entity a0) throws Throwable {o.setLastHurtMob(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.LivingEntity o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static void func_174812_G(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.kill();}
        public static void func_70030_z(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.baseTick();}
        public static boolean func_70067_L(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isPickable();}
        public static boolean func_70104_M(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isPushable();}
        public static boolean func_70089_S(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isAlive();}
        public static boolean func_70094_T(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isInWall();}
        public static void func_70098_U(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.rideTick();}
        public static java.lang.Iterable func_184193_aE(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getArmorSlots();}
        public static float func_70079_am(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getYHeadRot();}
        public static boolean func_94059_bO(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.shouldShowName();}
        public static net.minecraft.world.phys.AABB func_184177_bl(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getBoundingBoxForCulling();}
        public static boolean func_70617_f_(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.onClimbable();}
        public static boolean func_70648_aU(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.canBreatheUnderwater();}
        public static boolean func_146066_aG(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.shouldDropExperience();}
        public static net.minecraft.world.entity.LivingEntity func_70643_av(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getLastHurtByMob();}
        public static int func_142015_aE(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getLastHurtByMobTimestamp();}
        public static net.minecraft.world.entity.LivingEntity func_110144_aD(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getLastHurtMob();}
        public static int func_142013_aG(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getLastHurtMobTimestamp();}
        public static int func_70654_ax(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getNoActionTime();}
        public static java.util.Collection func_70651_bq(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getActiveEffects();}
        public static java.util.Map func_193076_bZ(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getActiveEffectsMap();}
        public static boolean func_70662_br(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isInvertedHealAndHarm();}
        public static float func_110143_aJ(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getHealth();}
        public static net.minecraft.world.damagesource.DamageSource func_189748_bU(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getLastDamageSource();}
        public static int func_70658_aO(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getArmorValue();}
        public static net.minecraft.world.damagesource.CombatTracker func_110142_aN(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getCombatTracker();}
        public static net.minecraft.world.entity.LivingEntity func_94060_bK(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getKillCredit();}
        public static float func_110138_aP(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getMaxHealth();}
        public static int func_85035_bI(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getArrowCount();}
        public static net.minecraft.world.item.ItemStack func_184614_ca(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getMainHandItem();}
        public static net.minecraft.world.item.ItemStack func_184592_cb(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getOffhandItem();}
        public static float func_70647_i(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getVoicePitch();}
        public static void func_70664_aZ(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.jumpFromGround();}
        public static float func_70689_ay(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getSpeed();}
        public static float func_110139_bj(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getAbsorptionAmount();}
        public static net.minecraft.world.entity.HumanoidArm func_184591_cq(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getMainArm();}
        public static boolean func_184587_cr(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isUsingItem();}
        public static net.minecraft.world.InteractionHand func_184600_cs(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getUsedItemHand();}
        public static net.minecraft.world.item.ItemStack func_184607_cu(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getUseItem();}
        public static int func_184605_cv(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getUseItemRemainingTicks();}
        public static int func_184612_cw(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getTicksUsingItem();}
        public static void func_184597_cx(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.releaseUsingItem();}
        public static void func_184602_cy(net.minecraft.world.entity.LivingEntity o) throws Throwable {o.stopUsingItem();}
        public static boolean func_184585_cz(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isBlocking();}
        public static boolean func_184613_cA(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isFallFlying();}
        public static int func_184599_cB(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.getFallFlyingTicks();}
        public static boolean func_184603_cC(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isAffectedByPotions();}
        public static boolean func_190631_cK(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.attackable();}
        public static boolean func_70608_bn(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isSleeping();}
        public static boolean func_70631_g_(net.minecraft.world.entity.LivingEntity o) throws Throwable {return o.isBaby();}
    }

    public static final class world_entity_LivingEntity_S {
        public static boolean func_184593_a(java.util.Collection a0) throws Throwable {return net.minecraft.world.entity.LivingEntity.areAllEffectsAmbient(a0);}
    }

    public static final class world_entity_Mob {
        public static int field_70757_a(net.minecraft.world.entity.Mob o) {return o.ambientSoundTime;}
        public static void field_70757_a(net.minecraft.world.entity.Mob o, int v) {o.ambientSoundTime = v;}
        public static void func_70103_a(net.minecraft.world.entity.Mob o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70625_a(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.Entity a0, float a1, float a2) throws Throwable {o.lookAt(a0, a1, a2);}
        public static boolean func_184205_a(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.Entity a0, boolean a1) throws Throwable {return o.startRiding(a0, a1);}
        public static void func_184642_a(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.EquipmentSlot a0, float a1) throws Throwable {o.setDropChance(a0, a1);}
        public static void func_184201_a(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.EquipmentSlot a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItemSlot(a0, a1);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.Mob o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_82227_f(net.minecraft.world.entity.Mob o, boolean a0) throws Throwable {o.setBaby(a0);}
        public static void func_110160_i(net.minecraft.world.entity.Mob o, boolean a0, boolean a1) throws Throwable {o.dropLeash(a0, a1);}
        public static net.minecraft.world.item.ItemStack func_184582_a(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.EquipmentSlot a0) throws Throwable {return o.getItemBySlot(a0);}
        public static void func_70624_b(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setTarget(a0);}
        public static boolean func_175448_a(net.minecraft.world.entity.Mob o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.canHoldItem(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.Mob o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.Mob o) throws Throwable {o.aiStep();}
        public static void func_98053_h(net.minecraft.world.entity.Mob o, boolean a0) throws Throwable {o.setCanPickUpLoot(a0);}
        public static void func_70659_e(net.minecraft.world.entity.Mob o, float a0) throws Throwable {o.setSpeed(a0);}
        public static void func_94061_f(net.minecraft.world.entity.Mob o, boolean a0) throws Throwable {o.setNoAi(a0);}
        public static void func_184641_n(net.minecraft.world.entity.Mob o, boolean a0) throws Throwable {o.setLeftHanded(a0);}
        public static net.minecraft.world.entity.ai.control.LookControl func_70671_ap(net.minecraft.world.entity.Mob o) throws Throwable {return o.getLookControl();}
        public static void func_191989_p(net.minecraft.world.entity.Mob o, float a0) throws Throwable {o.setZza(a0);}
        public static net.minecraft.world.entity.ai.control.MoveControl func_70605_aq(net.minecraft.world.entity.Mob o) throws Throwable {return o.getMoveControl();}
        public static void func_70657_f(net.minecraft.world.entity.Mob o, float a0) throws Throwable {o.setYya(a0);}
        public static net.minecraft.world.entity.ai.control.JumpControl func_70683_ar(net.minecraft.world.entity.Mob o) throws Throwable {return o.getJumpControl();}
        public static void func_184646_p(net.minecraft.world.entity.Mob o, float a0) throws Throwable {o.setXxa(a0);}
        public static net.minecraft.world.entity.ai.navigation.PathNavigation func_70661_as(net.minecraft.world.entity.Mob o) throws Throwable {return o.getNavigation();}
        public static net.minecraft.world.entity.ai.sensing.Sensing func_70635_at(net.minecraft.world.entity.Mob o) throws Throwable {return o.getSensing();}
        public static net.minecraft.world.entity.LivingEntity func_70638_az(net.minecraft.world.entity.Mob o) throws Throwable {return o.getTarget();}
        public static void func_70615_aA(net.minecraft.world.entity.Mob o) throws Throwable {o.ate();}
        public static boolean func_70652_k(net.minecraft.world.entity.Mob o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.Mob o) throws Throwable {return o.getAmbientSoundInterval();}
        public static void func_70642_aH(net.minecraft.world.entity.Mob o) throws Throwable {o.playAmbientSound();}
        public static void func_70656_aK(net.minecraft.world.entity.Mob o) throws Throwable {o.spawnAnim();}
        public static int func_70646_bf(net.minecraft.world.entity.Mob o) throws Throwable {return o.getMaxHeadXRot();}
        public static int func_184649_cE(net.minecraft.world.entity.Mob o) throws Throwable {return o.getMaxHeadYRot();}
        public static void func_70030_z(net.minecraft.world.entity.Mob o) throws Throwable {o.baseTick();}
        public static java.lang.Iterable func_184214_aD(net.minecraft.world.entity.Mob o) throws Throwable {return o.getHandSlots();}
        public static java.lang.Iterable func_184193_aE(net.minecraft.world.entity.Mob o) throws Throwable {return o.getArmorSlots();}
        public static int func_82143_as(net.minecraft.world.entity.Mob o) throws Throwable {return o.getMaxFallDistance();}
        public static void func_70623_bb(net.minecraft.world.entity.Mob o) throws Throwable {o.checkDespawn();}
        public static boolean func_70613_aW(net.minecraft.world.entity.Mob o) throws Throwable {return o.isEffectiveAi();}
        public static net.minecraft.world.entity.HumanoidArm func_184591_cq(net.minecraft.world.entity.Mob o) throws Throwable {return o.getMainArm();}
        public static int func_70641_bl(net.minecraft.world.entity.Mob o) throws Throwable {return o.getMaxSpawnClusterSize();}
        public static void func_110163_bv(net.minecraft.world.entity.Mob o) throws Throwable {o.setPersistenceRequired();}
        public static boolean func_98052_bS(net.minecraft.world.entity.Mob o) throws Throwable {return o.canPickUpLoot();}
        public static boolean func_104002_bU(net.minecraft.world.entity.Mob o) throws Throwable {return o.isPersistenceRequired();}
        public static boolean func_175446_cd(net.minecraft.world.entity.Mob o) throws Throwable {return o.isNoAi();}
        public static boolean func_184638_cS(net.minecraft.world.entity.Mob o) throws Throwable {return o.isLeftHanded();}
    }

    public static final class world_entity_Mob_S {
        public static net.minecraft.world.item.Item func_184636_a(net.minecraft.world.entity.EquipmentSlot a0, int a1) throws Throwable {return net.minecraft.world.entity.Mob.getEquipmentForSlot(a0, a1);}
    }

    public static final class world_entity_MobCategory {
        public static java.lang.String func_176610_l(net.minecraft.world.entity.MobCategory o) throws Throwable {return o.getSerializedName();}
        public static int func_75601_b(net.minecraft.world.entity.MobCategory o) throws Throwable {return o.getMaxInstancesPerChunk();}
        public static boolean func_75599_d(net.minecraft.world.entity.MobCategory o) throws Throwable {return o.isFriendly();}
        public static boolean func_82705_e(net.minecraft.world.entity.MobCategory o) throws Throwable {return o.isPersistent();}
    }

    public static final class world_entity_NeutralMob {
        public static void func_70604_c(net.minecraft.world.entity.NeutralMob o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setLastHurtByMob(a0);}
        public static void func_70624_b(net.minecraft.world.entity.NeutralMob o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setTarget(a0);}
        public static net.minecraft.world.entity.LivingEntity func_70638_az(net.minecraft.world.entity.NeutralMob o) throws Throwable {return o.getTarget();}
    }

    public static final class world_entity_PathfinderMob {
        public static float func_180484_a(net.minecraft.world.entity.PathfinderMob o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getWalkTargetValue(a0);}
        public static boolean func_70781_l(net.minecraft.world.entity.PathfinderMob o) throws Throwable {return o.isPathFinding();}
    }

    public static final class world_entity_PlayerRideableJumping {
        public static void func_184775_b(net.minecraft.world.entity.PlayerRideableJumping o, int a0) throws Throwable {o.handleStartJump(a0);}
        public static void func_184777_r_(net.minecraft.world.entity.PlayerRideableJumping o) throws Throwable {o.handleStopJump();}
        public static void func_110206_u(net.minecraft.world.entity.PlayerRideableJumping o, int a0) throws Throwable {o.onPlayerJump(a0);}
        public static boolean func_184776_b(net.minecraft.world.entity.PlayerRideableJumping o) throws Throwable {return o.canJump();}
    }

    public static final class world_entity_Saddleable {
        public static boolean func_110257_ck(net.minecraft.world.entity.Saddleable o) throws Throwable {return o.isSaddled();}
    }

    public static final class world_entity_TamableAnimal {
        public static void func_70103_a(net.minecraft.world.entity.TamableAnimal o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70645_a(net.minecraft.world.entity.TamableAnimal o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_142018_a(net.minecraft.world.entity.TamableAnimal o, net.minecraft.world.entity.LivingEntity a0, net.minecraft.world.entity.LivingEntity a1) throws Throwable {return o.wantsToAttack(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.TamableAnimal o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184754_b(net.minecraft.world.entity.TamableAnimal o, java.util.UUID a0) throws Throwable {o.setOwnerUUID(a0);}
        public static void func_193101_c(net.minecraft.world.entity.TamableAnimal o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.tame(a0);}
        public static boolean func_152114_e(net.minecraft.world.entity.TamableAnimal o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {return o.isOwnedBy(a0);}
        public static boolean func_184191_r(net.minecraft.world.entity.TamableAnimal o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.isAlliedTo(a0);}
        public static net.minecraft.world.scores.PlayerTeam func_96124_cp(net.minecraft.world.entity.TamableAnimal o) throws Throwable {return o.getTeam();}
        public static boolean func_70909_n(net.minecraft.world.entity.TamableAnimal o) throws Throwable {return o.isTame();}
        public static java.util.UUID func_184753_b(net.minecraft.world.entity.TamableAnimal o) throws Throwable {return o.getOwnerUUID();}
    }

    public static final class world_entity_ambient_Bat {
        public static boolean func_70097_a(net.minecraft.world.entity.ambient.Bat o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.ambient.Bat o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.ambient.Bat o) throws Throwable {o.tick();}
        public static void func_82236_f(net.minecraft.world.entity.ambient.Bat o, boolean a0) throws Throwable {o.setResting(a0);}
        public static net.minecraft.sounds.SoundEvent func_184639_G(net.minecraft.world.entity.ambient.Bat o) throws Throwable {return o.getAmbientSound();}
        public static boolean func_70104_M(net.minecraft.world.entity.ambient.Bat o) throws Throwable {return o.isPushable();}
        public static boolean func_145773_az(net.minecraft.world.entity.ambient.Bat o) throws Throwable {return o.isIgnoringBlockTriggers();}
        public static float func_70647_i(net.minecraft.world.entity.ambient.Bat o) throws Throwable {return o.getVoicePitch();}
        public static boolean func_82235_h(net.minecraft.world.entity.ambient.Bat o) throws Throwable {return o.isResting();}
    }

    public static final class world_entity_animal_AbstractFish {
        public static void func_70037_a(net.minecraft.world.entity.animal.AbstractFish o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.AbstractFish o) throws Throwable {o.aiStep();}
        public static int func_70641_bl(net.minecraft.world.entity.animal.AbstractFish o) throws Throwable {return o.getMaxSpawnClusterSize();}
    }

    public static final class world_entity_animal_AbstractGolem {
        public static int func_70627_aG(net.minecraft.world.entity.animal.AbstractGolem o) throws Throwable {return o.getAmbientSoundInterval();}
    }

    public static final class world_entity_animal_AbstractSchoolingFish {
        public static void func_70071_h_(net.minecraft.world.entity.animal.AbstractSchoolingFish o) throws Throwable {o.tick();}
        public static int func_70641_bl(net.minecraft.world.entity.animal.AbstractSchoolingFish o) throws Throwable {return o.getMaxSpawnClusterSize();}
    }

    public static final class world_entity_animal_Animal {
        public static void func_70103_a(net.minecraft.world.entity.animal.Animal o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static boolean func_70878_b(net.minecraft.world.entity.animal.Animal o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Animal o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_146082_f(net.minecraft.world.entity.animal.Animal o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.setInLove(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Animal o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Animal o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.animal.Animal o) throws Throwable {return o.getAmbientSoundInterval();}
        public static net.minecraft.server.level.ServerPlayer func_191993_do(net.minecraft.world.entity.animal.Animal o) throws Throwable {return o.getLoveCause();}
        public static boolean func_70880_s(net.minecraft.world.entity.animal.Animal o) throws Throwable {return o.isInLove();}
        public static void func_70875_t(net.minecraft.world.entity.animal.Animal o) throws Throwable {o.resetLove();}
    }

    public static final class world_entity_animal_Bee {
        public static boolean func_70097_a(net.minecraft.world.entity.animal.Bee o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Bee o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Bee o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.animal.Bee o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Bee o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.animal.Bee o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
    }

    public static final class world_entity_animal_Cat {
        public static boolean func_70878_b(net.minecraft.world.entity.animal.Cat o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Cat o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Cat o) throws Throwable {o.tick();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Cat o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.animal.Cat o) throws Throwable {return o.getAmbientSoundInterval();}
        public static void func_70619_bc(net.minecraft.world.entity.animal.Cat o) throws Throwable {o.customServerAiStep();}
    }

    public static final class world_entity_animal_Chicken {
        public static float field_70886_e(net.minecraft.world.entity.animal.Chicken o) {return o.flap;}
        public static void field_70886_e(net.minecraft.world.entity.animal.Chicken o, float v) {o.flap = v;}
        public static float field_70883_f(net.minecraft.world.entity.animal.Chicken o) {return o.flapSpeed;}
        public static void field_70883_f(net.minecraft.world.entity.animal.Chicken o, float v) {o.flapSpeed = v;}
        public static float field_70884_g(net.minecraft.world.entity.animal.Chicken o) {return o.oFlapSpeed;}
        public static void field_70884_g(net.minecraft.world.entity.animal.Chicken o, float v) {o.oFlapSpeed = v;}
        public static float field_70888_h(net.minecraft.world.entity.animal.Chicken o) {return o.oFlap;}
        public static void field_70888_h(net.minecraft.world.entity.animal.Chicken o, float v) {o.oFlap = v;}
        public static float field_70889_i(net.minecraft.world.entity.animal.Chicken o) {return o.flapping;}
        public static void field_70889_i(net.minecraft.world.entity.animal.Chicken o, float v) {o.flapping = v;}
        public static int field_70887_j(net.minecraft.world.entity.animal.Chicken o) {return o.eggTime;}
        public static void field_70887_j(net.minecraft.world.entity.animal.Chicken o, int v) {o.eggTime = v;}
        public static boolean field_152118_bv(net.minecraft.world.entity.animal.Chicken o) {return o.isChickenJockey;}
        public static void field_152118_bv(net.minecraft.world.entity.animal.Chicken o, boolean v) {o.isChickenJockey = v;}
        public static void func_70037_a(net.minecraft.world.entity.animal.Chicken o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Chicken o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Chicken o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static void func_152117_i(net.minecraft.world.entity.animal.Chicken o, boolean a0) throws Throwable {o.setChickenJockey(a0);}
        public static boolean func_152116_bZ(net.minecraft.world.entity.animal.Chicken o) throws Throwable {return o.isChickenJockey();}
    }

    public static final class world_entity_animal_Dolphin {
        public static void func_70103_a(net.minecraft.world.entity.animal.Dolphin o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Dolphin o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Dolphin o) throws Throwable {o.tick();}
        public static int func_70646_bf(net.minecraft.world.entity.animal.Dolphin o) throws Throwable {return o.getMaxHeadXRot();}
        public static int func_184649_cE(net.minecraft.world.entity.animal.Dolphin o) throws Throwable {return o.getMaxHeadYRot();}
    }

    public static final class world_entity_animal_Fox {
        public static void func_70103_a(net.minecraft.world.entity.animal.Fox o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Fox o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70624_b(net.minecraft.world.entity.animal.Fox o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.setTarget(a0);}
        public static boolean func_175448_a(net.minecraft.world.entity.animal.Fox o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.canHoldItem(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Fox o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.animal.Fox o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Fox o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static void func_70642_aH(net.minecraft.world.entity.animal.Fox o) throws Throwable {o.playAmbientSound();}
        public static boolean func_70608_bn(net.minecraft.world.entity.animal.Fox o) throws Throwable {return o.isSleeping();}
    }

    public static final class world_entity_animal_Fox_FoxLookControl {
        public static void func_75649_a(net.minecraft.world.entity.animal.Fox.FoxLookControl o) throws Throwable {o.tick();}
    }

    public static final class world_entity_animal_IronGolem {
        public static void func_70103_a(net.minecraft.world.entity.animal.IronGolem o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70645_a(net.minecraft.world.entity.animal.IronGolem o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.animal.IronGolem o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.animal.IronGolem o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.IronGolem o) throws Throwable {o.aiStep();}
        public static void func_70851_e(net.minecraft.world.entity.animal.IronGolem o, boolean a0) throws Throwable {o.offerFlower(a0);}
        public static void func_70849_f(net.minecraft.world.entity.animal.IronGolem o, boolean a0) throws Throwable {o.setPlayerCreated(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.animal.IronGolem o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
        public static int func_70854_o(net.minecraft.world.entity.animal.IronGolem o) throws Throwable {return o.getAttackAnimationTick();}
        public static int func_70853_p(net.minecraft.world.entity.animal.IronGolem o) throws Throwable {return o.getOfferFlowerTick();}
        public static boolean func_70850_q(net.minecraft.world.entity.animal.IronGolem o) throws Throwable {return o.isPlayerCreated();}
    }

    public static final class world_entity_animal_MushroomCow {
        public static void func_70037_a(net.minecraft.world.entity.animal.MushroomCow o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
    }

    public static final class world_entity_animal_Ocelot {
        public static void func_70103_a(net.minecraft.world.entity.animal.Ocelot o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Ocelot o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Ocelot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static int func_70627_aG(net.minecraft.world.entity.animal.Ocelot o) throws Throwable {return o.getAmbientSoundInterval();}
        public static void func_70619_bc(net.minecraft.world.entity.animal.Ocelot o) throws Throwable {o.customServerAiStep();}
    }

    public static final class world_entity_animal_Panda {
        public static boolean func_70097_a(net.minecraft.world.entity.animal.Panda o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Panda o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Panda o) throws Throwable {o.tick();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Panda o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static boolean func_70652_k(net.minecraft.world.entity.animal.Panda o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.doHurtTarget(a0);}
    }

    public static final class world_entity_animal_Parrot {
        public static float field_192008_bB(net.minecraft.world.entity.animal.Parrot o) {return o.flap;}
        public static void field_192008_bB(net.minecraft.world.entity.animal.Parrot o, float v) {o.flap = v;}
        public static float field_192009_bC(net.minecraft.world.entity.animal.Parrot o) {return o.flapSpeed;}
        public static void field_192009_bC(net.minecraft.world.entity.animal.Parrot o, float v) {o.flapSpeed = v;}
        public static float field_192010_bD(net.minecraft.world.entity.animal.Parrot o) {return o.oFlapSpeed;}
        public static void field_192010_bD(net.minecraft.world.entity.animal.Parrot o, float v) {o.oFlapSpeed = v;}
        public static float field_192011_bE(net.minecraft.world.entity.animal.Parrot o) {return o.oFlap;}
        public static void field_192011_bE(net.minecraft.world.entity.animal.Parrot o, float v) {o.oFlap = v;}
        public static boolean func_70097_a(net.minecraft.world.entity.animal.Parrot o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static boolean func_70878_b(net.minecraft.world.entity.animal.Parrot o, net.minecraft.world.entity.animal.Animal a0) throws Throwable {return o.canMate(a0);}
        public static void func_191987_a(net.minecraft.world.entity.animal.Parrot o, net.minecraft.core.BlockPos a0, boolean a1) throws Throwable {o.setRecordPlayingNearby(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Parrot o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Parrot o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Parrot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static net.minecraft.sounds.SoundEvent func_184639_G(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.getAmbientSound();}
        public static boolean func_70104_M(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.isPushable();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.getSoundSource();}
        public static float func_70647_i(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.getVoicePitch();}
        public static boolean func_192004_dr(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.isPartyParrot();}
        public static net.minecraft.world.entity.animal.Parrot.Variant func_191998_ds(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.getVariant();}
        public static boolean func_192002_a(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.isFlying();}
        public static boolean func_70631_g_(net.minecraft.world.entity.animal.Parrot o) throws Throwable {return o.isBaby();}
    }

    public static final class world_entity_animal_Parrot_S {
        public static boolean func_192006_b(net.minecraft.world.level.Level a0, net.minecraft.world.entity.Entity a1) throws Throwable {return net.minecraft.world.entity.animal.Parrot.imitateNearbyMobs(a0, a1);}
    }

    public static final class world_entity_animal_Pig {
        public static void func_70037_a(net.minecraft.world.entity.animal.Pig o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.animal.Pig o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Pig o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static net.minecraft.world.entity.LivingEntity func_184179_bs(net.minecraft.world.entity.animal.Pig o) throws Throwable {return o.getControllingPassenger();}
        public static boolean func_110257_ck(net.minecraft.world.entity.animal.Pig o) throws Throwable {return o.isSaddled();}
        public static boolean func_184762_da(net.minecraft.world.entity.animal.Pig o) throws Throwable {return o.boost();}
    }

    public static final class world_entity_animal_PolarBear {
        public static void func_70037_a(net.minecraft.world.entity.animal.PolarBear o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.PolarBear o) throws Throwable {o.tick();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.PolarBear o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static void func_189794_p(net.minecraft.world.entity.animal.PolarBear o, boolean a0) throws Throwable {o.setStanding(a0);}
        public static float func_189795_r(net.minecraft.world.entity.animal.PolarBear o, float a0) throws Throwable {return o.getStandingAnimationScale(a0);}
        public static boolean func_189793_df(net.minecraft.world.entity.animal.PolarBear o) throws Throwable {return o.isStanding();}
    }

    public static final class world_entity_animal_Pufferfish {
        public static void func_70037_a(net.minecraft.world.entity.animal.Pufferfish o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_184206_a(net.minecraft.world.entity.animal.Pufferfish o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.animal.Pufferfish o) throws Throwable {o.tick();}
        public static void func_70636_d(net.minecraft.world.entity.animal.Pufferfish o) throws Throwable {o.aiStep();}
        public static void func_70100_b_(net.minecraft.world.entity.animal.Pufferfish o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.playerTouch(a0);}
    }

    public static final class world_entity_animal_Rabbit {
        public static void func_70103_a(net.minecraft.world.entity.animal.Rabbit o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Rabbit o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_175515_b(net.minecraft.world.entity.animal.Rabbit o, double a0) throws Throwable {o.setSpeedModifier(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Rabbit o) throws Throwable {o.aiStep();}
        public static boolean func_70877_b(net.minecraft.world.entity.animal.Rabbit o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFood(a0);}
        public static void func_70637_d(net.minecraft.world.entity.animal.Rabbit o, boolean a0) throws Throwable {o.setJumping(a0);}
        public static float func_175521_o(net.minecraft.world.entity.animal.Rabbit o, float a0) throws Throwable {return o.getJumpCompletion(a0);}
        public static void func_70619_bc(net.minecraft.world.entity.animal.Rabbit o) throws Throwable {o.customServerAiStep();}
        public static net.minecraft.sounds.SoundSource func_184176_by(net.minecraft.world.entity.animal.Rabbit o) throws Throwable {return o.getSoundSource();}
        public static void func_70664_aZ(net.minecraft.world.entity.animal.Rabbit o) throws Throwable {o.jumpFromGround();}
        public static void func_184770_cZ(net.minecraft.world.entity.animal.Rabbit o) throws Throwable {o.startJumping();}
    }

    public static final class world_entity_animal_Rabbit_RabbitJumpControl {
        public static void func_180066_a(net.minecraft.world.entity.animal.Rabbit.RabbitJumpControl o, boolean a0) throws Throwable {o.setCanJump(a0);}
        public static void func_75661_b(net.minecraft.world.entity.animal.Rabbit.RabbitJumpControl o) throws Throwable {o.tick();}
        public static boolean func_180067_c(net.minecraft.world.entity.animal.Rabbit.RabbitJumpControl o) throws Throwable {return o.wantJump();}
        public static boolean func_180065_d(net.minecraft.world.entity.animal.Rabbit.RabbitJumpControl o) throws Throwable {return o.canJump();}
    }

    public static final class world_entity_animal_Sheep {
        public static void func_70103_a(net.minecraft.world.entity.animal.Sheep o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70037_a(net.minecraft.world.entity.animal.Sheep o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_175512_b(net.minecraft.world.entity.animal.Sheep o, net.minecraft.world.item.DyeColor a0) throws Throwable {o.setColor(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Sheep o) throws Throwable {o.aiStep();}
        public static void func_70893_e(net.minecraft.world.entity.animal.Sheep o, boolean a0) throws Throwable {o.setSheared(a0);}
        public static float func_70894_j(net.minecraft.world.entity.animal.Sheep o, float a0) throws Throwable {return o.getHeadEatPositionScale(a0);}
        public static float func_70890_k(net.minecraft.world.entity.animal.Sheep o, float a0) throws Throwable {return o.getHeadEatAngleScale(a0);}
        public static void func_70615_aA(net.minecraft.world.entity.animal.Sheep o) throws Throwable {o.ate();}
        public static net.minecraft.resources.ResourceKey func_184647_J(net.minecraft.world.entity.animal.Sheep o) throws Throwable {return o.getDefaultLootTable();}
        public static net.minecraft.world.item.DyeColor func_175509_cj(net.minecraft.world.entity.animal.Sheep o) throws Throwable {return o.getColor();}
        public static boolean func_70892_o(net.minecraft.world.entity.animal.Sheep o) throws Throwable {return o.isSheared();}
    }

    public static final class world_entity_animal_ShoulderRidingEntity {
        public static void func_70071_h_(net.minecraft.world.entity.animal.ShoulderRidingEntity o) throws Throwable {o.tick();}
        public static boolean func_191995_du(net.minecraft.world.entity.animal.ShoulderRidingEntity o) throws Throwable {return o.canSitOnShoulder();}
    }

    public static final class world_entity_animal_SnowGolem {
        public static void func_82196_d(net.minecraft.world.entity.animal.SnowGolem o, net.minecraft.world.entity.LivingEntity a0, float a1) throws Throwable {o.performRangedAttack(a0, a1);}
        public static void func_70037_a(net.minecraft.world.entity.animal.SnowGolem o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_70636_d(net.minecraft.world.entity.animal.SnowGolem o) throws Throwable {o.aiStep();}
        public static void func_184747_a(net.minecraft.world.entity.animal.SnowGolem o, boolean a0) throws Throwable {o.setPumpkin(a0);}
        public static boolean func_184748_o(net.minecraft.world.entity.animal.SnowGolem o) throws Throwable {return o.hasPumpkin();}
    }

    public static final class world_entity_animal_Squid {
        public static float field_70861_d(net.minecraft.world.entity.animal.Squid o) {return o.xBodyRot;}
        public static void field_70861_d(net.minecraft.world.entity.animal.Squid o, float v) {o.xBodyRot = v;}
        public static float field_70862_e(net.minecraft.world.entity.animal.Squid o) {return o.xBodyRotO;}
        public static void field_70862_e(net.minecraft.world.entity.animal.Squid o, float v) {o.xBodyRotO = v;}
        public static float field_70859_f(net.minecraft.world.entity.animal.Squid o) {return o.zBodyRot;}
        public static void field_70859_f(net.minecraft.world.entity.animal.Squid o, float v) {o.zBodyRot = v;}
        public static float field_70860_g(net.minecraft.world.entity.animal.Squid o) {return o.zBodyRotO;}
        public static void field_70860_g(net.minecraft.world.entity.animal.Squid o, float v) {o.zBodyRotO = v;}
        public static float field_70867_h(net.minecraft.world.entity.animal.Squid o) {return o.tentacleMovement;}
        public static void field_70867_h(net.minecraft.world.entity.animal.Squid o, float v) {o.tentacleMovement = v;}
        public static float field_70868_i(net.minecraft.world.entity.animal.Squid o) {return o.oldTentacleMovement;}
        public static void field_70868_i(net.minecraft.world.entity.animal.Squid o, float v) {o.oldTentacleMovement = v;}
        public static float field_70866_j(net.minecraft.world.entity.animal.Squid o) {return o.tentacleAngle;}
        public static void field_70866_j(net.minecraft.world.entity.animal.Squid o, float v) {o.tentacleAngle = v;}
        public static float field_70865_by(net.minecraft.world.entity.animal.Squid o) {return o.oldTentacleAngle;}
        public static void field_70865_by(net.minecraft.world.entity.animal.Squid o, float v) {o.oldTentacleAngle = v;}
        public static void func_70103_a(net.minecraft.world.entity.animal.Squid o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_175568_b(net.minecraft.world.entity.animal.Squid o, float a0, float a1, float a2) throws Throwable {o.setMovementVector(a0, a1, a2);}
        public static boolean func_70097_a(net.minecraft.world.entity.animal.Squid o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_70636_d(net.minecraft.world.entity.animal.Squid o) throws Throwable {o.aiStep();}
        public static boolean func_175567_n(net.minecraft.world.entity.animal.Squid o) throws Throwable {return o.hasMovementVector();}
    }
}
