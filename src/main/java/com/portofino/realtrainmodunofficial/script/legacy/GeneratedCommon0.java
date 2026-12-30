package com.portofino.realtrainmodunofficial.script.legacy;

/** SRG 名 → 1.21.1 の同じ処理。自動生成。手で直す物は Legacy*Members に書く (そちらが優先)。 */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedCommon0 {
    private GeneratedCommon0() {
    }

    public static final class math_OctahedralGroup {
        public static java.lang.String func_176610_l(com.mojang.math.OctahedralGroup o) throws Throwable {return o.getSerializedName();}
    }

    public static final class ChatFormatting {
        public static int func_175746_b(net.minecraft.ChatFormatting o) throws Throwable {return o.getId();}
        public static boolean func_96301_b(net.minecraft.ChatFormatting o) throws Throwable {return o.isFormat();}
        public static boolean func_96302_c(net.minecraft.ChatFormatting o) throws Throwable {return o.isColor();}
        public static java.lang.String func_96297_d(net.minecraft.ChatFormatting o) throws Throwable {return o.getName();}
    }

    public static final class ChatFormatting_S {
        public static net.minecraft.ChatFormatting func_175744_a(int a0) throws Throwable {return net.minecraft.ChatFormatting.getById(a0);}
        public static java.lang.String func_110646_a(java.lang.String a0) throws Throwable {return net.minecraft.ChatFormatting.stripFormatting(a0);}
        public static java.util.Collection func_96296_a(boolean a0, boolean a1) throws Throwable {return net.minecraft.ChatFormatting.getNames(a0, a1);}
        public static net.minecraft.ChatFormatting func_96300_b(java.lang.String a0) throws Throwable {return net.minecraft.ChatFormatting.getByName(a0);}
    }

    public static final class CrashReport {
        public static java.lang.String func_71501_a(net.minecraft.CrashReport o) throws Throwable {return o.getTitle();}
        public static net.minecraft.CrashReportCategory func_85058_a(net.minecraft.CrashReport o, java.lang.String a0) throws Throwable {return o.addCategory(a0);}
        public static net.minecraft.CrashReportCategory func_85057_a(net.minecraft.CrashReport o, java.lang.String a0, int a1) throws Throwable {return o.addCategory(a0, a1);}
        public static void func_71506_a(net.minecraft.CrashReport o, java.lang.StringBuilder a0) throws Throwable {o.getDetails(a0);}
        public static java.lang.Throwable func_71505_b(net.minecraft.CrashReport o) throws Throwable {return o.getException();}
        public static java.lang.String func_71498_d(net.minecraft.CrashReport o) throws Throwable {return o.getExceptionMessage();}
        public static java.nio.file.Path func_71497_f(net.minecraft.CrashReport o) throws Throwable {return o.getSaveFile();}
    }

    public static final class CrashReport_S {
        public static net.minecraft.CrashReport func_85055_a(java.lang.Throwable a0, java.lang.String a1) throws Throwable {return net.minecraft.CrashReport.forThrowable(a0, a1);}
    }

    public static final class CrashReportCategory {
        public static java.lang.StackTraceElement[] func_147152_a(net.minecraft.CrashReportCategory o) throws Throwable {return o.getStacktrace();}
        public static int func_85073_a(net.minecraft.CrashReportCategory o, int a0) throws Throwable {return o.fillInStackTrace(a0);}
        public static boolean func_85069_a(net.minecraft.CrashReportCategory o, java.lang.StackTraceElement a0, java.lang.StackTraceElement a1) throws Throwable {return o.validateStackTrace(a0, a1);}
        public static net.minecraft.CrashReportCategory func_71507_a(net.minecraft.CrashReportCategory o, java.lang.String a0, java.lang.Object a1) throws Throwable {return o.setDetail(a0, a1);}
        public static void func_71499_a(net.minecraft.CrashReportCategory o, java.lang.String a0, java.lang.Throwable a1) throws Throwable {o.setDetailError(a0, a1);}
        public static net.minecraft.CrashReportCategory func_189529_a(net.minecraft.CrashReportCategory o, java.lang.String a0, net.minecraft.CrashReportDetail a1) throws Throwable {return o.setDetail(a0, a1);}
        public static void func_85072_a(net.minecraft.CrashReportCategory o, java.lang.StringBuilder a0) throws Throwable {o.getDetails(a0);}
        public static void func_85070_b(net.minecraft.CrashReportCategory o, int a0) throws Throwable {o.trimStacktrace(a0);}
    }

    public static final class ReportedException {
        public static net.minecraft.CrashReport func_71575_a(net.minecraft.ReportedException o) throws Throwable {return o.getReport();}
    }

    public static final class SharedConstants_S {
        public static io.netty.util.ResourceLeakDetector.Level field_184877_a() {return net.minecraft.SharedConstants.NETTY_LEAK_DETECTION;}
        public static char[] field_71567_b() {return net.minecraft.SharedConstants.ILLEGAL_FILE_CHARACTERS;}
    }

    public static final class Util_S {
        public static net.minecraft.Util.OS func_110647_a() throws Throwable {return net.minecraft.Util.getPlatform();}
    }

    public static final class core_BlockPos {
        public static net.minecraft.core.BlockPos func_190942_a(net.minecraft.core.BlockPos o, net.minecraft.world.level.block.Rotation a0) throws Throwable {return o.rotate(a0);}
        public static net.minecraft.core.BlockPos func_177972_a(net.minecraft.core.BlockPos o, net.minecraft.core.Direction a0) throws Throwable {return o.relative(a0);}
        public static net.minecraft.core.BlockPos func_177967_a(net.minecraft.core.BlockPos o, net.minecraft.core.Direction a0, int a1) throws Throwable {return o.relative(a0, a1);}
        public static net.minecraft.core.BlockPos func_177971_a(net.minecraft.core.BlockPos o, net.minecraft.core.Vec3i a0) throws Throwable {return o.offset(a0);}
        public static net.minecraft.core.BlockPos func_177984_a(net.minecraft.core.BlockPos o) throws Throwable {return o.above();}
        public static net.minecraft.core.BlockPos func_177981_b(net.minecraft.core.BlockPos o, int a0) throws Throwable {return o.above(a0);}
        public static net.minecraft.core.BlockPos func_177982_a(net.minecraft.core.BlockPos o, int a0, int a1, int a2) throws Throwable {return o.offset(a0, a1, a2);}
        public static net.minecraft.core.BlockPos func_177973_b(net.minecraft.core.BlockPos o, net.minecraft.core.Vec3i a0) throws Throwable {return o.subtract(a0);}
        public static net.minecraft.core.BlockPos func_177977_b(net.minecraft.core.BlockPos o) throws Throwable {return o.below();}
        public static net.minecraft.core.BlockPos func_177979_c(net.minecraft.core.BlockPos o, int a0) throws Throwable {return o.below(a0);}
        public static net.minecraft.core.BlockPos func_177955_d(net.minecraft.core.BlockPos o, net.minecraft.core.Vec3i a0) throws Throwable {return o.cross(a0);}
        public static net.minecraft.core.BlockPos func_177978_c(net.minecraft.core.BlockPos o) throws Throwable {return o.north();}
        public static net.minecraft.core.BlockPos func_177964_d(net.minecraft.core.BlockPos o, int a0) throws Throwable {return o.north(a0);}
        public static net.minecraft.core.BlockPos func_177968_d(net.minecraft.core.BlockPos o) throws Throwable {return o.south();}
        public static net.minecraft.core.BlockPos func_177970_e(net.minecraft.core.BlockPos o, int a0) throws Throwable {return o.south(a0);}
        public static net.minecraft.core.BlockPos func_177976_e(net.minecraft.core.BlockPos o) throws Throwable {return o.west();}
        public static net.minecraft.core.BlockPos func_177985_f(net.minecraft.core.BlockPos o, int a0) throws Throwable {return o.west(a0);}
        public static net.minecraft.core.BlockPos func_177974_f(net.minecraft.core.BlockPos o) throws Throwable {return o.east();}
        public static net.minecraft.core.BlockPos func_177965_g(net.minecraft.core.BlockPos o, int a0) throws Throwable {return o.east(a0);}
        public static net.minecraft.core.BlockPos func_185334_h(net.minecraft.core.BlockPos o) throws Throwable {return o.immutable();}
    }

    public static final class core_BlockPos_S {
        public static net.minecraft.core.BlockPos field_177992_a() {return net.minecraft.core.BlockPos.ZERO;}
        public static int field_177989_d() {return net.minecraft.core.BlockPos.PACKED_Y_LENGTH;}
        public static java.lang.Iterable func_191531_b(int a0, int a1, int a2, int a3, int a4, int a5) throws Throwable {return net.minecraft.core.BlockPos.betweenClosed(a0, a1, a2, a3, a4, a5);}
    }

    public static final class core_BlockPos_MutableBlockPos {
        public static net.minecraft.core.BlockPos func_190942_a(net.minecraft.core.BlockPos.MutableBlockPos o, net.minecraft.world.level.block.Rotation a0) throws Throwable {return o.rotate(a0);}
        public static net.minecraft.core.BlockPos func_177967_a(net.minecraft.core.BlockPos.MutableBlockPos o, net.minecraft.core.Direction a0, int a1) throws Throwable {return o.relative(a0, a1);}
        public static net.minecraft.core.BlockPos func_177982_a(net.minecraft.core.BlockPos.MutableBlockPos o, int a0, int a1, int a2) throws Throwable {return o.offset(a0, a1, a2);}
        public static net.minecraft.core.BlockPos.MutableBlockPos func_189532_c(net.minecraft.core.BlockPos.MutableBlockPos o, double a0, double a1, double a2) throws Throwable {return o.set(a0, a1, a2);}
        public static net.minecraft.core.BlockPos.MutableBlockPos func_189536_c(net.minecraft.core.BlockPos.MutableBlockPos o, net.minecraft.core.Direction a0) throws Throwable {return o.move(a0);}
        public static net.minecraft.core.BlockPos.MutableBlockPos func_189534_c(net.minecraft.core.BlockPos.MutableBlockPos o, net.minecraft.core.Direction a0, int a1) throws Throwable {return o.move(a0, a1);}
        public static net.minecraft.core.BlockPos.MutableBlockPos func_181079_c(net.minecraft.core.BlockPos.MutableBlockPos o, int a0, int a1, int a2) throws Throwable {return o.set(a0, a1, a2);}
        public static net.minecraft.core.Vec3i func_177955_d(net.minecraft.core.BlockPos.MutableBlockPos o, net.minecraft.core.Vec3i a0) throws Throwable {return o.cross(a0);}
        public static net.minecraft.core.BlockPos.MutableBlockPos func_189533_g(net.minecraft.core.BlockPos.MutableBlockPos o, net.minecraft.core.Vec3i a0) throws Throwable {return o.set(a0);}
        public static net.minecraft.core.BlockPos func_185334_h(net.minecraft.core.BlockPos.MutableBlockPos o) throws Throwable {return o.immutable();}
        public static net.minecraft.core.Vec3i func_177979_c(net.minecraft.core.BlockPos.MutableBlockPos o, int a0) throws Throwable {return o.below(a0);}
        public static net.minecraft.core.Vec3i func_177981_b(net.minecraft.core.BlockPos.MutableBlockPos o, int a0) throws Throwable {return o.above(a0);}
        public static net.minecraft.core.Vec3i func_177977_b(net.minecraft.core.BlockPos.MutableBlockPos o) throws Throwable {return o.below();}
        public static net.minecraft.core.Vec3i func_177984_a(net.minecraft.core.BlockPos.MutableBlockPos o) throws Throwable {return o.above();}
        public static net.minecraft.core.BlockPos.MutableBlockPos func_185336_p(net.minecraft.core.BlockPos.MutableBlockPos o, int a0) throws Throwable {return o.setY(a0);}
    }

    public static final class core_DefaultedRegistry {
        public static java.lang.Object func_148745_a(net.minecraft.core.DefaultedRegistry o, int a0) throws Throwable {return o.byId(a0);}
        public static java.lang.Object func_82594_a(net.minecraft.core.DefaultedRegistry o, net.minecraft.resources.ResourceLocation a0) throws Throwable {return o.get(a0);}
        public static net.minecraft.resources.ResourceLocation func_177774_c(net.minecraft.core.DefaultedRegistry o, java.lang.Object a0) throws Throwable {return o.getKey(a0);}
    }

    public static final class core_Direction {
        public static java.lang.String func_176610_l(net.minecraft.core.Direction o) throws Throwable {return o.getSerializedName();}
        public static net.minecraft.core.Direction func_176732_a(net.minecraft.core.Direction o, net.minecraft.core.Direction.Axis a0) throws Throwable {return o.getClockWise(a0);}
        public static int func_176745_a(net.minecraft.core.Direction o) throws Throwable {return o.get3DDataValue();}
        public static int func_176736_b(net.minecraft.core.Direction o) throws Throwable {return o.get2DDataValue();}
        public static net.minecraft.core.Direction.AxisDirection func_176743_c(net.minecraft.core.Direction o) throws Throwable {return o.getAxisDirection();}
        public static net.minecraft.core.Direction func_176734_d(net.minecraft.core.Direction o) throws Throwable {return o.getOpposite();}
        public static net.minecraft.core.Direction func_176746_e(net.minecraft.core.Direction o) throws Throwable {return o.getClockWise();}
        public static net.minecraft.core.Direction func_176735_f(net.minecraft.core.Direction o) throws Throwable {return o.getCounterClockWise();}
        public static int func_82601_c(net.minecraft.core.Direction o) throws Throwable {return o.getStepX();}
        public static int func_96559_d(net.minecraft.core.Direction o) throws Throwable {return o.getStepY();}
        public static int func_82599_e(net.minecraft.core.Direction o) throws Throwable {return o.getStepZ();}
        public static java.lang.String func_176742_j(net.minecraft.core.Direction o) throws Throwable {return o.getName();}
        public static net.minecraft.core.Direction.Axis func_176740_k(net.minecraft.core.Direction o) throws Throwable {return o.getAxis();}
        public static float func_185119_l(net.minecraft.core.Direction o) throws Throwable {return o.toYRot();}
        public static net.minecraft.core.Vec3i func_176730_m(net.minecraft.core.Direction o) throws Throwable {return o.getNormal();}
    }

    public static final class core_Direction_S {
        public static net.minecraft.core.Direction func_176733_a(double a0) throws Throwable {return net.minecraft.core.Direction.fromYRot(a0);}
        public static net.minecraft.core.Direction func_176737_a(float a0, float a1, float a2) throws Throwable {return net.minecraft.core.Direction.getNearest(a0, a1, a2);}
        public static net.minecraft.core.Direction func_82600_a(int a0) throws Throwable {return net.minecraft.core.Direction.from3DDataValue(a0);}
        public static net.minecraft.core.Direction func_181076_a(net.minecraft.core.Direction.AxisDirection a0, net.minecraft.core.Direction.Axis a1) throws Throwable {return net.minecraft.core.Direction.get(a0, a1);}
        public static net.minecraft.core.Direction func_176739_a(java.lang.String a0) throws Throwable {return net.minecraft.core.Direction.byName(a0);}
        public static net.minecraft.core.Direction func_176731_b(int a0) throws Throwable {return net.minecraft.core.Direction.from2DDataValue(a0);}
    }

    public static final class core_Direction_Axis {
        public static java.lang.String func_176610_l(net.minecraft.core.Direction.Axis o) throws Throwable {return o.getSerializedName();}
        public static java.lang.String func_176719_a(net.minecraft.core.Direction.Axis o) throws Throwable {return o.getName();}
        public static boolean func_176722_c(net.minecraft.core.Direction.Axis o) throws Throwable {return o.isHorizontal();}
        public static net.minecraft.core.Direction.Plane func_176716_d(net.minecraft.core.Direction.Axis o) throws Throwable {return o.getPlane();}
    }

    public static final class core_Direction_Axis_S {
        public static net.minecraft.core.Direction.Axis func_176717_a(java.lang.String a0) throws Throwable {return net.minecraft.core.Direction.Axis.byName(a0);}
    }

    public static final class core_Direction_AxisDirection {
        public static int func_179524_a(net.minecraft.core.Direction.AxisDirection o) throws Throwable {return o.getStep();}
    }

    public static final class core_FrontAndTop {
        public static java.lang.String func_176610_l(net.minecraft.core.FrontAndTop o) throws Throwable {return o.getSerializedName();}
    }

    public static final class core_IdMap {
        public static java.lang.Object func_148745_a(net.minecraft.core.IdMap o, int a0) throws Throwable {return o.byId(a0);}
        public static int func_148757_b(net.minecraft.core.IdMap o, java.lang.Object a0) throws Throwable {return o.getId(a0);}
    }

    public static final class core_IdMapper {
        public static int func_186804_a(net.minecraft.core.IdMapper o) throws Throwable {return o.size();}
        public static java.lang.Object func_148745_a(net.minecraft.core.IdMapper o, int a0) throws Throwable {return o.byId(a0);}
        public static int func_148757_b(net.minecraft.core.IdMapper o, java.lang.Object a0) throws Throwable {return o.getId(a0);}
        public static void func_148746_a(net.minecraft.core.IdMapper o, java.lang.Object a0, int a1) throws Throwable {o.addMapping(a0, a1);}
    }

    public static final class core_MappedRegistry {
        public static java.lang.Object func_148745_a(net.minecraft.core.MappedRegistry o, int a0) throws Throwable {return o.byId(a0);}
        public static int func_148757_b(net.minecraft.core.MappedRegistry o, java.lang.Object a0) throws Throwable {return o.getId(a0);}
        public static java.lang.Object func_82594_a(net.minecraft.core.MappedRegistry o, net.minecraft.resources.ResourceLocation a0) throws Throwable {return o.get(a0);}
        public static net.minecraft.resources.ResourceLocation func_177774_c(net.minecraft.core.MappedRegistry o, java.lang.Object a0) throws Throwable {return o.getKey(a0);}
        public static java.util.Set func_148742_b(net.minecraft.core.MappedRegistry o) throws Throwable {return o.keySet();}
    }

    public static final class core_NonNullList_S {
        public static net.minecraft.core.NonNullList func_191196_a() throws Throwable {return net.minecraft.core.NonNullList.create();}
        public static net.minecraft.core.NonNullList func_191197_a(int a0, java.lang.Object a1) throws Throwable {return net.minecraft.core.NonNullList.withSize(a0, a1);}
        public static net.minecraft.core.NonNullList func_193580_a(java.lang.Object a0, java.lang.Object[] a1) throws Throwable {return net.minecraft.core.NonNullList.of(a0, a1);}
    }

    public static final class core_Position {
        public static double func_82615_a(net.minecraft.core.Position o) throws Throwable {return o.x();}
        public static double func_82617_b(net.minecraft.core.Position o) throws Throwable {return o.y();}
        public static double func_82616_c(net.minecraft.core.Position o) throws Throwable {return o.z();}
    }

    public static final class core_Registry {
        public static int func_148757_b(net.minecraft.core.Registry o, java.lang.Object a0) throws Throwable {return o.getId(a0);}
        public static java.lang.Object func_82594_a(net.minecraft.core.Registry o, net.minecraft.resources.ResourceLocation a0) throws Throwable {return o.get(a0);}
        public static net.minecraft.resources.ResourceLocation func_177774_c(net.minecraft.core.Registry o, java.lang.Object a0) throws Throwable {return o.getKey(a0);}
        public static java.util.Set func_148742_b(net.minecraft.core.Registry o) throws Throwable {return o.keySet();}
    }

    public static final class core_Rotations {
        public static net.minecraft.nbt.ListTag func_179414_a(net.minecraft.core.Rotations o) throws Throwable {return o.save();}
        public static float func_179415_b(net.minecraft.core.Rotations o) throws Throwable {return o.getX();}
        public static float func_179416_c(net.minecraft.core.Rotations o) throws Throwable {return o.getY();}
        public static float func_179413_d(net.minecraft.core.Rotations o) throws Throwable {return o.getZ();}
    }

    public static final class core_Vec3i {
        public static net.minecraft.core.Vec3i func_177967_a(net.minecraft.core.Vec3i o, net.minecraft.core.Direction a0, int a1) throws Throwable {return o.relative(a0, a1);}
        public static net.minecraft.core.Vec3i func_177955_d(net.minecraft.core.Vec3i o, net.minecraft.core.Vec3i a0) throws Throwable {return o.cross(a0);}
        public static double func_177951_i(net.minecraft.core.Vec3i o, net.minecraft.core.Vec3i a0) throws Throwable {return o.distSqr(a0);}
        public static net.minecraft.core.Vec3i func_177979_c(net.minecraft.core.Vec3i o, int a0) throws Throwable {return o.below(a0);}
        public static net.minecraft.core.Vec3i func_177981_b(net.minecraft.core.Vec3i o, int a0) throws Throwable {return o.above(a0);}
        public static net.minecraft.core.Vec3i func_177977_b(net.minecraft.core.Vec3i o) throws Throwable {return o.below();}
        public static net.minecraft.core.Vec3i func_177984_a(net.minecraft.core.Vec3i o) throws Throwable {return o.above();}
        public static int func_177958_n(net.minecraft.core.Vec3i o) throws Throwable {return o.getX();}
        public static int func_177956_o(net.minecraft.core.Vec3i o) throws Throwable {return o.getY();}
        public static int func_177952_p(net.minecraft.core.Vec3i o) throws Throwable {return o.getZ();}
    }

    public static final class core_Vec3i_S {
        public static net.minecraft.core.Vec3i field_177959_e() {return net.minecraft.core.Vec3i.ZERO;}
    }

    public static final class core_dispenser_BoatDispenseItemBehavior {
        public static net.minecraft.world.item.ItemStack func_82487_b(net.minecraft.core.dispenser.BoatDispenseItemBehavior o, net.minecraft.core.dispenser.BlockSource a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.execute(a0, a1);}
    }

    public static final class core_dispenser_DefaultDispenseItemBehavior_S {
        public static void func_82486_a(net.minecraft.world.level.Level a0, net.minecraft.world.item.ItemStack a1, int a2, net.minecraft.core.Direction a3, net.minecraft.core.Position a4) throws Throwable {net.minecraft.core.dispenser.DefaultDispenseItemBehavior.spawnItem(a0, a1, a2, a3, a4);}
    }

    public static final class locale_Language_S {
        public static net.minecraft.locale.Language func_74808_a() throws Throwable {return net.minecraft.locale.Language.getInstance();}
    }

    public static final class nbt_ByteArrayTag {
        public static byte func_74732_a(net.minecraft.nbt.ByteArrayTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.ByteArrayTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.Tag func_74737_b(net.minecraft.nbt.ByteArrayTag o) throws Throwable {return o.copy();}
        public static byte[] func_150292_c(net.minecraft.nbt.ByteArrayTag o) throws Throwable {return o.getAsByteArray();}
    }

    public static final class nbt_ByteTag {
        public static byte func_74732_a(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.ByteTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.ByteTag func_74737_b(net.minecraft.nbt.ByteTag o) throws Throwable {return o.copy();}
        public static long func_150291_c(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.ByteTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_CompoundTag {
        public static byte func_74732_a(net.minecraft.nbt.CompoundTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.CompoundTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static java.util.UUID func_186857_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getUUID(a0);}
        public static void func_74774_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, byte a1) throws Throwable {o.putByte(a0, a1);}
        public static void func_74780_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, double a1) throws Throwable {o.putDouble(a0, a1);}
        public static void func_74776_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, float a1) throws Throwable {o.putFloat(a0, a1);}
        public static void func_74772_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, long a1) throws Throwable {o.putLong(a0, a1);}
        public static void func_74778_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, java.lang.String a1) throws Throwable {o.putString(a0, a1);}
        public static void func_186854_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, java.util.UUID a1) throws Throwable {o.putUUID(a0, a1);}
        public static void func_74777_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, short a1) throws Throwable {o.putShort(a0, a1);}
        public static void func_74757_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, boolean a1) throws Throwable {o.putBoolean(a0, a1);}
        public static void func_74773_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, byte[] a1) throws Throwable {o.putByteArray(a0, a1);}
        public static void func_74783_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, int[] a1) throws Throwable {o.putIntArray(a0, a1);}
        public static boolean func_186855_b(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.hasUUID(a0);}
        public static void func_74768_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0, int a1) throws Throwable {o.putInt(a0, a1);}
        public static net.minecraft.nbt.CompoundTag func_74737_b(net.minecraft.nbt.CompoundTag o) throws Throwable {return o.copy();}
        public static net.minecraft.nbt.Tag func_74781_a(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.get(a0);}
        public static boolean func_150297_b(net.minecraft.nbt.CompoundTag o, java.lang.String a0, int a1) throws Throwable {return o.contains(a0, a1);}
        public static java.util.Set func_150296_c(net.minecraft.nbt.CompoundTag o) throws Throwable {return o.getAllKeys();}
        public static byte func_150299_b(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getTagType(a0);}
        public static net.minecraft.nbt.ListTag func_150295_c(net.minecraft.nbt.CompoundTag o, java.lang.String a0, int a1) throws Throwable {return o.getList(a0, a1);}
        public static int func_186856_d(net.minecraft.nbt.CompoundTag o) throws Throwable {return o.size();}
        public static boolean func_74764_b(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.contains(a0);}
        public static byte func_74771_c(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getByte(a0);}
        public static short func_74765_d(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getShort(a0);}
        public static int func_74762_e(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getInt(a0);}
        public static long func_74763_f(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getLong(a0);}
        public static float func_74760_g(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getFloat(a0);}
        public static double func_74769_h(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getDouble(a0);}
        public static java.lang.String func_74779_i(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getString(a0);}
        public static byte[] func_74770_j(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getByteArray(a0);}
        public static int[] func_74759_k(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getIntArray(a0);}
        public static net.minecraft.nbt.CompoundTag func_74775_l(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getCompound(a0);}
        public static boolean func_74767_n(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {return o.getBoolean(a0);}
        public static void func_82580_o(net.minecraft.nbt.CompoundTag o, java.lang.String a0) throws Throwable {o.remove(a0);}
    }

    public static final class nbt_DoubleTag {
        public static byte func_74732_a(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.DoubleTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.DoubleTag func_74737_b(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.copy();}
        public static long func_150291_c(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.DoubleTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_EndTag {
        public static byte func_74732_a(net.minecraft.nbt.EndTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.EndTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.EndTag func_74737_b(net.minecraft.nbt.EndTag o) throws Throwable {return o.copy();}
    }

    public static final class nbt_FloatTag {
        public static byte func_74732_a(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.FloatTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.FloatTag func_74737_b(net.minecraft.nbt.FloatTag o) throws Throwable {return o.copy();}
        public static long func_150291_c(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.FloatTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_IntArrayTag {
        public static byte func_74732_a(net.minecraft.nbt.IntArrayTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.IntArrayTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.IntArrayTag func_74737_b(net.minecraft.nbt.IntArrayTag o) throws Throwable {return o.copy();}
        public static int[] func_150302_c(net.minecraft.nbt.IntArrayTag o) throws Throwable {return o.getAsIntArray();}
    }

    public static final class nbt_IntTag {
        public static byte func_74732_a(net.minecraft.nbt.IntTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.IntTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.IntTag func_74737_b(net.minecraft.nbt.IntTag o) throws Throwable {return o.copy();}
        public static long func_150291_c(net.minecraft.nbt.IntTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.IntTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.IntTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.IntTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.IntTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.IntTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_ListTag {
        public static byte func_74732_a(net.minecraft.nbt.ListTag o) throws Throwable {return o.getId();}
        public static net.minecraft.nbt.CompoundTag func_150305_b(net.minecraft.nbt.ListTag o, int a0) throws Throwable {return o.getCompound(a0);}
        public static void func_74734_a(net.minecraft.nbt.ListTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.ListTag func_74737_b(net.minecraft.nbt.ListTag o) throws Throwable {return o.copy();}
        public static int func_186858_c(net.minecraft.nbt.ListTag o, int a0) throws Throwable {return o.getInt(a0);}
        public static int[] func_150306_c(net.minecraft.nbt.ListTag o, int a0) throws Throwable {return o.getIntArray(a0);}
        public static double func_150309_d(net.minecraft.nbt.ListTag o, int a0) throws Throwable {return o.getDouble(a0);}
        public static float func_150308_e(net.minecraft.nbt.ListTag o, int a0) throws Throwable {return o.getFloat(a0);}
        public static java.lang.String func_150307_f(net.minecraft.nbt.ListTag o, int a0) throws Throwable {return o.getString(a0);}
    }

    public static final class nbt_LongArrayTag {
        public static byte func_74732_a(net.minecraft.nbt.LongArrayTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.LongArrayTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.LongArrayTag func_74737_b(net.minecraft.nbt.LongArrayTag o) throws Throwable {return o.copy();}
    }

    public static final class nbt_LongTag {
        public static byte func_74732_a(net.minecraft.nbt.LongTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.LongTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.LongTag func_74737_b(net.minecraft.nbt.LongTag o) throws Throwable {return o.copy();}
        public static long func_150291_c(net.minecraft.nbt.LongTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.LongTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.LongTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.LongTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.LongTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.LongTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_NbtIo_S {
        public static net.minecraft.nbt.CompoundTag func_74794_a(java.io.DataInput a0) throws Throwable {return net.minecraft.nbt.NbtIo.read(a0);}
        public static net.minecraft.nbt.CompoundTag func_152456_a(java.io.DataInput a0, net.minecraft.nbt.NbtAccounter a1) throws Throwable {return net.minecraft.nbt.NbtIo.read(a0, a1);}
        public static void func_74800_a(net.minecraft.nbt.CompoundTag a0, java.io.DataOutput a1) throws Throwable {net.minecraft.nbt.NbtIo.write(a0, a1);}
        public static void func_74799_a(net.minecraft.nbt.CompoundTag a0, java.io.OutputStream a1) throws Throwable {net.minecraft.nbt.NbtIo.writeCompressed(a0, a1);}
        public static void func_150663_a(net.minecraft.nbt.Tag a0, java.io.DataOutput a1) throws Throwable {net.minecraft.nbt.NbtIo.writeUnnamedTag(a0, a1);}
    }

    public static final class nbt_NbtUtils_S {
        public static net.minecraft.nbt.CompoundTag func_190009_a(net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return net.minecraft.nbt.NbtUtils.writeBlockState(a0);}
        public static net.minecraft.nbt.Tag func_186859_a(net.minecraft.core.BlockPos a0) throws Throwable {return net.minecraft.nbt.NbtUtils.writeBlockPos(a0);}
        public static java.util.UUID func_186860_b(net.minecraft.nbt.Tag a0) throws Throwable {return net.minecraft.nbt.NbtUtils.loadUUID(a0);}
        public static boolean func_181123_a(net.minecraft.nbt.Tag a0, net.minecraft.nbt.Tag a1, boolean a2) throws Throwable {return net.minecraft.nbt.NbtUtils.compareNbt(a0, a1, a2);}
    }

    public static final class nbt_NumericTag {
        public static long func_150291_c(net.minecraft.nbt.NumericTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.NumericTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.NumericTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.NumericTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.NumericTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.NumericTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_ShortTag {
        public static byte func_74732_a(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.ShortTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.ShortTag func_74737_b(net.minecraft.nbt.ShortTag o) throws Throwable {return o.copy();}
        public static long func_150291_c(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getAsLong();}
        public static int func_150287_d(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getAsInt();}
        public static short func_150289_e(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getAsShort();}
        public static byte func_150290_f(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getAsByte();}
        public static double func_150286_g(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getAsDouble();}
        public static float func_150288_h(net.minecraft.nbt.ShortTag o) throws Throwable {return o.getAsFloat();}
    }

    public static final class nbt_StringTag {
        public static byte func_74732_a(net.minecraft.nbt.StringTag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.StringTag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.StringTag func_74737_b(net.minecraft.nbt.StringTag o) throws Throwable {return o.copy();}
        public static java.lang.String func_150285_a_(net.minecraft.nbt.StringTag o) throws Throwable {return o.getAsString();}
    }

    public static final class nbt_Tag {
        public static byte func_74732_a(net.minecraft.nbt.Tag o) throws Throwable {return o.getId();}
        public static void func_74734_a(net.minecraft.nbt.Tag o, java.io.DataOutput a0) throws Throwable {o.write(a0);}
        public static net.minecraft.nbt.Tag func_74737_b(net.minecraft.nbt.Tag o) throws Throwable {return o.copy();}
        public static java.lang.String func_150285_a_(net.minecraft.nbt.Tag o) throws Throwable {return o.getAsString();}
    }

    public static final class nbt_TagParser {
        public static net.minecraft.nbt.Tag func_193610_d(net.minecraft.nbt.TagParser o) throws Throwable {return o.readValue();}
        public static net.minecraft.nbt.CompoundTag func_193593_f(net.minecraft.nbt.TagParser o) throws Throwable {return o.readStruct();}
    }

    public static final class nbt_TagParser_S {
        public static net.minecraft.nbt.CompoundTag func_180713_a(java.lang.String a0) throws Throwable {return net.minecraft.nbt.TagParser.parseTag(a0);}
    }

    public static final class network_CompressionEncoder {
        public static void func_179299_a(net.minecraft.network.CompressionEncoder o, int a0) throws Throwable {o.setThreshold(a0);}
    }

    public static final class network_Connection {
        public static void func_74428_b(net.minecraft.network.Connection o) throws Throwable {o.tick();}
        public static void func_150718_a(net.minecraft.network.Connection o, net.minecraft.network.chat.Component a0) throws Throwable {o.disconnect(a0);}
        public static void func_179290_a(net.minecraft.network.Connection o, net.minecraft.network.protocol.Packet a0) throws Throwable {o.send(a0);}
        public static java.net.SocketAddress func_74430_c(net.minecraft.network.Connection o) throws Throwable {return o.getRemoteAddress();}
        public static boolean func_150731_c(net.minecraft.network.Connection o) throws Throwable {return o.isMemoryConnection();}
        public static boolean func_179292_f(net.minecraft.network.Connection o) throws Throwable {return o.isEncrypted();}
        public static boolean func_150724_d(net.minecraft.network.Connection o) throws Throwable {return o.isConnected();}
        public static boolean func_179291_h(net.minecraft.network.Connection o) throws Throwable {return o.isConnecting();}
        public static net.minecraft.network.PacketListener func_150729_e(net.minecraft.network.Connection o) throws Throwable {return o.getPacketListener();}
        public static void func_150721_g(net.minecraft.network.Connection o) throws Throwable {o.setReadOnly();}
        public static void func_179293_l(net.minecraft.network.Connection o) throws Throwable {o.handleDisconnection();}
    }

    public static final class network_Connection_S {
        public static org.slf4j.Marker field_150740_a() {return net.minecraft.network.Connection.ROOT_MARKER;}
        public static org.slf4j.Marker field_150738_b() {return net.minecraft.network.Connection.PACKET_MARKER;}
        public static java.util.function.Supplier field_179295_d() {return net.minecraft.network.Connection.NETWORK_WORKER_GROUP;}
        public static java.util.function.Supplier field_181125_e() {return net.minecraft.network.Connection.NETWORK_EPOLL_WORKER_GROUP;}
        public static java.util.function.Supplier field_179296_e() {return net.minecraft.network.Connection.LOCAL_WORKER_GROUP;}
        public static net.minecraft.network.Connection func_150722_a(java.net.SocketAddress a0) throws Throwable {return net.minecraft.network.Connection.connectToLocalServer(a0);}
    }

    public static final class network_FriendlyByteBuf {
        public static byte[] func_179251_a(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readByteArray();}
        public static net.minecraft.network.FriendlyByteBuf func_179255_a(net.minecraft.network.FriendlyByteBuf o, net.minecraft.core.BlockPos a0) throws Throwable {return o.writeBlockPos(a0);}
        public static java.lang.Enum func_179257_a(net.minecraft.network.FriendlyByteBuf o, java.lang.Class a0) throws Throwable {return o.readEnum(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_179249_a(net.minecraft.network.FriendlyByteBuf o, java.lang.Enum a0) throws Throwable {return o.writeEnum(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_180714_a(net.minecraft.network.FriendlyByteBuf o, java.lang.String a0) throws Throwable {return o.writeUtf(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_192574_a(net.minecraft.network.FriendlyByteBuf o, java.util.Date a0) throws Throwable {return o.writeDate(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_179252_a(net.minecraft.network.FriendlyByteBuf o, java.util.UUID a0) throws Throwable {return o.writeUUID(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_192572_a(net.minecraft.network.FriendlyByteBuf o, net.minecraft.resources.ResourceLocation a0) throws Throwable {return o.writeResourceLocation(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_179250_a(net.minecraft.network.FriendlyByteBuf o, byte[] a0) throws Throwable {return o.writeByteArray(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_186875_a(net.minecraft.network.FriendlyByteBuf o, int[] a0) throws Throwable {return o.writeVarIntArray(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_186865_a(net.minecraft.network.FriendlyByteBuf o, long[] a0) throws Throwable {return o.writeLongArray(a0);}
        public static long[] func_189423_a(net.minecraft.network.FriendlyByteBuf o, long[] a0, int a1) throws Throwable {return o.readLongArray(a0, a1);}
        public static int[] func_186863_b(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readVarIntArray();}
        public static byte[] func_189425_b(net.minecraft.network.FriendlyByteBuf o, int a0) throws Throwable {return o.readByteArray(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_179254_b(net.minecraft.network.FriendlyByteBuf o, long a0) throws Throwable {return o.writeVarLong(a0);}
        public static long[] func_186873_b(net.minecraft.network.FriendlyByteBuf o, long[] a0) throws Throwable {return o.readLongArray(a0);}
        public static int[] func_189424_c(net.minecraft.network.FriendlyByteBuf o, int a0) throws Throwable {return o.readVarIntArray(a0);}
        public static net.minecraft.network.FriendlyByteBuf func_150787_b(net.minecraft.network.FriendlyByteBuf o, int a0) throws Throwable {return o.writeVarInt(a0);}
        public static net.minecraft.core.BlockPos func_179259_c(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readBlockPos();}
        public static java.lang.String func_150789_c(net.minecraft.network.FriendlyByteBuf o, int a0) throws Throwable {return o.readUtf(a0);}
        public static int func_150792_a(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readVarInt();}
        public static long func_179260_f(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readVarLong();}
        public static java.util.UUID func_179253_g(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readUUID();}
        public static net.minecraft.nbt.CompoundTag func_150793_b(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readNbt();}
        public static net.minecraft.resources.ResourceLocation func_192575_l(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readResourceLocation();}
        public static java.util.Date func_192573_m(net.minecraft.network.FriendlyByteBuf o) throws Throwable {return o.readDate();}
    }

    public static final class network_chat_ClickEvent {
        public static net.minecraft.network.chat.ClickEvent.Action func_150669_a(net.minecraft.network.chat.ClickEvent o) throws Throwable {return o.getAction();}
        public static java.lang.String func_150668_b(net.minecraft.network.chat.ClickEvent o) throws Throwable {return o.getValue();}
    }

    public static final class network_chat_ClickEvent_Action {
        public static boolean func_150674_a(net.minecraft.network.chat.ClickEvent.Action o) throws Throwable {return o.isAllowedFromServer();}
    }

    public static final class network_chat_Component {
        public static net.minecraft.network.chat.ComponentContents func_150261_e(net.minecraft.network.chat.Component o) throws Throwable {return o.getContents();}
        public static java.util.List func_150253_a(net.minecraft.network.chat.Component o) throws Throwable {return o.getSiblings();}
        public static net.minecraft.network.chat.Style func_150256_b(net.minecraft.network.chat.Component o) throws Throwable {return o.getStyle();}
    }

    public static final class network_chat_HoverEvent {
        public static net.minecraft.network.chat.HoverEvent.Action func_150701_a(net.minecraft.network.chat.HoverEvent o) throws Throwable {return o.getAction();}
    }

    public static final class network_chat_HoverEvent_Action {
        public static boolean func_150686_a(net.minecraft.network.chat.HoverEvent.Action o) throws Throwable {return o.isAllowedFromServer();}
    }

    public static final class network_chat_Style {
        public static boolean func_150223_b(net.minecraft.network.chat.Style o) throws Throwable {return o.isBold();}
        public static boolean func_150242_c(net.minecraft.network.chat.Style o) throws Throwable {return o.isItalic();}
        public static boolean func_150236_d(net.minecraft.network.chat.Style o) throws Throwable {return o.isStrikethrough();}
        public static boolean func_150234_e(net.minecraft.network.chat.Style o) throws Throwable {return o.isUnderlined();}
        public static boolean func_150233_f(net.minecraft.network.chat.Style o) throws Throwable {return o.isObfuscated();}
        public static boolean func_150229_g(net.minecraft.network.chat.Style o) throws Throwable {return o.isEmpty();}
        public static net.minecraft.network.chat.ClickEvent func_150235_h(net.minecraft.network.chat.Style o) throws Throwable {return o.getClickEvent();}
        public static net.minecraft.network.chat.HoverEvent func_150210_i(net.minecraft.network.chat.Style o) throws Throwable {return o.getHoverEvent();}
        public static java.lang.String func_179986_j(net.minecraft.network.chat.Style o) throws Throwable {return o.getInsertion();}
    }

    public static final class network_syncher_EntityDataSerializer {
        public static net.minecraft.network.syncher.EntityDataAccessor func_187161_a(net.minecraft.network.syncher.EntityDataSerializer o, int a0) throws Throwable {return o.createAccessor(a0);}
        public static java.lang.Object func_192717_a(net.minecraft.network.syncher.EntityDataSerializer o, java.lang.Object a0) throws Throwable {return o.copy(a0);}
    }

    public static final class network_syncher_EntityDataSerializers_S {
        public static net.minecraft.network.syncher.EntityDataSerializer field_187191_a() {return net.minecraft.network.syncher.EntityDataSerializers.BYTE;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187192_b() {return net.minecraft.network.syncher.EntityDataSerializers.INT;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187193_c() {return net.minecraft.network.syncher.EntityDataSerializers.FLOAT;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187194_d() {return net.minecraft.network.syncher.EntityDataSerializers.STRING;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187195_e() {return net.minecraft.network.syncher.EntityDataSerializers.COMPONENT;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187196_f() {return net.minecraft.network.syncher.EntityDataSerializers.ITEM_STACK;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187197_g() {return net.minecraft.network.syncher.EntityDataSerializers.BLOCK_STATE;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187198_h() {return net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187199_i() {return net.minecraft.network.syncher.EntityDataSerializers.ROTATIONS;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187200_j() {return net.minecraft.network.syncher.EntityDataSerializers.BLOCK_POS;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187201_k() {return net.minecraft.network.syncher.EntityDataSerializers.OPTIONAL_BLOCK_POS;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187202_l() {return net.minecraft.network.syncher.EntityDataSerializers.DIRECTION;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_187203_m() {return net.minecraft.network.syncher.EntityDataSerializers.OPTIONAL_UUID;}
        public static net.minecraft.network.syncher.EntityDataSerializer field_192734_n() {return net.minecraft.network.syncher.EntityDataSerializers.COMPOUND_TAG;}
        public static net.minecraft.network.syncher.EntityDataSerializer func_187190_a(int a0) throws Throwable {return net.minecraft.network.syncher.EntityDataSerializers.getSerializer(a0);}
        public static void func_187189_a(net.minecraft.network.syncher.EntityDataSerializer a0) throws Throwable {net.minecraft.network.syncher.EntityDataSerializers.registerSerializer(a0);}
        public static int func_187188_b(net.minecraft.network.syncher.EntityDataSerializer a0) throws Throwable {return net.minecraft.network.syncher.EntityDataSerializers.getSerializedId(a0);}
    }

    public static final class network_syncher_SynchedEntityData {
        public static boolean func_187223_a(net.minecraft.network.syncher.SynchedEntityData o) throws Throwable {return o.isDirty();}
        public static void func_187218_a(net.minecraft.network.syncher.SynchedEntityData o, java.util.List a0) throws Throwable {o.assignValues(a0);}
        public static java.lang.Object func_187225_a(net.minecraft.network.syncher.SynchedEntityData o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {return o.get(a0);}
        public static java.util.List func_187221_b(net.minecraft.network.syncher.SynchedEntityData o) throws Throwable {return o.packDirty();}
        public static void func_187227_b(net.minecraft.network.syncher.SynchedEntityData o, net.minecraft.network.syncher.EntityDataAccessor a0, java.lang.Object a1) throws Throwable {o.set(a0, a1);}
    }

    public static final class network_syncher_SynchedEntityData_S {
        public static net.minecraft.network.syncher.EntityDataAccessor func_187226_a(java.lang.Class a0, net.minecraft.network.syncher.EntityDataSerializer a1) throws Throwable {return net.minecraft.network.syncher.SynchedEntityData.defineId(a0, a1);}
    }

    public static final class network_syncher_SynchedEntityData_DataItem {
        public static net.minecraft.network.syncher.EntityDataAccessor func_187205_a(net.minecraft.network.syncher.SynchedEntityData.DataItem o) throws Throwable {return o.getAccessor();}
        public static void func_187210_a(net.minecraft.network.syncher.SynchedEntityData.DataItem o, java.lang.Object a0) throws Throwable {o.setValue(a0);}
        public static void func_187208_a(net.minecraft.network.syncher.SynchedEntityData.DataItem o, boolean a0) throws Throwable {o.setDirty(a0);}
        public static java.lang.Object func_187206_b(net.minecraft.network.syncher.SynchedEntityData.DataItem o) throws Throwable {return o.getValue();}
        public static boolean func_187209_c(net.minecraft.network.syncher.SynchedEntityData.DataItem o) throws Throwable {return o.isDirty();}
    }

    public static final class resources_ResourceLocation {
        public static java.lang.String func_110623_a(net.minecraft.resources.ResourceLocation o) throws Throwable {return o.getPath();}
        public static java.lang.String func_110624_b(net.minecraft.resources.ResourceLocation o) throws Throwable {return o.getNamespace();}
    }

    public static final class server_Bootstrap_S {
        public static java.io.PrintStream field_179872_a() {return net.minecraft.server.Bootstrap.STDOUT;}
        public static void func_151354_b() throws Throwable {net.minecraft.server.Bootstrap.bootStrap();}
        public static void func_179870_a(java.lang.String a0) throws Throwable {net.minecraft.server.Bootstrap.realStdoutPrintln(a0);}
    }

    public static final class server_ChainedJsonException {
        public static void func_151380_a(net.minecraft.server.ChainedJsonException o, java.lang.String a0) throws Throwable {o.prependJsonKey(a0);}
        public static void func_151381_b(net.minecraft.server.ChainedJsonException o, java.lang.String a0) throws Throwable {o.setFilenameAndFlush(a0);}
    }

    public static final class server_ChainedJsonException_S {
        public static net.minecraft.server.ChainedJsonException func_151379_a(java.lang.Exception a0) throws Throwable {return net.minecraft.server.ChainedJsonException.forException(a0);}
    }

    public static final class server_ChainedJsonException_Entry {
        public static java.lang.String func_151372_b(net.minecraft.server.ChainedJsonException.Entry o) throws Throwable {return o.getJsonKeys();}
    }

    public static final class server_ConsoleInput {
        public static java.lang.String field_73702_a(net.minecraft.server.ConsoleInput o) {return o.msg;}
        public static net.minecraft.commands.CommandSourceStack field_73701_b(net.minecraft.server.ConsoleInput o) {return o.source;}
    }

    public static final class server_Eula {
        public static boolean func_154346_a(net.minecraft.server.Eula o) throws Throwable {return o.hasAgreedToEULA();}
    }

    public static final class server_PlayerAdvancements {
        public static void func_192745_a(net.minecraft.server.PlayerAdvancements o) throws Throwable {o.stopListening();}
        public static void func_192739_a(net.minecraft.server.PlayerAdvancements o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.setPlayer(a0);}
        public static void func_192749_b(net.minecraft.server.PlayerAdvancements o) throws Throwable {o.save();}
        public static void func_192741_b(net.minecraft.server.PlayerAdvancements o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.flushDirty(a0);}
    }

    public static final class server_RunningOnDifferentThreadException_S {
        public static net.minecraft.server.RunningOnDifferentThreadException field_179886_a() {return net.minecraft.server.RunningOnDifferentThreadException.RUNNING_ON_DIFFERENT_THREAD;}
    }

    public static final class server_ServerFunctionManager {
        public static void func_73660_a(net.minecraft.server.ServerFunctionManager o) throws Throwable {o.tick();}
    }

    public static final class server_ServerInterface {
        public static java.lang.String func_71252_i(net.minecraft.server.ServerInterface o, java.lang.String a0) throws Throwable {return o.runCommand(a0);}
        public static int func_71234_u(net.minecraft.server.ServerInterface o) throws Throwable {return o.getServerPort();}
        public static java.lang.String[] func_71213_z(net.minecraft.server.ServerInterface o) throws Throwable {return o.getPlayerNames();}
        public static java.lang.String func_71277_t(net.minecraft.server.ServerInterface o) throws Throwable {return o.getServerIp();}
        public static java.lang.String func_71274_v(net.minecraft.server.ServerInterface o) throws Throwable {return o.getServerName();}
        public static java.lang.String func_71258_A(net.minecraft.server.ServerInterface o) throws Throwable {return o.getPluginNames();}
    }

    public static final class server_ServerScoreboard {
        public static void func_96522_a(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.onObjectiveAdded(a0);}
        public static void func_96523_a(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.onTeamAdded(a0);}
        public static void func_186684_a(net.minecraft.server.ServerScoreboard o, java.lang.Runnable a0) throws Throwable {o.addDirtyListener(a0);}
        public static void func_96538_b(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.onTeamChanged(a0);}
        public static void func_96512_b(net.minecraft.server.ServerScoreboard o, java.lang.String a0, net.minecraft.world.scores.PlayerTeam a1) throws Throwable {o.removePlayerFromTeam(a0, a1);}
        public static void func_96533_c(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.onObjectiveRemoved(a0);}
        public static void func_96513_c(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.onTeamRemoved(a0);}
        public static java.util.List func_96550_d(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {return o.getStartTrackingPackets(a0);}
        public static void func_96549_e(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.startTrackingObjective(a0);}
        public static java.util.List func_96548_f(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {return o.getStopTrackingPackets(a0);}
        public static void func_96546_g(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.stopTrackingObjective(a0);}
        public static int func_96552_h(net.minecraft.server.ServerScoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {return o.getObjectiveDisplaySlotCount(a0);}
    }

    public static final class server_bossevents_CustomBossEvent {
        public static void func_186760_a(net.minecraft.server.bossevents.CustomBossEvent o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.addPlayer(a0);}
        public static void func_186761_b(net.minecraft.server.bossevents.CustomBossEvent o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.removePlayer(a0);}
    }

    public static final class server_gui_MinecraftServerGui {
        public static void func_164247_a(net.minecraft.server.gui.MinecraftServerGui o, javax.swing.JTextArea a0, javax.swing.JScrollPane a1, java.lang.String a2) throws Throwable {o.print(a0, a1, a2);}
    }

    public static final class server_gui_PlayerListComponent {
        public static void func_73660_a(net.minecraft.server.gui.PlayerListComponent o) throws Throwable {o.tick();}
    }

    public static final class server_level_BlockDestructionProgress {
        public static void func_73107_a(net.minecraft.server.level.BlockDestructionProgress o, int a0) throws Throwable {o.setProgress(a0);}
        public static net.minecraft.core.BlockPos func_180246_b(net.minecraft.server.level.BlockDestructionProgress o) throws Throwable {return o.getPos();}
        public static void func_82744_b(net.minecraft.server.level.BlockDestructionProgress o, int a0) throws Throwable {o.updateTick(a0);}
        public static int func_73106_e(net.minecraft.server.level.BlockDestructionProgress o) throws Throwable {return o.getProgress();}
        public static int func_82743_f(net.minecraft.server.level.BlockDestructionProgress o) throws Throwable {return o.getUpdatedRenderTick();}
    }

    public static final class server_level_DemoMode {
        public static void func_73075_a(net.minecraft.server.level.DemoMode o) throws Throwable {o.tick();}
        public static net.minecraft.world.InteractionResult func_187250_a(net.minecraft.server.level.DemoMode o, net.minecraft.server.level.ServerPlayer a0, net.minecraft.world.level.Level a1, net.minecraft.world.item.ItemStack a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.useItem(a0, a1, a2, a3);}
    }

    public static final class server_level_ServerBossEvent {
        public static void func_186760_a(net.minecraft.server.level.ServerBossEvent o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.addPlayer(a0);}
        public static void func_186745_a(net.minecraft.server.level.ServerBossEvent o, net.minecraft.world.BossEvent.BossBarColor a0) throws Throwable {o.setColor(a0);}
        public static void func_186746_a(net.minecraft.server.level.ServerBossEvent o, net.minecraft.world.BossEvent.BossBarOverlay a0) throws Throwable {o.setOverlay(a0);}
        public static void func_186739_a(net.minecraft.server.level.ServerBossEvent o, net.minecraft.network.chat.Component a0) throws Throwable {o.setName(a0);}
        public static net.minecraft.world.BossEvent func_186741_a(net.minecraft.server.level.ServerBossEvent o, boolean a0) throws Throwable {return o.setDarkenScreen(a0);}
        public static void func_186761_b(net.minecraft.server.level.ServerBossEvent o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.removePlayer(a0);}
        public static net.minecraft.world.BossEvent func_186742_b(net.minecraft.server.level.ServerBossEvent o, boolean a0) throws Throwable {return o.setPlayBossMusic(a0);}
        public static net.minecraft.world.BossEvent func_186743_c(net.minecraft.server.level.ServerBossEvent o, boolean a0) throws Throwable {return o.setCreateWorldFog(a0);}
        public static void func_186758_d(net.minecraft.server.level.ServerBossEvent o, boolean a0) throws Throwable {o.setVisible(a0);}
        public static java.util.Collection func_186757_c(net.minecraft.server.level.ServerBossEvent o) throws Throwable {return o.getPlayers();}
    }

    public static final class server_level_ServerChunkCache {
        public static boolean func_73149_a(net.minecraft.server.level.ServerChunkCache o, int a0, int a1) throws Throwable {return o.hasChunk(a0, a1);}
        public static java.lang.String func_73148_d(net.minecraft.server.level.ServerChunkCache o) throws Throwable {return o.gatherStats();}
        public static int func_73152_e(net.minecraft.server.level.ServerChunkCache o) throws Throwable {return o.getLoadedChunksCount();}
    }

    public static final class server_level_ServerLevel {
        public static boolean field_73058_d(net.minecraft.server.level.ServerLevel o) {return o.noSave;}
        public static void field_73058_d(net.minecraft.server.level.ServerLevel o, boolean v) {o.noSave = v;}
        public static net.minecraft.world.entity.Entity func_73045_a(net.minecraft.server.level.ServerLevel o, int a0) throws Throwable {return o.getEntity(a0);}
        public static void func_175715_c(net.minecraft.server.level.ServerLevel o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.destroyBlockProgress(a0, a1, a2);}
        public static void func_72960_a(net.minecraft.server.level.ServerLevel o, net.minecraft.world.entity.Entity a0, byte a1) throws Throwable {o.broadcastEntityEvent(a0, a1);}
        public static boolean func_175660_a(net.minecraft.server.level.ServerLevel o, net.minecraft.world.entity.player.Player a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.mayInteract(a0, a1);}
        public static void func_175641_c(net.minecraft.server.level.ServerLevel o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.Block a1, int a2, int a3) throws Throwable {o.blockEvent(a0, a1, a2, a3);}
        public static void func_184138_a(net.minecraft.server.level.ServerLevel o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, net.minecraft.world.level.block.state.BlockState a2, int a3) throws Throwable {o.sendBlockUpdated(a0, a1, a2, a3);}
        public static void func_72835_b(net.minecraft.server.level.ServerLevel o, java.util.function.BooleanSupplier a0) throws Throwable {o.tick(a0);}
        public static void func_175669_a(net.minecraft.server.level.ServerLevel o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.globalLevelEvent(a0, a1, a2);}
        public static net.minecraft.server.level.ServerChunkCache func_72863_F(net.minecraft.server.level.ServerLevel o) throws Throwable {return o.getChunkSource();}
        public static net.minecraft.server.MinecraftServer func_73046_m(net.minecraft.server.level.ServerLevel o) throws Throwable {return o.getServer();}
        public static net.minecraft.world.level.portal.PortalForcer func_85176_s(net.minecraft.server.level.ServerLevel o) throws Throwable {return o.getPortalForcer();}
        public static net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager func_184163_y(net.minecraft.server.level.ServerLevel o) throws Throwable {return o.getStructureManager();}
        public static long func_72905_C(net.minecraft.server.level.ServerLevel o) throws Throwable {return o.getSeed();}
        public static net.minecraft.server.ServerScoreboard func_96441_U(net.minecraft.server.level.ServerLevel o) throws Throwable {return o.getScoreboard();}
        public static void func_72854_c(net.minecraft.server.level.ServerLevel o) throws Throwable {o.updateSleepingPlayerList();}
        public static void func_82742_i(net.minecraft.server.level.ServerLevel o) throws Throwable {o.resetEmptyTime();}
    }

    public static final class server_level_ServerPlayer {
        public static net.minecraft.server.network.ServerGamePacketListenerImpl field_71135_a(net.minecraft.server.level.ServerPlayer o) {return o.connection;}
        public static void field_71135_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.server.network.ServerGamePacketListenerImpl v) {o.connection = v;}
        public static net.minecraft.server.MinecraftServer field_71133_b(net.minecraft.server.level.ServerPlayer o) {return o.server;}
        public static net.minecraft.server.level.ServerPlayerGameMode field_71134_c(net.minecraft.server.level.ServerPlayer o) {return o.gameMode;}
        public static boolean field_71136_j(net.minecraft.server.level.ServerPlayer o) {return o.wonGame;}
        public static void field_71136_j(net.minecraft.server.level.ServerPlayer o, boolean v) {o.wonGame = v;}
        public static boolean field_192040_cp(net.minecraft.server.level.ServerPlayer o) {return o.seenCredits;}
        public static void field_192040_cp(net.minecraft.server.level.ServerPlayer o, boolean v) {o.seenCredits = v;}
        public static void func_70634_a(net.minecraft.server.level.ServerPlayer o, double a0, double a1, double a2) throws Throwable {o.teleportTo(a0, a1, a2);}
        public static void func_110430_a(net.minecraft.server.level.ServerPlayer o, float a0, float a1, boolean a2, boolean a3) throws Throwable {o.setPlayerInput(a0, a1, a2, a3);}
        public static boolean func_174827_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {return o.broadcastToPlayer(a0);}
        public static void func_193104_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.server.level.ServerPlayer a0, boolean a1) throws Throwable {o.restoreFrom(a0, a1);}
        public static void func_175145_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.stats.Stat a0) throws Throwable {o.resetStat(a0);}
        public static void func_71064_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.stats.Stat a0, int a1) throws Throwable {o.awardStat(a0, a1);}
        public static void func_184609_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.InteractionHand a0) throws Throwable {o.swing(a0);}
        public static void func_70645_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.die(a0);}
        public static boolean func_70097_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static void func_71009_b(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.crit(a0);}
        public static void func_71001_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0, int a1) throws Throwable {o.take(a0, a1);}
        public static void func_191956_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0, int a1, net.minecraft.world.damagesource.DamageSource a2) throws Throwable {o.awardKillScore(a0, a1, a2);}
        public static boolean func_184205_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0, boolean a1) throws Throwable {return o.startRiding(a0, a1);}
        public static void func_184826_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.animal.horse.AbstractHorse a0, net.minecraft.world.Container a1) throws Throwable {o.openHorseInventory(a0, a1);}
        public static boolean func_96122_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.canHarmPlayer(a0);}
        public static void func_192024_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.item.ItemStack a0, int a1) throws Throwable {o.onEnchantmentPerformed(a0, a1);}
        public static void func_184814_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.InteractionHand a1) throws Throwable {o.openItemGui(a0, a1);}
        public static net.minecraft.world.entity.item.ItemEntity func_146097_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.item.ItemStack a0, boolean a1, boolean a2) throws Throwable {return o.drop(a0, a1, a2);}
        public static boolean func_71033_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.level.GameType a0) throws Throwable {return o.setGameMode(a0);}
        public static void func_184824_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.level.block.entity.CommandBlockEntity a0) throws Throwable {o.openCommandBlock(a0);}
        public static void func_191955_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {o.onInsideBlock(a0);}
        public static void func_70037_a(net.minecraft.server.level.ServerPlayer o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_146105_b(net.minecraft.server.level.ServerPlayer o, net.minecraft.network.chat.Component a0, boolean a1) throws Throwable {o.displayClientMessage(a0, a1);}
        public static boolean func_180431_b(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {return o.isInvulnerableTo(a0);}
        public static void func_71047_c(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.magicCrit(a0);}
        public static void func_82242_a(net.minecraft.server.level.ServerPlayer o, int a0) throws Throwable {o.giveExperienceLevels(a0);}
        public static void func_175399_e(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.setCamera(a0);}
        public static void func_71059_n(net.minecraft.server.level.ServerPlayer o, net.minecraft.world.entity.Entity a0) throws Throwable {o.attack(a0);}
        public static void func_152111_bt(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.onEnterCombat();}
        public static void func_152112_bu(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.onLeaveCombat();}
        public static void func_70071_h_(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.tick();}
        public static void func_184210_p(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.stopRiding();}
        public static void func_71053_j(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.closeContainer();}
        public static void func_71128_l(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.doCloseContainer();}
        public static void func_71123_m(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.disconnect();}
        public static boolean func_193105_t(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.hasDisconnected();}
        public static void func_71118_n(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.resetSentInfo();}
        public static void func_71016_p(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.onUpdateAbilities();}
        public static java.lang.String func_71114_r(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getIpAddress();}
        public static net.minecraft.world.entity.player.ChatVisiblity func_147096_v(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getChatVisibility();}
        public static void func_143004_u(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.resetLastActionTime();}
        public static net.minecraft.stats.ServerStatsCounter func_147099_x(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getStats();}
        public static net.minecraft.stats.ServerRecipeBook func_192037_E(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getRecipeBook();}
        public static net.minecraft.world.entity.Entity func_175398_C(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getCamera();}
        public static long func_154331_x(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getLastActionTime();}
        public static net.minecraft.network.chat.Component func_175396_E(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getTabListDisplayName();}
        public static boolean func_184850_K(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.isChangingDimension();}
        public static void func_184846_L(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.hasChangedDimension();}
        public static net.minecraft.server.PlayerAdvancements func_192039_O(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.getAdvancements();}
        public static boolean func_175149_v(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.isSpectator();}
        public static boolean func_184812_l_(net.minecraft.server.level.ServerPlayer o) throws Throwable {return o.isCreative();}
        public static void func_71127_g(net.minecraft.server.level.ServerPlayer o) throws Throwable {o.doTick();}
    }

    public static final class server_level_ServerPlayerGameMode {
        public static void func_73075_a(net.minecraft.server.level.ServerPlayerGameMode o) throws Throwable {o.tick();}
        public static void func_73080_a(net.minecraft.server.level.ServerPlayerGameMode o, net.minecraft.server.level.ServerLevel a0) throws Throwable {o.setLevel(a0);}
        public static net.minecraft.world.InteractionResult func_187250_a(net.minecraft.server.level.ServerPlayerGameMode o, net.minecraft.server.level.ServerPlayer a0, net.minecraft.world.level.Level a1, net.minecraft.world.item.ItemStack a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.useItem(a0, a1, a2, a3);}
        public static boolean func_180237_b(net.minecraft.server.level.ServerPlayerGameMode o, net.minecraft.core.BlockPos a0) throws Throwable {return o.destroyBlock(a0);}
        public static net.minecraft.world.level.GameType func_73081_b(net.minecraft.server.level.ServerPlayerGameMode o) throws Throwable {return o.getGameModeForPlayer();}
        public static boolean func_180239_c(net.minecraft.server.level.ServerPlayerGameMode o) throws Throwable {return o.isSurvival();}
        public static boolean func_73083_d(net.minecraft.server.level.ServerPlayerGameMode o) throws Throwable {return o.isCreative();}
    }

    public static final class server_level_WorldGenRegion {
        public static net.minecraft.world.entity.player.Player func_190525_a(net.minecraft.server.level.WorldGenRegion o, double a0, double a1, double a2, double a3, java.util.function.Predicate a4) throws Throwable {return o.getNearestPlayer(a0, a1, a2, a3, a4);}
        public static java.util.List func_175674_a(net.minecraft.server.level.WorldGenRegion o, net.minecraft.world.entity.Entity a0, net.minecraft.world.phys.AABB a1, java.util.function.Predicate a2) throws Throwable {return o.getEntities(a0, a1, a2);}
        public static void func_184133_a(net.minecraft.server.level.WorldGenRegion o, net.minecraft.world.entity.player.Player a0, net.minecraft.core.BlockPos a1, net.minecraft.sounds.SoundEvent a2, net.minecraft.sounds.SoundSource a3, float a4, float a5) throws Throwable {o.playSound(a0, a1, a2, a3, a4, a5);}
        public static int func_175657_ab(net.minecraft.server.level.WorldGenRegion o) throws Throwable {return o.getSkyDarken();}
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.server.level.WorldGenRegion o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static net.minecraft.world.DifficultyInstance func_175649_E(net.minecraft.server.level.WorldGenRegion o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getCurrentDifficultyAt(a0);}
        public static net.minecraft.world.level.border.WorldBorder func_175723_af(net.minecraft.server.level.WorldGenRegion o) throws Throwable {return o.getWorldBorder();}
        public static net.minecraft.world.level.storage.LevelData func_72912_H(net.minecraft.server.level.WorldGenRegion o) throws Throwable {return o.getLevelData();}
        public static long func_72905_C(net.minecraft.server.level.WorldGenRegion o) throws Throwable {return o.getSeed();}
        public static net.minecraft.world.level.chunk.ChunkSource func_72863_F(net.minecraft.server.level.WorldGenRegion o) throws Throwable {return o.getChunkSource();}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.server.level.WorldGenRegion o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
        public static int func_181545_F(net.minecraft.server.level.WorldGenRegion o) throws Throwable {return o.getSeaLevel();}
    }

    public static final class server_network_MemoryServerHandshakePacketListenerImpl {
        public static void func_147383_a(net.minecraft.server.network.MemoryServerHandshakePacketListenerImpl o, net.minecraft.network.protocol.handshake.ClientIntentionPacket a0) throws Throwable {o.handleIntention(a0);}
    }

    public static final class server_network_ServerConnectionListener {
        public static boolean field_151277_a(net.minecraft.server.network.ServerConnectionListener o) {return o.running;}
        public static void field_151277_a(net.minecraft.server.network.ServerConnectionListener o, boolean v) {o.running = v;}
        public static java.net.SocketAddress func_151270_a(net.minecraft.server.network.ServerConnectionListener o) throws Throwable {return o.startMemoryChannel();}
        public static void func_151265_a(net.minecraft.server.network.ServerConnectionListener o, java.net.InetAddress a0, int a1) throws Throwable {o.startTcpServerListener(a0, a1);}
        public static void func_151268_b(net.minecraft.server.network.ServerConnectionListener o) throws Throwable {o.stop();}
        public static void func_151269_c(net.minecraft.server.network.ServerConnectionListener o) throws Throwable {o.tick();}
        public static net.minecraft.server.MinecraftServer func_151267_d(net.minecraft.server.network.ServerConnectionListener o) throws Throwable {return o.getServer();}
    }

    public static final class server_network_ServerConnectionListener_S {
        public static java.util.function.Supplier field_151276_c() {return net.minecraft.server.network.ServerConnectionListener.SERVER_EVENT_GROUP;}
        public static java.util.function.Supplier field_181141_b() {return net.minecraft.server.network.ServerConnectionListener.SERVER_EPOLL_EVENT_GROUP;}
    }

    public static final class server_network_ServerGamePacketListenerImpl {
        public static net.minecraft.server.level.ServerPlayer field_147369_b(net.minecraft.server.network.ServerGamePacketListenerImpl o) {return o.player;}
        public static void field_147369_b(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.server.level.ServerPlayer v) {o.player = v;}
        public static void func_147364_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, double a0, double a1, double a2, float a3, float a4) throws Throwable {o.teleport(a0, a1, a2, a3, a4);}
        public static void func_175089_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, double a0, double a1, double a2, float a3, float a4, java.util.Set a5) throws Throwable {o.teleport(a0, a1, a2, a3, a4, a5);}
        public static void func_184339_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket a0) throws Throwable {o.handleAcceptTeleportPacket(a0);}
        public static void func_147354_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundChatPacket a0) throws Throwable {o.handleChat(a0);}
        public static void func_147342_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundClientCommandPacket a0) throws Throwable {o.handleClientCommand(a0);}
        public static void func_147352_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.common.ServerboundClientInformationPacket a0) throws Throwable {o.handleClientInformation(a0);}
        public static void func_147338_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket a0) throws Throwable {o.handleContainerButtonClick(a0);}
        public static void func_147351_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundContainerClickPacket a0) throws Throwable {o.handleContainerClick(a0);}
        public static void func_147356_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundContainerClosePacket a0) throws Throwable {o.handleContainerClose(a0);}
        public static void func_147349_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket a0) throws Throwable {o.handleCustomPayload(a0);}
        public static void func_147340_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundInteractPacket a0) throws Throwable {o.handleInteract(a0);}
        public static void func_147347_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundMovePlayerPacket a0) throws Throwable {o.handleMovePlayer(a0);}
        public static void func_184338_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket a0) throws Throwable {o.handleMoveVehicle(a0);}
        public static void func_184340_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket a0) throws Throwable {o.handlePaddleBoat(a0);}
        public static void func_194308_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket a0) throws Throwable {o.handlePlaceRecipe(a0);}
        public static void func_147348_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket a0) throws Throwable {o.handlePlayerAbilities(a0);}
        public static void func_147345_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundPlayerActionPacket a0) throws Throwable {o.handlePlayerAction(a0);}
        public static void func_147357_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket a0) throws Throwable {o.handlePlayerCommand(a0);}
        public static void func_147358_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundPlayerInputPacket a0) throws Throwable {o.handlePlayerInput(a0);}
        public static void func_191984_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket a0) throws Throwable {o.handleRecipeBookSeenRecipePacket(a0);}
        public static void func_194027_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket a0) throws Throwable {o.handleSeenAdvancements(a0);}
        public static void func_147355_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket a0) throws Throwable {o.handleSetCarriedItem(a0);}
        public static void func_147344_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket a0) throws Throwable {o.handleSetCreativeModeSlot(a0);}
        public static void func_147343_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundSignUpdatePacket a0) throws Throwable {o.handleSignUpdate(a0);}
        public static void func_175087_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundSwingPacket a0) throws Throwable {o.handleAnimate(a0);}
        public static void func_175088_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket a0) throws Throwable {o.handleTeleportToEntityPacket(a0);}
        public static void func_184337_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundUseItemOnPacket a0) throws Throwable {o.handleUseItemOn(a0);}
        public static void func_147346_a(net.minecraft.server.network.ServerGamePacketListenerImpl o, net.minecraft.network.protocol.game.ServerboundUseItemPacket a0) throws Throwable {o.handleUseItem(a0);}
        public static void func_73660_a(net.minecraft.server.network.ServerGamePacketListenerImpl o) throws Throwable {o.tick();}
        public static void func_184342_d(net.minecraft.server.network.ServerGamePacketListenerImpl o) throws Throwable {o.resetPosition();}
    }

    public static final class server_network_ServerHandshakePacketListenerImpl {
        public static void func_147383_a(net.minecraft.server.network.ServerHandshakePacketListenerImpl o, net.minecraft.network.protocol.handshake.ClientIntentionPacket a0) throws Throwable {o.handleIntention(a0);}
    }

    public static final class server_network_ServerLoginPacketListenerImpl {
        public static void func_147316_a(net.minecraft.server.network.ServerLoginPacketListenerImpl o, net.minecraft.network.protocol.login.ServerboundHelloPacket a0) throws Throwable {o.handleHello(a0);}
        public static void func_147315_a(net.minecraft.server.network.ServerLoginPacketListenerImpl o, net.minecraft.network.protocol.login.ServerboundKeyPacket a0) throws Throwable {o.handleKey(a0);}
        public static void func_73660_a(net.minecraft.server.network.ServerLoginPacketListenerImpl o) throws Throwable {o.tick();}
        public static void func_194026_b(net.minecraft.server.network.ServerLoginPacketListenerImpl o, net.minecraft.network.chat.Component a0) throws Throwable {o.disconnect(a0);}
        public static java.lang.String func_147317_d(net.minecraft.server.network.ServerLoginPacketListenerImpl o) throws Throwable {return o.getUserName();}
    }

    public static final class server_network_ServerStatusPacketListenerImpl {
        public static void func_147311_a(net.minecraft.server.network.ServerStatusPacketListenerImpl o, net.minecraft.network.protocol.ping.ServerboundPingRequestPacket a0) throws Throwable {o.handlePingRequest(a0);}
        public static void func_147312_a(net.minecraft.server.network.ServerStatusPacketListenerImpl o, net.minecraft.network.protocol.status.ServerboundStatusRequestPacket a0) throws Throwable {o.handleStatusRequest(a0);}
    }

    public static final class server_packs_metadata_MetadataSectionSerializer {
        public static java.lang.String func_110483_a(net.minecraft.server.packs.metadata.MetadataSectionSerializer o) throws Throwable {return o.getMetadataSectionName();}
    }

    public static final class server_players_BanListEntry {
        public static java.util.Date func_73680_d(net.minecraft.server.players.BanListEntry o) throws Throwable {return o.getExpires();}
        public static java.lang.String func_73686_f(net.minecraft.server.players.BanListEntry o) throws Throwable {return o.getReason();}
    }

    public static final class server_players_BanListEntry_S {
        public static java.text.SimpleDateFormat field_73698_a() {return net.minecraft.server.players.BanListEntry.DATE_FORMAT;}
    }

    public static final class server_players_GameProfileCache {
        public static void func_152649_a(net.minecraft.server.players.GameProfileCache o, com.mojang.authlib.GameProfile a0) throws Throwable {o.add(a0);}
        public static java.util.Optional func_152655_a(net.minecraft.server.players.GameProfileCache o, java.lang.String a0) throws Throwable {return o.get(a0);}
        public static java.util.Optional func_152652_a(net.minecraft.server.players.GameProfileCache o, java.util.UUID a0) throws Throwable {return o.get(a0);}
        public static void func_152658_c(net.minecraft.server.players.GameProfileCache o) throws Throwable {o.save();}
    }

    public static final class server_players_GameProfileCache_S {
        public static void func_187320_a(boolean a0) throws Throwable {net.minecraft.server.players.GameProfileCache.setUsesAuthentication(a0);}
    }

    public static final class server_players_IpBanList {
        public static boolean func_152708_a(net.minecraft.server.players.IpBanList o, java.net.SocketAddress a0) throws Throwable {return o.isBanned(a0);}
        public static net.minecraft.server.players.IpBanListEntry func_152709_b(net.minecraft.server.players.IpBanList o, java.net.SocketAddress a0) throws Throwable {return o.get(a0);}
    }

    public static final class server_players_OldUsersConverter_S {
        public static java.io.File field_152728_a() {return net.minecraft.server.players.OldUsersConverter.OLD_IPBANLIST;}
        public static java.io.File field_152729_b() {return net.minecraft.server.players.OldUsersConverter.OLD_USERBANLIST;}
        public static java.io.File field_152730_c() {return net.minecraft.server.players.OldUsersConverter.OLD_OPLIST;}
        public static java.io.File field_152731_d() {return net.minecraft.server.players.OldUsersConverter.OLD_WHITELIST;}
        public static boolean func_152724_a(net.minecraft.server.MinecraftServer a0) throws Throwable {return net.minecraft.server.players.OldUsersConverter.convertUserBanlist(a0);}
        public static java.util.UUID func_187473_a(net.minecraft.server.MinecraftServer a0, java.lang.String a1) throws Throwable {return net.minecraft.server.players.OldUsersConverter.convertMobOwnerIfNecessary(a0, a1);}
        public static boolean func_152723_a(net.minecraft.server.dedicated.DedicatedServer a0) throws Throwable {return net.minecraft.server.players.OldUsersConverter.convertPlayers(a0);}
        public static boolean func_152722_b(net.minecraft.server.MinecraftServer a0) throws Throwable {return net.minecraft.server.players.OldUsersConverter.convertIpBanlist(a0);}
        public static boolean func_152718_c(net.minecraft.server.MinecraftServer a0) throws Throwable {return net.minecraft.server.players.OldUsersConverter.convertOpsList(a0);}
        public static boolean func_152710_d(net.minecraft.server.MinecraftServer a0) throws Throwable {return net.minecraft.server.players.OldUsersConverter.convertWhiteList(a0);}
    }

    public static final class server_players_PlayerList {
        public static void func_187244_a(net.minecraft.server.players.PlayerList o) throws Throwable {o.reloadWhiteList();}
        public static java.util.Optional func_72380_a(net.minecraft.server.players.PlayerList o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {return o.load(a0);}
        public static void func_72354_b(net.minecraft.server.players.PlayerList o, net.minecraft.server.level.ServerPlayer a0, net.minecraft.server.level.ServerLevel a1) throws Throwable {o.sendLevelInfo(a0, a1);}
        public static net.minecraft.stats.ServerStatsCounter func_152602_a(net.minecraft.server.players.PlayerList o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.getPlayerStats(a0);}
        public static void func_148543_a(net.minecraft.server.players.PlayerList o, net.minecraft.world.entity.player.Player a0, double a1, double a2, double a3, double a4, net.minecraft.resources.ResourceKey a5, net.minecraft.network.protocol.Packet a6) throws Throwable {o.broadcast(a0, a1, a2, a3, a4, a5, a6);}
        public static void func_152605_a(net.minecraft.server.players.PlayerList o, com.mojang.authlib.GameProfile a0) throws Throwable {o.op(a0);}
        public static net.minecraft.server.level.ServerPlayer func_152612_a(net.minecraft.server.players.PlayerList o, java.lang.String a0) throws Throwable {return o.getPlayerByName(a0);}
        public static net.minecraft.server.level.ServerPlayer func_177451_a(net.minecraft.server.players.PlayerList o, java.util.UUID a0) throws Throwable {return o.getPlayer(a0);}
        public static void func_148540_a(net.minecraft.server.players.PlayerList o, net.minecraft.network.protocol.Packet a0) throws Throwable {o.broadcastAll(a0);}
        public static void func_72371_a(net.minecraft.server.players.PlayerList o, boolean a0) throws Throwable {o.setUsingWhiteList(a0);}
        public static void func_152610_b(net.minecraft.server.players.PlayerList o, com.mojang.authlib.GameProfile a0) throws Throwable {o.deop(a0);}
        public static java.util.List func_72382_j(net.minecraft.server.players.PlayerList o, java.lang.String a0) throws Throwable {return o.getPlayersWithAddress(a0);}
        public static net.minecraft.server.MinecraftServer func_72365_p(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getServer();}
        public static void func_72367_e(net.minecraft.server.players.PlayerList o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.remove(a0);}
        public static void func_72374_b(net.minecraft.server.players.PlayerList o) throws Throwable {o.tick();}
        public static void func_187243_f(net.minecraft.server.players.PlayerList o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.sendPlayerPermissionLevel(a0);}
        public static java.lang.String[] func_72369_d(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getPlayerNamesArray();}
        public static void func_72385_f(net.minecraft.server.players.PlayerList o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {o.sendAllPlayerInfo(a0);}
        public static boolean func_152607_e(net.minecraft.server.players.PlayerList o, com.mojang.authlib.GameProfile a0) throws Throwable {return o.isWhiteListed(a0);}
        public static net.minecraft.server.players.UserBanList func_152608_h(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getBans();}
        public static net.minecraft.server.PlayerAdvancements func_192054_h(net.minecraft.server.players.PlayerList o, net.minecraft.server.level.ServerPlayer a0) throws Throwable {return o.getPlayerAdvancements(a0);}
        public static boolean func_183023_f(net.minecraft.server.players.PlayerList o, com.mojang.authlib.GameProfile a0) throws Throwable {return o.canBypassPlayerLimit(a0);}
        public static net.minecraft.server.players.IpBanList func_72363_f(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getIpBans();}
        public static void func_72389_g(net.minecraft.server.players.PlayerList o) throws Throwable {o.saveAll();}
        public static boolean func_152596_g(net.minecraft.server.players.PlayerList o, com.mojang.authlib.GameProfile a0) throws Throwable {return o.isOp(a0);}
        public static net.minecraft.server.players.UserWhiteList func_152599_k(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getWhiteList();}
        public static java.lang.String[] func_152598_l(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getWhiteListNames();}
        public static net.minecraft.server.players.ServerOpList func_152603_m(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getOps();}
        public static java.lang.String[] func_152606_n(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getOpNames();}
        public static int func_72394_k(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getPlayerCount();}
        public static int func_72352_l(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getMaxPlayers();}
        public static boolean func_72383_n(net.minecraft.server.players.PlayerList o) throws Throwable {return o.isUsingWhitelist();}
        public static int func_72395_o(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getViewDistance();}
        public static net.minecraft.nbt.CompoundTag func_72378_q(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getSingleplayerData();}
        public static void func_72392_r(net.minecraft.server.players.PlayerList o) throws Throwable {o.removeAll();}
        public static java.util.List func_181057_v(net.minecraft.server.players.PlayerList o) throws Throwable {return o.getPlayers();}
        public static void func_193244_w(net.minecraft.server.players.PlayerList o) throws Throwable {o.reloadResources();}
    }

    public static final class server_players_PlayerList_S {
        public static java.io.File field_152613_a() {return net.minecraft.server.players.PlayerList.USERBANLIST_FILE;}
        public static java.io.File field_152614_b() {return net.minecraft.server.players.PlayerList.IPBANLIST_FILE;}
        public static java.io.File field_152615_c() {return net.minecraft.server.players.PlayerList.OPLIST_FILE;}
        public static java.io.File field_152616_d() {return net.minecraft.server.players.PlayerList.WHITELIST_FILE;}
    }

    public static final class server_players_ServerOpList {
        public static java.lang.String[] func_152685_a(net.minecraft.server.players.ServerOpList o) throws Throwable {return o.getUserList();}
        public static boolean func_183026_b(net.minecraft.server.players.ServerOpList o, com.mojang.authlib.GameProfile a0) throws Throwable {return o.canBypassPlayerLimit(a0);}
    }

    public static final class server_players_ServerOpListEntry {
        public static int func_152644_a(net.minecraft.server.players.ServerOpListEntry o) throws Throwable {return o.getLevel();}
        public static boolean func_183024_b(net.minecraft.server.players.ServerOpListEntry o) throws Throwable {return o.getBypassesPlayerLimit();}
    }

    public static final class server_players_StoredUserList {
        public static java.lang.String[] func_152685_a(net.minecraft.server.players.StoredUserList o) throws Throwable {return o.getUserList();}
        public static void func_152687_a(net.minecraft.server.players.StoredUserList o, net.minecraft.server.players.StoredUserEntry a0) throws Throwable {o.add(a0);}
        public static java.io.File func_152691_c(net.minecraft.server.players.StoredUserList o) throws Throwable {return o.getFile();}
        public static net.minecraft.server.players.StoredUserEntry func_152683_b(net.minecraft.server.players.StoredUserList o, java.lang.Object a0) throws Throwable {return o.get(a0);}
        public static boolean func_152690_d(net.minecraft.server.players.StoredUserList o) throws Throwable {return o.isEmpty();}
        public static void func_152684_c(net.minecraft.server.players.StoredUserList o, java.lang.Object a0) throws Throwable {o.remove(a0);}
        public static void func_152678_f(net.minecraft.server.players.StoredUserList o) throws Throwable {o.save();}
        public static void func_152679_g(net.minecraft.server.players.StoredUserList o) throws Throwable {o.load();}
    }

    public static final class server_players_UserBanList {
        public static java.lang.String[] func_152685_a(net.minecraft.server.players.UserBanList o) throws Throwable {return o.getUserList();}
        public static boolean func_152702_a(net.minecraft.server.players.UserBanList o, com.mojang.authlib.GameProfile a0) throws Throwable {return o.isBanned(a0);}
    }

    public static final class server_players_UserWhiteList {
        public static java.lang.String[] func_152685_a(net.minecraft.server.players.UserWhiteList o) throws Throwable {return o.getUserList();}
        public static boolean func_152705_a(net.minecraft.server.players.UserWhiteList o, com.mojang.authlib.GameProfile a0) throws Throwable {return o.isWhiteListed(a0);}
    }

    public static final class sounds_SoundEvent {
        public static net.minecraft.resources.ResourceLocation func_187503_a(net.minecraft.sounds.SoundEvent o) throws Throwable {return o.getLocation();}
    }

    public static final class sounds_SoundEvents_S {
        public static net.minecraft.core.Holder.Reference field_187674_a() {return net.minecraft.sounds.SoundEvents.AMBIENT_CAVE;}
        public static net.minecraft.sounds.SoundEvent field_187677_b() {return net.minecraft.sounds.SoundEvents.ANVIL_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187680_c() {return net.minecraft.sounds.SoundEvents.ANVIL_DESTROY;}
        public static net.minecraft.sounds.SoundEvent field_187683_d() {return net.minecraft.sounds.SoundEvents.ANVIL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187686_e() {return net.minecraft.sounds.SoundEvents.ANVIL_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187689_f() {return net.minecraft.sounds.SoundEvents.ANVIL_LAND;}
        public static net.minecraft.sounds.SoundEvent field_187692_g() {return net.minecraft.sounds.SoundEvents.ANVIL_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187695_h() {return net.minecraft.sounds.SoundEvents.ANVIL_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187698_i() {return net.minecraft.sounds.SoundEvents.ANVIL_USE;}
        public static net.minecraft.core.Holder field_187713_n() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_CHAIN;}
        public static net.minecraft.core.Holder field_187716_o() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_DIAMOND;}
        public static net.minecraft.core.Holder field_191258_p() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_ELYTRA;}
        public static net.minecraft.core.Holder field_187719_p() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC;}
        public static net.minecraft.core.Holder field_187722_q() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GOLD;}
        public static net.minecraft.core.Holder field_187725_r() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON;}
        public static net.minecraft.core.Holder field_187728_s() {return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER;}
        public static net.minecraft.sounds.SoundEvent field_187701_j() {return net.minecraft.sounds.SoundEvents.ARMOR_STAND_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187704_k() {return net.minecraft.sounds.SoundEvents.ARMOR_STAND_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187707_l() {return net.minecraft.sounds.SoundEvents.ARMOR_STAND_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187710_m() {return net.minecraft.sounds.SoundEvents.ARMOR_STAND_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187731_t() {return net.minecraft.sounds.SoundEvents.ARROW_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187734_u() {return net.minecraft.sounds.SoundEvents.ARROW_HIT_PLAYER;}
        public static net.minecraft.sounds.SoundEvent field_187737_v() {return net.minecraft.sounds.SoundEvents.ARROW_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_187740_w() {return net.minecraft.sounds.SoundEvents.BAT_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187742_x() {return net.minecraft.sounds.SoundEvents.BAT_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187743_y() {return net.minecraft.sounds.SoundEvents.BAT_HURT;}
        public static net.minecraft.sounds.SoundEvent field_189108_z() {return net.minecraft.sounds.SoundEvents.BAT_LOOP;}
        public static net.minecraft.sounds.SoundEvent field_187744_z() {return net.minecraft.sounds.SoundEvents.BAT_TAKEOFF;}
        public static net.minecraft.sounds.SoundEvent field_187594_A() {return net.minecraft.sounds.SoundEvents.BLAZE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187597_B() {return net.minecraft.sounds.SoundEvents.BLAZE_BURN;}
        public static net.minecraft.sounds.SoundEvent field_187600_C() {return net.minecraft.sounds.SoundEvents.BLAZE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187603_D() {return net.minecraft.sounds.SoundEvents.BLAZE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187606_E() {return net.minecraft.sounds.SoundEvents.BLAZE_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_193778_H() {return net.minecraft.sounds.SoundEvents.BOAT_PADDLE_LAND;}
        public static net.minecraft.sounds.SoundEvent field_193779_I() {return net.minecraft.sounds.SoundEvents.BOAT_PADDLE_WATER;}
        public static net.minecraft.sounds.SoundEvent field_191241_J() {return net.minecraft.sounds.SoundEvents.BOTTLE_EMPTY;}
        public static net.minecraft.sounds.SoundEvent field_187615_H() {return net.minecraft.sounds.SoundEvents.BOTTLE_FILL;}
        public static net.minecraft.sounds.SoundEvent field_187618_I() {return net.minecraft.sounds.SoundEvents.BOTTLE_FILL_DRAGONBREATH;}
        public static net.minecraft.sounds.SoundEvent field_187621_J() {return net.minecraft.sounds.SoundEvents.BREWING_STAND_BREW;}
        public static net.minecraft.sounds.SoundEvent field_187624_K() {return net.minecraft.sounds.SoundEvents.BUCKET_EMPTY;}
        public static net.minecraft.sounds.SoundEvent field_187627_L() {return net.minecraft.sounds.SoundEvents.BUCKET_EMPTY_LAVA;}
        public static net.minecraft.sounds.SoundEvent field_187630_M() {return net.minecraft.sounds.SoundEvents.BUCKET_FILL;}
        public static net.minecraft.sounds.SoundEvent field_187633_N() {return net.minecraft.sounds.SoundEvents.BUCKET_FILL_LAVA;}
        public static net.minecraft.sounds.SoundEvent field_187636_O() {return net.minecraft.sounds.SoundEvents.CAT_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187639_P() {return net.minecraft.sounds.SoundEvents.CAT_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_189106_R() {return net.minecraft.sounds.SoundEvents.CAT_HISS;}
        public static net.minecraft.sounds.SoundEvent field_187642_Q() {return net.minecraft.sounds.SoundEvents.CAT_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187645_R() {return net.minecraft.sounds.SoundEvents.CAT_PURR;}
        public static net.minecraft.sounds.SoundEvent field_187648_S() {return net.minecraft.sounds.SoundEvents.CAT_PURREOW;}
        public static net.minecraft.sounds.SoundEvent field_187651_T() {return net.minecraft.sounds.SoundEvents.CHEST_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187654_U() {return net.minecraft.sounds.SoundEvents.CHEST_LOCKED;}
        public static net.minecraft.sounds.SoundEvent field_187657_V() {return net.minecraft.sounds.SoundEvents.CHEST_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187660_W() {return net.minecraft.sounds.SoundEvents.CHICKEN_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187663_X() {return net.minecraft.sounds.SoundEvents.CHICKEN_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187665_Y() {return net.minecraft.sounds.SoundEvents.CHICKEN_EGG;}
        public static net.minecraft.sounds.SoundEvent field_187666_Z() {return net.minecraft.sounds.SoundEvents.CHICKEN_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187538_aa() {return net.minecraft.sounds.SoundEvents.CHICKEN_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187540_ab() {return net.minecraft.sounds.SoundEvents.CHORUS_FLOWER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187542_ac() {return net.minecraft.sounds.SoundEvents.CHORUS_FLOWER_GROW;}
        public static net.minecraft.sounds.SoundEvent field_187544_ad() {return net.minecraft.sounds.SoundEvents.CHORUS_FRUIT_TELEPORT;}
        public static net.minecraft.sounds.SoundEvent field_187556_aj() {return net.minecraft.sounds.SoundEvents.COMPARATOR_CLICK;}
        public static net.minecraft.sounds.SoundEvent field_187558_ak() {return net.minecraft.sounds.SoundEvents.COW_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187560_al() {return net.minecraft.sounds.SoundEvents.COW_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187562_am() {return net.minecraft.sounds.SoundEvents.COW_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187564_an() {return net.minecraft.sounds.SoundEvents.COW_MILK;}
        public static net.minecraft.sounds.SoundEvent field_187566_ao() {return net.minecraft.sounds.SoundEvents.COW_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187568_ap() {return net.minecraft.sounds.SoundEvents.CREEPER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187570_aq() {return net.minecraft.sounds.SoundEvents.CREEPER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187572_ar() {return net.minecraft.sounds.SoundEvents.CREEPER_PRIMED;}
        public static net.minecraft.sounds.SoundEvent field_187574_as() {return net.minecraft.sounds.SoundEvents.DISPENSER_DISPENSE;}
        public static net.minecraft.sounds.SoundEvent field_187576_at() {return net.minecraft.sounds.SoundEvents.DISPENSER_FAIL;}
        public static net.minecraft.sounds.SoundEvent field_187578_au() {return net.minecraft.sounds.SoundEvents.DISPENSER_LAUNCH;}
        public static net.minecraft.sounds.SoundEvent field_187580_av() {return net.minecraft.sounds.SoundEvents.DONKEY_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187582_aw() {return net.minecraft.sounds.SoundEvents.DONKEY_ANGRY;}
        public static net.minecraft.sounds.SoundEvent field_187584_ax() {return net.minecraft.sounds.SoundEvents.DONKEY_CHEST;}
        public static net.minecraft.sounds.SoundEvent field_187586_ay() {return net.minecraft.sounds.SoundEvents.DONKEY_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187588_az() {return net.minecraft.sounds.SoundEvents.DONKEY_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187511_aA() {return net.minecraft.sounds.SoundEvents.EGG_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187512_aB() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187513_aC() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND;}
        public static net.minecraft.sounds.SoundEvent field_187514_aD() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_CURSE;}
        public static net.minecraft.sounds.SoundEvent field_187515_aE() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187516_aF() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_DEATH_LAND;}
        public static net.minecraft.sounds.SoundEvent field_191240_aK() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_FLOP;}
        public static net.minecraft.sounds.SoundEvent field_187517_aG() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187518_aH() {return net.minecraft.sounds.SoundEvents.ELDER_GUARDIAN_HURT_LAND;}
        public static net.minecraft.sounds.SoundEvent field_189426_aK() {return net.minecraft.sounds.SoundEvents.ELYTRA_FLYING;}
        public static net.minecraft.sounds.SoundEvent field_190021_aL() {return net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE;}
        public static net.minecraft.sounds.SoundEvent field_187519_aI() {return net.minecraft.sounds.SoundEvents.ENDER_CHEST_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187520_aJ() {return net.minecraft.sounds.SoundEvents.ENDER_CHEST_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187521_aK() {return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187522_aL() {return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187523_aM() {return net.minecraft.sounds.SoundEvents.DRAGON_FIREBALL_EXPLODE;}
        public static net.minecraft.sounds.SoundEvent field_187524_aN() {return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_FLAP;}
        public static net.minecraft.sounds.SoundEvent field_187525_aO() {return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL;}
        public static net.minecraft.sounds.SoundEvent field_187526_aP() {return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187527_aQ() {return net.minecraft.sounds.SoundEvents.ENDER_DRAGON_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_193777_bb() {return net.minecraft.sounds.SoundEvents.ENDER_EYE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187528_aR() {return net.minecraft.sounds.SoundEvents.ENDER_EYE_LAUNCH;}
        public static net.minecraft.sounds.SoundEvent field_187529_aS() {return net.minecraft.sounds.SoundEvents.ENDERMAN_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187530_aT() {return net.minecraft.sounds.SoundEvents.ENDERMAN_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187531_aU() {return net.minecraft.sounds.SoundEvents.ENDERMAN_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187532_aV() {return net.minecraft.sounds.SoundEvents.ENDERMAN_SCREAM;}
        public static net.minecraft.sounds.SoundEvent field_187533_aW() {return net.minecraft.sounds.SoundEvents.ENDERMAN_STARE;}
        public static net.minecraft.sounds.SoundEvent field_187534_aX() {return net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT;}
        public static net.minecraft.sounds.SoundEvent field_187535_aY() {return net.minecraft.sounds.SoundEvents.ENDERMITE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187536_aZ() {return net.minecraft.sounds.SoundEvents.ENDERMITE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187590_ba() {return net.minecraft.sounds.SoundEvents.ENDERMITE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187592_bb() {return net.minecraft.sounds.SoundEvents.ENDERMITE_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187595_bc() {return net.minecraft.sounds.SoundEvents.ENDER_PEARL_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187598_bd() {return net.minecraft.sounds.SoundEvents.END_GATEWAY_SPAWN;}
        public static net.minecraft.sounds.SoundEvent field_193781_bp() {return net.minecraft.sounds.SoundEvents.END_PORTAL_FRAME_FILL;}
        public static net.minecraft.sounds.SoundEvent field_193782_bq() {return net.minecraft.sounds.SoundEvents.END_PORTAL_SPAWN;}
        public static net.minecraft.sounds.SoundEvent field_191243_bm() {return net.minecraft.sounds.SoundEvents.EVOKER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_191244_bn() {return net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL;}
        public static net.minecraft.sounds.SoundEvent field_191245_bo() {return net.minecraft.sounds.SoundEvents.EVOKER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_191242_bl() {return net.minecraft.sounds.SoundEvents.EVOKER_FANGS_ATTACK;}
        public static net.minecraft.sounds.SoundEvent field_191246_bp() {return net.minecraft.sounds.SoundEvents.EVOKER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_191247_bq() {return net.minecraft.sounds.SoundEvents.EVOKER_PREPARE_ATTACK;}
        public static net.minecraft.sounds.SoundEvent field_191248_br() {return net.minecraft.sounds.SoundEvents.EVOKER_PREPARE_SUMMON;}
        public static net.minecraft.sounds.SoundEvent field_191249_bs() {return net.minecraft.sounds.SoundEvents.EVOKER_PREPARE_WOLOLO;}
        public static net.minecraft.sounds.SoundEvent field_187601_be() {return net.minecraft.sounds.SoundEvents.EXPERIENCE_BOTTLE_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187604_bf() {return net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP;}
        public static net.minecraft.sounds.SoundEvent field_187610_bh() {return net.minecraft.sounds.SoundEvents.FENCE_GATE_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187613_bi() {return net.minecraft.sounds.SoundEvents.FENCE_GATE_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187616_bj() {return net.minecraft.sounds.SoundEvents.FIRECHARGE_USE;}
        public static net.minecraft.sounds.SoundEvent field_187619_bk() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST;}
        public static net.minecraft.sounds.SoundEvent field_187622_bl() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_BLAST_FAR;}
        public static net.minecraft.sounds.SoundEvent field_187625_bm() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;}
        public static net.minecraft.sounds.SoundEvent field_187628_bn() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR;}
        public static net.minecraft.sounds.SoundEvent field_187631_bo() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_LAUNCH;}
        public static net.minecraft.sounds.SoundEvent field_187634_bp() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_187637_bq() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_TWINKLE;}
        public static net.minecraft.sounds.SoundEvent field_187640_br() {return net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR;}
        public static net.minecraft.sounds.SoundEvent field_187643_bs() {return net.minecraft.sounds.SoundEvents.FIRE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187646_bt() {return net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH;}
        public static net.minecraft.sounds.SoundEvent field_193780_J() {return net.minecraft.sounds.SoundEvents.FISHING_BOBBER_RETRIEVE;}
        public static net.minecraft.sounds.SoundEvent field_187609_F() {return net.minecraft.sounds.SoundEvents.FISHING_BOBBER_SPLASH;}
        public static net.minecraft.sounds.SoundEvent field_187612_G() {return net.minecraft.sounds.SoundEvents.FISHING_BOBBER_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187649_bu() {return net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE;}
        public static net.minecraft.sounds.SoundEvent field_187652_bv() {return net.minecraft.sounds.SoundEvents.FURNACE_FIRE_CRACKLE;}
        public static net.minecraft.sounds.SoundEvent field_187655_bw() {return net.minecraft.sounds.SoundEvents.GENERIC_BIG_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187658_bx() {return net.minecraft.sounds.SoundEvents.GENERIC_BURN;}
        public static net.minecraft.sounds.SoundEvent field_187661_by() {return net.minecraft.sounds.SoundEvents.GENERIC_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187664_bz() {return net.minecraft.sounds.SoundEvents.GENERIC_DRINK;}
        public static net.minecraft.sounds.SoundEvent field_187537_bA() {return net.minecraft.sounds.SoundEvents.GENERIC_EAT;}
        public static net.minecraft.core.Holder.Reference field_187539_bB() {return net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE;}
        public static net.minecraft.sounds.SoundEvent field_187541_bC() {return net.minecraft.sounds.SoundEvents.GENERIC_EXTINGUISH_FIRE;}
        public static net.minecraft.sounds.SoundEvent field_187543_bD() {return net.minecraft.sounds.SoundEvents.GENERIC_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187545_bE() {return net.minecraft.sounds.SoundEvents.GENERIC_SMALL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187547_bF() {return net.minecraft.sounds.SoundEvents.GENERIC_SPLASH;}
        public static net.minecraft.sounds.SoundEvent field_187549_bG() {return net.minecraft.sounds.SoundEvents.GENERIC_SWIM;}
        public static net.minecraft.sounds.SoundEvent field_187551_bH() {return net.minecraft.sounds.SoundEvents.GHAST_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187553_bI() {return net.minecraft.sounds.SoundEvents.GHAST_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187555_bJ() {return net.minecraft.sounds.SoundEvents.GHAST_HURT;}
        public static net.minecraft.sounds.SoundEvent field_189105_bM() {return net.minecraft.sounds.SoundEvents.GHAST_SCREAM;}
        public static net.minecraft.sounds.SoundEvent field_187557_bK() {return net.minecraft.sounds.SoundEvents.GHAST_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_187559_bL() {return net.minecraft.sounds.SoundEvents.GHAST_WARN;}
        public static net.minecraft.sounds.SoundEvent field_187561_bM() {return net.minecraft.sounds.SoundEvents.GLASS_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187563_bN() {return net.minecraft.sounds.SoundEvents.GLASS_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187565_bO() {return net.minecraft.sounds.SoundEvents.GLASS_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187567_bP() {return net.minecraft.sounds.SoundEvents.GLASS_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187569_bQ() {return net.minecraft.sounds.SoundEvents.GLASS_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187571_bR() {return net.minecraft.sounds.SoundEvents.GRASS_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187573_bS() {return net.minecraft.sounds.SoundEvents.GRASS_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187575_bT() {return net.minecraft.sounds.SoundEvents.GRASS_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187577_bU() {return net.minecraft.sounds.SoundEvents.GRASS_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187579_bV() {return net.minecraft.sounds.SoundEvents.GRASS_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187581_bW() {return net.minecraft.sounds.SoundEvents.GRAVEL_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187583_bX() {return net.minecraft.sounds.SoundEvents.GRAVEL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187585_bY() {return net.minecraft.sounds.SoundEvents.GRAVEL_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187587_bZ() {return net.minecraft.sounds.SoundEvents.GRAVEL_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187668_ca() {return net.minecraft.sounds.SoundEvents.GRAVEL_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187670_cb() {return net.minecraft.sounds.SoundEvents.GUARDIAN_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187672_cc() {return net.minecraft.sounds.SoundEvents.GUARDIAN_AMBIENT_LAND;}
        public static net.minecraft.sounds.SoundEvent field_187675_cd() {return net.minecraft.sounds.SoundEvents.GUARDIAN_ATTACK;}
        public static net.minecraft.sounds.SoundEvent field_187678_ce() {return net.minecraft.sounds.SoundEvents.GUARDIAN_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187681_cf() {return net.minecraft.sounds.SoundEvents.GUARDIAN_DEATH_LAND;}
        public static net.minecraft.sounds.SoundEvent field_187684_cg() {return net.minecraft.sounds.SoundEvents.GUARDIAN_FLOP;}
        public static net.minecraft.sounds.SoundEvent field_187687_ch() {return net.minecraft.sounds.SoundEvents.GUARDIAN_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187690_ci() {return net.minecraft.sounds.SoundEvents.GUARDIAN_HURT_LAND;}
        public static net.minecraft.sounds.SoundEvent field_187693_cj() {return net.minecraft.sounds.SoundEvents.HOE_TILL;}
        public static net.minecraft.sounds.SoundEvent field_187696_ck() {return net.minecraft.sounds.SoundEvents.HORSE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187699_cl() {return net.minecraft.sounds.SoundEvents.HORSE_ANGRY;}
        public static net.minecraft.sounds.SoundEvent field_187702_cm() {return net.minecraft.sounds.SoundEvents.HORSE_ARMOR;}
        public static net.minecraft.sounds.SoundEvent field_187705_cn() {return net.minecraft.sounds.SoundEvents.HORSE_BREATHE;}
        public static net.minecraft.sounds.SoundEvent field_187708_co() {return net.minecraft.sounds.SoundEvents.HORSE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187711_cp() {return net.minecraft.sounds.SoundEvents.HORSE_EAT;}
        public static net.minecraft.sounds.SoundEvent field_187714_cq() {return net.minecraft.sounds.SoundEvents.HORSE_GALLOP;}
        public static net.minecraft.sounds.SoundEvent field_187717_cr() {return net.minecraft.sounds.SoundEvents.HORSE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187720_cs() {return net.minecraft.sounds.SoundEvents.HORSE_JUMP;}
        public static net.minecraft.sounds.SoundEvent field_187723_ct() {return net.minecraft.sounds.SoundEvents.HORSE_LAND;}
        public static net.minecraft.sounds.SoundEvent field_187726_cu() {return net.minecraft.sounds.SoundEvents.HORSE_SADDLE;}
        public static net.minecraft.sounds.SoundEvent field_187729_cv() {return net.minecraft.sounds.SoundEvents.HORSE_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187732_cw() {return net.minecraft.sounds.SoundEvents.HORSE_STEP_WOOD;}
        public static net.minecraft.sounds.SoundEvent field_187735_cx() {return net.minecraft.sounds.SoundEvents.HOSTILE_BIG_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187738_cy() {return net.minecraft.sounds.SoundEvents.HOSTILE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187741_cz() {return net.minecraft.sounds.SoundEvents.HOSTILE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187589_cA() {return net.minecraft.sounds.SoundEvents.HOSTILE_SMALL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187591_cB() {return net.minecraft.sounds.SoundEvents.HOSTILE_SPLASH;}
        public static net.minecraft.sounds.SoundEvent field_187593_cC() {return net.minecraft.sounds.SoundEvents.HOSTILE_SWIM;}
        public static net.minecraft.sounds.SoundEvent field_190022_cI() {return net.minecraft.sounds.SoundEvents.HUSK_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_190023_cJ() {return net.minecraft.sounds.SoundEvents.HUSK_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_190024_cK() {return net.minecraft.sounds.SoundEvents.HUSK_HURT;}
        public static net.minecraft.sounds.SoundEvent field_190025_cL() {return net.minecraft.sounds.SoundEvents.HUSK_STEP;}
        public static net.minecraft.sounds.SoundEvent field_193783_dc() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_193784_dd() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_CAST_SPELL;}
        public static net.minecraft.sounds.SoundEvent field_193786_de() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_193787_df() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_193788_dg() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_MIRROR_MOVE;}
        public static net.minecraft.sounds.SoundEvent field_193789_dh() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_PREPARE_BLINDNESS;}
        public static net.minecraft.sounds.SoundEvent field_193790_di() {return net.minecraft.sounds.SoundEvents.ILLUSIONER_PREPARE_MIRROR;}
        public static net.minecraft.sounds.SoundEvent field_187608_cH() {return net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187611_cI() {return net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187596_cD() {return net.minecraft.sounds.SoundEvents.IRON_GOLEM_ATTACK;}
        public static net.minecraft.sounds.SoundEvent field_187599_cE() {return net.minecraft.sounds.SoundEvents.IRON_GOLEM_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187602_cF() {return net.minecraft.sounds.SoundEvents.IRON_GOLEM_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187605_cG() {return net.minecraft.sounds.SoundEvents.IRON_GOLEM_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187614_cJ() {return net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187617_cK() {return net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187620_cL() {return net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM;}
        public static net.minecraft.sounds.SoundEvent field_187623_cM() {return net.minecraft.sounds.SoundEvents.ITEM_FRAME_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187626_cN() {return net.minecraft.sounds.SoundEvents.ITEM_FRAME_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187629_cO() {return net.minecraft.sounds.SoundEvents.ITEM_FRAME_REMOVE_ITEM;}
        public static net.minecraft.sounds.SoundEvent field_187632_cP() {return net.minecraft.sounds.SoundEvents.ITEM_FRAME_ROTATE_ITEM;}
        public static net.minecraft.sounds.SoundEvent field_187635_cQ() {return net.minecraft.sounds.SoundEvents.ITEM_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187638_cR() {return net.minecraft.sounds.SoundEvents.ITEM_PICKUP;}
        public static net.minecraft.sounds.SoundEvent field_187641_cS() {return net.minecraft.sounds.SoundEvents.LADDER_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187644_cT() {return net.minecraft.sounds.SoundEvents.LADDER_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187647_cU() {return net.minecraft.sounds.SoundEvents.LADDER_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187650_cV() {return net.minecraft.sounds.SoundEvents.LADDER_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187653_cW() {return net.minecraft.sounds.SoundEvents.LADDER_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187656_cX() {return net.minecraft.sounds.SoundEvents.LAVA_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187659_cY() {return net.minecraft.sounds.SoundEvents.LAVA_EXTINGUISH;}
        public static net.minecraft.sounds.SoundEvent field_187662_cZ() {return net.minecraft.sounds.SoundEvents.LAVA_POP;}
        public static net.minecraft.sounds.SoundEvent field_187746_da() {return net.minecraft.sounds.SoundEvents.LEASH_KNOT_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187748_db() {return net.minecraft.sounds.SoundEvents.LEASH_KNOT_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187750_dc() {return net.minecraft.sounds.SoundEvents.LEVER_CLICK;}
        public static net.minecraft.sounds.SoundEvent field_187752_dd() {return net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT;}
        public static net.minecraft.sounds.SoundEvent field_187754_de() {return net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER;}
        public static net.minecraft.sounds.SoundEvent field_187756_df() {return net.minecraft.sounds.SoundEvents.LINGERING_POTION_THROW;}
        public static net.minecraft.sounds.SoundEvent field_191260_dz() {return net.minecraft.sounds.SoundEvents.LLAMA_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_191250_dA() {return net.minecraft.sounds.SoundEvents.LLAMA_ANGRY;}
        public static net.minecraft.sounds.SoundEvent field_191251_dB() {return net.minecraft.sounds.SoundEvents.LLAMA_CHEST;}
        public static net.minecraft.sounds.SoundEvent field_191252_dC() {return net.minecraft.sounds.SoundEvents.LLAMA_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_191253_dD() {return net.minecraft.sounds.SoundEvents.LLAMA_EAT;}
        public static net.minecraft.sounds.SoundEvent field_191254_dE() {return net.minecraft.sounds.SoundEvents.LLAMA_HURT;}
        public static net.minecraft.sounds.SoundEvent field_191255_dF() {return net.minecraft.sounds.SoundEvents.LLAMA_SPIT;}
        public static net.minecraft.sounds.SoundEvent field_191256_dG() {return net.minecraft.sounds.SoundEvents.LLAMA_STEP;}
        public static net.minecraft.core.Holder field_191257_dH() {return net.minecraft.sounds.SoundEvents.LLAMA_SWAG;}
        public static net.minecraft.sounds.SoundEvent field_187890_fu() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_DEATH_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_187758_dg() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187760_dh() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187892_fv() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_HURT_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_187762_di() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_JUMP;}
        public static net.minecraft.sounds.SoundEvent field_187764_dj() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_SQUISH;}
        public static net.minecraft.sounds.SoundEvent field_187894_fw() {return net.minecraft.sounds.SoundEvents.MAGMA_CUBE_SQUISH_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_187766_dk() {return net.minecraft.sounds.SoundEvents.METAL_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187768_dl() {return net.minecraft.sounds.SoundEvents.METAL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187770_dm() {return net.minecraft.sounds.SoundEvents.METAL_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187772_dn() {return net.minecraft.sounds.SoundEvents.METAL_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187774_do() {return net.minecraft.sounds.SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF;}
        public static net.minecraft.sounds.SoundEvent field_187776_dp() {return net.minecraft.sounds.SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON;}
        public static net.minecraft.sounds.SoundEvent field_187778_dq() {return net.minecraft.sounds.SoundEvents.METAL_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187780_dr() {return net.minecraft.sounds.SoundEvents.MINECART_INSIDE;}
        public static net.minecraft.sounds.SoundEvent field_187782_ds() {return net.minecraft.sounds.SoundEvents.MINECART_RIDING;}
        public static net.minecraft.sounds.SoundEvent field_187784_dt() {return net.minecraft.sounds.SoundEvents.MOOSHROOM_SHEAR;}
        public static net.minecraft.sounds.SoundEvent field_187786_du() {return net.minecraft.sounds.SoundEvents.MULE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_191259_dX() {return net.minecraft.sounds.SoundEvents.MULE_CHEST;}
        public static net.minecraft.sounds.SoundEvent field_187788_dv() {return net.minecraft.sounds.SoundEvents.MULE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187790_dw() {return net.minecraft.sounds.SoundEvents.MULE_HURT;}
        public static net.minecraft.core.Holder.Reference field_187792_dx() {return net.minecraft.sounds.SoundEvents.MUSIC_CREATIVE;}
        public static net.minecraft.core.Holder.Reference field_187794_dy() {return net.minecraft.sounds.SoundEvents.MUSIC_CREDITS;}
        public static net.minecraft.core.Holder.Reference field_187826_eo() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_11;}
        public static net.minecraft.core.Holder.Reference field_187828_ep() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_13;}
        public static net.minecraft.core.Holder.Reference field_187830_eq() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_BLOCKS;}
        public static net.minecraft.core.Holder.Reference field_187832_er() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_CAT;}
        public static net.minecraft.core.Holder.Reference field_187834_es() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_CHIRP;}
        public static net.minecraft.core.Holder.Reference field_187836_et() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_FAR;}
        public static net.minecraft.core.Holder.Reference field_187838_eu() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_MALL;}
        public static net.minecraft.core.Holder.Reference field_187840_ev() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_MELLOHI;}
        public static net.minecraft.core.Holder.Reference field_187842_ew() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_STAL;}
        public static net.minecraft.core.Holder.Reference field_187844_ex() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_STRAD;}
        public static net.minecraft.core.Holder.Reference field_187846_ey() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_WAIT;}
        public static net.minecraft.core.Holder.Reference field_187848_ez() {return net.minecraft.sounds.SoundEvents.MUSIC_DISC_WARD;}
        public static net.minecraft.core.Holder.Reference field_187796_dz() {return net.minecraft.sounds.SoundEvents.MUSIC_DRAGON;}
        public static net.minecraft.core.Holder.Reference field_187667_dA() {return net.minecraft.sounds.SoundEvents.MUSIC_END;}
        public static net.minecraft.core.Holder.Reference field_187669_dB() {return net.minecraft.sounds.SoundEvents.MUSIC_GAME;}
        public static net.minecraft.core.Holder.Reference field_187671_dC() {return net.minecraft.sounds.SoundEvents.MUSIC_MENU;}
        public static net.minecraft.core.Holder.Reference field_187676_dE() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASEDRUM;}
        public static net.minecraft.core.Holder.Reference field_187679_dF() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BASS;}
        public static net.minecraft.core.Holder.Reference field_193807_ew() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL;}
        public static net.minecraft.core.Holder.Reference field_193808_ex() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME;}
        public static net.minecraft.core.Holder.Reference field_193809_ey() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_FLUTE;}
        public static net.minecraft.core.Holder.Reference field_193810_ez() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_GUITAR;}
        public static net.minecraft.core.Holder.Reference field_187682_dG() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HARP;}
        public static net.minecraft.core.Holder.Reference field_187685_dH() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HAT;}
        public static net.minecraft.core.Holder.Reference field_189107_dL() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_PLING;}
        public static net.minecraft.core.Holder.Reference field_187688_dI() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_SNARE;}
        public static net.minecraft.core.Holder.Reference field_193785_eE() {return net.minecraft.sounds.SoundEvents.NOTE_BLOCK_XYLOPHONE;}
        public static net.minecraft.sounds.SoundEvent field_187691_dJ() {return net.minecraft.sounds.SoundEvents.PAINTING_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187694_dK() {return net.minecraft.sounds.SoundEvents.PAINTING_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_192792_ep() {return net.minecraft.sounds.SoundEvents.PARROT_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_192793_eq() {return net.minecraft.sounds.SoundEvents.PARROT_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_192797_eu() {return net.minecraft.sounds.SoundEvents.PARROT_EAT;}
        public static net.minecraft.sounds.SoundEvent field_192796_et() {return net.minecraft.sounds.SoundEvents.PARROT_FLY;}
        public static net.minecraft.sounds.SoundEvent field_192794_er() {return net.minecraft.sounds.SoundEvents.PARROT_HURT;}
        public static net.minecraft.sounds.SoundEvent field_193791_eM() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_BLAZE;}
        public static net.minecraft.sounds.SoundEvent field_193792_eN() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_CREEPER;}
        public static net.minecraft.sounds.SoundEvent field_193793_eO() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_ELDER_GUARDIAN;}
        public static net.minecraft.sounds.SoundEvent field_193794_eP() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_ENDER_DRAGON;}
        public static net.minecraft.sounds.SoundEvent field_193796_eR() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_ENDERMITE;}
        public static net.minecraft.sounds.SoundEvent field_193797_eS() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_EVOKER;}
        public static net.minecraft.sounds.SoundEvent field_193798_eT() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_GHAST;}
        public static net.minecraft.sounds.SoundEvent field_193799_eU() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_HUSK;}
        public static net.minecraft.sounds.SoundEvent field_193800_eV() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_ILLUSIONER;}
        public static net.minecraft.sounds.SoundEvent field_193801_eW() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_MAGMA_CUBE;}
        public static net.minecraft.sounds.SoundEvent field_193803_eY() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_SHULKER;}
        public static net.minecraft.sounds.SoundEvent field_193804_eZ() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_SILVERFISH;}
        public static net.minecraft.sounds.SoundEvent field_193811_fa() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_SKELETON;}
        public static net.minecraft.sounds.SoundEvent field_193812_fb() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_SLIME;}
        public static net.minecraft.sounds.SoundEvent field_193813_fc() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_SPIDER;}
        public static net.minecraft.sounds.SoundEvent field_193814_fd() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_STRAY;}
        public static net.minecraft.sounds.SoundEvent field_193815_fe() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_VEX;}
        public static net.minecraft.sounds.SoundEvent field_193816_ff() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_VINDICATOR;}
        public static net.minecraft.sounds.SoundEvent field_193817_fg() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_WITCH;}
        public static net.minecraft.sounds.SoundEvent field_193818_fh() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_WITHER;}
        public static net.minecraft.sounds.SoundEvent field_193819_fi() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_WITHER_SKELETON;}
        public static net.minecraft.sounds.SoundEvent field_193821_fk() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_ZOMBIE;}
        public static net.minecraft.sounds.SoundEvent field_193823_fm() {return net.minecraft.sounds.SoundEvents.PARROT_IMITATE_ZOMBIE_VILLAGER;}
        public static net.minecraft.sounds.SoundEvent field_192795_es() {return net.minecraft.sounds.SoundEvents.PARROT_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187697_dL() {return net.minecraft.sounds.SoundEvents.PIG_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187700_dM() {return net.minecraft.sounds.SoundEvents.PIG_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187703_dN() {return net.minecraft.sounds.SoundEvents.PIG_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187706_dO() {return net.minecraft.sounds.SoundEvents.PIG_SADDLE;}
        public static net.minecraft.sounds.SoundEvent field_187709_dP() {return net.minecraft.sounds.SoundEvents.PIG_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187712_dQ() {return net.minecraft.sounds.SoundEvents.PISTON_CONTRACT;}
        public static net.minecraft.sounds.SoundEvent field_187715_dR() {return net.minecraft.sounds.SoundEvents.PISTON_EXTEND;}
        public static net.minecraft.sounds.SoundEvent field_187718_dS() {return net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_CRIT;}
        public static net.minecraft.sounds.SoundEvent field_187721_dT() {return net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_KNOCKBACK;}
        public static net.minecraft.sounds.SoundEvent field_187724_dU() {return net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_NODAMAGE;}
        public static net.minecraft.sounds.SoundEvent field_187727_dV() {return net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_STRONG;}
        public static net.minecraft.sounds.SoundEvent field_187730_dW() {return net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP;}
        public static net.minecraft.sounds.SoundEvent field_187733_dX() {return net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_WEAK;}
        public static net.minecraft.sounds.SoundEvent field_187736_dY() {return net.minecraft.sounds.SoundEvents.PLAYER_BIG_FALL;}
        public static net.minecraft.sounds.SoundEvent field_189109_ed() {return net.minecraft.sounds.SoundEvents.PLAYER_BREATH;}
        public static net.minecraft.sounds.SoundEvent field_187739_dZ() {return net.minecraft.sounds.SoundEvents.PLAYER_BURP;}
        public static net.minecraft.sounds.SoundEvent field_187798_ea() {return net.minecraft.sounds.SoundEvents.PLAYER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187800_eb() {return net.minecraft.sounds.SoundEvents.PLAYER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_193805_fG() {return net.minecraft.sounds.SoundEvents.PLAYER_HURT_DROWN;}
        public static net.minecraft.sounds.SoundEvent field_193806_fH() {return net.minecraft.sounds.SoundEvents.PLAYER_HURT_ON_FIRE;}
        public static net.minecraft.sounds.SoundEvent field_187802_ec() {return net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP;}
        public static net.minecraft.sounds.SoundEvent field_187804_ed() {return net.minecraft.sounds.SoundEvents.PLAYER_SMALL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187806_ee() {return net.minecraft.sounds.SoundEvents.PLAYER_SPLASH;}
        public static net.minecraft.sounds.SoundEvent field_187808_ef() {return net.minecraft.sounds.SoundEvents.PLAYER_SWIM;}
        public static net.minecraft.sounds.SoundEvent field_190026_er() {return net.minecraft.sounds.SoundEvents.POLAR_BEAR_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_190027_es() {return net.minecraft.sounds.SoundEvents.POLAR_BEAR_AMBIENT_BABY;}
        public static net.minecraft.sounds.SoundEvent field_190028_et() {return net.minecraft.sounds.SoundEvents.POLAR_BEAR_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_190029_eu() {return net.minecraft.sounds.SoundEvents.POLAR_BEAR_HURT;}
        public static net.minecraft.sounds.SoundEvent field_190030_ev() {return net.minecraft.sounds.SoundEvents.POLAR_BEAR_STEP;}
        public static net.minecraft.sounds.SoundEvent field_190031_ew() {return net.minecraft.sounds.SoundEvents.POLAR_BEAR_WARNING;}
        public static net.minecraft.sounds.SoundEvent field_187810_eg() {return net.minecraft.sounds.SoundEvents.PORTAL_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187812_eh() {return net.minecraft.sounds.SoundEvents.PORTAL_TRAVEL;}
        public static net.minecraft.sounds.SoundEvent field_187814_ei() {return net.minecraft.sounds.SoundEvents.PORTAL_TRIGGER;}
        public static net.minecraft.sounds.SoundEvent field_187816_ej() {return net.minecraft.sounds.SoundEvents.RABBIT_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187818_ek() {return net.minecraft.sounds.SoundEvents.RABBIT_ATTACK;}
        public static net.minecraft.sounds.SoundEvent field_187820_el() {return net.minecraft.sounds.SoundEvents.RABBIT_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187822_em() {return net.minecraft.sounds.SoundEvents.RABBIT_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187824_en() {return net.minecraft.sounds.SoundEvents.RABBIT_JUMP;}
        public static net.minecraft.sounds.SoundEvent field_187745_eA() {return net.minecraft.sounds.SoundEvents.REDSTONE_TORCH_BURNOUT;}
        public static net.minecraft.sounds.SoundEvent field_187747_eB() {return net.minecraft.sounds.SoundEvents.SAND_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187749_eC() {return net.minecraft.sounds.SoundEvents.SAND_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187751_eD() {return net.minecraft.sounds.SoundEvents.SAND_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187753_eE() {return net.minecraft.sounds.SoundEvents.SAND_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187755_eF() {return net.minecraft.sounds.SoundEvents.SAND_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187757_eG() {return net.minecraft.sounds.SoundEvents.SHEEP_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187759_eH() {return net.minecraft.sounds.SoundEvents.SHEEP_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187761_eI() {return net.minecraft.sounds.SoundEvents.SHEEP_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187763_eJ() {return net.minecraft.sounds.SoundEvents.SHEEP_SHEAR;}
        public static net.minecraft.sounds.SoundEvent field_187765_eK() {return net.minecraft.sounds.SoundEvents.SHEEP_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187767_eL() {return net.minecraft.sounds.SoundEvents.SHIELD_BLOCK;}
        public static net.minecraft.sounds.SoundEvent field_187769_eM() {return net.minecraft.sounds.SoundEvents.SHIELD_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187771_eN() {return net.minecraft.sounds.SoundEvents.SHOVEL_FLATTEN;}
        public static net.minecraft.sounds.SoundEvent field_187773_eO() {return net.minecraft.sounds.SoundEvents.SHULKER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_191261_fA() {return net.minecraft.sounds.SoundEvents.SHULKER_BOX_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_191262_fB() {return net.minecraft.sounds.SoundEvents.SHULKER_BOX_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187775_eP() {return net.minecraft.sounds.SoundEvents.SHULKER_BULLET_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187777_eQ() {return net.minecraft.sounds.SoundEvents.SHULKER_BULLET_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187779_eR() {return net.minecraft.sounds.SoundEvents.SHULKER_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187781_eS() {return net.minecraft.sounds.SoundEvents.SHULKER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187783_eT() {return net.minecraft.sounds.SoundEvents.SHULKER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187785_eU() {return net.minecraft.sounds.SoundEvents.SHULKER_HURT_CLOSED;}
        public static net.minecraft.sounds.SoundEvent field_187787_eV() {return net.minecraft.sounds.SoundEvents.SHULKER_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187789_eW() {return net.minecraft.sounds.SoundEvents.SHULKER_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_187791_eX() {return net.minecraft.sounds.SoundEvents.SHULKER_TELEPORT;}
        public static net.minecraft.sounds.SoundEvent field_187793_eY() {return net.minecraft.sounds.SoundEvents.SILVERFISH_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187795_eZ() {return net.minecraft.sounds.SoundEvents.SILVERFISH_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187850_fa() {return net.minecraft.sounds.SoundEvents.SILVERFISH_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187852_fb() {return net.minecraft.sounds.SoundEvents.SILVERFISH_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187854_fc() {return net.minecraft.sounds.SoundEvents.SKELETON_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187856_fd() {return net.minecraft.sounds.SoundEvents.SKELETON_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187858_fe() {return net.minecraft.sounds.SoundEvents.SKELETON_HORSE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187860_ff() {return net.minecraft.sounds.SoundEvents.SKELETON_HORSE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187862_fg() {return net.minecraft.sounds.SoundEvents.SKELETON_HORSE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187864_fh() {return net.minecraft.sounds.SoundEvents.SKELETON_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187866_fi() {return net.minecraft.sounds.SoundEvents.SKELETON_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_187868_fj() {return net.minecraft.sounds.SoundEvents.SKELETON_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187870_fk() {return net.minecraft.sounds.SoundEvents.SLIME_ATTACK;}
        public static net.minecraft.sounds.SoundEvent field_187874_fm() {return net.minecraft.sounds.SoundEvents.SLIME_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187880_fp() {return net.minecraft.sounds.SoundEvents.SLIME_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187882_fq() {return net.minecraft.sounds.SoundEvents.SLIME_JUMP;}
        public static net.minecraft.sounds.SoundEvent field_187886_fs() {return net.minecraft.sounds.SoundEvents.SLIME_SQUISH;}
        public static net.minecraft.sounds.SoundEvent field_187872_fl() {return net.minecraft.sounds.SoundEvents.SLIME_BLOCK_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187876_fn() {return net.minecraft.sounds.SoundEvents.SLIME_BLOCK_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187878_fo() {return net.minecraft.sounds.SoundEvents.SLIME_BLOCK_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187884_fr() {return net.minecraft.sounds.SoundEvents.SLIME_BLOCK_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187888_ft() {return net.minecraft.sounds.SoundEvents.SLIME_BLOCK_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187896_fx() {return net.minecraft.sounds.SoundEvents.SLIME_DEATH_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_187898_fy() {return net.minecraft.sounds.SoundEvents.SLIME_HURT_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_189110_fE() {return net.minecraft.sounds.SoundEvents.SLIME_JUMP_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_187900_fz() {return net.minecraft.sounds.SoundEvents.SLIME_SQUISH_SMALL;}
        public static net.minecraft.sounds.SoundEvent field_187797_fA() {return net.minecraft.sounds.SoundEvents.SNOWBALL_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187807_fF() {return net.minecraft.sounds.SoundEvents.SNOW_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187809_fG() {return net.minecraft.sounds.SoundEvents.SNOW_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187799_fB() {return net.minecraft.sounds.SoundEvents.SNOW_GOLEM_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187801_fC() {return net.minecraft.sounds.SoundEvents.SNOW_GOLEM_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187803_fD() {return net.minecraft.sounds.SoundEvents.SNOW_GOLEM_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187805_fE() {return net.minecraft.sounds.SoundEvents.SNOW_GOLEM_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_187811_fH() {return net.minecraft.sounds.SoundEvents.SNOW_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187813_fI() {return net.minecraft.sounds.SoundEvents.SNOW_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187815_fJ() {return net.minecraft.sounds.SoundEvents.SNOW_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187817_fK() {return net.minecraft.sounds.SoundEvents.SPIDER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187819_fL() {return net.minecraft.sounds.SoundEvents.SPIDER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187821_fM() {return net.minecraft.sounds.SoundEvents.SPIDER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187823_fN() {return net.minecraft.sounds.SoundEvents.SPIDER_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187825_fO() {return net.minecraft.sounds.SoundEvents.SPLASH_POTION_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187827_fP() {return net.minecraft.sounds.SoundEvents.SPLASH_POTION_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187829_fQ() {return net.minecraft.sounds.SoundEvents.SQUID_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187831_fR() {return net.minecraft.sounds.SoundEvents.SQUID_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187833_fS() {return net.minecraft.sounds.SoundEvents.SQUID_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187835_fT() {return net.minecraft.sounds.SoundEvents.STONE_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187837_fU() {return net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_OFF;}
        public static net.minecraft.sounds.SoundEvent field_187839_fV() {return net.minecraft.sounds.SoundEvents.STONE_BUTTON_CLICK_ON;}
        public static net.minecraft.sounds.SoundEvent field_187841_fW() {return net.minecraft.sounds.SoundEvents.STONE_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187843_fX() {return net.minecraft.sounds.SoundEvents.STONE_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187845_fY() {return net.minecraft.sounds.SoundEvents.STONE_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187847_fZ() {return net.minecraft.sounds.SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF;}
        public static net.minecraft.sounds.SoundEvent field_187901_ga() {return net.minecraft.sounds.SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON;}
        public static net.minecraft.sounds.SoundEvent field_187902_gb() {return net.minecraft.sounds.SoundEvents.STONE_STEP;}
        public static net.minecraft.sounds.SoundEvent field_190032_gu() {return net.minecraft.sounds.SoundEvents.STRAY_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_190033_gv() {return net.minecraft.sounds.SoundEvents.STRAY_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_190034_gw() {return net.minecraft.sounds.SoundEvents.STRAY_HURT;}
        public static net.minecraft.sounds.SoundEvent field_190035_gx() {return net.minecraft.sounds.SoundEvents.STRAY_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187903_gc() {return net.minecraft.sounds.SoundEvents.THORNS_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187904_gd() {return net.minecraft.sounds.SoundEvents.TNT_PRIMED;}
        public static net.minecraft.sounds.SoundEvent field_191263_gW() {return net.minecraft.sounds.SoundEvents.TOTEM_USE;}
        public static net.minecraft.sounds.SoundEvent field_187905_ge() {return net.minecraft.sounds.SoundEvents.TRIPWIRE_ATTACH;}
        public static net.minecraft.sounds.SoundEvent field_187906_gf() {return net.minecraft.sounds.SoundEvents.TRIPWIRE_CLICK_OFF;}
        public static net.minecraft.sounds.SoundEvent field_187907_gg() {return net.minecraft.sounds.SoundEvents.TRIPWIRE_CLICK_ON;}
        public static net.minecraft.sounds.SoundEvent field_187908_gh() {return net.minecraft.sounds.SoundEvents.TRIPWIRE_DETACH;}
        public static net.minecraft.core.Holder.Reference field_187909_gi() {return net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK;}
        public static net.minecraft.sounds.SoundEvent field_194228_if() {return net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;}
        public static net.minecraft.sounds.SoundEvent field_194226_id() {return net.minecraft.sounds.SoundEvents.UI_TOAST_IN;}
        public static net.minecraft.sounds.SoundEvent field_194227_ie() {return net.minecraft.sounds.SoundEvents.UI_TOAST_OUT;}
        public static net.minecraft.sounds.SoundEvent field_191264_hc() {return net.minecraft.sounds.SoundEvents.VEX_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_191265_hd() {return net.minecraft.sounds.SoundEvents.VEX_CHARGE;}
        public static net.minecraft.sounds.SoundEvent field_191266_he() {return net.minecraft.sounds.SoundEvents.VEX_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_191267_hf() {return net.minecraft.sounds.SoundEvents.VEX_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187910_gj() {return net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187911_gk() {return net.minecraft.sounds.SoundEvents.VILLAGER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187912_gl() {return net.minecraft.sounds.SoundEvents.VILLAGER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187913_gm() {return net.minecraft.sounds.SoundEvents.VILLAGER_NO;}
        public static net.minecraft.sounds.SoundEvent field_187914_gn() {return net.minecraft.sounds.SoundEvents.VILLAGER_TRADE;}
        public static net.minecraft.sounds.SoundEvent field_187915_go() {return net.minecraft.sounds.SoundEvents.VILLAGER_YES;}
        public static net.minecraft.sounds.SoundEvent field_191268_hm() {return net.minecraft.sounds.SoundEvents.VINDICATOR_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_191269_hn() {return net.minecraft.sounds.SoundEvents.VINDICATOR_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_191270_ho() {return net.minecraft.sounds.SoundEvents.VINDICATOR_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187916_gp() {return net.minecraft.sounds.SoundEvents.LILY_PAD_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187917_gq() {return net.minecraft.sounds.SoundEvents.WATER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187918_gr() {return net.minecraft.sounds.SoundEvents.WEATHER_RAIN;}
        public static net.minecraft.sounds.SoundEvent field_187919_gs() {return net.minecraft.sounds.SoundEvents.WEATHER_RAIN_ABOVE;}
        public static net.minecraft.sounds.SoundEvent field_187920_gt() {return net.minecraft.sounds.SoundEvents.WITCH_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187921_gu() {return net.minecraft.sounds.SoundEvents.WITCH_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187922_gv() {return net.minecraft.sounds.SoundEvents.WITCH_DRINK;}
        public static net.minecraft.sounds.SoundEvent field_187923_gw() {return net.minecraft.sounds.SoundEvents.WITCH_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187924_gx() {return net.minecraft.sounds.SoundEvents.WITCH_THROW;}
        public static net.minecraft.sounds.SoundEvent field_187925_gy() {return net.minecraft.sounds.SoundEvents.WITHER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187926_gz() {return net.minecraft.sounds.SoundEvents.WITHER_BREAK_BLOCK;}
        public static net.minecraft.sounds.SoundEvent field_187849_gA() {return net.minecraft.sounds.SoundEvents.WITHER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187851_gB() {return net.minecraft.sounds.SoundEvents.WITHER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187853_gC() {return net.minecraft.sounds.SoundEvents.WITHER_SHOOT;}
        public static net.minecraft.sounds.SoundEvent field_190036_ha() {return net.minecraft.sounds.SoundEvents.WITHER_SKELETON_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_190037_hb() {return net.minecraft.sounds.SoundEvents.WITHER_SKELETON_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_190038_hc() {return net.minecraft.sounds.SoundEvents.WITHER_SKELETON_HURT;}
        public static net.minecraft.sounds.SoundEvent field_190039_hd() {return net.minecraft.sounds.SoundEvents.WITHER_SKELETON_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187855_gD() {return net.minecraft.sounds.SoundEvents.WITHER_SPAWN;}
        public static net.minecraft.sounds.SoundEvent field_187857_gE() {return net.minecraft.sounds.SoundEvents.WOLF_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187859_gF() {return net.minecraft.sounds.SoundEvents.WOLF_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187861_gG() {return net.minecraft.sounds.SoundEvents.WOLF_GROWL;}
        public static net.minecraft.sounds.SoundEvent field_189111_gN() {return net.minecraft.sounds.SoundEvents.WOLF_HOWL;}
        public static net.minecraft.sounds.SoundEvent field_187863_gH() {return net.minecraft.sounds.SoundEvents.WOLF_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187865_gI() {return net.minecraft.sounds.SoundEvents.WOLF_PANT;}
        public static net.minecraft.sounds.SoundEvent field_187867_gJ() {return net.minecraft.sounds.SoundEvents.WOLF_SHAKE;}
        public static net.minecraft.sounds.SoundEvent field_187869_gK() {return net.minecraft.sounds.SoundEvents.WOLF_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187871_gL() {return net.minecraft.sounds.SoundEvents.WOLF_WHINE;}
        public static net.minecraft.sounds.SoundEvent field_187873_gM() {return net.minecraft.sounds.SoundEvents.WOODEN_DOOR_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187875_gN() {return net.minecraft.sounds.SoundEvents.WOODEN_DOOR_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187877_gO() {return net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_CLOSE;}
        public static net.minecraft.sounds.SoundEvent field_187879_gP() {return net.minecraft.sounds.SoundEvents.WOODEN_TRAPDOOR_OPEN;}
        public static net.minecraft.sounds.SoundEvent field_187881_gQ() {return net.minecraft.sounds.SoundEvents.WOOD_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187883_gR() {return net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_OFF;}
        public static net.minecraft.sounds.SoundEvent field_187885_gS() {return net.minecraft.sounds.SoundEvents.WOODEN_BUTTON_CLICK_ON;}
        public static net.minecraft.sounds.SoundEvent field_187887_gT() {return net.minecraft.sounds.SoundEvents.WOOD_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187889_gU() {return net.minecraft.sounds.SoundEvents.WOOD_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187891_gV() {return net.minecraft.sounds.SoundEvents.WOOD_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187893_gW() {return net.minecraft.sounds.SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF;}
        public static net.minecraft.sounds.SoundEvent field_187895_gX() {return net.minecraft.sounds.SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON;}
        public static net.minecraft.sounds.SoundEvent field_187897_gY() {return net.minecraft.sounds.SoundEvents.WOOD_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187546_ae() {return net.minecraft.sounds.SoundEvents.WOOL_BREAK;}
        public static net.minecraft.sounds.SoundEvent field_187548_af() {return net.minecraft.sounds.SoundEvents.WOOL_FALL;}
        public static net.minecraft.sounds.SoundEvent field_187550_ag() {return net.minecraft.sounds.SoundEvents.WOOL_HIT;}
        public static net.minecraft.sounds.SoundEvent field_187552_ah() {return net.minecraft.sounds.SoundEvents.WOOL_PLACE;}
        public static net.minecraft.sounds.SoundEvent field_187554_ai() {return net.minecraft.sounds.SoundEvents.WOOL_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187899_gZ() {return net.minecraft.sounds.SoundEvents.ZOMBIE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187927_ha() {return net.minecraft.sounds.SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR;}
        public static net.minecraft.sounds.SoundEvent field_187928_hb() {return net.minecraft.sounds.SoundEvents.ZOMBIE_ATTACK_IRON_DOOR;}
        public static net.minecraft.sounds.SoundEvent field_187929_hc() {return net.minecraft.sounds.SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR;}
        public static net.minecraft.sounds.SoundEvent field_187930_hd() {return net.minecraft.sounds.SoundEvents.ZOMBIE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187931_he() {return net.minecraft.sounds.SoundEvents.ZOMBIE_HORSE_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187932_hf() {return net.minecraft.sounds.SoundEvents.ZOMBIE_HORSE_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187933_hg() {return net.minecraft.sounds.SoundEvents.ZOMBIE_HORSE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187934_hh() {return net.minecraft.sounds.SoundEvents.ZOMBIE_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187945_hs() {return net.minecraft.sounds.SoundEvents.ZOMBIE_INFECT;}
        public static net.minecraft.sounds.SoundEvent field_187939_hm() {return net.minecraft.sounds.SoundEvents.ZOMBIE_STEP;}
        public static net.minecraft.sounds.SoundEvent field_187940_hn() {return net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_AMBIENT;}
        public static net.minecraft.sounds.SoundEvent field_187941_ho() {return net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_CONVERTED;}
        public static net.minecraft.sounds.SoundEvent field_187942_hp() {return net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_CURE;}
        public static net.minecraft.sounds.SoundEvent field_187943_hq() {return net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_DEATH;}
        public static net.minecraft.sounds.SoundEvent field_187944_hr() {return net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_HURT;}
        public static net.minecraft.sounds.SoundEvent field_187946_ht() {return net.minecraft.sounds.SoundEvents.ZOMBIE_VILLAGER_STEP;}
    }
}
