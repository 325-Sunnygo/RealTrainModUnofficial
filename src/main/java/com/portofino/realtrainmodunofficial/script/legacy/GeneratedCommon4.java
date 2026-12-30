package com.portofino.realtrainmodunofficial.script.legacy;

/** SRG 名 → 1.21.1 の同じ処理。自動生成。手で直す物は Legacy*Members に書く (そちらが優先)。 */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedCommon4 {
    private GeneratedCommon4() {
    }

    public static final class world_level_block_BrewingStandBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty[] field_176451_a() {return net.minecraft.world.level.block.BrewingStandBlock.HAS_BOTTLE;}
    }

    public static final class world_level_block_ButtonBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176584_b() {return net.minecraft.world.level.block.ButtonBlock.POWERED;}
    }

    public static final class world_level_block_CactusBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176587_a() {return net.minecraft.world.level.block.CactusBlock.AGE;}
    }

    public static final class world_level_block_CakeBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176589_a() {return net.minecraft.world.level.block.CakeBlock.BITES;}
    }

    public static final class world_level_block_ChestBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176459_a() {return net.minecraft.world.level.block.ChestBlock.FACING;}
    }

    public static final class world_level_block_ChorusFlowerBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_185607_a() {return net.minecraft.world.level.block.ChorusFlowerBlock.AGE;}
    }

    public static final class world_level_block_CocoaBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176501_a() {return net.minecraft.world.level.block.CocoaBlock.AGE;}
    }

    public static final class world_level_block_CommandBlock {
        public static void func_180633_a(net.minecraft.world.level.block.CommandBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_CommandBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_185564_a() {return net.minecraft.world.level.block.CommandBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_185565_b() {return net.minecraft.world.level.block.CommandBlock.CONDITIONAL;}
    }

    public static final class world_level_block_ComparatorBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176463_b() {return net.minecraft.world.level.block.ComparatorBlock.MODE;}
    }

    public static final class world_level_block_ConcretePowderBlock {
        public static void func_176502_a_(net.minecraft.world.level.block.ConcretePowderBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.entity.item.FallingBlockEntity a4) throws Throwable {o.onLand(a0, a1, a2, a3, a4);}
        public static int func_189876_x(net.minecraft.world.level.block.ConcretePowderBlock o, net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2) throws Throwable {return o.getDustColor(a0, a1, a2);}
    }

    public static final class world_level_block_CropBlock {
        public static void func_176487_g(net.minecraft.world.level.block.CropBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2) throws Throwable {o.growCrops(a0, a1, a2);}
        public static net.minecraft.world.level.block.state.BlockState func_185528_e(net.minecraft.world.level.block.CropBlock o, int a0) throws Throwable {return o.getStateForAge(a0);}
        public static int func_185526_g(net.minecraft.world.level.block.CropBlock o) throws Throwable {return o.getMaxAge();}
        public static int func_185527_x(net.minecraft.world.level.block.CropBlock o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getAge(a0);}
        public static boolean func_185525_y(net.minecraft.world.level.block.CropBlock o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.isMaxAge(a0);}
    }

    public static final class world_level_block_CropBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176488_a() {return net.minecraft.world.level.block.CropBlock.AGE;}
    }

    public static final class world_level_block_DaylightDetectorBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176436_a() {return net.minecraft.world.level.block.DaylightDetectorBlock.POWER;}
    }

    public static final class world_level_block_DetectorRailBlock {
        public static net.minecraft.world.level.block.state.properties.Property func_176560_l(net.minecraft.world.level.block.DetectorRailBlock o) throws Throwable {return o.getShapeProperty();}
    }

    public static final class world_level_block_DetectorRailBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176573_b() {return net.minecraft.world.level.block.DetectorRailBlock.SHAPE;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176574_M() {return net.minecraft.world.level.block.DetectorRailBlock.POWERED;}
    }

    public static final class world_level_block_DiodeBlock {
        public static void func_180633_a(net.minecraft.world.level.block.DiodeBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
        public static boolean func_176405_b(net.minecraft.world.level.block.DiodeBlock o, net.minecraft.world.level.LevelReader a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2) throws Throwable {return o.isLocked(a0, a1, a2);}
        public static boolean func_176402_i(net.minecraft.world.level.block.DiodeBlock o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2) throws Throwable {return o.shouldPrioritize(a0, a1, a2);}
    }

    public static final class world_level_block_DiodeBlock_S {
        public static boolean func_185546_B(net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return net.minecraft.world.level.block.DiodeBlock.isDiode(a0);}
    }

    public static final class world_level_block_DirectionalBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176387_N() {return net.minecraft.world.level.block.DirectionalBlock.FACING;}
    }

    public static final class world_level_block_DispenserBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176441_a() {return net.minecraft.world.level.block.DispenserBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176440_b() {return net.minecraft.world.level.block.DispenserBlock.TRIGGERED;}
        public static java.util.Map field_149943_a() {return net.minecraft.world.level.block.DispenserBlock.DISPENSER_REGISTRY;}
        public static net.minecraft.core.Position func_149939_a(net.minecraft.core.dispenser.BlockSource a0) throws Throwable {return net.minecraft.world.level.block.DispenserBlock.getDispensePosition(a0);}
    }

    public static final class world_level_block_DoorBlock {
        public static void func_180633_a(net.minecraft.world.level.block.DoorBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.DoorBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_DoorBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176520_a() {return net.minecraft.world.level.block.DoorBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176519_b() {return net.minecraft.world.level.block.DoorBlock.OPEN;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176521_M() {return net.minecraft.world.level.block.DoorBlock.HINGE;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176522_N() {return net.minecraft.world.level.block.DoorBlock.POWERED;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176523_O() {return net.minecraft.world.level.block.DoorBlock.HALF;}
    }

    public static final class world_level_block_DoublePlantBlock {
        public static void func_180657_a(net.minecraft.world.level.block.DoublePlantBlock o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.block.entity.BlockEntity a4, net.minecraft.world.item.ItemStack a5) throws Throwable {o.playerDestroy(a0, a1, a2, a3, a4, a5);}
        public static void func_180633_a(net.minecraft.world.level.block.DoublePlantBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.DoublePlantBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_DoublePlantBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176492_b() {return net.minecraft.world.level.block.DoublePlantBlock.HALF;}
    }

    public static final class world_level_block_EndPortalFrameBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176508_a() {return net.minecraft.world.level.block.EndPortalFrameBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176507_b() {return net.minecraft.world.level.block.EndPortalFrameBlock.HAS_EYE;}
        public static net.minecraft.world.level.block.state.pattern.BlockPattern func_185661_e() throws Throwable {return net.minecraft.world.level.block.EndPortalFrameBlock.getOrCreatePortalShape();}
    }

    public static final class world_level_block_EnderChestBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176437_a() {return net.minecraft.world.level.block.EnderChestBlock.FACING;}
    }

    public static final class world_level_block_FallingBlock {
        public static int func_189876_x(net.minecraft.world.level.block.FallingBlock o, net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2) throws Throwable {return o.getDustColor(a0, a1, a2);}
    }

    public static final class world_level_block_FallingBlock_S {
        public static boolean func_185759_i(net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return net.minecraft.world.level.block.FallingBlock.isFree(a0);}
    }

    public static final class world_level_block_FarmBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176531_a() {return net.minecraft.world.level.block.FarmBlock.MOISTURE;}
    }

    public static final class world_level_block_FenceGateBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176466_a() {return net.minecraft.world.level.block.FenceGateBlock.OPEN;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176465_b() {return net.minecraft.world.level.block.FenceGateBlock.POWERED;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176467_M() {return net.minecraft.world.level.block.FenceGateBlock.IN_WALL;}
    }

    public static final class world_level_block_FireBlock {
        public static void func_180686_a(net.minecraft.world.level.block.FireBlock o, net.minecraft.world.level.block.Block a0, int a1, int a2) throws Throwable {o.setFlammable(a0, a1, a2);}
    }

    public static final class world_level_block_FireBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176543_a() {return net.minecraft.world.level.block.FireBlock.AGE;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176545_N() {return net.minecraft.world.level.block.FireBlock.NORTH;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176546_O() {return net.minecraft.world.level.block.FireBlock.EAST;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176541_P() {return net.minecraft.world.level.block.FireBlock.SOUTH;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176539_Q() {return net.minecraft.world.level.block.FireBlock.WEST;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176542_R() {return net.minecraft.world.level.block.FireBlock.UP;}
        public static void func_149843_e() throws Throwable {net.minecraft.world.level.block.FireBlock.bootStrap();}
    }

    public static final class world_level_block_FrostedIceBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_185682_a() {return net.minecraft.world.level.block.FrostedIceBlock.AGE;}
    }

    public static final class world_level_block_HopperBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176430_a() {return net.minecraft.world.level.block.HopperBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176429_b() {return net.minecraft.world.level.block.HopperBlock.ENABLED;}
    }

    public static final class world_level_block_HorizontalDirectionalBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_185512_D() {return net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;}
    }

    public static final class world_level_block_IceBlock {
        public static void func_180657_a(net.minecraft.world.level.block.IceBlock o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.block.entity.BlockEntity a4, net.minecraft.world.item.ItemStack a5) throws Throwable {o.playerDestroy(a0, a1, a2, a3, a4, a5);}
    }

    public static final class world_level_block_JukeboxBlock {
        public static void func_180633_a(net.minecraft.world.level.block.JukeboxBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_JukeboxBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176432_a() {return net.minecraft.world.level.block.JukeboxBlock.HAS_RECORD;}
    }

    public static final class world_level_block_LadderBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176382_a() {return net.minecraft.world.level.block.LadderBlock.FACING;}
    }

    public static final class world_level_block_LeverBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176359_b() {return net.minecraft.world.level.block.LeverBlock.POWERED;}
    }

    public static final class world_level_block_LiquidBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176367_b() {return net.minecraft.world.level.block.LiquidBlock.LEVEL;}
    }

    public static final class world_level_block_Mirror {
        public static int func_185802_a(net.minecraft.world.level.block.Mirror o, int a0, int a1) throws Throwable {return o.mirror(a0, a1);}
        public static net.minecraft.world.level.block.Rotation func_185800_a(net.minecraft.world.level.block.Mirror o, net.minecraft.core.Direction a0) throws Throwable {return o.getRotation(a0);}
        public static net.minecraft.core.Direction func_185803_b(net.minecraft.world.level.block.Mirror o, net.minecraft.core.Direction a0) throws Throwable {return o.mirror(a0);}
    }

    public static final class world_level_block_NetherPortalBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176550_a() {return net.minecraft.world.level.block.NetherPortalBlock.AXIS;}
    }

    public static final class world_level_block_NetherWartBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176486_a() {return net.minecraft.world.level.block.NetherWartBlock.AGE;}
    }

    public static final class world_level_block_ObserverBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_190963_a() {return net.minecraft.world.level.block.ObserverBlock.POWERED;}
    }

    public static final class world_level_block_PoweredRailBlock {
        public static net.minecraft.world.level.block.state.properties.Property func_176560_l(net.minecraft.world.level.block.PoweredRailBlock o) throws Throwable {return o.getShapeProperty();}
    }

    public static final class world_level_block_PoweredRailBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176568_b() {return net.minecraft.world.level.block.PoweredRailBlock.SHAPE;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176569_M() {return net.minecraft.world.level.block.PoweredRailBlock.POWERED;}
    }

    public static final class world_level_block_PressurePlateBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176580_a() {return net.minecraft.world.level.block.PressurePlateBlock.POWERED;}
    }

    public static final class world_level_block_RailBlock {
        public static net.minecraft.world.level.block.state.properties.Property func_176560_l(net.minecraft.world.level.block.RailBlock o) throws Throwable {return o.getShapeProperty();}
    }

    public static final class world_level_block_RailBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176565_b() {return net.minecraft.world.level.block.RailBlock.SHAPE;}
    }

    public static final class world_level_block_RedStoneWireBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176348_a() {return net.minecraft.world.level.block.RedStoneWireBlock.NORTH;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176347_b() {return net.minecraft.world.level.block.RedStoneWireBlock.EAST;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176349_M() {return net.minecraft.world.level.block.RedStoneWireBlock.SOUTH;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176350_N() {return net.minecraft.world.level.block.RedStoneWireBlock.WEST;}
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176351_O() {return net.minecraft.world.level.block.RedStoneWireBlock.POWER;}
    }

    public static final class world_level_block_RedstoneWallTorchBlock {
        public static java.lang.String func_149739_a(net.minecraft.world.level.block.RedstoneWallTorchBlock o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_level_block_RepeaterBlock {
        public static boolean func_176405_b(net.minecraft.world.level.block.RepeaterBlock o, net.minecraft.world.level.LevelReader a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2) throws Throwable {return o.isLocked(a0, a1, a2);}
    }

    public static final class world_level_block_RepeaterBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176411_a() {return net.minecraft.world.level.block.RepeaterBlock.LOCKED;}
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176410_b() {return net.minecraft.world.level.block.RepeaterBlock.DELAY;}
    }

    public static final class world_level_block_RotatedPillarBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176298_M() {return net.minecraft.world.level.block.RotatedPillarBlock.AXIS;}
    }

    public static final class world_level_block_Rotation {
        public static int func_185833_a(net.minecraft.world.level.block.Rotation o, int a0, int a1) throws Throwable {return o.rotate(a0, a1);}
        public static net.minecraft.world.level.block.Rotation func_185830_a(net.minecraft.world.level.block.Rotation o, net.minecraft.world.level.block.Rotation a0) throws Throwable {return o.getRotated(a0);}
        public static net.minecraft.core.Direction func_185831_a(net.minecraft.world.level.block.Rotation o, net.minecraft.core.Direction a0) throws Throwable {return o.rotate(a0);}
    }

    public static final class world_level_block_SaplingBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176479_b() {return net.minecraft.world.level.block.SaplingBlock.STAGE;}
    }

    public static final class world_level_block_ShulkerBoxBlock {
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.ShulkerBoxBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
        public static net.minecraft.world.item.DyeColor func_190956_e(net.minecraft.world.level.block.ShulkerBoxBlock o) throws Throwable {return o.getColor();}
    }

    public static final class world_level_block_ShulkerBoxBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_190957_a() {return net.minecraft.world.level.block.ShulkerBoxBlock.FACING;}
        public static net.minecraft.world.level.block.Block func_190952_a(net.minecraft.world.item.DyeColor a0) throws Throwable {return net.minecraft.world.level.block.ShulkerBoxBlock.getBlockByColor(a0);}
        public static net.minecraft.world.item.ItemStack func_190953_b(net.minecraft.world.item.DyeColor a0) throws Throwable {return net.minecraft.world.level.block.ShulkerBoxBlock.getColoredItemStack(a0);}
        public static net.minecraft.world.item.DyeColor func_190955_b(net.minecraft.world.item.Item a0) throws Throwable {return net.minecraft.world.level.block.ShulkerBoxBlock.getColorFromItem(a0);}
        public static net.minecraft.world.item.DyeColor func_190954_c(net.minecraft.world.level.block.Block a0) throws Throwable {return net.minecraft.world.level.block.ShulkerBoxBlock.getColorFromBlock(a0);}
    }

    public static final class world_level_block_SlimeBlock {
        public static void func_176216_a(net.minecraft.world.level.block.SlimeBlock o, net.minecraft.world.level.BlockGetter a0, net.minecraft.world.entity.Entity a1) throws Throwable {o.updateEntityAfterFallOn(a0, a1);}
    }

    public static final class world_level_block_SnowLayerBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176315_a() {return net.minecraft.world.level.block.SnowLayerBlock.LAYERS;}
    }

    public static final class world_level_block_SoundType {
        public static float field_185860_m(net.minecraft.world.level.block.SoundType o) {return o.volume;}
        public static float field_185861_n(net.minecraft.world.level.block.SoundType o) {return o.pitch;}
        public static float func_185843_a(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getVolume();}
        public static float func_185847_b(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getPitch();}
        public static net.minecraft.sounds.SoundEvent func_185845_c(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getBreakSound();}
        public static net.minecraft.sounds.SoundEvent func_185844_d(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getStepSound();}
        public static net.minecraft.sounds.SoundEvent func_185841_e(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getPlaceSound();}
        public static net.minecraft.sounds.SoundEvent func_185846_f(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getHitSound();}
        public static net.minecraft.sounds.SoundEvent func_185842_g(net.minecraft.world.level.block.SoundType o) throws Throwable {return o.getFallSound();}
    }

    public static final class world_level_block_SoundType_S {
        public static net.minecraft.world.level.block.SoundType field_185848_a() {return net.minecraft.world.level.block.SoundType.WOOD;}
        public static net.minecraft.world.level.block.SoundType field_185849_b() {return net.minecraft.world.level.block.SoundType.GRAVEL;}
        public static net.minecraft.world.level.block.SoundType field_185850_c() {return net.minecraft.world.level.block.SoundType.GRASS;}
        public static net.minecraft.world.level.block.SoundType field_185851_d() {return net.minecraft.world.level.block.SoundType.STONE;}
        public static net.minecraft.world.level.block.SoundType field_185852_e() {return net.minecraft.world.level.block.SoundType.METAL;}
        public static net.minecraft.world.level.block.SoundType field_185853_f() {return net.minecraft.world.level.block.SoundType.GLASS;}
        public static net.minecraft.world.level.block.SoundType field_185854_g() {return net.minecraft.world.level.block.SoundType.WOOL;}
        public static net.minecraft.world.level.block.SoundType field_185855_h() {return net.minecraft.world.level.block.SoundType.SAND;}
        public static net.minecraft.world.level.block.SoundType field_185856_i() {return net.minecraft.world.level.block.SoundType.SNOW;}
        public static net.minecraft.world.level.block.SoundType field_185857_j() {return net.minecraft.world.level.block.SoundType.LADDER;}
        public static net.minecraft.world.level.block.SoundType field_185858_k() {return net.minecraft.world.level.block.SoundType.ANVIL;}
        public static net.minecraft.world.level.block.SoundType field_185859_l() {return net.minecraft.world.level.block.SoundType.SLIME_BLOCK;}
    }

    public static final class world_level_block_StairBlock {
        public static float func_149638_a(net.minecraft.world.level.block.StairBlock o) throws Throwable {return o.getExplosionResistance();}
    }

    public static final class world_level_block_StairBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176309_a() {return net.minecraft.world.level.block.StairBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176308_b() {return net.minecraft.world.level.block.StairBlock.HALF;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176310_M() {return net.minecraft.world.level.block.StairBlock.SHAPE;}
        public static boolean func_185709_i(net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return net.minecraft.world.level.block.StairBlock.isStairs(a0);}
    }

    public static final class world_level_block_StandingSignBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176413_a() {return net.minecraft.world.level.block.StandingSignBlock.ROTATION;}
    }

    public static final class world_level_block_StemBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176484_a() {return net.minecraft.world.level.block.StemBlock.AGE;}
    }

    public static final class world_level_block_StructureBlock {
        public static void func_180633_a(net.minecraft.world.level.block.StructureBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_StructureBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_185587_a() {return net.minecraft.world.level.block.StructureBlock.MODE;}
    }

    public static final class world_level_block_SugarCaneBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176355_a() {return net.minecraft.world.level.block.SugarCaneBlock.AGE;}
    }

    public static final class world_level_block_TntBlock {
        public static boolean func_149659_a(net.minecraft.world.level.block.TntBlock o, net.minecraft.world.level.Explosion a0) throws Throwable {return o.dropFromExplosion(a0);}
        public static void func_180652_a(net.minecraft.world.level.block.TntBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.Explosion a2) throws Throwable {o.wasExploded(a0, a1, a2);}
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.TntBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_TrapDoorBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176283_b() {return net.minecraft.world.level.block.TrapDoorBlock.OPEN;}
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176285_M() {return net.minecraft.world.level.block.TrapDoorBlock.HALF;}
    }

    public static final class world_level_block_TripWireBlock {
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.TripWireBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_TripWireBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176293_a() {return net.minecraft.world.level.block.TripWireBlock.POWERED;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176294_M() {return net.minecraft.world.level.block.TripWireBlock.ATTACHED;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176295_N() {return net.minecraft.world.level.block.TripWireBlock.DISARMED;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176296_O() {return net.minecraft.world.level.block.TripWireBlock.NORTH;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176291_P() {return net.minecraft.world.level.block.TripWireBlock.EAST;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176289_Q() {return net.minecraft.world.level.block.TripWireBlock.SOUTH;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176292_R() {return net.minecraft.world.level.block.TripWireBlock.WEST;}
    }

    public static final class world_level_block_TripWireHookBlock {
        public static void func_180633_a(net.minecraft.world.level.block.TripWireHookBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_TripWireHookBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176264_a() {return net.minecraft.world.level.block.TripWireHookBlock.FACING;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176263_b() {return net.minecraft.world.level.block.TripWireHookBlock.POWERED;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176265_M() {return net.minecraft.world.level.block.TripWireHookBlock.ATTACHED;}
        public static void func_176260_a(net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, boolean a3, boolean a4, int a5, net.minecraft.world.level.block.state.BlockState a6) throws Throwable {net.minecraft.world.level.block.TripWireHookBlock.calculateState(a0, a1, a2, a3, a4, a5, a6);}
    }

    public static final class world_level_block_TurtleEggBlock {
        public static void func_180657_a(net.minecraft.world.level.block.TurtleEggBlock o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.block.entity.BlockEntity a4, net.minecraft.world.item.ItemStack a5) throws Throwable {o.playerDestroy(a0, a1, a2, a3, a4, a5);}
    }

    public static final class world_level_block_VineBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176277_a() {return net.minecraft.world.level.block.VineBlock.UP;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176273_b() {return net.minecraft.world.level.block.VineBlock.NORTH;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176278_M() {return net.minecraft.world.level.block.VineBlock.EAST;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176279_N() {return net.minecraft.world.level.block.VineBlock.SOUTH;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176280_O() {return net.minecraft.world.level.block.VineBlock.WEST;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty func_176267_a(net.minecraft.core.Direction a0) throws Throwable {return net.minecraft.world.level.block.VineBlock.getPropertyForFace(a0);}
    }

    public static final class world_level_block_WallBannerBlock {
        public static java.lang.String func_149739_a(net.minecraft.world.level.block.WallBannerBlock o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_level_block_WallBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176256_a() {return net.minecraft.world.level.block.WallBlock.UP;}
    }

    public static final class world_level_block_WallSignBlock {
        public static java.lang.String func_149739_a(net.minecraft.world.level.block.WallSignBlock o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_level_block_WallSignBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176412_a() {return net.minecraft.world.level.block.WallSignBlock.FACING;}
    }

    public static final class world_level_block_WallSkullBlock {
        public static java.lang.String func_149739_a(net.minecraft.world.level.block.WallSkullBlock o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_level_block_WallTorchBlock {
        public static java.lang.String func_149739_a(net.minecraft.world.level.block.WallTorchBlock o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_level_block_WeightedPressurePlateBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176579_a() {return net.minecraft.world.level.block.WeightedPressurePlateBlock.POWER;}
    }

    public static final class world_level_block_WitherSkullBlock {
        public static void func_180633_a(net.minecraft.world.level.block.WitherSkullBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_WitherWallSkullBlock {
        public static void func_180633_a(net.minecraft.world.level.block.WitherWallSkullBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_entity_AbstractFurnaceBlockEntity {
        public static void func_70299_a(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static boolean func_180462_a(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canPlaceItemThroughFace(a0, a1, a2);}
        public static void func_194018_a(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o, net.minecraft.world.entity.player.StackedContents a0) throws Throwable {o.fillStackedContents(a0);}
        public static int[] func_180463_a(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o, net.minecraft.core.Direction a0) throws Throwable {return o.getSlotsForFace(a0);}
        public static boolean func_94041_b(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.canPlaceItem(a0, a1);}
        public static boolean func_180461_b(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canTakeItemThroughFace(a0, a1, a2);}
        public static int func_70302_i_(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o) throws Throwable {return o.getContainerSize();}
        public static net.minecraft.world.item.crafting.RecipeHolder func_193055_i(net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity o) throws Throwable {return o.getRecipeUsed();}
    }

    public static final class world_level_block_entity_BannerBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.BannerBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static net.minecraft.world.level.block.entity.BannerPatternLayers func_175114_c(net.minecraft.world.level.block.entity.BannerBlockEntity o) throws Throwable {return o.getPatterns();}
    }

    public static final class world_level_block_entity_BarrelBlockEntity {
        public static void func_174886_c(net.minecraft.world.level.block.entity.BarrelBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.stopOpen(a0);}
        public static void func_174889_b(net.minecraft.world.level.block.entity.BarrelBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.startOpen(a0);}
        public static int func_70302_i_(net.minecraft.world.level.block.entity.BarrelBlockEntity o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_level_block_entity_BaseContainerBlockEntity {
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.level.block.entity.BaseContainerBlockEntity o) throws Throwable {return o.getDisplayName();}
    }

    public static final class world_level_block_entity_BeaconBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.BeaconBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.level.block.entity.BeaconBlockEntity o) throws Throwable {return o.getDisplayName();}
        public static java.util.List func_174907_n(net.minecraft.world.level.block.entity.BeaconBlockEntity o) throws Throwable {return o.getBeamSections();}
        public static void func_145843_s(net.minecraft.world.level.block.entity.BeaconBlockEntity o) throws Throwable {o.setRemoved();}
    }

    public static final class world_level_block_entity_BeaconBlockEntity_S {
        public static java.util.List field_146009_a() {return net.minecraft.world.level.block.entity.BeaconBlockEntity.BEACON_EFFECTS;}
    }

    public static final class world_level_block_entity_BeaconBlockEntity_BeaconBeamSection {
        public static int func_177263_b(net.minecraft.world.level.block.entity.BeaconBlockEntity.BeaconBeamSection o) throws Throwable {return o.getColor();}
        public static int func_177264_c(net.minecraft.world.level.block.entity.BeaconBlockEntity.BeaconBeamSection o) throws Throwable {return o.getHeight();}
    }

    public static final class world_level_block_entity_BedBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.BedBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static void func_193052_a(net.minecraft.world.level.block.entity.BedBlockEntity o, net.minecraft.world.item.DyeColor a0) throws Throwable {o.setColor(a0);}
        public static net.minecraft.world.item.DyeColor func_193048_a(net.minecraft.world.level.block.entity.BedBlockEntity o) throws Throwable {return o.getColor();}
    }

    public static final class world_level_block_entity_BeehiveBlockEntity {
        public static void func_70296_d(net.minecraft.world.level.block.entity.BeehiveBlockEntity o) throws Throwable {o.setChanged();}
    }

    public static final class world_level_block_entity_BellBlockEntity {
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.BellBlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
    }

    public static final class world_level_block_entity_BlockEntity {
        public static net.minecraft.network.protocol.Packet func_189518_D_(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static void func_145828_a(net.minecraft.world.level.block.entity.BlockEntity o, net.minecraft.CrashReportCategory a0) throws Throwable {o.fillCrashReportCategory(a0);}
        public static boolean func_145830_o(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {return o.hasLevel();}
        public static net.minecraft.core.BlockPos func_174877_v(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {return o.getBlockPos();}
        public static boolean func_145837_r(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {return o.isRemoved();}
        public static void func_145829_t(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {o.clearRemoved();}
        public static boolean func_183000_F(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {return o.onlyOpCanSetNbt();}
        public static net.minecraft.world.level.Level func_145831_w(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {return o.getLevel();}
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.BlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
        public static void func_70296_d(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {o.setChanged();}
        public static void func_145843_s(net.minecraft.world.level.block.entity.BlockEntity o) throws Throwable {o.setRemoved();}
    }

    public static final class world_level_block_entity_BrewingStandBlockEntity {
        public static boolean func_180462_a(net.minecraft.world.level.block.entity.BrewingStandBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canPlaceItemThroughFace(a0, a1, a2);}
        public static int[] func_180463_a(net.minecraft.world.level.block.entity.BrewingStandBlockEntity o, net.minecraft.core.Direction a0) throws Throwable {return o.getSlotsForFace(a0);}
        public static boolean func_94041_b(net.minecraft.world.level.block.entity.BrewingStandBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.canPlaceItem(a0, a1);}
        public static boolean func_180461_b(net.minecraft.world.level.block.entity.BrewingStandBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canTakeItemThroughFace(a0, a1, a2);}
        public static int func_70302_i_(net.minecraft.world.level.block.entity.BrewingStandBlockEntity o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_level_block_entity_CampfireBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.CampfireBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static void func_174888_l(net.minecraft.world.level.block.entity.CampfireBlockEntity o) throws Throwable {o.clearContent();}
    }

    public static final class world_level_block_entity_ChestBlockEntity {
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.ChestBlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
        public static void func_174886_c(net.minecraft.world.level.block.entity.ChestBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.stopOpen(a0);}
        public static void func_174889_b(net.minecraft.world.level.block.entity.ChestBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.startOpen(a0);}
        public static int func_70302_i_(net.minecraft.world.level.block.entity.ChestBlockEntity o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_level_block_entity_CommandBlockEntity {
        public static void func_184250_a(net.minecraft.world.level.block.entity.CommandBlockEntity o, boolean a0) throws Throwable {o.setPowered(a0);}
        public static void func_184253_b(net.minecraft.world.level.block.entity.CommandBlockEntity o, boolean a0) throws Throwable {o.setAutomatic(a0);}
        public static net.minecraft.world.level.BaseCommandBlock func_145993_a(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.getCommandBlock();}
        public static boolean func_184255_d(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.isPowered();}
        public static boolean func_184254_e(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.isAutomatic();}
        public static boolean func_184256_g(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.wasConditionMet();}
        public static boolean func_184249_c(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.markConditionMet();}
        public static net.minecraft.world.level.block.entity.CommandBlockEntity.Mode func_184251_i(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.getMode();}
        public static boolean func_183000_F(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.onlyOpCanSetNbt();}
        public static boolean func_184258_j(net.minecraft.world.level.block.entity.CommandBlockEntity o) throws Throwable {return o.isConditional();}
    }

    public static final class world_level_block_entity_ComparatorBlockEntity {
        public static void func_145995_a(net.minecraft.world.level.block.entity.ComparatorBlockEntity o, int a0) throws Throwable {o.setOutputSignal(a0);}
        public static int func_145996_a(net.minecraft.world.level.block.entity.ComparatorBlockEntity o) throws Throwable {return o.getOutputSignal();}
    }

    public static final class world_level_block_entity_ConduitBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.ConduitBlockEntity o) throws Throwable {return o.getUpdatePacket();}
    }

    public static final class world_level_block_entity_DispenserBlockEntity {
        public static int func_70302_i_(net.minecraft.world.level.block.entity.DispenserBlockEntity o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_level_block_entity_EnderChestBlockEntity {
        public static boolean func_145971_a(net.minecraft.world.level.block.entity.EnderChestBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.EnderChestBlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
    }

    public static final class world_level_block_entity_Hopper {
        public static double func_96107_aA(net.minecraft.world.level.block.entity.Hopper o) throws Throwable {return o.getLevelX();}
        public static double func_96109_aB(net.minecraft.world.level.block.entity.Hopper o) throws Throwable {return o.getLevelY();}
        public static double func_96108_aC(net.minecraft.world.level.block.entity.Hopper o) throws Throwable {return o.getLevelZ();}
    }

    public static final class world_level_block_entity_HopperBlockEntity {
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.level.block.entity.HopperBlockEntity o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.level.block.entity.HopperBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static double func_96107_aA(net.minecraft.world.level.block.entity.HopperBlockEntity o) throws Throwable {return o.getLevelX();}
        public static double func_96109_aB(net.minecraft.world.level.block.entity.HopperBlockEntity o) throws Throwable {return o.getLevelY();}
        public static double func_96108_aC(net.minecraft.world.level.block.entity.HopperBlockEntity o) throws Throwable {return o.getLevelZ();}
        public static int func_70302_i_(net.minecraft.world.level.block.entity.HopperBlockEntity o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_level_block_entity_HopperBlockEntity_S {
        public static net.minecraft.world.item.ItemStack func_174918_a(net.minecraft.world.Container a0, net.minecraft.world.Container a1, net.minecraft.world.item.ItemStack a2, net.minecraft.core.Direction a3) throws Throwable {return net.minecraft.world.level.block.entity.HopperBlockEntity.addItem(a0, a1, a2, a3);}
    }

    public static final class world_level_block_entity_JigsawBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.JigsawBlockEntity o) throws Throwable {return o.getUpdatePacket();}
    }

    public static final class world_level_block_entity_JigsawBlockEntity_JointType {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.entity.JigsawBlockEntity.JointType o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_entity_LecternBlockEntity {
        public static net.minecraft.network.chat.Component func_145748_c_(net.minecraft.world.level.block.entity.LecternBlockEntity o) throws Throwable {return o.getDisplayName();}
        public static boolean func_183000_F(net.minecraft.world.level.block.entity.LecternBlockEntity o) throws Throwable {return o.onlyOpCanSetNbt();}
        public static void func_174888_l(net.minecraft.world.level.block.entity.LecternBlockEntity o) throws Throwable {o.clearContent();}
    }

    public static final class world_level_block_entity_RandomizableContainerBlockEntity {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static boolean func_191420_l(net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity o) throws Throwable {return o.isEmpty();}
    }

    public static final class world_level_block_entity_ShulkerBoxBlockEntity {
        public static float func_190585_a(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, float a0) throws Throwable {return o.getProgress(a0);}
        public static boolean func_180462_a(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canPlaceItemThroughFace(a0, a1, a2);}
        public static net.minecraft.world.phys.AABB func_190584_a(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getBoundingBox(a0);}
        public static int[] func_180463_a(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, net.minecraft.core.Direction a0) throws Throwable {return o.getSlotsForFace(a0);}
        public static boolean func_180461_b(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, int a0, net.minecraft.world.item.ItemStack a1, net.minecraft.core.Direction a2) throws Throwable {return o.canTakeItemThroughFace(a0, a1, a2);}
        public static net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity.AnimationStatus func_190591_p(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o) throws Throwable {return o.getAnimationStatus();}
        public static net.minecraft.world.item.DyeColor func_190592_s(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o) throws Throwable {return o.getColor();}
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
        public static void func_174886_c(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.stopOpen(a0);}
        public static void func_174889_b(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.startOpen(a0);}
        public static int func_70302_i_(net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_level_block_entity_SignBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.SignBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static java.util.UUID func_145911_b(net.minecraft.world.level.block.entity.SignBlockEntity o) throws Throwable {return o.getPlayerWhoMayEdit();}
        public static boolean func_183000_F(net.minecraft.world.level.block.entity.SignBlockEntity o) throws Throwable {return o.onlyOpCanSetNbt();}
    }

    public static final class world_level_block_entity_SkullBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.SkullBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static net.minecraft.world.item.component.ResolvableProfile func_152108_a(net.minecraft.world.level.block.entity.SkullBlockEntity o) throws Throwable {return o.getOwnerProfile();}
    }

    public static final class world_level_block_entity_SpawnerBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.SpawnerBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static net.minecraft.world.level.BaseSpawner func_145881_a(net.minecraft.world.level.block.entity.SpawnerBlockEntity o) throws Throwable {return o.getSpawner();}
        public static boolean func_183000_F(net.minecraft.world.level.block.entity.SpawnerBlockEntity o) throws Throwable {return o.onlyOpCanSetNbt();}
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.SpawnerBlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
    }

    public static final class world_level_block_entity_StructureBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static void func_189718_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, float a0) throws Throwable {o.setIntegrity(a0);}
        public static void func_189725_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, long a0) throws Throwable {o.setSeed(a0);}
        public static void func_189720_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, net.minecraft.world.entity.LivingEntity a0) throws Throwable {o.createdBy(a0);}
        public static boolean func_189701_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.usedBy(a0);}
        public static void func_184405_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, net.minecraft.world.level.block.state.properties.StructureMode a0) throws Throwable {o.setMode(a0);}
        public static void func_184404_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, java.lang.String a0) throws Throwable {o.setStructureName(a0);}
        public static void func_184406_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, boolean a0) throws Throwable {o.setIgnoreEntities(a0);}
        public static void func_184411_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, net.minecraft.world.level.block.Mirror a0) throws Throwable {o.setMirror(a0);}
        public static void func_184408_a(net.minecraft.world.level.block.entity.StructureBlockEntity o, net.minecraft.world.level.block.Rotation a0) throws Throwable {o.setRotation(a0);}
        public static void func_184414_b(net.minecraft.world.level.block.entity.StructureBlockEntity o, net.minecraft.core.BlockPos a0) throws Throwable {o.setStructurePos(a0);}
        public static void func_184410_b(net.minecraft.world.level.block.entity.StructureBlockEntity o, java.lang.String a0) throws Throwable {o.setMetaData(a0);}
        public static boolean func_189712_b(net.minecraft.world.level.block.entity.StructureBlockEntity o, boolean a0) throws Throwable {return o.saveStructure(a0);}
        public static void func_189723_d(net.minecraft.world.level.block.entity.StructureBlockEntity o, boolean a0) throws Throwable {o.setPowered(a0);}
        public static java.lang.String func_189715_d(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getStructureName();}
        public static void func_189703_e(net.minecraft.world.level.block.entity.StructureBlockEntity o, boolean a0) throws Throwable {o.setShowAir(a0);}
        public static void func_189710_f(net.minecraft.world.level.block.entity.StructureBlockEntity o, boolean a0) throws Throwable {o.setShowBoundingBox(a0);}
        public static net.minecraft.core.BlockPos func_189711_e(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getStructurePos();}
        public static net.minecraft.core.Vec3i func_189717_g(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getStructureSize();}
        public static net.minecraft.world.level.block.Mirror func_189716_h(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getMirror();}
        public static net.minecraft.world.level.block.Rotation func_189726_i(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getRotation();}
        public static java.lang.String func_189708_j(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getMetaData();}
        public static net.minecraft.world.level.block.state.properties.StructureMode func_189700_k(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getMode();}
        public static boolean func_189713_m(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.isIgnoreEntities();}
        public static float func_189702_n(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getIntegrity();}
        public static long func_189719_o(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getSeed();}
        public static boolean func_184417_l(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.detectSize();}
        public static boolean func_184419_m(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.saveStructure();}
        public static void func_189706_E(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {o.unloadStructure();}
        public static boolean func_189709_F(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.isStructureLoadable();}
        public static boolean func_189722_G(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.isPowered();}
        public static boolean func_189707_H(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getShowAir();}
        public static boolean func_189721_I(net.minecraft.world.level.block.entity.StructureBlockEntity o) throws Throwable {return o.getShowBoundingBox();}
    }

    public static final class world_level_block_entity_TheEndGatewayBlockEntity {
        public static net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket func_189518_D_(net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity o) throws Throwable {return o.getUpdatePacket();}
        public static boolean func_184313_a(net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity o, net.minecraft.core.Direction a0) throws Throwable {return o.shouldRenderFace(a0);}
        public static boolean func_145842_c(net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity o, int a0, int a1) throws Throwable {return o.triggerEvent(a0, a1);}
    }

    public static final class world_level_block_entity_TheEndPortalBlockEntity {
        public static boolean func_184313_a(net.minecraft.world.level.block.entity.TheEndPortalBlockEntity o, net.minecraft.core.Direction a0) throws Throwable {return o.shouldRenderFace(a0);}
    }

    public static final class world_level_block_piston_MovingPistonBlock {
        public static void func_176206_d(net.minecraft.world.level.block.piston.MovingPistonBlock o, net.minecraft.world.level.LevelAccessor a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2) throws Throwable {o.destroy(a0, a1, a2);}
    }

    public static final class world_level_block_piston_PistonBaseBlock {
        public static void func_180633_a(net.minecraft.world.level.block.piston.PistonBaseBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_block_piston_PistonBaseBlock_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176320_b() {return net.minecraft.world.level.block.piston.PistonBaseBlock.EXTENDED;}
        public static boolean func_185646_a(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.Level a1, net.minecraft.core.BlockPos a2, net.minecraft.core.Direction a3, boolean a4, net.minecraft.core.Direction a5) throws Throwable {return net.minecraft.world.level.block.piston.PistonBaseBlock.isPushable(a0, a1, a2, a3, a4, a5);}
    }

    public static final class world_level_block_piston_PistonHeadBlock {
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.piston.PistonHeadBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_piston_PistonHeadBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176325_b() {return net.minecraft.world.level.block.piston.PistonHeadBlock.TYPE;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176327_M() {return net.minecraft.world.level.block.piston.PistonHeadBlock.SHORT;}
    }

    public static final class world_level_block_piston_PistonMovingBlockEntity {
        public static float func_145860_a(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o, float a0) throws Throwable {return o.getProgress(a0);}
        public static float func_174929_b(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o, float a0) throws Throwable {return o.getXOff(a0);}
        public static float func_174928_c(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o, float a0) throws Throwable {return o.getYOff(a0);}
        public static boolean func_145868_b(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o) throws Throwable {return o.isExtending();}
        public static float func_174926_d(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o, float a0) throws Throwable {return o.getZOff(a0);}
        public static boolean func_145867_d(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o) throws Throwable {return o.isSourcePiston();}
        public static void func_145866_f(net.minecraft.world.level.block.piston.PistonMovingBlockEntity o) throws Throwable {o.finalTick();}
    }

    public static final class world_level_block_piston_PistonStructureResolver {
        public static boolean func_177253_a(net.minecraft.world.level.block.piston.PistonStructureResolver o) throws Throwable {return o.resolve();}
        public static java.util.List func_177254_c(net.minecraft.world.level.block.piston.PistonStructureResolver o) throws Throwable {return o.getToPush();}
        public static java.util.List func_177252_d(net.minecraft.world.level.block.piston.PistonStructureResolver o) throws Throwable {return o.getToDestroy();}
    }

    public static final class world_level_block_state_BlockBehaviour_BlockStateBase {
        public static float func_185903_a(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2) throws Throwable {return o.getDestroyProgress(a0, a1, a2);}
        public static int func_185888_a(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.getAnalogOutputSignal(a0, a1);}
        public static net.minecraft.world.level.block.state.BlockState func_185902_a(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.block.Mirror a0) throws Throwable {return o.mirror(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_185907_a(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.block.Rotation a0) throws Throwable {return o.rotate(a0);}
        public static net.minecraft.world.level.block.Block func_177230_c(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o) throws Throwable {return o.getBlock();}
        public static int func_185911_a(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1, net.minecraft.core.Direction a2) throws Throwable {return o.getSignal(a0, a1, a2);}
        public static int func_185893_b(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1, net.minecraft.core.Direction a2) throws Throwable {return o.getDirectSignal(a0, a1, a2);}
        public static net.minecraft.world.level.material.MapColor func_185909_g(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.getMapColor(a0, a1);}
        public static int func_185906_d(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o) throws Throwable {return o.getLightEmission();}
        public static net.minecraft.world.level.block.RenderShape func_185901_i(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o) throws Throwable {return o.getRenderShape();}
        public static float func_185887_b(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.getDestroySpeed(a0, a1);}
        public static boolean func_185897_m(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o) throws Throwable {return o.isSignalSource();}
        public static boolean func_185912_n(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o) throws Throwable {return o.hasAnalogOutputSignal();}
        public static net.minecraft.world.level.material.PushReaction func_185905_o(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o) throws Throwable {return o.getPistonPushReaction();}
        public static net.minecraft.world.phys.Vec3 func_191059_e(net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase o, net.minecraft.world.level.BlockGetter a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.getOffset(a0, a1);}
    }

    public static final class world_level_block_state_StateDefinition {
        public static com.google.common.collect.ImmutableList func_177619_a(net.minecraft.world.level.block.state.StateDefinition o) throws Throwable {return o.getPossibleStates();}
        public static net.minecraft.world.level.block.state.properties.Property func_185920_a(net.minecraft.world.level.block.state.StateDefinition o, java.lang.String a0) throws Throwable {return o.getProperty(a0);}
        public static net.minecraft.world.level.block.state.StateHolder func_177621_b(net.minecraft.world.level.block.state.StateDefinition o) throws Throwable {return o.any();}
        public static java.lang.Object func_177622_c(net.minecraft.world.level.block.state.StateDefinition o) throws Throwable {return o.getOwner();}
        public static java.util.Collection func_177623_d(net.minecraft.world.level.block.state.StateDefinition o) throws Throwable {return o.getProperties();}
    }

    public static final class world_level_block_state_StateHolder {
        public static java.lang.Comparable func_177229_b(net.minecraft.world.level.block.state.StateHolder o, net.minecraft.world.level.block.state.properties.Property a0) throws Throwable {return o.getValue(a0);}
    }

    public static final class world_level_block_state_pattern_BlockInWorld {
        public static net.minecraft.world.level.block.state.BlockState func_177509_a(net.minecraft.world.level.block.state.pattern.BlockInWorld o) throws Throwable {return o.getState();}
        public static net.minecraft.world.level.block.entity.BlockEntity func_177507_b(net.minecraft.world.level.block.state.pattern.BlockInWorld o) throws Throwable {return o.getEntity();}
        public static net.minecraft.core.BlockPos func_177508_d(net.minecraft.world.level.block.state.pattern.BlockInWorld o) throws Throwable {return o.getPos();}
    }

    public static final class world_level_block_state_pattern_BlockInWorld_S {
        public static java.util.function.Predicate func_177510_a(java.util.function.Predicate a0) throws Throwable {return net.minecraft.world.level.block.state.pattern.BlockInWorld.hasState(a0);}
    }

    public static final class world_level_block_state_pattern_BlockPattern {
        public static int func_185922_a(net.minecraft.world.level.block.state.pattern.BlockPattern o) throws Throwable {return o.getDepth();}
        public static net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch func_177681_a(net.minecraft.world.level.block.state.pattern.BlockPattern o, net.minecraft.world.level.LevelReader a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.find(a0, a1);}
        public static int func_177685_b(net.minecraft.world.level.block.state.pattern.BlockPattern o) throws Throwable {return o.getHeight();}
        public static int func_177684_c(net.minecraft.world.level.block.state.pattern.BlockPattern o) throws Throwable {return o.getWidth();}
    }

    public static final class world_level_block_state_pattern_BlockPattern_S {
        public static com.google.common.cache.LoadingCache func_181627_a(net.minecraft.world.level.LevelReader a0, boolean a1) throws Throwable {return net.minecraft.world.level.block.state.pattern.BlockPattern.createLevelCache(a0, a1);}
    }

    public static final class world_level_block_state_pattern_BlockPattern_BlockPatternMatch {
        public static net.minecraft.core.BlockPos func_181117_a(net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch o) throws Throwable {return o.getFrontTopLeft();}
        public static net.minecraft.world.level.block.state.pattern.BlockInWorld func_177670_a(net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch o, int a0, int a1, int a2) throws Throwable {return o.getBlock(a0, a1, a2);}
        public static net.minecraft.core.Direction func_177669_b(net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch o) throws Throwable {return o.getForwards();}
        public static net.minecraft.core.Direction func_177668_c(net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch o) throws Throwable {return o.getUp();}
        public static int func_181118_d(net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch o) throws Throwable {return o.getWidth();}
        public static int func_181119_e(net.minecraft.world.level.block.state.pattern.BlockPattern.BlockPatternMatch o) throws Throwable {return o.getHeight();}
    }

    public static final class world_level_block_state_pattern_BlockPatternBuilder {
        public static net.minecraft.world.level.block.state.pattern.BlockPatternBuilder func_177662_a(net.minecraft.world.level.block.state.pattern.BlockPatternBuilder o, char a0, java.util.function.Predicate a1) throws Throwable {return o.where(a0, a1);}
        public static net.minecraft.world.level.block.state.pattern.BlockPatternBuilder func_177659_a(net.minecraft.world.level.block.state.pattern.BlockPatternBuilder o, java.lang.String[] a0) throws Throwable {return o.aisle(a0);}
        public static net.minecraft.world.level.block.state.pattern.BlockPattern func_177661_b(net.minecraft.world.level.block.state.pattern.BlockPatternBuilder o) throws Throwable {return o.build();}
    }

    public static final class world_level_block_state_pattern_BlockPatternBuilder_S {
        public static net.minecraft.world.level.block.state.pattern.BlockPatternBuilder func_177660_a() throws Throwable {return net.minecraft.world.level.block.state.pattern.BlockPatternBuilder.start();}
    }

    public static final class world_level_block_state_predicate_BlockPredicate_S {
        public static net.minecraft.world.level.block.state.predicate.BlockPredicate func_177642_a(net.minecraft.world.level.block.Block a0) throws Throwable {return net.minecraft.world.level.block.state.predicate.BlockPredicate.forBlock(a0);}
    }

    public static final class world_level_block_state_predicate_BlockStatePredicate_S {
        public static java.util.function.Predicate field_185928_a() {return net.minecraft.world.level.block.state.predicate.BlockStatePredicate.ANY;}
        public static net.minecraft.world.level.block.state.predicate.BlockStatePredicate func_177638_a(net.minecraft.world.level.block.Block a0) throws Throwable {return net.minecraft.world.level.block.state.predicate.BlockStatePredicate.forBlock(a0);}
    }

    public static final class world_level_block_state_properties_AttachFace {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.AttachFace o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_BambooLeaves {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.BambooLeaves o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_BedPart {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.BedPart o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_BellAttachType {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.BellAttachType o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_BooleanProperty {
        public static java.util.Collection func_177700_c(net.minecraft.world.level.block.state.properties.BooleanProperty o) throws Throwable {return o.getPossibleValues();}
        public static java.lang.String func_177702_a(net.minecraft.world.level.block.state.properties.BooleanProperty o, java.lang.Boolean a0) throws Throwable {return o.getName(a0);}
        public static java.util.Optional func_185929_b(net.minecraft.world.level.block.state.properties.BooleanProperty o, java.lang.String a0) throws Throwable {return o.getValue(a0);}
    }

    public static final class world_level_block_state_properties_BooleanProperty_S {
        public static net.minecraft.world.level.block.state.properties.BooleanProperty func_177716_a(java.lang.String a0) throws Throwable {return net.minecraft.world.level.block.state.properties.BooleanProperty.create(a0);}
    }

    public static final class world_level_block_state_properties_ChestType {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.ChestType o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_ComparatorMode {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.ComparatorMode o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_DirectionProperty_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty func_177713_a(java.lang.String a0, java.util.Collection a1) throws Throwable {return net.minecraft.world.level.block.state.properties.DirectionProperty.create(a0, a1);}
        public static net.minecraft.world.level.block.state.properties.DirectionProperty func_177712_a(java.lang.String a0, java.util.function.Predicate a1) throws Throwable {return net.minecraft.world.level.block.state.properties.DirectionProperty.create(a0, a1);}
    }

    public static final class world_level_block_state_properties_DoorHingeSide {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.DoorHingeSide o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_DoubleBlockHalf {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.DoubleBlockHalf o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_EnumProperty {
        public static java.util.Collection func_177700_c(net.minecraft.world.level.block.state.properties.EnumProperty o) throws Throwable {return o.getPossibleValues();}
        public static java.lang.String func_177702_a(net.minecraft.world.level.block.state.properties.EnumProperty o, java.lang.Comparable a0) throws Throwable {return o.getName(a0);}
        public static java.util.Optional func_185929_b(net.minecraft.world.level.block.state.properties.EnumProperty o, java.lang.String a0) throws Throwable {return o.getValue(a0);}
    }

    public static final class world_level_block_state_properties_EnumProperty_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty func_177709_a(java.lang.String a0, java.lang.Class a1) throws Throwable {return net.minecraft.world.level.block.state.properties.EnumProperty.create(a0, a1);}
        public static net.minecraft.world.level.block.state.properties.EnumProperty func_177707_a(java.lang.String a0, java.lang.Class a1, java.util.Collection a2) throws Throwable {return net.minecraft.world.level.block.state.properties.EnumProperty.create(a0, a1, a2);}
        public static net.minecraft.world.level.block.state.properties.EnumProperty func_177708_a(java.lang.String a0, java.lang.Class a1, java.util.function.Predicate a2) throws Throwable {return net.minecraft.world.level.block.state.properties.EnumProperty.create(a0, a1, a2);}
    }

    public static final class world_level_block_state_properties_Half {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.Half o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_IntegerProperty {
        public static java.util.Collection func_177700_c(net.minecraft.world.level.block.state.properties.IntegerProperty o) throws Throwable {return o.getPossibleValues();}
        public static java.util.Optional func_185929_b(net.minecraft.world.level.block.state.properties.IntegerProperty o, java.lang.String a0) throws Throwable {return o.getValue(a0);}
    }

    public static final class world_level_block_state_properties_IntegerProperty_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty func_177719_a(java.lang.String a0, int a1, int a2) throws Throwable {return net.minecraft.world.level.block.state.properties.IntegerProperty.create(a0, a1, a2);}
    }

    public static final class world_level_block_state_properties_NoteBlockInstrument {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.NoteBlockInstrument o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_PistonType {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.PistonType o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_Property {
        public static java.util.Collection func_177700_c(net.minecraft.world.level.block.state.properties.Property o) throws Throwable {return o.getPossibleValues();}
        public static java.lang.String func_177702_a(net.minecraft.world.level.block.state.properties.Property o, java.lang.Comparable a0) throws Throwable {return o.getName(a0);}
        public static java.util.Optional func_185929_b(net.minecraft.world.level.block.state.properties.Property o, java.lang.String a0) throws Throwable {return o.getValue(a0);}
        public static java.lang.String func_177701_a(net.minecraft.world.level.block.state.properties.Property o) throws Throwable {return o.getName();}
        public static java.lang.Class func_177699_b(net.minecraft.world.level.block.state.properties.Property o) throws Throwable {return o.getValueClass();}
    }

    public static final class world_level_block_state_properties_RailShape {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.RailShape o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_RedstoneSide {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.RedstoneSide o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_SlabType {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.SlabType o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_StairsShape {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.StairsShape o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_StructureMode {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.StructureMode o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_block_state_properties_WallSide {
        public static java.lang.String func_176610_l(net.minecraft.world.level.block.state.properties.WallSide o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_border_BorderChangeListener {
        public static void func_177694_a(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1) throws Throwable {o.onBorderSizeSet(a0, a1);}
        public static void func_177693_a(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1, double a2) throws Throwable {o.onBorderCenterSet(a0, a1, a2);}
        public static void func_177692_a(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1, double a2, long a3) throws Throwable {o.onBorderSizeLerping(a0, a1, a2, a3);}
        public static void func_177691_a(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, int a1) throws Throwable {o.onBorderSetWarningTime(a0, a1);}
        public static void func_177696_b(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1) throws Throwable {o.onBorderSetDamagePerBlock(a0, a1);}
        public static void func_177690_b(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, int a1) throws Throwable {o.onBorderSetWarningBlocks(a0, a1);}
        public static void func_177695_c(net.minecraft.world.level.border.BorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1) throws Throwable {o.onBorderSetDamageSafeZOne(a0, a1);}
    }

    public static final class world_level_border_BorderChangeListener_DelegateBorderChangeListener {
        public static void func_177694_a(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1) throws Throwable {o.onBorderSizeSet(a0, a1);}
        public static void func_177693_a(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1, double a2) throws Throwable {o.onBorderCenterSet(a0, a1, a2);}
        public static void func_177692_a(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1, double a2, long a3) throws Throwable {o.onBorderSizeLerping(a0, a1, a2, a3);}
        public static void func_177691_a(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, int a1) throws Throwable {o.onBorderSetWarningTime(a0, a1);}
        public static void func_177696_b(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1) throws Throwable {o.onBorderSetDamagePerBlock(a0, a1);}
        public static void func_177690_b(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, int a1) throws Throwable {o.onBorderSetWarningBlocks(a0, a1);}
        public static void func_177695_c(net.minecraft.world.level.border.BorderChangeListener.DelegateBorderChangeListener o, net.minecraft.world.level.border.WorldBorder a0, double a1) throws Throwable {o.onBorderSetDamageSafeZOne(a0, a1);}
    }

    public static final class world_level_border_BorderStatus {
        public static int func_177766_a(net.minecraft.world.level.border.BorderStatus o) throws Throwable {return o.getColor();}
    }

    public static final class world_level_border_WorldBorder {
        public static void func_177750_a(net.minecraft.world.level.border.WorldBorder o, double a0) throws Throwable {o.setSize(a0);}
        public static void func_177738_a(net.minecraft.world.level.border.WorldBorder o, double a0, double a1, long a2) throws Throwable {o.lerpSizeBetween(a0, a1, a2);}
        public static void func_177725_a(net.minecraft.world.level.border.WorldBorder o, int a0) throws Throwable {o.setAbsoluteMaxSize(a0);}
        public static double func_177745_a(net.minecraft.world.level.border.WorldBorder o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.getDistanceToBorder(a0);}
        public static boolean func_177730_a(net.minecraft.world.level.border.WorldBorder o, net.minecraft.world.level.ChunkPos a0) throws Throwable {return o.isWithinBounds(a0);}
        public static void func_177737_a(net.minecraft.world.level.border.WorldBorder o, net.minecraft.world.level.border.BorderChangeListener a0) throws Throwable {o.addListener(a0);}
        public static boolean func_177743_a(net.minecraft.world.level.border.WorldBorder o, net.minecraft.world.phys.AABB a0) throws Throwable {return o.isWithinBounds(a0);}
        public static boolean func_177746_a(net.minecraft.world.level.border.WorldBorder o, net.minecraft.core.BlockPos a0) throws Throwable {return o.isWithinBounds(a0);}
        public static void func_177724_b(net.minecraft.world.level.border.WorldBorder o, double a0) throws Throwable {o.setDamageSafeZone(a0);}
        public static double func_177729_b(net.minecraft.world.level.border.WorldBorder o, double a0, double a1) throws Throwable {return o.getDistanceToBorder(a0, a1);}
        public static void func_177723_b(net.minecraft.world.level.border.WorldBorder o, int a0) throws Throwable {o.setWarningTime(a0);}
        public static void func_177744_c(net.minecraft.world.level.border.WorldBorder o, double a0) throws Throwable {o.setDamagePerBlock(a0);}
        public static void func_177739_c(net.minecraft.world.level.border.WorldBorder o, double a0, double a1) throws Throwable {o.setCenter(a0, a1);}
        public static void func_177747_c(net.minecraft.world.level.border.WorldBorder o, int a0) throws Throwable {o.setWarningBlocks(a0);}
        public static net.minecraft.world.level.border.BorderStatus func_177734_a(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getStatus();}
        public static double func_177726_b(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getMinX();}
        public static double func_177736_c(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getMinZ();}
        public static double func_177728_d(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getMaxX();}
        public static double func_177733_e(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getMaxZ();}
        public static double func_177741_h(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getSize();}
        public static long func_177732_i(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getLerpRemainingTime();}
        public static double func_177751_j(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getLerpTarget();}
        public static int func_177722_l(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getAbsoluteMaxSize();}
        public static double func_177742_m(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getDamageSafeZone();}
        public static double func_177727_n(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getDamagePerBlock();}
        public static double func_177749_o(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getLerpSpeed();}
        public static int func_177740_p(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getWarningTime();}
        public static int func_177748_q(net.minecraft.world.level.border.WorldBorder o) throws Throwable {return o.getWarningBlocks();}
    }

    public static final class world_level_chunk_ChunkAccess {
        public static boolean func_76606_c(net.minecraft.world.level.chunk.ChunkAccess o, int a0, int a1) throws Throwable {return o.isYSpaceEmpty(a0, a1);}
        public static void func_76612_a(net.minecraft.world.level.chunk.ChunkAccess o, net.minecraft.world.entity.Entity a0) throws Throwable {o.addEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_177436_a(net.minecraft.world.level.chunk.ChunkAccess o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, boolean a2) throws Throwable {return o.setBlockState(a0, a1, a2);}
        public static void func_177427_f(net.minecraft.world.level.chunk.ChunkAccess o, boolean a0) throws Throwable {o.setUnsaved(a0);}
        public static int func_76625_h(net.minecraft.world.level.chunk.ChunkAccess o) throws Throwable {return o.getHighestSectionPosition();}
        public static void func_177415_c(net.minecraft.world.level.chunk.ChunkAccess o, long a0) throws Throwable {o.setInhabitedTime(a0);}
        public static net.minecraft.world.level.chunk.LevelChunkSection[] func_76587_i(net.minecraft.world.level.chunk.ChunkAccess o) throws Throwable {return o.getSections();}
        public static void func_177425_e(net.minecraft.world.level.chunk.ChunkAccess o, net.minecraft.core.BlockPos a0) throws Throwable {o.removeBlockEntity(a0);}
        public static net.minecraft.world.level.ChunkPos func_76632_l(net.minecraft.world.level.chunk.ChunkAccess o) throws Throwable {return o.getPos();}
        public static long func_177416_w(net.minecraft.world.level.chunk.ChunkAccess o) throws Throwable {return o.getInhabitedTime();}
    }

    public static final class world_level_chunk_ChunkSource {
        public static boolean func_73149_a(net.minecraft.world.level.chunk.ChunkSource o, int a0, int a1) throws Throwable {return o.hasChunk(a0, a1);}
        public static java.lang.String func_73148_d(net.minecraft.world.level.chunk.ChunkSource o) throws Throwable {return o.gatherStats();}
    }

    public static final class world_level_chunk_DataLayer {
        public static byte[] func_177481_a(net.minecraft.world.level.chunk.DataLayer o) throws Throwable {return o.getData();}
        public static int func_76582_a(net.minecraft.world.level.chunk.DataLayer o, int a0, int a1, int a2) throws Throwable {return o.get(a0, a1, a2);}
        public static void func_76581_a(net.minecraft.world.level.chunk.DataLayer o, int a0, int a1, int a2, int a3) throws Throwable {o.set(a0, a1, a2, a3);}
    }

    public static final class world_level_chunk_EmptyLevelChunk {
        public static boolean func_76606_c(net.minecraft.world.level.chunk.EmptyLevelChunk o, int a0, int a1) throws Throwable {return o.isYSpaceEmpty(a0, a1);}
        public static net.minecraft.world.level.block.state.BlockState func_177436_a(net.minecraft.world.level.chunk.EmptyLevelChunk o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, boolean a2) throws Throwable {return o.setBlockState(a0, a1, a2);}
        public static net.minecraft.world.level.block.entity.BlockEntity func_177424_a(net.minecraft.world.level.chunk.EmptyLevelChunk o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.chunk.LevelChunk.EntityCreationType a1) throws Throwable {return o.getBlockEntity(a0, a1);}
        public static void func_177425_e(net.minecraft.world.level.chunk.EmptyLevelChunk o, net.minecraft.core.BlockPos a0) throws Throwable {o.removeBlockEntity(a0);}
        public static boolean func_76621_g(net.minecraft.world.level.chunk.EmptyLevelChunk o) throws Throwable {return o.isEmpty();}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.chunk.EmptyLevelChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_chunk_GlobalPalette {
        public static int func_186040_a(net.minecraft.world.level.chunk.GlobalPalette o) throws Throwable {return o.getSerializedSize();}
        public static java.lang.Object func_186039_a(net.minecraft.world.level.chunk.GlobalPalette o, int a0) throws Throwable {return o.valueFor(a0);}
        public static int func_186041_a(net.minecraft.world.level.chunk.GlobalPalette o, java.lang.Object a0) throws Throwable {return o.idFor(a0);}
        public static void func_186038_a(net.minecraft.world.level.chunk.GlobalPalette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.read(a0);}
        public static void func_186037_b(net.minecraft.world.level.chunk.GlobalPalette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.write(a0);}
    }

    public static final class world_level_chunk_HashMapPalette {
        public static int func_186040_a(net.minecraft.world.level.chunk.HashMapPalette o) throws Throwable {return o.getSerializedSize();}
        public static java.lang.Object func_186039_a(net.minecraft.world.level.chunk.HashMapPalette o, int a0) throws Throwable {return o.valueFor(a0);}
        public static int func_186041_a(net.minecraft.world.level.chunk.HashMapPalette o, java.lang.Object a0) throws Throwable {return o.idFor(a0);}
        public static void func_186038_a(net.minecraft.world.level.chunk.HashMapPalette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.read(a0);}
        public static void func_186037_b(net.minecraft.world.level.chunk.HashMapPalette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.write(a0);}
    }

    public static final class world_level_chunk_ImposterProtoChunk {
        public static void func_76612_a(net.minecraft.world.level.chunk.ImposterProtoChunk o, net.minecraft.world.entity.Entity a0) throws Throwable {o.addEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_177436_a(net.minecraft.world.level.chunk.ImposterProtoChunk o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, boolean a2) throws Throwable {return o.setBlockState(a0, a1, a2);}
        public static void func_177427_f(net.minecraft.world.level.chunk.ImposterProtoChunk o, boolean a0) throws Throwable {o.setUnsaved(a0);}
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.chunk.ImposterProtoChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static net.minecraft.world.level.chunk.LevelChunkSection[] func_76587_i(net.minecraft.world.level.chunk.ImposterProtoChunk o) throws Throwable {return o.getSections();}
        public static void func_177425_e(net.minecraft.world.level.chunk.ImposterProtoChunk o, net.minecraft.core.BlockPos a0) throws Throwable {o.removeBlockEntity(a0);}
        public static net.minecraft.world.level.ChunkPos func_76632_l(net.minecraft.world.level.chunk.ImposterProtoChunk o) throws Throwable {return o.getPos();}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.chunk.ImposterProtoChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_chunk_LevelChunk {
        public static void func_76612_a(net.minecraft.world.level.chunk.LevelChunk o, net.minecraft.world.entity.Entity a0) throws Throwable {o.addEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_177436_a(net.minecraft.world.level.chunk.LevelChunk o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, boolean a2) throws Throwable {return o.setBlockState(a0, a1, a2);}
        public static net.minecraft.world.level.block.entity.BlockEntity func_177424_a(net.minecraft.world.level.chunk.LevelChunk o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.chunk.LevelChunk.EntityCreationType a1) throws Throwable {return o.getBlockEntity(a0, a1);}
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.chunk.LevelChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static void func_177417_c(net.minecraft.world.level.chunk.LevelChunk o, boolean a0) throws Throwable {o.setLoaded(a0);}
        public static void func_177425_e(net.minecraft.world.level.chunk.LevelChunk o, net.minecraft.core.BlockPos a0) throws Throwable {o.removeBlockEntity(a0);}
        public static boolean func_76621_g(net.minecraft.world.level.chunk.LevelChunk o) throws Throwable {return o.isEmpty();}
        public static net.minecraft.world.level.Level func_177412_p(net.minecraft.world.level.chunk.LevelChunk o) throws Throwable {return o.getLevel();}
        public static java.util.Map func_177434_r(net.minecraft.world.level.chunk.LevelChunk o) throws Throwable {return o.getBlockEntities();}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.chunk.LevelChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_chunk_LevelChunkSection {
        public static net.minecraft.world.level.block.state.BlockState func_177485_a(net.minecraft.world.level.chunk.LevelChunkSection o, int a0, int a1, int a2) throws Throwable {return o.getBlockState(a0, a1, a2);}
        public static net.minecraft.world.level.block.state.BlockState func_177484_a(net.minecraft.world.level.chunk.LevelChunkSection o, int a0, int a1, int a2, net.minecraft.world.level.block.state.BlockState a3, boolean a4) throws Throwable {return o.setBlockState(a0, a1, a2, a3, a4);}
        public static boolean func_76675_b(net.minecraft.world.level.chunk.LevelChunkSection o) throws Throwable {return o.isRandomlyTickingBlocks();}
        public static void func_76672_e(net.minecraft.world.level.chunk.LevelChunkSection o) throws Throwable {o.recalcBlockCounts();}
        public static net.minecraft.world.level.chunk.PalettedContainer func_186049_g(net.minecraft.world.level.chunk.LevelChunkSection o) throws Throwable {return o.getStates();}
    }

    public static final class world_level_chunk_LinearPalette {
        public static int func_186040_a(net.minecraft.world.level.chunk.LinearPalette o) throws Throwable {return o.getSerializedSize();}
        public static java.lang.Object func_186039_a(net.minecraft.world.level.chunk.LinearPalette o, int a0) throws Throwable {return o.valueFor(a0);}
        public static int func_186041_a(net.minecraft.world.level.chunk.LinearPalette o, java.lang.Object a0) throws Throwable {return o.idFor(a0);}
        public static void func_186038_a(net.minecraft.world.level.chunk.LinearPalette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.read(a0);}
        public static void func_186037_b(net.minecraft.world.level.chunk.LinearPalette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.write(a0);}
    }

    public static final class world_level_chunk_Palette {
        public static int func_186040_a(net.minecraft.world.level.chunk.Palette o) throws Throwable {return o.getSerializedSize();}
        public static java.lang.Object func_186039_a(net.minecraft.world.level.chunk.Palette o, int a0) throws Throwable {return o.valueFor(a0);}
        public static int func_186041_a(net.minecraft.world.level.chunk.Palette o, java.lang.Object a0) throws Throwable {return o.idFor(a0);}
        public static void func_186038_a(net.minecraft.world.level.chunk.Palette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.read(a0);}
        public static void func_186037_b(net.minecraft.world.level.chunk.Palette o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.write(a0);}
    }

    public static final class world_level_chunk_PalettedContainer {
        public static java.lang.Object func_186016_a(net.minecraft.world.level.chunk.PalettedContainer o, int a0, int a1, int a2) throws Throwable {return o.get(a0, a1, a2);}
        public static void func_186010_a(net.minecraft.world.level.chunk.PalettedContainer o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.read(a0);}
        public static void func_186009_b(net.minecraft.world.level.chunk.PalettedContainer o, net.minecraft.network.FriendlyByteBuf a0) throws Throwable {o.write(a0);}
        public static int func_186018_a(net.minecraft.world.level.chunk.PalettedContainer o) throws Throwable {return o.getSerializedSize();}
    }

    public static final class world_level_chunk_ProtoChunk {
        public static void func_76612_a(net.minecraft.world.level.chunk.ProtoChunk o, net.minecraft.world.entity.Entity a0) throws Throwable {o.addEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_177436_a(net.minecraft.world.level.chunk.ProtoChunk o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, boolean a2) throws Throwable {return o.setBlockState(a0, a1, a2);}
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.chunk.ProtoChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static void func_177425_e(net.minecraft.world.level.chunk.ProtoChunk o, net.minecraft.core.BlockPos a0) throws Throwable {o.removeBlockEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.chunk.ProtoChunk o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_dimension_end_DragonRespawnAnimation {
        public static void func_186079_a(net.minecraft.world.level.dimension.end.DragonRespawnAnimation o, net.minecraft.server.level.ServerLevel a0, net.minecraft.world.level.dimension.end.EndDragonFight a1, java.util.List a2, int a3, net.minecraft.core.BlockPos a4) throws Throwable {o.tick(a0, a1, a2, a3, a4);}
    }

    public static final class world_level_dimension_end_EndDragonFight {
        public static net.minecraft.world.level.dimension.end.EndDragonFight.Data func_186088_a(net.minecraft.world.level.dimension.end.EndDragonFight o) throws Throwable {return o.saveData();}
        public static void func_186090_a(net.minecraft.world.level.dimension.end.EndDragonFight o, net.minecraft.world.entity.boss.enderdragon.EndCrystal a0, net.minecraft.world.damagesource.DamageSource a1) throws Throwable {o.onCrystalDestroyed(a0, a1);}
        public static void func_186096_a(net.minecraft.world.level.dimension.end.EndDragonFight o, net.minecraft.world.entity.boss.enderdragon.EnderDragon a0) throws Throwable {o.setDragonKilled(a0);}
        public static void func_186105_b(net.minecraft.world.level.dimension.end.EndDragonFight o) throws Throwable {o.tick();}
        public static void func_186099_b(net.minecraft.world.level.dimension.end.EndDragonFight o, net.minecraft.world.entity.boss.enderdragon.EnderDragon a0) throws Throwable {o.updateDragon(a0);}
        public static int func_186092_c(net.minecraft.world.level.dimension.end.EndDragonFight o) throws Throwable {return o.getCrystalsAlive();}
        public static boolean func_186102_d(net.minecraft.world.level.dimension.end.EndDragonFight o) throws Throwable {return o.hasPreviouslyKilledDragon();}
        public static void func_186106_e(net.minecraft.world.level.dimension.end.EndDragonFight o) throws Throwable {o.tryRespawn();}
        public static void func_186087_f(net.minecraft.world.level.dimension.end.EndDragonFight o) throws Throwable {o.resetSpikeCrystals();}
    }

    public static final class world_level_material_LavaFluid {
        public static int func_185698_b(net.minecraft.world.level.material.LavaFluid o, net.minecraft.world.level.LevelReader a0) throws Throwable {return o.getSlopeFindDistance(a0);}
    }

    public static final class world_level_material_WaterFluid {
        public static int func_185698_b(net.minecraft.world.level.material.WaterFluid o, net.minecraft.world.level.LevelReader a0) throws Throwable {return o.getSlopeFindDistance(a0);}
    }

    public static final class world_level_pathfinder_BinaryHeap {
        public static void func_75848_a(net.minecraft.world.level.pathfinder.BinaryHeap o) throws Throwable {o.clear();}
        public static net.minecraft.world.level.pathfinder.Node func_75849_a(net.minecraft.world.level.pathfinder.BinaryHeap o, net.minecraft.world.level.pathfinder.Node a0) throws Throwable {return o.insert(a0);}
        public static void func_75850_a(net.minecraft.world.level.pathfinder.BinaryHeap o, net.minecraft.world.level.pathfinder.Node a0, float a1) throws Throwable {o.changeCost(a0, a1);}
        public static net.minecraft.world.level.pathfinder.Node func_75844_c(net.minecraft.world.level.pathfinder.BinaryHeap o) throws Throwable {return o.pop();}
        public static boolean func_75845_e(net.minecraft.world.level.pathfinder.BinaryHeap o) throws Throwable {return o.isEmpty();}
    }

    public static final class world_level_pathfinder_FlyNodeEvaluator {
        public static void func_176163_a(net.minecraft.world.level.pathfinder.FlyNodeEvaluator o) throws Throwable {o.done();}
        public static net.minecraft.world.level.pathfinder.Node func_186318_b(net.minecraft.world.level.pathfinder.FlyNodeEvaluator o) throws Throwable {return o.getStart();}
    }

    public static final class world_level_pathfinder_Node {
        public static int field_75839_a(net.minecraft.world.level.pathfinder.Node o) {return o.x;}
        public static int field_75837_b(net.minecraft.world.level.pathfinder.Node o) {return o.y;}
        public static int field_75838_c(net.minecraft.world.level.pathfinder.Node o) {return o.z;}
        public static int field_75835_d(net.minecraft.world.level.pathfinder.Node o) {return o.heapIdx;}
        public static void field_75835_d(net.minecraft.world.level.pathfinder.Node o, int v) {o.heapIdx = v;}
        public static float field_75836_e(net.minecraft.world.level.pathfinder.Node o) {return o.g;}
        public static void field_75836_e(net.minecraft.world.level.pathfinder.Node o, float v) {o.g = v;}
        public static float field_75833_f(net.minecraft.world.level.pathfinder.Node o) {return o.h;}
        public static void field_75833_f(net.minecraft.world.level.pathfinder.Node o, float v) {o.h = v;}
        public static float field_75834_g(net.minecraft.world.level.pathfinder.Node o) {return o.f;}
        public static void field_75834_g(net.minecraft.world.level.pathfinder.Node o, float v) {o.f = v;}
        public static net.minecraft.world.level.pathfinder.Node field_75841_h(net.minecraft.world.level.pathfinder.Node o) {return o.cameFrom;}
        public static void field_75841_h(net.minecraft.world.level.pathfinder.Node o, net.minecraft.world.level.pathfinder.Node v) {o.cameFrom = v;}
        public static boolean field_75842_i(net.minecraft.world.level.pathfinder.Node o) {return o.closed;}
        public static void field_75842_i(net.minecraft.world.level.pathfinder.Node o, boolean v) {o.closed = v;}
        public static float field_186286_l(net.minecraft.world.level.pathfinder.Node o) {return o.costMalus;}
        public static void field_186286_l(net.minecraft.world.level.pathfinder.Node o, float v) {o.costMalus = v;}
        public static net.minecraft.world.level.pathfinder.PathType field_186287_m(net.minecraft.world.level.pathfinder.Node o) {return o.type;}
        public static void field_186287_m(net.minecraft.world.level.pathfinder.Node o, net.minecraft.world.level.pathfinder.PathType v) {o.type = v;}
        public static net.minecraft.world.level.pathfinder.Node func_186283_a(net.minecraft.world.level.pathfinder.Node o, int a0, int a1, int a2) throws Throwable {return o.cloneAndMove(a0, a1, a2);}
        public static float func_75829_a(net.minecraft.world.level.pathfinder.Node o, net.minecraft.world.level.pathfinder.Node a0) throws Throwable {return o.distanceTo(a0);}
        public static float func_75832_b(net.minecraft.world.level.pathfinder.Node o, net.minecraft.world.level.pathfinder.Node a0) throws Throwable {return o.distanceToSqr(a0);}
        public static boolean func_75831_a(net.minecraft.world.level.pathfinder.Node o) throws Throwable {return o.inOpenSet();}
    }

    public static final class world_level_pathfinder_Node_S {
        public static int func_75830_a(int a0, int a1, int a2) throws Throwable {return net.minecraft.world.level.pathfinder.Node.createHash(a0, a1, a2);}
        public static net.minecraft.world.level.pathfinder.Node func_186282_b(net.minecraft.network.FriendlyByteBuf a0) throws Throwable {return net.minecraft.world.level.pathfinder.Node.createFromStream(a0);}
    }

    public static final class world_level_pathfinder_NodeEvaluator {
        public static void func_176163_a(net.minecraft.world.level.pathfinder.NodeEvaluator o) throws Throwable {o.done();}
        public static void func_186317_a(net.minecraft.world.level.pathfinder.NodeEvaluator o, boolean a0) throws Throwable {o.setCanPassDoors(a0);}
        public static net.minecraft.world.level.pathfinder.Node func_186318_b(net.minecraft.world.level.pathfinder.NodeEvaluator o) throws Throwable {return o.getStart();}
        public static void func_186321_b(net.minecraft.world.level.pathfinder.NodeEvaluator o, boolean a0) throws Throwable {o.setCanOpenDoors(a0);}
        public static boolean func_186323_c(net.minecraft.world.level.pathfinder.NodeEvaluator o) throws Throwable {return o.canPassDoors();}
        public static void func_186316_c(net.minecraft.world.level.pathfinder.NodeEvaluator o, boolean a0) throws Throwable {o.setCanFloat(a0);}
        public static boolean func_186324_d(net.minecraft.world.level.pathfinder.NodeEvaluator o) throws Throwable {return o.canOpenDoors();}
        public static boolean func_186322_e(net.minecraft.world.level.pathfinder.NodeEvaluator o) throws Throwable {return o.canFloat();}
    }

    public static final class world_level_pathfinder_Path {
        public static void func_75875_a(net.minecraft.world.level.pathfinder.Path o) throws Throwable {o.advance();}
        public static net.minecraft.world.level.pathfinder.Node func_75877_a(net.minecraft.world.level.pathfinder.Path o, int a0) throws Throwable {return o.getNode(a0);}
        public static void func_186309_a(net.minecraft.world.level.pathfinder.Path o, int a0, net.minecraft.world.level.pathfinder.Node a1) throws Throwable {o.replaceNode(a0, a1);}
        public static net.minecraft.world.phys.Vec3 func_75878_a(net.minecraft.world.level.pathfinder.Path o, net.minecraft.world.entity.Entity a0) throws Throwable {return o.getNextEntityPos(a0);}
        public static net.minecraft.world.phys.Vec3 func_75881_a(net.minecraft.world.level.pathfinder.Path o, net.minecraft.world.entity.Entity a0, int a1) throws Throwable {return o.getEntityPosAtNode(a0, a1);}
        public static boolean func_75876_a(net.minecraft.world.level.pathfinder.Path o, net.minecraft.world.level.pathfinder.Path a0) throws Throwable {return o.sameAs(a0);}
        public static boolean func_75879_b(net.minecraft.world.level.pathfinder.Path o) throws Throwable {return o.isDone();}
        public static void func_75872_c(net.minecraft.world.level.pathfinder.Path o, int a0) throws Throwable {o.setNextNodeIndex(a0);}
        public static net.minecraft.world.level.pathfinder.Node func_75870_c(net.minecraft.world.level.pathfinder.Path o) throws Throwable {return o.getEndNode();}
        public static int func_75874_d(net.minecraft.world.level.pathfinder.Path o) throws Throwable {return o.getNodeCount();}
        public static int func_75873_e(net.minecraft.world.level.pathfinder.Path o) throws Throwable {return o.getNextNodeIndex();}
    }

    public static final class world_level_pathfinder_Path_S {
        public static net.minecraft.world.level.pathfinder.Path func_186311_b(net.minecraft.network.FriendlyByteBuf a0) throws Throwable {return net.minecraft.world.level.pathfinder.Path.createFromStream(a0);}
    }

    public static final class world_level_pathfinder_SwimNodeEvaluator {
        public static net.minecraft.world.level.pathfinder.Node func_186318_b(net.minecraft.world.level.pathfinder.SwimNodeEvaluator o) throws Throwable {return o.getStart();}
    }

    public static final class world_level_pathfinder_WalkNodeEvaluator {
        public static void func_176163_a(net.minecraft.world.level.pathfinder.WalkNodeEvaluator o) throws Throwable {o.done();}
        public static net.minecraft.world.level.pathfinder.Node func_186318_b(net.minecraft.world.level.pathfinder.WalkNodeEvaluator o) throws Throwable {return o.getStart();}
    }

    public static final class world_level_portal_PortalShape {
        public static boolean func_150860_b(net.minecraft.world.level.portal.PortalShape o) throws Throwable {return o.isValid();}
        public static void func_150859_c(net.minecraft.world.level.portal.PortalShape o) throws Throwable {o.createPortalBlocks();}
    }

    public static final class world_level_saveddata_SavedData {
        public static void func_76186_a(net.minecraft.world.level.saveddata.SavedData o, boolean a0) throws Throwable {o.setDirty(a0);}
        public static void func_76185_a(net.minecraft.world.level.saveddata.SavedData o) throws Throwable {o.setDirty();}
        public static boolean func_76188_b(net.minecraft.world.level.saveddata.SavedData o) throws Throwable {return o.isDirty();}
    }

    public static final class world_level_saveddata_maps_MapDecoration {
        public static boolean func_191180_f(net.minecraft.world.level.saveddata.maps.MapDecoration o) throws Throwable {return o.renderOnFrame();}
    }

    public static final class world_level_saveddata_maps_MapItemSavedData {
        public static net.minecraft.resources.ResourceKey field_76200_c(net.minecraft.world.level.saveddata.maps.MapItemSavedData o) {return o.dimension;}
        public static byte field_76197_d(net.minecraft.world.level.saveddata.maps.MapItemSavedData o) {return o.scale;}
        public static byte[] field_76198_e(net.minecraft.world.level.saveddata.maps.MapItemSavedData o) {return o.colors;}
        public static void field_76198_e(net.minecraft.world.level.saveddata.maps.MapItemSavedData o, byte[] v) {o.colors = v;}
        public static net.minecraft.world.level.saveddata.maps.MapItemSavedData.HoldingPlayer func_82568_a(net.minecraft.world.level.saveddata.maps.MapItemSavedData o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.getHoldingPlayer(a0);}
        public static void func_76191_a(net.minecraft.world.level.saveddata.maps.MapItemSavedData o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.tickCarriedBy(a0, a1);}
    }

    public static final class world_level_saveddata_maps_MapItemSavedData_HoldingPlayer {
        public static net.minecraft.world.entity.player.Player field_76211_a(net.minecraft.world.level.saveddata.maps.MapItemSavedData.HoldingPlayer o) {return o.player;}
        public static int field_82569_d(net.minecraft.world.level.saveddata.maps.MapItemSavedData.HoldingPlayer o) {return o.step;}
        public static void field_82569_d(net.minecraft.world.level.saveddata.maps.MapItemSavedData.HoldingPlayer o, int v) {o.step = v;}
    }

    public static final class world_level_storage_DerivedLevelData {
        public static void func_82572_b(net.minecraft.world.level.storage.DerivedLevelData o, long a0) throws Throwable {o.setGameTime(a0);}
        public static void func_176143_a(net.minecraft.world.level.storage.DerivedLevelData o, net.minecraft.core.BlockPos a0, float a1) throws Throwable {o.setSpawn(a0, a1);}
        public static void func_76069_a(net.minecraft.world.level.storage.DerivedLevelData o, boolean a0) throws Throwable {o.setThundering(a0);}
        public static void func_76068_b(net.minecraft.world.level.storage.DerivedLevelData o, long a0) throws Throwable {o.setDayTime(a0);}
        public static void func_76084_b(net.minecraft.world.level.storage.DerivedLevelData o, boolean a0) throws Throwable {o.setRaining(a0);}
        public static void func_76091_d(net.minecraft.world.level.storage.DerivedLevelData o, boolean a0) throws Throwable {o.setInitialized(a0);}
        public static long func_82573_f(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getGameTime();}
        public static void func_76090_f(net.minecraft.world.level.storage.DerivedLevelData o, int a0) throws Throwable {o.setThunderTime(a0);}
        public static long func_76073_f(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getDayTime();}
        public static void func_76080_g(net.minecraft.world.level.storage.DerivedLevelData o, int a0) throws Throwable {o.setRainTime(a0);}
        public static java.lang.String func_76065_j(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getLevelName();}
        public static boolean func_76061_m(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.isThundering();}
        public static int func_76071_n(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getThunderTime();}
        public static boolean func_76059_o(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.isRaining();}
        public static int func_76083_p(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getRainTime();}
        public static net.minecraft.world.level.GameType func_76077_q(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getGameType();}
        public static boolean func_76093_s(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.isHardcore();}
        public static boolean func_76070_v(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.isInitialized();}
        public static net.minecraft.world.level.GameRules func_82574_x(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getGameRules();}
        public static net.minecraft.world.Difficulty func_176130_y(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.getDifficulty();}
        public static boolean func_176123_z(net.minecraft.world.level.storage.DerivedLevelData o) throws Throwable {return o.isDifficultyLocked();}
    }

    public static final class world_level_storage_LevelData {
        public static void func_76084_b(net.minecraft.world.level.storage.LevelData o, boolean a0) throws Throwable {o.setRaining(a0);}
        public static long func_82573_f(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.getGameTime();}
        public static long func_76073_f(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.getDayTime();}
        public static boolean func_76061_m(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.isThundering();}
        public static boolean func_76059_o(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.isRaining();}
        public static boolean func_76093_s(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.isHardcore();}
        public static net.minecraft.world.level.GameRules func_82574_x(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.getGameRules();}
        public static net.minecraft.world.Difficulty func_176130_y(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.getDifficulty();}
        public static boolean func_176123_z(net.minecraft.world.level.storage.LevelData o) throws Throwable {return o.isDifficultyLocked();}
    }

    public static final class world_level_storage_LevelStorageSource {
        public static boolean func_90033_f(net.minecraft.world.level.storage.LevelStorageSource o, java.lang.String a0) throws Throwable {return o.levelExists(a0);}
    }

    public static final class world_level_storage_LevelSummary {
        public static java.lang.String func_75786_a(net.minecraft.world.level.storage.LevelSummary o) throws Throwable {return o.getLevelId();}
        public static java.lang.String func_75788_b(net.minecraft.world.level.storage.LevelSummary o) throws Throwable {return o.getLevelName();}
        public static long func_75784_e(net.minecraft.world.level.storage.LevelSummary o) throws Throwable {return o.getLastPlayed();}
        public static net.minecraft.world.level.GameType func_75790_f(net.minecraft.world.level.storage.LevelSummary o) throws Throwable {return o.getGameMode();}
        public static boolean func_75789_g(net.minecraft.world.level.storage.LevelSummary o) throws Throwable {return o.isHardcore();}
    }

    public static final class world_level_storage_PrimaryLevelData {
        public static void func_82572_b(net.minecraft.world.level.storage.PrimaryLevelData o, long a0) throws Throwable {o.setGameTime(a0);}
        public static void func_176143_a(net.minecraft.world.level.storage.PrimaryLevelData o, net.minecraft.core.BlockPos a0, float a1) throws Throwable {o.setSpawn(a0, a1);}
        public static void func_76069_a(net.minecraft.world.level.storage.PrimaryLevelData o, boolean a0) throws Throwable {o.setThundering(a0);}
        public static void func_76068_b(net.minecraft.world.level.storage.PrimaryLevelData o, long a0) throws Throwable {o.setDayTime(a0);}
        public static void func_76084_b(net.minecraft.world.level.storage.PrimaryLevelData o, boolean a0) throws Throwable {o.setRaining(a0);}
        public static void func_76091_d(net.minecraft.world.level.storage.PrimaryLevelData o, boolean a0) throws Throwable {o.setInitialized(a0);}
        public static long func_82573_f(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getGameTime();}
        public static void func_76090_f(net.minecraft.world.level.storage.PrimaryLevelData o, int a0) throws Throwable {o.setThunderTime(a0);}
        public static long func_76073_f(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getDayTime();}
        public static void func_76080_g(net.minecraft.world.level.storage.PrimaryLevelData o, int a0) throws Throwable {o.setRainTime(a0);}
        public static java.lang.String func_76065_j(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getLevelName();}
        public static boolean func_76061_m(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.isThundering();}
        public static int func_76071_n(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getThunderTime();}
        public static boolean func_76059_o(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.isRaining();}
        public static int func_76083_p(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getRainTime();}
        public static net.minecraft.world.level.GameType func_76077_q(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getGameType();}
        public static boolean func_76093_s(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.isHardcore();}
        public static boolean func_76070_v(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.isInitialized();}
        public static net.minecraft.world.level.GameRules func_82574_x(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getGameRules();}
        public static net.minecraft.world.Difficulty func_176130_y(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.getDifficulty();}
        public static boolean func_176123_z(net.minecraft.world.level.storage.PrimaryLevelData o) throws Throwable {return o.isDifficultyLocked();}
    }

    public static final class world_level_storage_ServerLevelData {
        public static void func_82572_b(net.minecraft.world.level.storage.ServerLevelData o, long a0) throws Throwable {o.setGameTime(a0);}
        public static void func_76069_a(net.minecraft.world.level.storage.ServerLevelData o, boolean a0) throws Throwable {o.setThundering(a0);}
        public static void func_76068_b(net.minecraft.world.level.storage.ServerLevelData o, long a0) throws Throwable {o.setDayTime(a0);}
        public static void func_76091_d(net.minecraft.world.level.storage.ServerLevelData o, boolean a0) throws Throwable {o.setInitialized(a0);}
        public static void func_76090_f(net.minecraft.world.level.storage.ServerLevelData o, int a0) throws Throwable {o.setThunderTime(a0);}
        public static void func_76080_g(net.minecraft.world.level.storage.ServerLevelData o, int a0) throws Throwable {o.setRainTime(a0);}
        public static java.lang.String func_76065_j(net.minecraft.world.level.storage.ServerLevelData o) throws Throwable {return o.getLevelName();}
        public static int func_76071_n(net.minecraft.world.level.storage.ServerLevelData o) throws Throwable {return o.getThunderTime();}
        public static int func_76083_p(net.minecraft.world.level.storage.ServerLevelData o) throws Throwable {return o.getRainTime();}
        public static net.minecraft.world.level.GameType func_76077_q(net.minecraft.world.level.storage.ServerLevelData o) throws Throwable {return o.getGameType();}
        public static boolean func_76070_v(net.minecraft.world.level.storage.ServerLevelData o) throws Throwable {return o.isInitialized();}
    }

    public static final class world_level_storage_WorldData {
        public static void func_85118_a(net.minecraft.world.level.storage.WorldData o, net.minecraft.CrashReportCategory a0) throws Throwable {o.fillCrashReportCategory(a0);}
        public static java.lang.String func_76065_j(net.minecraft.world.level.storage.WorldData o) throws Throwable {return o.getLevelName();}
        public static net.minecraft.world.level.GameType func_76077_q(net.minecraft.world.level.storage.WorldData o) throws Throwable {return o.getGameType();}
        public static boolean func_76093_s(net.minecraft.world.level.storage.WorldData o) throws Throwable {return o.isHardcore();}
        public static net.minecraft.world.level.GameRules func_82574_x(net.minecraft.world.level.storage.WorldData o) throws Throwable {return o.getGameRules();}
        public static net.minecraft.world.Difficulty func_176130_y(net.minecraft.world.level.storage.WorldData o) throws Throwable {return o.getDifficulty();}
        public static boolean func_176123_z(net.minecraft.world.level.storage.WorldData o) throws Throwable {return o.isDifficultyLocked();}
    }

    public static final class world_level_storage_WritableLevelData {
        public static void func_176143_a(net.minecraft.world.level.storage.WritableLevelData o, net.minecraft.core.BlockPos a0, float a1) throws Throwable {o.setSpawn(a0, a1);}
    }

    public static final class world_phys_AABB {
        public static double field_72340_a(net.minecraft.world.phys.AABB o) {return o.minX;}
        public static double field_72338_b(net.minecraft.world.phys.AABB o) {return o.minY;}
        public static double field_72339_c(net.minecraft.world.phys.AABB o) {return o.minZ;}
        public static double field_72336_d(net.minecraft.world.phys.AABB o) {return o.maxX;}
        public static double field_72337_e(net.minecraft.world.phys.AABB o) {return o.maxY;}
        public static double field_72334_f(net.minecraft.world.phys.AABB o) {return o.maxZ;}
        public static double func_72320_b(net.minecraft.world.phys.AABB o) throws Throwable {return o.getSize();}
        public static net.minecraft.world.phys.AABB func_191195_a(net.minecraft.world.phys.AABB o, double a0, double a1, double a2) throws Throwable {return o.contract(a0, a1, a2);}
        public static boolean func_186668_a(net.minecraft.world.phys.AABB o, double a0, double a1, double a2, double a3, double a4, double a5) throws Throwable {return o.intersects(a0, a1, a2, a3, a4, a5);}
        public static net.minecraft.world.phys.AABB func_191500_a(net.minecraft.world.phys.AABB o, net.minecraft.world.phys.AABB a0) throws Throwable {return o.intersect(a0);}
        public static boolean func_189973_a(net.minecraft.world.phys.AABB o, net.minecraft.world.phys.Vec3 a0, net.minecraft.world.phys.Vec3 a1) throws Throwable {return o.intersects(a0, a1);}
        public static net.minecraft.world.phys.AABB func_186670_a(net.minecraft.world.phys.AABB o, net.minecraft.core.BlockPos a0) throws Throwable {return o.move(a0);}
        public static net.minecraft.world.phys.AABB func_72321_a(net.minecraft.world.phys.AABB o, double a0, double a1, double a2) throws Throwable {return o.expandTowards(a0, a1, a2);}
        public static net.minecraft.world.phys.AABB func_111270_a(net.minecraft.world.phys.AABB o, net.minecraft.world.phys.AABB a0) throws Throwable {return o.minmax(a0);}
        public static net.minecraft.world.phys.AABB func_72314_b(net.minecraft.world.phys.AABB o, double a0, double a1, double a2) throws Throwable {return o.inflate(a0, a1, a2);}
        public static boolean func_72326_a(net.minecraft.world.phys.AABB o, net.minecraft.world.phys.AABB a0) throws Throwable {return o.intersects(a0);}
        public static net.minecraft.world.phys.AABB func_191194_a(net.minecraft.world.phys.AABB o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.move(a0);}
        public static net.minecraft.world.phys.AABB func_72317_d(net.minecraft.world.phys.AABB o, double a0, double a1, double a2) throws Throwable {return o.move(a0, a1, a2);}
        public static boolean func_72318_a(net.minecraft.world.phys.AABB o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.contains(a0);}
        public static boolean func_181656_b(net.minecraft.world.phys.AABB o) throws Throwable {return o.hasNaN();}
        public static net.minecraft.world.phys.Vec3 func_189972_c(net.minecraft.world.phys.AABB o) throws Throwable {return o.getCenter();}
        public static net.minecraft.world.phys.AABB func_186662_g(net.minecraft.world.phys.AABB o, double a0) throws Throwable {return o.inflate(a0);}
        public static net.minecraft.world.phys.AABB func_186664_h(net.minecraft.world.phys.AABB o, double a0) throws Throwable {return o.deflate(a0);}
    }

    public static final class world_phys_Vec2 {
        public static float field_189982_i(net.minecraft.world.phys.Vec2 o) {return o.x;}
        public static float field_189983_j(net.minecraft.world.phys.Vec2 o) {return o.y;}
    }

    public static final class world_phys_Vec2_S {
        public static net.minecraft.world.phys.Vec2 field_189974_a() {return net.minecraft.world.phys.Vec2.ZERO;}
        public static net.minecraft.world.phys.Vec2 field_189975_b() {return net.minecraft.world.phys.Vec2.ONE;}
        public static net.minecraft.world.phys.Vec2 field_189976_c() {return net.minecraft.world.phys.Vec2.UNIT_X;}
        public static net.minecraft.world.phys.Vec2 field_189977_d() {return net.minecraft.world.phys.Vec2.NEG_UNIT_X;}
        public static net.minecraft.world.phys.Vec2 field_189978_e() {return net.minecraft.world.phys.Vec2.UNIT_Y;}
        public static net.minecraft.world.phys.Vec2 field_189979_f() {return net.minecraft.world.phys.Vec2.NEG_UNIT_Y;}
        public static net.minecraft.world.phys.Vec2 field_189980_g() {return net.minecraft.world.phys.Vec2.MAX;}
        public static net.minecraft.world.phys.Vec2 field_189981_h() {return net.minecraft.world.phys.Vec2.MIN;}
    }

    public static final class world_phys_Vec3 {
        public static double field_72450_a(net.minecraft.world.phys.Vec3 o) {return o.x;}
        public static double field_72448_b(net.minecraft.world.phys.Vec3 o) {return o.y;}
        public static double field_72449_c(net.minecraft.world.phys.Vec3 o) {return o.z;}
        public static double func_82615_a(net.minecraft.world.phys.Vec3 o) throws Throwable {return o.x();}
        public static net.minecraft.world.phys.Vec3 func_186678_a(net.minecraft.world.phys.Vec3 o, double a0) throws Throwable {return o.scale(a0);}
        public static net.minecraft.world.phys.Vec3 func_178786_a(net.minecraft.world.phys.Vec3 o, double a0, double a1, double a2) throws Throwable {return o.subtract(a0, a1, a2);}
        public static net.minecraft.world.phys.Vec3 func_178789_a(net.minecraft.world.phys.Vec3 o, float a0) throws Throwable {return o.xRot(a0);}
        public static net.minecraft.world.phys.Vec3 func_72444_a(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.vectorTo(a0);}
        public static double func_82617_b(net.minecraft.world.phys.Vec3 o) throws Throwable {return o.y();}
        public static net.minecraft.world.phys.Vec3 func_72441_c(net.minecraft.world.phys.Vec3 o, double a0, double a1, double a2) throws Throwable {return o.add(a0, a1, a2);}
        public static net.minecraft.world.phys.Vec3 func_178785_b(net.minecraft.world.phys.Vec3 o, float a0) throws Throwable {return o.yRot(a0);}
        public static double func_72430_b(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.dot(a0);}
        public static double func_82616_c(net.minecraft.world.phys.Vec3 o) throws Throwable {return o.z();}
        public static double func_186679_c(net.minecraft.world.phys.Vec3 o, double a0, double a1, double a2) throws Throwable {return o.distanceToSqr(a0, a1, a2);}
        public static net.minecraft.world.phys.Vec3 func_72431_c(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.cross(a0);}
        public static net.minecraft.world.phys.Vec3 func_72432_b(net.minecraft.world.phys.Vec3 o) throws Throwable {return o.normalize();}
        public static net.minecraft.world.phys.Vec3 func_178788_d(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.subtract(a0);}
        public static net.minecraft.world.phys.Vec3 func_178787_e(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.add(a0);}
        public static double func_72433_c(net.minecraft.world.phys.Vec3 o) throws Throwable {return o.length();}
        public static double func_72438_d(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.distanceTo(a0);}
        public static double func_189985_c(net.minecraft.world.phys.Vec3 o) throws Throwable {return o.lengthSqr();}
        public static double func_72436_e(net.minecraft.world.phys.Vec3 o, net.minecraft.world.phys.Vec3 a0) throws Throwable {return o.distanceToSqr(a0);}
    }

    public static final class world_phys_Vec3_S {
        public static net.minecraft.world.phys.Vec3 field_186680_a() {return net.minecraft.world.phys.Vec3.ZERO;}
        public static net.minecraft.world.phys.Vec3 func_189986_a(float a0, float a1) throws Throwable {return net.minecraft.world.phys.Vec3.directionFromRotation(a0, a1);}
        public static net.minecraft.world.phys.Vec3 func_189984_a(net.minecraft.world.phys.Vec2 a0) throws Throwable {return net.minecraft.world.phys.Vec3.directionFromRotation(a0);}
    }

    public static final class world_scores_Objective {
        public static net.minecraft.world.scores.Scoreboard func_96682_a(net.minecraft.world.scores.Objective o) throws Throwable {return o.getScoreboard();}
        public static java.lang.String func_96679_b(net.minecraft.world.scores.Objective o) throws Throwable {return o.getName();}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria func_96680_c(net.minecraft.world.scores.Objective o) throws Throwable {return o.getCriteria();}
        public static net.minecraft.network.chat.Component func_96678_d(net.minecraft.world.scores.Objective o) throws Throwable {return o.getDisplayName();}
    }

    public static final class world_scores_PlayerTeam {
        public static void func_98298_a(net.minecraft.world.scores.PlayerTeam o, int a0) throws Throwable {o.unpackOptions(a0);}
        public static void func_186682_a(net.minecraft.world.scores.PlayerTeam o, net.minecraft.world.scores.Team.CollisionRule a0) throws Throwable {o.setCollisionRule(a0);}
        public static void func_178772_a(net.minecraft.world.scores.PlayerTeam o, net.minecraft.world.scores.Team.Visibility a0) throws Throwable {o.setNameTagVisibility(a0);}
        public static void func_178774_a(net.minecraft.world.scores.PlayerTeam o, net.minecraft.ChatFormatting a0) throws Throwable {o.setColor(a0);}
        public static void func_96664_a(net.minecraft.world.scores.PlayerTeam o, net.minecraft.network.chat.Component a0) throws Throwable {o.setDisplayName(a0);}
        public static void func_96660_a(net.minecraft.world.scores.PlayerTeam o, boolean a0) throws Throwable {o.setAllowFriendlyFire(a0);}
        public static java.lang.String func_96661_b(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getName();}
        public static void func_178773_b(net.minecraft.world.scores.PlayerTeam o, net.minecraft.world.scores.Team.Visibility a0) throws Throwable {o.setDeathMessageVisibility(a0);}
        public static void func_98300_b(net.minecraft.world.scores.PlayerTeam o, boolean a0) throws Throwable {o.setSeeFriendlyInvisibles(a0);}
        public static net.minecraft.network.chat.Component func_96669_c(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getDisplayName();}
        public static java.util.Collection func_96670_d(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getPlayers();}
        public static boolean func_96665_g(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.isAllowFriendlyFire();}
        public static boolean func_98297_h(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.canSeeFriendlyInvisibles();}
        public static net.minecraft.world.scores.Team.Visibility func_178770_i(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getNameTagVisibility();}
        public static net.minecraft.world.scores.Team.Visibility func_178771_j(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getDeathMessageVisibility();}
        public static net.minecraft.world.scores.Team.CollisionRule func_186681_k(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getCollisionRule();}
        public static int func_98299_i(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.packOptions();}
        public static net.minecraft.ChatFormatting func_178775_l(net.minecraft.world.scores.PlayerTeam o) throws Throwable {return o.getColor();}
    }

    public static final class world_scores_Score {
        public static void func_178815_a(net.minecraft.world.scores.Score o, boolean a0) throws Throwable {o.setLocked(a0);}
        public static boolean func_178816_g(net.minecraft.world.scores.Score o) throws Throwable {return o.isLocked();}
    }

    public static final class world_scores_Scoreboard {
        public static void func_181140_a(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.entity.Entity a0) throws Throwable {o.entityRemoved(a0);}
        public static void func_96522_a(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.onObjectiveAdded(a0);}
        public static void func_96523_a(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.onTeamAdded(a0);}
        public static void func_96538_b(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.onTeamChanged(a0);}
        public static void func_96512_b(net.minecraft.world.scores.Scoreboard o, java.lang.String a0, net.minecraft.world.scores.PlayerTeam a1) throws Throwable {o.removePlayerFromTeam(a0, a1);}
        public static java.util.Collection func_96514_c(net.minecraft.world.scores.Scoreboard o) throws Throwable {return o.getObjectives();}
        public static void func_96533_c(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.onObjectiveRemoved(a0);}
        public static void func_96513_c(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.onTeamRemoved(a0);}
        public static void func_96511_d(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.PlayerTeam a0) throws Throwable {o.removePlayerTeam(a0);}
        public static net.minecraft.world.scores.Objective func_96518_b(net.minecraft.world.scores.Scoreboard o, java.lang.String a0) throws Throwable {return o.getObjective(a0);}
        public static java.util.Collection func_96526_d(net.minecraft.world.scores.Scoreboard o) throws Throwable {return o.getTrackedPlayers();}
        public static java.util.Collection func_96531_f(net.minecraft.world.scores.Scoreboard o) throws Throwable {return o.getTeamNames();}
        public static net.minecraft.world.scores.PlayerTeam func_96508_e(net.minecraft.world.scores.Scoreboard o, java.lang.String a0) throws Throwable {return o.getPlayerTeam(a0);}
        public static java.util.Collection func_96525_g(net.minecraft.world.scores.Scoreboard o) throws Throwable {return o.getPlayerTeams();}
        public static net.minecraft.world.scores.PlayerTeam func_96527_f(net.minecraft.world.scores.Scoreboard o, java.lang.String a0) throws Throwable {return o.addPlayerTeam(a0);}
        public static boolean func_96524_g(net.minecraft.world.scores.Scoreboard o, java.lang.String a0) throws Throwable {return o.removePlayerFromTeam(a0);}
        public static net.minecraft.world.scores.PlayerTeam func_96509_i(net.minecraft.world.scores.Scoreboard o, java.lang.String a0) throws Throwable {return o.getPlayersTeam(a0);}
        public static void func_96519_k(net.minecraft.world.scores.Scoreboard o, net.minecraft.world.scores.Objective a0) throws Throwable {o.removeObjective(a0);}
    }

    public static final class world_scores_Team {
        public static boolean func_142054_a(net.minecraft.world.scores.Team o, net.minecraft.world.scores.Team a0) throws Throwable {return o.isAlliedTo(a0);}
        public static java.lang.String func_96661_b(net.minecraft.world.scores.Team o) throws Throwable {return o.getName();}
        public static java.util.Collection func_96670_d(net.minecraft.world.scores.Team o) throws Throwable {return o.getPlayers();}
        public static boolean func_96665_g(net.minecraft.world.scores.Team o) throws Throwable {return o.isAllowFriendlyFire();}
        public static boolean func_98297_h(net.minecraft.world.scores.Team o) throws Throwable {return o.canSeeFriendlyInvisibles();}
        public static net.minecraft.world.scores.Team.Visibility func_178770_i(net.minecraft.world.scores.Team o) throws Throwable {return o.getNameTagVisibility();}
        public static net.minecraft.world.scores.Team.Visibility func_178771_j(net.minecraft.world.scores.Team o) throws Throwable {return o.getDeathMessageVisibility();}
        public static net.minecraft.world.scores.Team.CollisionRule func_186681_k(net.minecraft.world.scores.Team o) throws Throwable {return o.getCollisionRule();}
        public static net.minecraft.ChatFormatting func_178775_l(net.minecraft.world.scores.Team o) throws Throwable {return o.getColor();}
    }

    public static final class world_scores_Team_CollisionRule {
        public static java.lang.String field_186693_e(net.minecraft.world.scores.Team.CollisionRule o) {return o.name;}
        public static int field_186694_f(net.minecraft.world.scores.Team.CollisionRule o) {return o.id;}
    }

    public static final class world_scores_Team_CollisionRule_S {
        public static net.minecraft.world.scores.Team.CollisionRule func_186686_a(java.lang.String a0) throws Throwable {return net.minecraft.world.scores.Team.CollisionRule.byName(a0);}
    }

    public static final class world_scores_Team_Visibility {
        public static java.lang.String field_178830_e(net.minecraft.world.scores.Team.Visibility o) {return o.name;}
        public static int field_178827_f(net.minecraft.world.scores.Team.Visibility o) {return o.id;}
    }

    public static final class world_scores_Team_Visibility_S {
        public static net.minecraft.world.scores.Team.Visibility func_178824_a(java.lang.String a0) throws Throwable {return net.minecraft.world.scores.Team.Visibility.byName(a0);}
    }

    public static final class world_scores_criteria_ObjectiveCriteria {
        public static java.lang.String func_96636_a(net.minecraft.world.scores.criteria.ObjectiveCriteria o) throws Throwable {return o.getName();}
        public static boolean func_96637_b(net.minecraft.world.scores.criteria.ObjectiveCriteria o) throws Throwable {return o.isReadOnly();}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria.RenderType func_178790_c(net.minecraft.world.scores.criteria.ObjectiveCriteria o) throws Throwable {return o.getDefaultRenderType();}
    }

    public static final class world_scores_criteria_ObjectiveCriteria_S {
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_96641_b() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.DUMMY;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_178791_c() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.TRIGGER;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_96642_c() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.DEATH_COUNT;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_96639_d() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.KILL_COUNT_PLAYERS;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_96640_e() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.KILL_COUNT_ALL;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_96638_f() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.HEALTH;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_186698_h() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.FOOD;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_186699_i() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.AIR;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_186700_j() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.ARMOR;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_186701_k() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.EXPERIENCE;}
        public static net.minecraft.world.scores.criteria.ObjectiveCriteria field_186702_l() {return net.minecraft.world.scores.criteria.ObjectiveCriteria.LEVEL;}
    }
}
