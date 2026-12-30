package com.portofino.realtrainmodunofficial.script.legacy;

/** SRG 名 → 1.21.1 の同じ処理。自動生成。手で直す物は Legacy*Members に書く (そちらが優先)。 */
@SuppressWarnings({"rawtypes", "unchecked", "deprecation", "removal"})
final class GeneratedCommon3 {
    private GeneratedCommon3() {
    }

    public static final class world_entity_vehicle_Boat_Type {
        public static java.lang.String func_184980_a(net.minecraft.world.entity.vehicle.Boat.Type o) throws Throwable {return o.getName();}
    }

    public static final class world_entity_vehicle_Boat_Type_S {
        public static net.minecraft.world.entity.vehicle.Boat.Type func_184979_a(int a0) throws Throwable {return net.minecraft.world.entity.vehicle.Boat.Type.byId(a0);}
        public static net.minecraft.world.entity.vehicle.Boat.Type func_184981_a(java.lang.String a0) throws Throwable {return net.minecraft.world.entity.vehicle.Boat.Type.byName(a0);}
    }

    public static final class world_entity_vehicle_Minecart {
        public static void func_96095_a(net.minecraft.world.entity.vehicle.Minecart o, int a0, int a1, int a2, boolean a3) throws Throwable {o.activateMinecart(a0, a1, a2, a3);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.vehicle.Minecart o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.Minecart o) throws Throwable {return o.getMinecartType();}
    }

    public static final class world_entity_vehicle_MinecartChest {
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.MinecartChest o) throws Throwable {return o.getMinecartType();}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.MinecartChest o) throws Throwable {return o.getDefaultDisplayBlockState();}
        public static int func_94085_r(net.minecraft.world.entity.vehicle.MinecartChest o) throws Throwable {return o.getDefaultDisplayOffset();}
        public static int func_70302_i_(net.minecraft.world.entity.vehicle.MinecartChest o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_entity_vehicle_MinecartCommandBlock {
        public static void func_96095_a(net.minecraft.world.entity.vehicle.MinecartCommandBlock o, int a0, int a1, int a2, boolean a3) throws Throwable {o.activateMinecart(a0, a1, a2, a3);}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.vehicle.MinecartCommandBlock o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static void func_184206_a(net.minecraft.world.entity.vehicle.MinecartCommandBlock o, net.minecraft.network.syncher.EntityDataAccessor a0) throws Throwable {o.onSyncedDataUpdated(a0);}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.MinecartCommandBlock o) throws Throwable {return o.getMinecartType();}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.MinecartCommandBlock o) throws Throwable {return o.getDefaultDisplayBlockState();}
        public static net.minecraft.world.level.BaseCommandBlock func_145822_e(net.minecraft.world.entity.vehicle.MinecartCommandBlock o) throws Throwable {return o.getCommandBlock();}
        public static boolean func_184213_bq(net.minecraft.world.entity.vehicle.MinecartCommandBlock o) throws Throwable {return o.onlyOpCanSetNbt();}
    }

    public static final class world_entity_vehicle_MinecartCommandBlock_MinecartCommandBase {
        public static void func_145756_e(net.minecraft.world.entity.vehicle.MinecartCommandBlock.MinecartCommandBase o) throws Throwable {o.onUpdated();}
    }

    public static final class world_entity_vehicle_MinecartFurnace {
        public static double field_94111_a(net.minecraft.world.entity.vehicle.MinecartFurnace o) {return o.xPush;}
        public static void field_94111_a(net.minecraft.world.entity.vehicle.MinecartFurnace o, double v) {o.xPush = v;}
        public static double field_94109_b(net.minecraft.world.entity.vehicle.MinecartFurnace o) {return o.zPush;}
        public static void field_94109_b(net.minecraft.world.entity.vehicle.MinecartFurnace o, double v) {o.zPush = v;}
        public static net.minecraft.world.InteractionResult func_184230_a(net.minecraft.world.entity.vehicle.MinecartFurnace o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1) throws Throwable {return o.interact(a0, a1);}
        public static void func_70071_h_(net.minecraft.world.entity.vehicle.MinecartFurnace o) throws Throwable {o.tick();}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.MinecartFurnace o) throws Throwable {return o.getMinecartType();}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.MinecartFurnace o) throws Throwable {return o.getDefaultDisplayBlockState();}
    }

    public static final class world_entity_vehicle_MinecartHopper {
        public static void func_96095_a(net.minecraft.world.entity.vehicle.MinecartHopper o, int a0, int a1, int a2, boolean a3) throws Throwable {o.activateMinecart(a0, a1, a2, a3);}
        public static void func_70071_h_(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {o.tick();}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getMinecartType();}
        public static void func_96110_f(net.minecraft.world.entity.vehicle.MinecartHopper o, boolean a0) throws Throwable {o.setEnabled(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getDefaultDisplayBlockState();}
        public static int func_94085_r(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getDefaultDisplayOffset();}
        public static boolean func_96111_ay(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.isEnabled();}
        public static double func_96107_aA(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getLevelX();}
        public static double func_96109_aB(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getLevelY();}
        public static double func_96108_aC(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getLevelZ();}
        public static boolean func_96112_aD(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.suckInItems();}
        public static int func_70302_i_(net.minecraft.world.entity.vehicle.MinecartHopper o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_entity_vehicle_MinecartSpawner {
        public static void func_70103_a(net.minecraft.world.entity.vehicle.MinecartSpawner o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_70071_h_(net.minecraft.world.entity.vehicle.MinecartSpawner o) throws Throwable {o.tick();}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.MinecartSpawner o) throws Throwable {return o.getMinecartType();}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.MinecartSpawner o) throws Throwable {return o.getDefaultDisplayBlockState();}
        public static boolean func_184213_bq(net.minecraft.world.entity.vehicle.MinecartSpawner o) throws Throwable {return o.onlyOpCanSetNbt();}
    }

    public static final class world_entity_vehicle_MinecartTNT {
        public static void func_70103_a(net.minecraft.world.entity.vehicle.MinecartTNT o, byte a0) throws Throwable {o.handleEntityEvent(a0);}
        public static void func_96095_a(net.minecraft.world.entity.vehicle.MinecartTNT o, int a0, int a1, int a2, boolean a3) throws Throwable {o.activateMinecart(a0, a1, a2, a3);}
        public static void func_94095_a(net.minecraft.world.entity.vehicle.MinecartTNT o, net.minecraft.world.damagesource.DamageSource a0) throws Throwable {o.destroy(a0);}
        public static boolean func_70097_a(net.minecraft.world.entity.vehicle.MinecartTNT o, net.minecraft.world.damagesource.DamageSource a0, float a1) throws Throwable {return o.hurt(a0, a1);}
        public static boolean func_174816_a(net.minecraft.world.entity.vehicle.MinecartTNT o, net.minecraft.world.level.Explosion a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, float a4) throws Throwable {return o.shouldBlockExplode(a0, a1, a2, a3, a4);}
        public static float func_180428_a(net.minecraft.world.entity.vehicle.MinecartTNT o, net.minecraft.world.level.Explosion a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.material.FluidState a4, float a5) throws Throwable {return o.getBlockExplosionResistance(a0, a1, a2, a3, a4, a5);}
        public static void func_70071_h_(net.minecraft.world.entity.vehicle.MinecartTNT o) throws Throwable {o.tick();}
        public static net.minecraft.world.entity.vehicle.AbstractMinecart.Type func_184264_v(net.minecraft.world.entity.vehicle.MinecartTNT o) throws Throwable {return o.getMinecartType();}
        public static net.minecraft.world.level.block.state.BlockState func_180457_u(net.minecraft.world.entity.vehicle.MinecartTNT o) throws Throwable {return o.getDefaultDisplayBlockState();}
        public static void func_94105_c(net.minecraft.world.entity.vehicle.MinecartTNT o) throws Throwable {o.primeFuse();}
        public static int func_94104_d(net.minecraft.world.entity.vehicle.MinecartTNT o) throws Throwable {return o.getFuse();}
        public static boolean func_96096_ay(net.minecraft.world.entity.vehicle.MinecartTNT o) throws Throwable {return o.isPrimed();}
    }

    public static final class world_food_FoodData {
        public static int func_75116_a(net.minecraft.world.food.FoodData o) throws Throwable {return o.getFoodLevel();}
        public static void func_75113_a(net.minecraft.world.food.FoodData o, float a0) throws Throwable {o.addExhaustion(a0);}
        public static void func_75114_a(net.minecraft.world.food.FoodData o, int a0) throws Throwable {o.setFoodLevel(a0);}
        public static void func_75122_a(net.minecraft.world.food.FoodData o, int a0, float a1) throws Throwable {o.eat(a0, a1);}
        public static void func_75118_a(net.minecraft.world.food.FoodData o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.tick(a0);}
        public static void func_75112_a(net.minecraft.world.food.FoodData o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.readAdditionalSaveData(a0);}
        public static void func_75119_b(net.minecraft.world.food.FoodData o, float a0) throws Throwable {o.setSaturation(a0);}
        public static void func_75117_b(net.minecraft.world.food.FoodData o, net.minecraft.nbt.CompoundTag a0) throws Throwable {o.addAdditionalSaveData(a0);}
        public static boolean func_75121_c(net.minecraft.world.food.FoodData o) throws Throwable {return o.needsFood();}
        public static float func_75115_e(net.minecraft.world.food.FoodData o) throws Throwable {return o.getSaturationLevel();}
    }

    public static final class world_inventory_AbstractContainerMenu {
        public static net.minecraft.core.NonNullList field_75151_b(net.minecraft.world.inventory.AbstractContainerMenu o) {return o.slots;}
        public static int field_75152_c(net.minecraft.world.inventory.AbstractContainerMenu o) {return o.containerId;}
        public static net.minecraft.world.inventory.Slot func_75139_a(net.minecraft.world.inventory.AbstractContainerMenu o, int a0) throws Throwable {return o.getSlot(a0);}
        public static void func_75137_b(net.minecraft.world.inventory.AbstractContainerMenu o, int a0, int a1) throws Throwable {o.setData(a0, a1);}
        public static void func_184996_a(net.minecraft.world.inventory.AbstractContainerMenu o, int a0, int a1, net.minecraft.world.inventory.ClickType a2, net.minecraft.world.entity.player.Player a3) throws Throwable {o.clicked(a0, a1, a2, a3);}
        public static void func_75130_a(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_75140_a(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.clickMenuButton(a0, a1);}
        public static void func_75132_a(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.inventory.ContainerListener a0) throws Throwable {o.addSlotListener(a0);}
        public static boolean func_94530_a(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static net.minecraft.core.NonNullList func_75138_a(net.minecraft.world.inventory.AbstractContainerMenu o) throws Throwable {return o.getItems();}
        public static void func_75134_a(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
        public static void func_82847_b(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.inventory.ContainerListener a0) throws Throwable {o.removeSlotListener(a0);}
        public static boolean func_94531_b(net.minecraft.world.inventory.AbstractContainerMenu o, net.minecraft.world.inventory.Slot a0) throws Throwable {return o.canDragTo(a0);}
        public static void func_75142_b(net.minecraft.world.inventory.AbstractContainerMenu o) throws Throwable {o.broadcastChanges();}
    }

    public static final class world_inventory_AbstractContainerMenu_S {
        public static boolean func_180610_a(int a0, net.minecraft.world.entity.player.Player a1) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.isValidQuickcraftType(a0, a1);}
        public static boolean func_94527_a(net.minecraft.world.inventory.Slot a0, net.minecraft.world.item.ItemStack a1, boolean a2) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.canItemQuickReplace(a0, a1, a2);}
        public static int func_178144_a(net.minecraft.world.level.block.entity.BlockEntity a0) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromBlockEntity(a0);}
        public static int func_94529_b(int a0) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftType(a0);}
        public static int func_94534_d(int a0, int a1) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftMask(a0, a1);}
        public static int func_94526_b(net.minecraft.world.Container a0) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromContainer(a0);}
        public static int func_94532_c(int a0) throws Throwable {return net.minecraft.world.inventory.AbstractContainerMenu.getQuickcraftHeader(a0);}
    }

    public static final class world_inventory_AbstractFurnaceMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.AbstractFurnaceMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.AbstractFurnaceMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_AnvilMenu {
        public static boolean func_82850_a(net.minecraft.world.inventory.AnvilMenu o, java.lang.String a0) throws Throwable {return o.setItemName(a0);}
        public static void func_82848_d(net.minecraft.world.inventory.AnvilMenu o) throws Throwable {o.createResult();}
    }

    public static final class world_inventory_BeaconMenu {
        public static void func_75137_b(net.minecraft.world.inventory.BeaconMenu o, int a0, int a1) throws Throwable {o.setData(a0, a1);}
        public static boolean func_75145_c(net.minecraft.world.inventory.BeaconMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.BeaconMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.BeaconMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_BrewingStandMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.BrewingStandMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.BrewingStandMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_CartographyTableMenu {
        public static void func_75130_a(net.minecraft.world.inventory.CartographyTableMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.CartographyTableMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_94530_a(net.minecraft.world.inventory.CartographyTableMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.CartographyTableMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.CartographyTableMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_ChestMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.ChestMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.ChestMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.ChestMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
        public static net.minecraft.world.Container func_85151_d(net.minecraft.world.inventory.ChestMenu o) throws Throwable {return o.getContainer();}
    }

    public static final class world_inventory_ContainerListener {
        public static void func_71111_a(net.minecraft.world.inventory.ContainerListener o, net.minecraft.world.inventory.AbstractContainerMenu a0, int a1, net.minecraft.world.item.ItemStack a2) throws Throwable {o.slotChanged(a0, a1, a2);}
    }

    public static final class world_inventory_CraftingContainer {
        public static int func_174923_h(net.minecraft.world.inventory.CraftingContainer o) throws Throwable {return o.getHeight();}
        public static int func_174922_i(net.minecraft.world.inventory.CraftingContainer o) throws Throwable {return o.getWidth();}
    }

    public static final class world_inventory_CraftingMenu {
        public static void func_75130_a(net.minecraft.world.inventory.CraftingMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.CraftingMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_94530_a(net.minecraft.world.inventory.CraftingMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.CraftingMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.CraftingMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_DispenserMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.DispenserMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.DispenserMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.DispenserMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_EnchantmentMenu {
        public static int[] field_75167_g(net.minecraft.world.inventory.EnchantmentMenu o) {return o.costs;}
        public static int[] field_185001_h(net.minecraft.world.inventory.EnchantmentMenu o) {return o.enchantClue;}
        public static int[] field_185002_i(net.minecraft.world.inventory.EnchantmentMenu o) {return o.levelClue;}
        public static void func_75130_a(net.minecraft.world.inventory.EnchantmentMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.EnchantmentMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_75140_a(net.minecraft.world.inventory.EnchantmentMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.clickMenuButton(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.EnchantmentMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.EnchantmentMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
        public static int func_178147_e(net.minecraft.world.inventory.EnchantmentMenu o) throws Throwable {return o.getGoldCount();}
    }

    public static final class world_inventory_FurnaceFuelSlot {
        public static boolean func_75214_a(net.minecraft.world.inventory.FurnaceFuelSlot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.mayPlace(a0);}
        public static int func_178170_b(net.minecraft.world.inventory.FurnaceFuelSlot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getMaxStackSize(a0);}
    }

    public static final class world_inventory_FurnaceFuelSlot_S {
        public static boolean func_178173_c_(net.minecraft.world.item.ItemStack a0) throws Throwable {return net.minecraft.world.inventory.FurnaceFuelSlot.isBucket(a0);}
    }

    public static final class world_inventory_FurnaceResultSlot {
        public static net.minecraft.world.item.ItemStack func_75209_a(net.minecraft.world.inventory.FurnaceResultSlot o, int a0) throws Throwable {return o.remove(a0);}
        public static void func_190901_a(net.minecraft.world.inventory.FurnaceResultSlot o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.onTake(a0, a1);}
        public static boolean func_75214_a(net.minecraft.world.inventory.FurnaceResultSlot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.mayPlace(a0);}
    }

    public static final class world_inventory_GrindstoneMenu {
        public static void func_75130_a(net.minecraft.world.inventory.GrindstoneMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.GrindstoneMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.GrindstoneMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.GrindstoneMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_HopperMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.HopperMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.HopperMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.HopperMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_HorseInventoryMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.HorseInventoryMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.HorseInventoryMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.HorseInventoryMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_InventoryMenu {
        public static boolean field_75180_g(net.minecraft.world.inventory.InventoryMenu o) {return o.active;}
        public static void func_75130_a(net.minecraft.world.inventory.InventoryMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.InventoryMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_94530_a(net.minecraft.world.inventory.InventoryMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.InventoryMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.InventoryMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_ItemCombinerMenu {
        public static void func_75130_a(net.minecraft.world.inventory.ItemCombinerMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.ItemCombinerMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.ItemCombinerMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.ItemCombinerMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
        public static void func_82848_d(net.minecraft.world.inventory.ItemCombinerMenu o) throws Throwable {o.createResult();}
    }

    public static final class world_inventory_LecternMenu {
        public static void func_75137_b(net.minecraft.world.inventory.LecternMenu o, int a0, int a1) throws Throwable {o.setData(a0, a1);}
        public static boolean func_75145_c(net.minecraft.world.inventory.LecternMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_75140_a(net.minecraft.world.inventory.LecternMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.clickMenuButton(a0, a1);}
    }

    public static final class world_inventory_LoomMenu {
        public static void func_75130_a(net.minecraft.world.inventory.LoomMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.LoomMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_75140_a(net.minecraft.world.inventory.LoomMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.clickMenuButton(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.LoomMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.LoomMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_MerchantContainer {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.inventory.MerchantContainer o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.inventory.MerchantContainer o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.inventory.MerchantContainer o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static boolean func_70300_a(net.minecraft.world.inventory.MerchantContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.inventory.MerchantContainer o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static boolean func_191420_l(net.minecraft.world.inventory.MerchantContainer o) throws Throwable {return o.isEmpty();}
        public static void func_70471_c(net.minecraft.world.inventory.MerchantContainer o, int a0) throws Throwable {o.setSelectionHint(a0);}
        public static void func_70470_g(net.minecraft.world.inventory.MerchantContainer o) throws Throwable {o.updateSellItem();}
        public static void func_70296_d(net.minecraft.world.inventory.MerchantContainer o) throws Throwable {o.setChanged();}
        public static void func_174888_l(net.minecraft.world.inventory.MerchantContainer o) throws Throwable {o.clearContent();}
        public static int func_70302_i_(net.minecraft.world.inventory.MerchantContainer o) throws Throwable {return o.getContainerSize();}
    }

    public static final class world_inventory_MerchantMenu {
        public static void func_75130_a(net.minecraft.world.inventory.MerchantMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.MerchantMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_94530_a(net.minecraft.world.inventory.MerchantMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.MerchantMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.MerchantMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
        public static void func_75175_c(net.minecraft.world.inventory.MerchantMenu o, int a0) throws Throwable {o.setSelectionHint(a0);}
    }

    public static final class world_inventory_MerchantResultSlot {
        public static net.minecraft.world.item.ItemStack func_75209_a(net.minecraft.world.inventory.MerchantResultSlot o, int a0) throws Throwable {return o.remove(a0);}
        public static void func_190901_a(net.minecraft.world.inventory.MerchantResultSlot o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.onTake(a0, a1);}
        public static boolean func_75214_a(net.minecraft.world.inventory.MerchantResultSlot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.mayPlace(a0);}
    }

    public static final class world_inventory_PlayerEnderChestContainer {
        public static boolean func_70300_a(net.minecraft.world.inventory.PlayerEnderChestContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_146031_a(net.minecraft.world.inventory.PlayerEnderChestContainer o, net.minecraft.world.level.block.entity.EnderChestBlockEntity a0) throws Throwable {o.setActiveChest(a0);}
        public static void func_174886_c(net.minecraft.world.inventory.PlayerEnderChestContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.stopOpen(a0);}
        public static void func_174889_b(net.minecraft.world.inventory.PlayerEnderChestContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.startOpen(a0);}
    }

    public static final class world_inventory_ResultContainer {
        public static net.minecraft.world.item.ItemStack func_70301_a(net.minecraft.world.inventory.ResultContainer o, int a0) throws Throwable {return o.getItem(a0);}
        public static net.minecraft.world.item.ItemStack func_70298_a(net.minecraft.world.inventory.ResultContainer o, int a0, int a1) throws Throwable {return o.removeItem(a0, a1);}
        public static void func_70299_a(net.minecraft.world.inventory.ResultContainer o, int a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.setItem(a0, a1);}
        public static boolean func_70300_a(net.minecraft.world.inventory.ResultContainer o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static net.minecraft.world.item.ItemStack func_70304_b(net.minecraft.world.inventory.ResultContainer o, int a0) throws Throwable {return o.removeItemNoUpdate(a0);}
        public static boolean func_191420_l(net.minecraft.world.inventory.ResultContainer o) throws Throwable {return o.isEmpty();}
        public static void func_70296_d(net.minecraft.world.inventory.ResultContainer o) throws Throwable {o.setChanged();}
        public static void func_174888_l(net.minecraft.world.inventory.ResultContainer o) throws Throwable {o.clearContent();}
        public static int func_70302_i_(net.minecraft.world.inventory.ResultContainer o) throws Throwable {return o.getContainerSize();}
        public static net.minecraft.world.item.crafting.RecipeHolder func_193055_i(net.minecraft.world.inventory.ResultContainer o) throws Throwable {return o.getRecipeUsed();}
    }

    public static final class world_inventory_ResultSlot {
        public static net.minecraft.world.item.ItemStack func_75209_a(net.minecraft.world.inventory.ResultSlot o, int a0) throws Throwable {return o.remove(a0);}
        public static void func_190901_a(net.minecraft.world.inventory.ResultSlot o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.onTake(a0, a1);}
        public static boolean func_75214_a(net.minecraft.world.inventory.ResultSlot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.mayPlace(a0);}
    }

    public static final class world_inventory_ShulkerBoxMenu {
        public static boolean func_75145_c(net.minecraft.world.inventory.ShulkerBoxMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static void func_75134_a(net.minecraft.world.inventory.ShulkerBoxMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.ShulkerBoxMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_inventory_ShulkerBoxSlot {
        public static boolean func_75214_a(net.minecraft.world.inventory.ShulkerBoxSlot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.mayPlace(a0);}
    }

    public static final class world_inventory_Slot {
        public static net.minecraft.world.Container field_75224_c(net.minecraft.world.inventory.Slot o) {return o.container;}
        public static int field_75222_d(net.minecraft.world.inventory.Slot o) {return o.index;}
        public static void field_75222_d(net.minecraft.world.inventory.Slot o, int v) {o.index = v;}
        public static int field_75223_e(net.minecraft.world.inventory.Slot o) {return o.x;}
        public static int field_75221_f(net.minecraft.world.inventory.Slot o) {return o.y;}
        public static int func_75219_a(net.minecraft.world.inventory.Slot o) throws Throwable {return o.getMaxStackSize();}
        public static net.minecraft.world.item.ItemStack func_75209_a(net.minecraft.world.inventory.Slot o, int a0) throws Throwable {return o.remove(a0);}
        public static boolean func_82869_a(net.minecraft.world.inventory.Slot o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.mayPickup(a0);}
        public static void func_190901_a(net.minecraft.world.inventory.Slot o, net.minecraft.world.entity.player.Player a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.onTake(a0, a1);}
        public static boolean func_75214_a(net.minecraft.world.inventory.Slot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.mayPlace(a0);}
        public static void func_75220_a(net.minecraft.world.inventory.Slot o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {o.onQuickCraft(a0, a1);}
        public static boolean func_111238_b(net.minecraft.world.inventory.Slot o) throws Throwable {return o.isActive();}
        public static int func_178170_b(net.minecraft.world.inventory.Slot o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getMaxStackSize(a0);}
        public static void func_75218_e(net.minecraft.world.inventory.Slot o) throws Throwable {o.setChanged();}
        public static void func_75215_d(net.minecraft.world.inventory.Slot o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.set(a0);}
        public static net.minecraft.world.item.ItemStack func_75211_c(net.minecraft.world.inventory.Slot o) throws Throwable {return o.getItem();}
        public static boolean func_75216_d(net.minecraft.world.inventory.Slot o) throws Throwable {return o.hasItem();}
    }

    public static final class world_inventory_SmithingMenu {
        public static boolean func_94530_a(net.minecraft.world.inventory.SmithingMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static void func_82848_d(net.minecraft.world.inventory.SmithingMenu o) throws Throwable {o.createResult();}
    }

    public static final class world_inventory_StackedContentsCompatible {
        public static void func_194018_a(net.minecraft.world.inventory.StackedContentsCompatible o, net.minecraft.world.entity.player.StackedContents a0) throws Throwable {o.fillStackedContents(a0);}
    }

    public static final class world_inventory_StonecutterMenu {
        public static void func_75130_a(net.minecraft.world.inventory.StonecutterMenu o, net.minecraft.world.Container a0) throws Throwable {o.slotsChanged(a0);}
        public static boolean func_75145_c(net.minecraft.world.inventory.StonecutterMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.stillValid(a0);}
        public static boolean func_75140_a(net.minecraft.world.inventory.StonecutterMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.clickMenuButton(a0, a1);}
        public static boolean func_94530_a(net.minecraft.world.inventory.StonecutterMenu o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.inventory.Slot a1) throws Throwable {return o.canTakeItemForPickAll(a0, a1);}
        public static void func_75134_a(net.minecraft.world.inventory.StonecutterMenu o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.removed(a0);}
        public static net.minecraft.world.item.ItemStack func_82846_b(net.minecraft.world.inventory.StonecutterMenu o, net.minecraft.world.entity.player.Player a0, int a1) throws Throwable {return o.quickMoveStack(a0, a1);}
    }

    public static final class world_item_AirItem {
        public static java.lang.String func_77658_a(net.minecraft.world.item.AirItem o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_item_ArmorItem {
        public static boolean func_82789_a(net.minecraft.world.item.ArmorItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.isValidRepairItem(a0, a1);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.ArmorItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static int func_77619_b(net.minecraft.world.item.ArmorItem o) throws Throwable {return o.getEnchantmentValue();}
    }

    public static final class world_item_ArmorItem_S {
        public static net.minecraft.core.dispenser.DispenseItemBehavior field_96605_cw() {return net.minecraft.world.item.ArmorItem.DISPENSE_ITEM_BEHAVIOR;}
    }

    public static final class world_item_BannerItem_S {
        public static void func_185054_a(net.minecraft.world.item.ItemStack a0, java.util.List a1) throws Throwable {net.minecraft.world.item.BannerItem.appendHoverTextFromBannerBlockEntityTag(a0, a1);}
    }

    public static final class world_item_BlockItem {
        public static java.lang.String func_77658_a(net.minecraft.world.item.BlockItem o) throws Throwable {return o.getDescriptionId();}
        public static net.minecraft.world.level.block.Block func_179223_d(net.minecraft.world.item.BlockItem o) throws Throwable {return o.getBlock();}
    }

    public static final class world_item_BlockItem_S {
        public static boolean func_179224_a(net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.core.BlockPos a2, net.minecraft.world.item.ItemStack a3) throws Throwable {return net.minecraft.world.item.BlockItem.updateCustomBlockEntityTag(a0, a1, a2, a3);}
    }

    public static final class world_item_BoatItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.BoatItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_BookItem {
        public static int func_77619_b(net.minecraft.world.item.BookItem o) throws Throwable {return o.getEnchantmentValue();}
        public static boolean func_77616_k(net.minecraft.world.item.BookItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isEnchantable(a0);}
    }

    public static final class world_item_BottleItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.BottleItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_BowItem {
        public static void func_77615_a(net.minecraft.world.item.BowItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2, int a3) throws Throwable {o.releaseUsing(a0, a1, a2, a3);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.BowItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.BowItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_BowItem_S {
        public static float func_185059_b(int a0) throws Throwable {return net.minecraft.world.item.BowItem.getPowerForTime(a0);}
    }

    public static final class world_item_BucketItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.BucketItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_ChorusFruitItem {
        public static net.minecraft.world.item.ItemStack func_77654_b(net.minecraft.world.item.ChorusFruitItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.finishUsingItem(a0, a1, a2);}
    }

    public static final class world_item_CompassItem {
        public static void func_77663_a(net.minecraft.world.item.CompassItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.Entity a2, int a3, boolean a4) throws Throwable {o.inventoryTick(a0, a1, a2, a3, a4);}
        public static boolean func_77636_d(net.minecraft.world.item.CompassItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFoil(a0);}
        public static java.lang.String func_77667_c(net.minecraft.world.item.CompassItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getDescriptionId(a0);}
    }

    public static final class world_item_ComplexItem {
        public static net.minecraft.network.protocol.Packet func_150911_c(net.minecraft.world.item.ComplexItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.player.Player a2) throws Throwable {return o.getUpdatePacket(a0, a1, a2);}
        public static boolean func_77643_m_(net.minecraft.world.item.ComplexItem o) throws Throwable {return o.isComplex();}
    }

    public static final class world_item_CreativeModeTab {
        public static net.minecraft.world.item.ItemStack func_151244_d(net.minecraft.world.item.CreativeModeTab o) throws Throwable {return o.getIconItem();}
        public static boolean func_78019_g(net.minecraft.world.item.CreativeModeTab o) throws Throwable {return o.showTitle();}
        public static boolean func_78017_i(net.minecraft.world.item.CreativeModeTab o) throws Throwable {return o.canScroll();}
        public static boolean func_192394_m(net.minecraft.world.item.CreativeModeTab o) throws Throwable {return o.isAlignedRight();}
    }

    public static final class world_item_CrossbowItem {
        public static void func_77615_a(net.minecraft.world.item.CrossbowItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2, int a3) throws Throwable {o.releaseUsing(a0, a1, a2, a3);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.CrossbowItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.CrossbowItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_DiggerItem {
        public static boolean func_77644_a(net.minecraft.world.item.DiggerItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.LivingEntity a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.hurtEnemy(a0, a1, a2);}
    }

    public static final class world_item_DyeColor {
        public static java.lang.String func_176610_l(net.minecraft.world.item.DyeColor o) throws Throwable {return o.getSerializedName();}
        public static java.lang.String func_176762_d(net.minecraft.world.item.DyeColor o) throws Throwable {return o.getName();}
    }

    public static final class world_item_DyeItem {
        public static net.minecraft.world.InteractionResult func_111207_a(net.minecraft.world.item.DyeItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.entity.LivingEntity a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.interactLivingEntity(a0, a1, a2, a3);}
    }

    public static final class world_item_EggItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.EggItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_ElytraItem {
        public static boolean func_82789_a(net.minecraft.world.item.ElytraItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.isValidRepairItem(a0, a1);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.ElytraItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_ElytraItem_S {
        public static boolean func_185069_d(net.minecraft.world.item.ItemStack a0) throws Throwable {return net.minecraft.world.item.ElytraItem.isFlyEnabled(a0);}
    }

    public static final class world_item_EmptyMapItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.EmptyMapItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_EnchantedBookItem {
        public static boolean func_77616_k(net.minecraft.world.item.EnchantedBookItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isEnchantable(a0);}
    }

    public static final class world_item_EnchantedBookItem_S {
        public static net.minecraft.world.item.ItemStack func_92111_a(net.minecraft.world.item.enchantment.EnchantmentInstance a0) throws Throwable {return net.minecraft.world.item.EnchantedBookItem.createForEnchantment(a0);}
    }

    public static final class world_item_EnderEyeItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.EnderEyeItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_EnderpearlItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.EnderpearlItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_ExperienceBottleItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.ExperienceBottleItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_FireworkRocketItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.FireworkRocketItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_FishingRodItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.FishingRodItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static int func_77619_b(net.minecraft.world.item.FishingRodItem o) throws Throwable {return o.getEnchantmentValue();}
    }

    public static final class world_item_FoodOnAStickItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.FoodOnAStickItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_HoneyBottleItem {
        public static net.minecraft.world.item.ItemStack func_77654_b(net.minecraft.world.item.HoneyBottleItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.finishUsingItem(a0, a1, a2);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.HoneyBottleItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.HoneyBottleItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_Item {
        public static java.lang.String func_77658_a(net.minecraft.world.item.Item o) throws Throwable {return o.getDescriptionId();}
        public static boolean func_77644_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.LivingEntity a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.hurtEnemy(a0, a1, a2);}
        public static net.minecraft.world.InteractionResult func_111207_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.entity.LivingEntity a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.interactLivingEntity(a0, a1, a2, a3);}
        public static boolean func_82789_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.isValidRepairItem(a0, a1);}
        public static void func_77663_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.Entity a2, int a3, boolean a4) throws Throwable {o.inventoryTick(a0, a1, a2, a3, a4);}
        public static net.minecraft.world.item.ItemStack func_77654_b(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.finishUsingItem(a0, a1, a2);}
        public static void func_77615_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2, int a3) throws Throwable {o.releaseUsing(a0, a1, a2, a3);}
        public static boolean func_179218_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.core.BlockPos a3, net.minecraft.world.entity.LivingEntity a4) throws Throwable {return o.mineBlock(a0, a1, a2, a3, a4);}
        public static float func_150893_a(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.block.state.BlockState a1) throws Throwable {return o.getDestroySpeed(a0, a1);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.Item o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static void func_77622_d(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.player.Player a2) throws Throwable {o.onCraftedBy(a0, a1, a2);}
        public static int func_77619_b(net.minecraft.world.item.Item o) throws Throwable {return o.getEnchantmentValue();}
        public static boolean func_77636_d(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isFoil(a0);}
        public static java.lang.String func_77667_c(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getDescriptionId(a0);}
        public static net.minecraft.world.item.Item func_77668_q(net.minecraft.world.item.Item o) throws Throwable {return o.getCraftingRemainingItem();}
        public static boolean func_77634_r(net.minecraft.world.item.Item o) throws Throwable {return o.hasCraftingRemainingItem();}
        public static net.minecraft.world.item.ItemStack func_190903_i(net.minecraft.world.item.Item o) throws Throwable {return o.getDefaultInstance();}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
        public static boolean func_77616_k(net.minecraft.world.item.Item o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isEnchantable(a0);}
        public static boolean func_77643_m_(net.minecraft.world.item.Item o) throws Throwable {return o.isComplex();}
    }

    public static final class world_item_Item_S {
        public static java.util.Map field_179220_a() {return net.minecraft.world.item.Item.BY_BLOCK;}
        public static int func_150891_b(net.minecraft.world.item.Item a0) throws Throwable {return net.minecraft.world.item.Item.getId(a0);}
        public static net.minecraft.world.item.Item func_150898_a(net.minecraft.world.level.block.Block a0) throws Throwable {return net.minecraft.world.item.Item.byBlock(a0);}
        public static net.minecraft.world.item.Item func_150899_d(int a0) throws Throwable {return net.minecraft.world.item.Item.byId(a0);}
    }

    public static final class world_item_ItemCooldowns {
        public static void func_185144_a(net.minecraft.world.item.ItemCooldowns o) throws Throwable {o.tick();}
        public static boolean func_185141_a(net.minecraft.world.item.ItemCooldowns o, net.minecraft.world.item.Item a0) throws Throwable {return o.isOnCooldown(a0);}
        public static float func_185143_a(net.minecraft.world.item.ItemCooldowns o, net.minecraft.world.item.Item a0, float a1) throws Throwable {return o.getCooldownPercent(a0, a1);}
        public static void func_185145_a(net.minecraft.world.item.ItemCooldowns o, net.minecraft.world.item.Item a0, int a1) throws Throwable {o.addCooldown(a0, a1);}
        public static void func_185142_b(net.minecraft.world.item.ItemCooldowns o, net.minecraft.world.item.Item a0) throws Throwable {o.removeCooldown(a0);}
    }

    public static final class world_item_ItemNameBlockItem {
        public static java.lang.String func_77658_a(net.minecraft.world.item.ItemNameBlockItem o) throws Throwable {return o.getDescriptionId();}
    }

    public static final class world_item_ItemStack {
        public static boolean func_190926_b(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isEmpty();}
        public static net.minecraft.world.item.ItemStack func_77979_a(net.minecraft.world.item.ItemStack o, int a0) throws Throwable {return o.split(a0);}
        public static boolean func_77961_a(net.minecraft.world.item.ItemStack o, net.minecraft.world.entity.LivingEntity a0, net.minecraft.world.entity.player.Player a1) throws Throwable {return o.hurtEnemy(a0, a1);}
        public static void func_77945_a(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.Entity a1, int a2, boolean a3) throws Throwable {o.inventoryTick(a0, a1, a2, a3);}
        public static net.minecraft.world.item.ItemStack func_77950_b(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.LivingEntity a1) throws Throwable {return o.finishUsingItem(a0, a1);}
        public static void func_77974_b(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.LivingEntity a1, int a2) throws Throwable {o.releaseUsing(a0, a1, a2);}
        public static void func_77980_a(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, int a2) throws Throwable {o.onCraftedBy(a0, a1, a2);}
        public static net.minecraft.world.InteractionResultHolder func_77957_a(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static void func_179548_a(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.Level a0, net.minecraft.world.level.block.state.BlockState a1, net.minecraft.core.BlockPos a2, net.minecraft.world.entity.player.Player a3) throws Throwable {o.mineBlock(a0, a1, a2, a3);}
        public static float func_150997_a(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.getDestroySpeed(a0);}
        public static net.minecraft.world.item.Item func_77973_b(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getItem();}
        public static boolean func_150998_b(net.minecraft.world.item.ItemStack o, net.minecraft.world.level.block.state.BlockState a0) throws Throwable {return o.isCorrectToolForDrops(a0);}
        public static int func_77976_d(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getMaxStackSize();}
        public static boolean func_77985_e(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isStackable();}
        public static void func_190915_d(net.minecraft.world.item.ItemStack o, int a0) throws Throwable {o.setPopTime(a0);}
        public static boolean func_77984_f(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isDamageableItem();}
        public static void func_190920_e(net.minecraft.world.item.ItemStack o, int a0) throws Throwable {o.setCount(a0);}
        public static boolean func_77951_h(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isDamaged();}
        public static void func_190917_f(net.minecraft.world.item.ItemStack o, int a0) throws Throwable {o.grow(a0);}
        public static int func_77952_i(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getDamageValue();}
        public static void func_190918_g(net.minecraft.world.item.ItemStack o, int a0) throws Throwable {o.shrink(a0);}
        public static int func_77958_k(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getMaxDamage();}
        public static net.minecraft.world.item.ItemStack func_77946_l(net.minecraft.world.item.ItemStack o) throws Throwable {return o.copy();}
        public static java.lang.String func_77977_a(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getDescriptionId();}
        public static net.minecraft.world.item.UseAnim func_77975_n(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getUseAnimation();}
        public static boolean func_77962_s(net.minecraft.world.item.ItemStack o) throws Throwable {return o.hasFoil();}
        public static net.minecraft.world.item.Rarity func_77953_t(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getRarity();}
        public static boolean func_77956_u(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isEnchantable();}
        public static boolean func_77948_v(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isEnchanted();}
        public static boolean func_82839_y(net.minecraft.world.item.ItemStack o) throws Throwable {return o.isFramed();}
        public static net.minecraft.world.entity.decoration.ItemFrame func_82836_z(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getFrame();}
        public static net.minecraft.network.chat.Component func_151000_E(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getDisplayName();}
        public static int func_190921_D(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getPopTime();}
        public static int func_190916_E(net.minecraft.world.item.ItemStack o) throws Throwable {return o.getCount();}
    }

    public static final class world_item_ItemStack_S {
        public static net.minecraft.world.item.ItemStack field_190927_a() {return net.minecraft.world.item.ItemStack.EMPTY;}
        public static boolean func_77989_b(net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return net.minecraft.world.item.ItemStack.matches(a0, a1);}
    }

    public static final class world_item_Items_S {
        public static net.minecraft.world.item.Item field_190931_a() {return net.minecraft.world.item.Items.AIR;}
        public static net.minecraft.world.item.Item field_151033_d() {return net.minecraft.world.item.Items.FLINT_AND_STEEL;}
        public static net.minecraft.world.item.Item field_151034_e() {return net.minecraft.world.item.Items.APPLE;}
        public static net.minecraft.world.item.Item field_151031_f() {return net.minecraft.world.item.Items.BOW;}
        public static net.minecraft.world.item.Item field_151032_g() {return net.minecraft.world.item.Items.ARROW;}
        public static net.minecraft.world.item.Item field_151044_h() {return net.minecraft.world.item.Items.COAL;}
        public static net.minecraft.world.item.Item field_151045_i() {return net.minecraft.world.item.Items.DIAMOND;}
        public static net.minecraft.world.item.Item field_151042_j() {return net.minecraft.world.item.Items.IRON_INGOT;}
        public static net.minecraft.world.item.Item field_151043_k() {return net.minecraft.world.item.Items.GOLD_INGOT;}
        public static net.minecraft.world.item.Item field_151041_m() {return net.minecraft.world.item.Items.WOODEN_SWORD;}
        public static net.minecraft.world.item.Item field_151038_n() {return net.minecraft.world.item.Items.WOODEN_SHOVEL;}
        public static net.minecraft.world.item.Item field_151039_o() {return net.minecraft.world.item.Items.WOODEN_PICKAXE;}
        public static net.minecraft.world.item.Item field_151053_p() {return net.minecraft.world.item.Items.WOODEN_AXE;}
        public static net.minecraft.world.item.Item field_151017_I() {return net.minecraft.world.item.Items.WOODEN_HOE;}
        public static net.minecraft.world.item.Item field_151052_q() {return net.minecraft.world.item.Items.STONE_SWORD;}
        public static net.minecraft.world.item.Item field_151051_r() {return net.minecraft.world.item.Items.STONE_SHOVEL;}
        public static net.minecraft.world.item.Item field_151050_s() {return net.minecraft.world.item.Items.STONE_PICKAXE;}
        public static net.minecraft.world.item.Item field_151049_t() {return net.minecraft.world.item.Items.STONE_AXE;}
        public static net.minecraft.world.item.Item field_151018_J() {return net.minecraft.world.item.Items.STONE_HOE;}
        public static net.minecraft.world.item.Item field_151010_B() {return net.minecraft.world.item.Items.GOLDEN_SWORD;}
        public static net.minecraft.world.item.Item field_151011_C() {return net.minecraft.world.item.Items.GOLDEN_SHOVEL;}
        public static net.minecraft.world.item.Item field_151005_D() {return net.minecraft.world.item.Items.GOLDEN_PICKAXE;}
        public static net.minecraft.world.item.Item field_151006_E() {return net.minecraft.world.item.Items.GOLDEN_AXE;}
        public static net.minecraft.world.item.Item field_151013_M() {return net.minecraft.world.item.Items.GOLDEN_HOE;}
        public static net.minecraft.world.item.Item field_151040_l() {return net.minecraft.world.item.Items.IRON_SWORD;}
        public static net.minecraft.world.item.Item field_151037_a() {return net.minecraft.world.item.Items.IRON_SHOVEL;}
        public static net.minecraft.world.item.Item field_151035_b() {return net.minecraft.world.item.Items.IRON_PICKAXE;}
        public static net.minecraft.world.item.Item field_151036_c() {return net.minecraft.world.item.Items.IRON_AXE;}
        public static net.minecraft.world.item.Item field_151019_K() {return net.minecraft.world.item.Items.IRON_HOE;}
        public static net.minecraft.world.item.Item field_151048_u() {return net.minecraft.world.item.Items.DIAMOND_SWORD;}
        public static net.minecraft.world.item.Item field_151047_v() {return net.minecraft.world.item.Items.DIAMOND_SHOVEL;}
        public static net.minecraft.world.item.Item field_151046_w() {return net.minecraft.world.item.Items.DIAMOND_PICKAXE;}
        public static net.minecraft.world.item.Item field_151056_x() {return net.minecraft.world.item.Items.DIAMOND_AXE;}
        public static net.minecraft.world.item.Item field_151012_L() {return net.minecraft.world.item.Items.DIAMOND_HOE;}
        public static net.minecraft.world.item.Item field_151055_y() {return net.minecraft.world.item.Items.STICK;}
        public static net.minecraft.world.item.Item field_151054_z() {return net.minecraft.world.item.Items.BOWL;}
        public static net.minecraft.world.item.Item field_151009_A() {return net.minecraft.world.item.Items.MUSHROOM_STEW;}
        public static net.minecraft.world.item.Item field_151007_F() {return net.minecraft.world.item.Items.STRING;}
        public static net.minecraft.world.item.Item field_151008_G() {return net.minecraft.world.item.Items.FEATHER;}
        public static net.minecraft.world.item.Item field_151016_H() {return net.minecraft.world.item.Items.GUNPOWDER;}
        public static net.minecraft.world.item.Item field_151014_N() {return net.minecraft.world.item.Items.WHEAT_SEEDS;}
        public static net.minecraft.world.item.Item field_151015_O() {return net.minecraft.world.item.Items.WHEAT;}
        public static net.minecraft.world.item.Item field_151025_P() {return net.minecraft.world.item.Items.BREAD;}
        public static net.minecraft.world.item.Item field_151024_Q() {return net.minecraft.world.item.Items.LEATHER_HELMET;}
        public static net.minecraft.world.item.Item field_151027_R() {return net.minecraft.world.item.Items.LEATHER_CHESTPLATE;}
        public static net.minecraft.world.item.Item field_151026_S() {return net.minecraft.world.item.Items.LEATHER_LEGGINGS;}
        public static net.minecraft.world.item.Item field_151021_T() {return net.minecraft.world.item.Items.LEATHER_BOOTS;}
        public static net.minecraft.world.item.Item field_151020_U() {return net.minecraft.world.item.Items.CHAINMAIL_HELMET;}
        public static net.minecraft.world.item.Item field_151023_V() {return net.minecraft.world.item.Items.CHAINMAIL_CHESTPLATE;}
        public static net.minecraft.world.item.Item field_151022_W() {return net.minecraft.world.item.Items.CHAINMAIL_LEGGINGS;}
        public static net.minecraft.world.item.Item field_151029_X() {return net.minecraft.world.item.Items.CHAINMAIL_BOOTS;}
        public static net.minecraft.world.item.Item field_151028_Y() {return net.minecraft.world.item.Items.IRON_HELMET;}
        public static net.minecraft.world.item.Item field_151030_Z() {return net.minecraft.world.item.Items.IRON_CHESTPLATE;}
        public static net.minecraft.world.item.Item field_151165_aa() {return net.minecraft.world.item.Items.IRON_LEGGINGS;}
        public static net.minecraft.world.item.Item field_151167_ab() {return net.minecraft.world.item.Items.IRON_BOOTS;}
        public static net.minecraft.world.item.Item field_151161_ac() {return net.minecraft.world.item.Items.DIAMOND_HELMET;}
        public static net.minecraft.world.item.Item field_151163_ad() {return net.minecraft.world.item.Items.DIAMOND_CHESTPLATE;}
        public static net.minecraft.world.item.Item field_151173_ae() {return net.minecraft.world.item.Items.DIAMOND_LEGGINGS;}
        public static net.minecraft.world.item.Item field_151175_af() {return net.minecraft.world.item.Items.DIAMOND_BOOTS;}
        public static net.minecraft.world.item.Item field_151169_ag() {return net.minecraft.world.item.Items.GOLDEN_HELMET;}
        public static net.minecraft.world.item.Item field_151171_ah() {return net.minecraft.world.item.Items.GOLDEN_CHESTPLATE;}
        public static net.minecraft.world.item.Item field_151149_ai() {return net.minecraft.world.item.Items.GOLDEN_LEGGINGS;}
        public static net.minecraft.world.item.Item field_151151_aj() {return net.minecraft.world.item.Items.GOLDEN_BOOTS;}
        public static net.minecraft.world.item.Item field_151145_ak() {return net.minecraft.world.item.Items.FLINT;}
        public static net.minecraft.world.item.Item field_151147_al() {return net.minecraft.world.item.Items.PORKCHOP;}
        public static net.minecraft.world.item.Item field_151157_am() {return net.minecraft.world.item.Items.COOKED_PORKCHOP;}
        public static net.minecraft.world.item.Item field_151159_an() {return net.minecraft.world.item.Items.PAINTING;}
        public static net.minecraft.world.item.Item field_151153_ao() {return net.minecraft.world.item.Items.GOLDEN_APPLE;}
        public static net.minecraft.world.item.Item field_151133_ar() {return net.minecraft.world.item.Items.BUCKET;}
        public static net.minecraft.world.item.Item field_151131_as() {return net.minecraft.world.item.Items.WATER_BUCKET;}
        public static net.minecraft.world.item.Item field_151129_at() {return net.minecraft.world.item.Items.LAVA_BUCKET;}
        public static net.minecraft.world.item.Item field_151143_au() {return net.minecraft.world.item.Items.MINECART;}
        public static net.minecraft.world.item.Item field_151141_av() {return net.minecraft.world.item.Items.SADDLE;}
        public static net.minecraft.world.item.Item field_151137_ax() {return net.minecraft.world.item.Items.REDSTONE;}
        public static net.minecraft.world.item.Item field_151126_ay() {return net.minecraft.world.item.Items.SNOWBALL;}
        public static net.minecraft.world.item.Item field_151124_az() {return net.minecraft.world.item.Items.OAK_BOAT;}
        public static net.minecraft.world.item.Item field_151116_aA() {return net.minecraft.world.item.Items.LEATHER;}
        public static net.minecraft.world.item.Item field_151117_aB() {return net.minecraft.world.item.Items.MILK_BUCKET;}
        public static net.minecraft.world.item.Item field_151118_aC() {return net.minecraft.world.item.Items.BRICK;}
        public static net.minecraft.world.item.Item field_151119_aD() {return net.minecraft.world.item.Items.CLAY_BALL;}
        public static net.minecraft.world.item.Item field_151121_aF() {return net.minecraft.world.item.Items.PAPER;}
        public static net.minecraft.world.item.Item field_151122_aG() {return net.minecraft.world.item.Items.BOOK;}
        public static net.minecraft.world.item.Item field_151123_aH() {return net.minecraft.world.item.Items.SLIME_BALL;}
        public static net.minecraft.world.item.Item field_151108_aI() {return net.minecraft.world.item.Items.CHEST_MINECART;}
        public static net.minecraft.world.item.Item field_151109_aJ() {return net.minecraft.world.item.Items.FURNACE_MINECART;}
        public static net.minecraft.world.item.Item field_151110_aK() {return net.minecraft.world.item.Items.EGG;}
        public static net.minecraft.world.item.Item field_151111_aL() {return net.minecraft.world.item.Items.COMPASS;}
        public static net.minecraft.world.item.Item field_151112_aM() {return net.minecraft.world.item.Items.FISHING_ROD;}
        public static net.minecraft.world.item.Item field_151113_aN() {return net.minecraft.world.item.Items.CLOCK;}
        public static net.minecraft.world.item.Item field_151114_aO() {return net.minecraft.world.item.Items.GLOWSTONE_DUST;}
        public static net.minecraft.world.item.Item field_151103_aS() {return net.minecraft.world.item.Items.BONE;}
        public static net.minecraft.world.item.Item field_151102_aT() {return net.minecraft.world.item.Items.SUGAR;}
        public static net.minecraft.world.item.Item field_151106_aX() {return net.minecraft.world.item.Items.COOKIE;}
        public static net.minecraft.world.item.Item field_151098_aY() {return net.minecraft.world.item.Items.FILLED_MAP;}
        public static net.minecraft.world.item.Item field_151097_aZ() {return net.minecraft.world.item.Items.SHEARS;}
        public static net.minecraft.world.item.Item field_151127_ba() {return net.minecraft.world.item.Items.MELON_SLICE;}
        public static net.minecraft.world.item.Item field_151080_bb() {return net.minecraft.world.item.Items.PUMPKIN_SEEDS;}
        public static net.minecraft.world.item.Item field_151081_bc() {return net.minecraft.world.item.Items.MELON_SEEDS;}
        public static net.minecraft.world.item.Item field_151082_bd() {return net.minecraft.world.item.Items.BEEF;}
        public static net.minecraft.world.item.Item field_151083_be() {return net.minecraft.world.item.Items.COOKED_BEEF;}
        public static net.minecraft.world.item.Item field_151076_bf() {return net.minecraft.world.item.Items.CHICKEN;}
        public static net.minecraft.world.item.Item field_151077_bg() {return net.minecraft.world.item.Items.COOKED_CHICKEN;}
        public static net.minecraft.world.item.Item field_151078_bh() {return net.minecraft.world.item.Items.ROTTEN_FLESH;}
        public static net.minecraft.world.item.Item field_151079_bi() {return net.minecraft.world.item.Items.ENDER_PEARL;}
        public static net.minecraft.world.item.Item field_151072_bj() {return net.minecraft.world.item.Items.BLAZE_ROD;}
        public static net.minecraft.world.item.Item field_151073_bk() {return net.minecraft.world.item.Items.GHAST_TEAR;}
        public static net.minecraft.world.item.Item field_151074_bl() {return net.minecraft.world.item.Items.GOLD_NUGGET;}
        public static net.minecraft.world.item.Item field_151075_bm() {return net.minecraft.world.item.Items.NETHER_WART;}
        public static net.minecraft.world.item.Item field_151068_bn() {return net.minecraft.world.item.Items.POTION;}
        public static net.minecraft.world.item.Item field_151069_bo() {return net.minecraft.world.item.Items.GLASS_BOTTLE;}
        public static net.minecraft.world.item.Item field_151070_bp() {return net.minecraft.world.item.Items.SPIDER_EYE;}
        public static net.minecraft.world.item.Item field_151071_bq() {return net.minecraft.world.item.Items.FERMENTED_SPIDER_EYE;}
        public static net.minecraft.world.item.Item field_151065_br() {return net.minecraft.world.item.Items.BLAZE_POWDER;}
        public static net.minecraft.world.item.Item field_151064_bs() {return net.minecraft.world.item.Items.MAGMA_CREAM;}
        public static net.minecraft.world.item.Item field_151061_bv() {return net.minecraft.world.item.Items.ENDER_EYE;}
        public static net.minecraft.world.item.Item field_151060_bw() {return net.minecraft.world.item.Items.GLISTERING_MELON_SLICE;}
        public static net.minecraft.world.item.Item field_151062_by() {return net.minecraft.world.item.Items.EXPERIENCE_BOTTLE;}
        public static net.minecraft.world.item.Item field_151059_bz() {return net.minecraft.world.item.Items.FIRE_CHARGE;}
        public static net.minecraft.world.item.Item field_151099_bA() {return net.minecraft.world.item.Items.WRITABLE_BOOK;}
        public static net.minecraft.world.item.Item field_151164_bB() {return net.minecraft.world.item.Items.WRITTEN_BOOK;}
        public static net.minecraft.world.item.Item field_151166_bC() {return net.minecraft.world.item.Items.EMERALD;}
        public static net.minecraft.world.item.Item field_151160_bD() {return net.minecraft.world.item.Items.ITEM_FRAME;}
        public static net.minecraft.world.item.Item field_151172_bF() {return net.minecraft.world.item.Items.CARROT;}
        public static net.minecraft.world.item.Item field_151174_bG() {return net.minecraft.world.item.Items.POTATO;}
        public static net.minecraft.world.item.Item field_151168_bH() {return net.minecraft.world.item.Items.BAKED_POTATO;}
        public static net.minecraft.world.item.Item field_151170_bI() {return net.minecraft.world.item.Items.POISONOUS_POTATO;}
        public static net.minecraft.world.item.Item field_151148_bJ() {return net.minecraft.world.item.Items.MAP;}
        public static net.minecraft.world.item.Item field_151150_bK() {return net.minecraft.world.item.Items.GOLDEN_CARROT;}
        public static net.minecraft.world.item.Item field_151146_bM() {return net.minecraft.world.item.Items.CARROT_ON_A_STICK;}
        public static net.minecraft.world.item.Item field_151156_bN() {return net.minecraft.world.item.Items.NETHER_STAR;}
        public static net.minecraft.world.item.Item field_151158_bO() {return net.minecraft.world.item.Items.PUMPKIN_PIE;}
        public static net.minecraft.world.item.Item field_151134_bR() {return net.minecraft.world.item.Items.ENCHANTED_BOOK;}
        public static net.minecraft.world.item.Item field_151128_bU() {return net.minecraft.world.item.Items.QUARTZ;}
        public static net.minecraft.world.item.Item field_151142_bV() {return net.minecraft.world.item.Items.TNT_MINECART;}
        public static net.minecraft.world.item.Item field_151140_bW() {return net.minecraft.world.item.Items.HOPPER_MINECART;}
        public static net.minecraft.world.item.Item field_179562_cC() {return net.minecraft.world.item.Items.PRISMARINE_SHARD;}
        public static net.minecraft.world.item.Item field_179563_cD() {return net.minecraft.world.item.Items.PRISMARINE_CRYSTALS;}
        public static net.minecraft.world.item.Item field_179558_bo() {return net.minecraft.world.item.Items.RABBIT;}
        public static net.minecraft.world.item.Item field_179559_bp() {return net.minecraft.world.item.Items.COOKED_RABBIT;}
        public static net.minecraft.world.item.Item field_179560_bq() {return net.minecraft.world.item.Items.RABBIT_STEW;}
        public static net.minecraft.world.item.Item field_179556_br() {return net.minecraft.world.item.Items.RABBIT_FOOT;}
        public static net.minecraft.world.item.Item field_179555_bs() {return net.minecraft.world.item.Items.RABBIT_HIDE;}
        public static net.minecraft.world.item.Item field_179565_cj() {return net.minecraft.world.item.Items.ARMOR_STAND;}
        public static net.minecraft.world.item.Item field_151138_bX() {return net.minecraft.world.item.Items.IRON_HORSE_ARMOR;}
        public static net.minecraft.world.item.Item field_151136_bY() {return net.minecraft.world.item.Items.GOLDEN_HORSE_ARMOR;}
        public static net.minecraft.world.item.Item field_151125_bZ() {return net.minecraft.world.item.Items.DIAMOND_HORSE_ARMOR;}
        public static net.minecraft.world.item.Item field_151058_ca() {return net.minecraft.world.item.Items.LEAD;}
        public static net.minecraft.world.item.Item field_151057_cb() {return net.minecraft.world.item.Items.NAME_TAG;}
        public static net.minecraft.world.item.Item field_151095_cc() {return net.minecraft.world.item.Items.COMMAND_BLOCK_MINECART;}
        public static net.minecraft.world.item.Item field_179561_bm() {return net.minecraft.world.item.Items.MUTTON;}
        public static net.minecraft.world.item.Item field_179557_bn() {return net.minecraft.world.item.Items.COOKED_MUTTON;}
        public static net.minecraft.world.item.Item field_185158_cP() {return net.minecraft.world.item.Items.END_CRYSTAL;}
        public static net.minecraft.world.item.Item field_185161_cS() {return net.minecraft.world.item.Items.CHORUS_FRUIT;}
        public static net.minecraft.world.item.Item field_185162_cT() {return net.minecraft.world.item.Items.POPPED_CHORUS_FRUIT;}
        public static net.minecraft.world.item.Item field_185164_cV() {return net.minecraft.world.item.Items.BEETROOT;}
        public static net.minecraft.world.item.Item field_185163_cU() {return net.minecraft.world.item.Items.BEETROOT_SEEDS;}
        public static net.minecraft.world.item.Item field_185165_cW() {return net.minecraft.world.item.Items.BEETROOT_SOUP;}
        public static net.minecraft.world.item.Item field_185157_bK() {return net.minecraft.world.item.Items.DRAGON_BREATH;}
        public static net.minecraft.world.item.Item field_185155_bH() {return net.minecraft.world.item.Items.SPLASH_POTION;}
        public static net.minecraft.world.item.Item field_185166_h() {return net.minecraft.world.item.Items.SPECTRAL_ARROW;}
        public static net.minecraft.world.item.Item field_185167_i() {return net.minecraft.world.item.Items.TIPPED_ARROW;}
        public static net.minecraft.world.item.Item field_185156_bI() {return net.minecraft.world.item.Items.LINGERING_POTION;}
        public static net.minecraft.world.item.Item field_185159_cQ() {return net.minecraft.world.item.Items.SHIELD;}
        public static net.minecraft.world.item.Item field_185160_cR() {return net.minecraft.world.item.Items.ELYTRA;}
        public static net.minecraft.world.item.Item field_185150_aH() {return net.minecraft.world.item.Items.SPRUCE_BOAT;}
        public static net.minecraft.world.item.Item field_185151_aI() {return net.minecraft.world.item.Items.BIRCH_BOAT;}
        public static net.minecraft.world.item.Item field_185152_aJ() {return net.minecraft.world.item.Items.JUNGLE_BOAT;}
        public static net.minecraft.world.item.Item field_185153_aK() {return net.minecraft.world.item.Items.ACACIA_BOAT;}
        public static net.minecraft.world.item.Item field_185154_aL() {return net.minecraft.world.item.Items.DARK_OAK_BOAT;}
        public static net.minecraft.world.item.Item field_190929_cY() {return net.minecraft.world.item.Items.TOTEM_OF_UNDYING;}
        public static net.minecraft.world.item.Item field_190930_cZ() {return net.minecraft.world.item.Items.SHULKER_SHELL;}
        public static net.minecraft.world.item.Item field_191525_da() {return net.minecraft.world.item.Items.IRON_NUGGET;}
        public static net.minecraft.world.item.Item field_192397_db() {return net.minecraft.world.item.Items.KNOWLEDGE_BOOK;}
    }

    public static final class world_item_KnowledgeBookItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.KnowledgeBookItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_LingeringPotionItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.LingeringPotionItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_MapItem {
        public static void func_77663_a(net.minecraft.world.item.MapItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.Entity a2, int a3, boolean a4) throws Throwable {o.inventoryTick(a0, a1, a2, a3, a4);}
        public static net.minecraft.network.protocol.Packet func_150911_c(net.minecraft.world.item.MapItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.player.Player a2) throws Throwable {return o.getUpdatePacket(a0, a1, a2);}
        public static void func_77872_a(net.minecraft.world.item.MapItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.Entity a1, net.minecraft.world.level.saveddata.maps.MapItemSavedData a2) throws Throwable {o.update(a0, a1, a2);}
    }

    public static final class world_item_MilkBucketItem {
        public static net.minecraft.world.item.ItemStack func_77654_b(net.minecraft.world.item.MilkBucketItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.finishUsingItem(a0, a1, a2);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.MilkBucketItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.MilkBucketItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_NameTagItem {
        public static net.minecraft.world.InteractionResult func_111207_a(net.minecraft.world.item.NameTagItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.entity.LivingEntity a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.interactLivingEntity(a0, a1, a2, a3);}
    }

    public static final class world_item_PotionItem {
        public static net.minecraft.world.item.ItemStack func_77654_b(net.minecraft.world.item.PotionItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.finishUsingItem(a0, a1, a2);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.PotionItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static java.lang.String func_77667_c(net.minecraft.world.item.PotionItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getDescriptionId(a0);}
        public static net.minecraft.world.item.ItemStack func_190903_i(net.minecraft.world.item.PotionItem o) throws Throwable {return o.getDefaultInstance();}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.PotionItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_ProjectileWeaponItem {
        public static int func_77619_b(net.minecraft.world.item.ProjectileWeaponItem o) throws Throwable {return o.getEnchantmentValue();}
    }

    public static final class world_item_SaddleItem {
        public static net.minecraft.world.InteractionResult func_111207_a(net.minecraft.world.item.SaddleItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.entity.LivingEntity a2, net.minecraft.world.InteractionHand a3) throws Throwable {return o.interactLivingEntity(a0, a1, a2, a3);}
    }

    public static final class world_item_ShearsItem {
        public static boolean func_179218_a(net.minecraft.world.item.ShearsItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.core.BlockPos a3, net.minecraft.world.entity.LivingEntity a4) throws Throwable {return o.mineBlock(a0, a1, a2, a3, a4);}
    }

    public static final class world_item_ShieldItem {
        public static boolean func_82789_a(net.minecraft.world.item.ShieldItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.isValidRepairItem(a0, a1);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.ShieldItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static java.lang.String func_77667_c(net.minecraft.world.item.ShieldItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getDescriptionId(a0);}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.ShieldItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_SnowballItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.SnowballItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_SpawnEggItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.SpawnEggItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_SplashPotionItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.SplashPotionItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_SuspiciousStewItem {
        public static net.minecraft.world.item.ItemStack func_77654_b(net.minecraft.world.item.SuspiciousStewItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.finishUsingItem(a0, a1, a2);}
    }

    public static final class world_item_SwordItem {
        public static boolean func_77644_a(net.minecraft.world.item.SwordItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.LivingEntity a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.hurtEnemy(a0, a1, a2);}
    }

    public static final class world_item_ThrowablePotionItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.ThrowablePotionItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_TieredItem {
        public static boolean func_82789_a(net.minecraft.world.item.TieredItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.isValidRepairItem(a0, a1);}
        public static int func_77619_b(net.minecraft.world.item.TieredItem o) throws Throwable {return o.getEnchantmentValue();}
    }

    public static final class world_item_TippedArrowItem {
        public static java.lang.String func_77667_c(net.minecraft.world.item.TippedArrowItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getDescriptionId(a0);}
        public static net.minecraft.world.item.ItemStack func_190903_i(net.minecraft.world.item.TippedArrowItem o) throws Throwable {return o.getDefaultInstance();}
    }

    public static final class world_item_TooltipFlag {
        public static boolean func_194127_a(net.minecraft.world.item.TooltipFlag o) throws Throwable {return o.isAdvanced();}
    }

    public static final class world_item_TooltipFlag_Default {
        public static boolean func_194127_a(net.minecraft.world.item.TooltipFlag.Default o) throws Throwable {return o.isAdvanced();}
    }

    public static final class world_item_TridentItem {
        public static boolean func_77644_a(net.minecraft.world.item.TridentItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.entity.LivingEntity a1, net.minecraft.world.entity.LivingEntity a2) throws Throwable {return o.hurtEnemy(a0, a1, a2);}
        public static void func_77615_a(net.minecraft.world.item.TridentItem o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.level.Level a1, net.minecraft.world.entity.LivingEntity a2, int a3) throws Throwable {o.releaseUsing(a0, a1, a2, a3);}
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.TridentItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
        public static int func_77619_b(net.minecraft.world.item.TridentItem o) throws Throwable {return o.getEnchantmentValue();}
        public static net.minecraft.world.item.UseAnim func_77661_b(net.minecraft.world.item.TridentItem o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.getUseAnimation(a0);}
    }

    public static final class world_item_WritableBookItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.WritableBookItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_WrittenBookItem {
        public static net.minecraft.world.InteractionResultHolder func_77659_a(net.minecraft.world.item.WrittenBookItem o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.world.InteractionHand a2) throws Throwable {return o.use(a0, a1, a2);}
    }

    public static final class world_item_alchemy_Potion {
        public static java.util.List func_185170_a(net.minecraft.world.item.alchemy.Potion o) throws Throwable {return o.getEffects();}
        public static boolean func_185172_c(net.minecraft.world.item.alchemy.Potion o) throws Throwable {return o.hasInstantEffects();}
    }

    public static final class world_item_alchemy_PotionBrewing {
        public static boolean func_185205_a(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isIngredient(a0);}
        public static boolean func_185208_a(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.hasMix(a0, a1);}
        public static boolean func_185203_b(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isContainerIngredient(a0);}
        public static boolean func_185206_b(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.hasContainerMix(a0, a1);}
        public static boolean func_185211_c(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.isPotionIngredient(a0);}
        public static boolean func_185209_c(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.hasPotionMix(a0, a1);}
        public static net.minecraft.world.item.ItemStack func_185212_d(net.minecraft.world.item.alchemy.PotionBrewing o, net.minecraft.world.item.ItemStack a0, net.minecraft.world.item.ItemStack a1) throws Throwable {return o.mix(a0, a1);}
    }

    public static final class world_item_alchemy_Potions_S {
        public static net.minecraft.core.Holder field_185230_b() {return net.minecraft.world.item.alchemy.Potions.WATER;}
        public static net.minecraft.core.Holder field_185231_c() {return net.minecraft.world.item.alchemy.Potions.MUNDANE;}
        public static net.minecraft.core.Holder field_185232_d() {return net.minecraft.world.item.alchemy.Potions.THICK;}
        public static net.minecraft.core.Holder field_185233_e() {return net.minecraft.world.item.alchemy.Potions.AWKWARD;}
        public static net.minecraft.core.Holder field_185234_f() {return net.minecraft.world.item.alchemy.Potions.NIGHT_VISION;}
        public static net.minecraft.core.Holder field_185235_g() {return net.minecraft.world.item.alchemy.Potions.LONG_NIGHT_VISION;}
        public static net.minecraft.core.Holder field_185236_h() {return net.minecraft.world.item.alchemy.Potions.INVISIBILITY;}
        public static net.minecraft.core.Holder field_185237_i() {return net.minecraft.world.item.alchemy.Potions.LONG_INVISIBILITY;}
        public static net.minecraft.core.Holder field_185238_j() {return net.minecraft.world.item.alchemy.Potions.LEAPING;}
        public static net.minecraft.core.Holder field_185239_k() {return net.minecraft.world.item.alchemy.Potions.LONG_LEAPING;}
        public static net.minecraft.core.Holder field_185240_l() {return net.minecraft.world.item.alchemy.Potions.STRONG_LEAPING;}
        public static net.minecraft.core.Holder field_185241_m() {return net.minecraft.world.item.alchemy.Potions.FIRE_RESISTANCE;}
        public static net.minecraft.core.Holder field_185242_n() {return net.minecraft.world.item.alchemy.Potions.LONG_FIRE_RESISTANCE;}
        public static net.minecraft.core.Holder field_185243_o() {return net.minecraft.world.item.alchemy.Potions.SWIFTNESS;}
        public static net.minecraft.core.Holder field_185244_p() {return net.minecraft.world.item.alchemy.Potions.LONG_SWIFTNESS;}
        public static net.minecraft.core.Holder field_185245_q() {return net.minecraft.world.item.alchemy.Potions.STRONG_SWIFTNESS;}
        public static net.minecraft.core.Holder field_185246_r() {return net.minecraft.world.item.alchemy.Potions.SLOWNESS;}
        public static net.minecraft.core.Holder field_185247_s() {return net.minecraft.world.item.alchemy.Potions.LONG_SLOWNESS;}
        public static net.minecraft.core.Holder field_185248_t() {return net.minecraft.world.item.alchemy.Potions.WATER_BREATHING;}
        public static net.minecraft.core.Holder field_185249_u() {return net.minecraft.world.item.alchemy.Potions.LONG_WATER_BREATHING;}
        public static net.minecraft.core.Holder field_185250_v() {return net.minecraft.world.item.alchemy.Potions.HEALING;}
        public static net.minecraft.core.Holder field_185251_w() {return net.minecraft.world.item.alchemy.Potions.STRONG_HEALING;}
        public static net.minecraft.core.Holder field_185252_x() {return net.minecraft.world.item.alchemy.Potions.HARMING;}
        public static net.minecraft.core.Holder field_185253_y() {return net.minecraft.world.item.alchemy.Potions.STRONG_HARMING;}
        public static net.minecraft.core.Holder field_185254_z() {return net.minecraft.world.item.alchemy.Potions.POISON;}
        public static net.minecraft.core.Holder field_185218_A() {return net.minecraft.world.item.alchemy.Potions.LONG_POISON;}
        public static net.minecraft.core.Holder field_185219_B() {return net.minecraft.world.item.alchemy.Potions.STRONG_POISON;}
        public static net.minecraft.core.Holder field_185220_C() {return net.minecraft.world.item.alchemy.Potions.REGENERATION;}
        public static net.minecraft.core.Holder field_185221_D() {return net.minecraft.world.item.alchemy.Potions.LONG_REGENERATION;}
        public static net.minecraft.core.Holder field_185222_E() {return net.minecraft.world.item.alchemy.Potions.STRONG_REGENERATION;}
        public static net.minecraft.core.Holder field_185223_F() {return net.minecraft.world.item.alchemy.Potions.STRENGTH;}
        public static net.minecraft.core.Holder field_185224_G() {return net.minecraft.world.item.alchemy.Potions.LONG_STRENGTH;}
        public static net.minecraft.core.Holder field_185225_H() {return net.minecraft.world.item.alchemy.Potions.STRONG_STRENGTH;}
        public static net.minecraft.core.Holder field_185226_I() {return net.minecraft.world.item.alchemy.Potions.WEAKNESS;}
        public static net.minecraft.core.Holder field_185227_J() {return net.minecraft.world.item.alchemy.Potions.LONG_WEAKNESS;}
    }

    public static final class world_item_enchantment_Enchantment {
        public static int func_77325_b(net.minecraft.world.item.enchantment.Enchantment o) throws Throwable {return o.getMaxLevel();}
        public static int func_77321_a(net.minecraft.world.item.enchantment.Enchantment o, int a0) throws Throwable {return o.getMinCost(a0);}
        public static boolean func_92089_a(net.minecraft.world.item.enchantment.Enchantment o, net.minecraft.world.item.ItemStack a0) throws Throwable {return o.canEnchant(a0);}
        public static int func_77319_d(net.minecraft.world.item.enchantment.Enchantment o) throws Throwable {return o.getMinLevel();}
    }

    public static final class world_item_enchantment_EnchantmentHelper_S {
        public static void func_185282_a(java.util.List a0, net.minecraft.world.item.enchantment.EnchantmentInstance a1) throws Throwable {net.minecraft.world.item.enchantment.EnchantmentHelper.filterCompatibleEnchantments(a0, a1);}
    }

    public static final class world_item_enchantment_EnchantmentInstance {
        public static net.minecraft.core.Holder field_76302_b(net.minecraft.world.item.enchantment.EnchantmentInstance o) {return o.enchantment;}
        public static int field_76303_c(net.minecraft.world.item.enchantment.EnchantmentInstance o) {return o.level;}
    }

    public static final class world_item_enchantment_Enchantments_S {
        public static net.minecraft.resources.ResourceKey field_77329_d() {return net.minecraft.world.item.enchantment.Enchantments.FIRE_PROTECTION;}
        public static net.minecraft.resources.ResourceKey field_185297_d() {return net.minecraft.world.item.enchantment.Enchantments.BLAST_PROTECTION;}
        public static net.minecraft.resources.ResourceKey field_180308_g() {return net.minecraft.world.item.enchantment.Enchantments.PROJECTILE_PROTECTION;}
        public static net.minecraft.resources.ResourceKey field_185298_f() {return net.minecraft.world.item.enchantment.Enchantments.RESPIRATION;}
        public static net.minecraft.resources.ResourceKey field_185299_g() {return net.minecraft.world.item.enchantment.Enchantments.AQUA_AFFINITY;}
        public static net.minecraft.resources.ResourceKey field_92091_k() {return net.minecraft.world.item.enchantment.Enchantments.THORNS;}
        public static net.minecraft.resources.ResourceKey field_185300_i() {return net.minecraft.world.item.enchantment.Enchantments.DEPTH_STRIDER;}
        public static net.minecraft.resources.ResourceKey field_185301_j() {return net.minecraft.world.item.enchantment.Enchantments.FROST_WALKER;}
        public static net.minecraft.resources.ResourceKey field_190941_k() {return net.minecraft.world.item.enchantment.Enchantments.BINDING_CURSE;}
        public static net.minecraft.resources.ResourceKey field_185302_k() {return net.minecraft.world.item.enchantment.Enchantments.SHARPNESS;}
        public static net.minecraft.resources.ResourceKey field_185303_l() {return net.minecraft.world.item.enchantment.Enchantments.SMITE;}
        public static net.minecraft.resources.ResourceKey field_180312_n() {return net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS;}
        public static net.minecraft.resources.ResourceKey field_180313_o() {return net.minecraft.world.item.enchantment.Enchantments.KNOCKBACK;}
        public static net.minecraft.resources.ResourceKey field_77334_n() {return net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT;}
        public static net.minecraft.resources.ResourceKey field_191530_r() {return net.minecraft.world.item.enchantment.Enchantments.SWEEPING_EDGE;}
        public static net.minecraft.resources.ResourceKey field_185306_r() {return net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH;}
        public static net.minecraft.resources.ResourceKey field_185307_s() {return net.minecraft.world.item.enchantment.Enchantments.UNBREAKING;}
        public static net.minecraft.resources.ResourceKey field_185296_A() {return net.minecraft.world.item.enchantment.Enchantments.MENDING;}
        public static net.minecraft.resources.ResourceKey field_190940_C() {return net.minecraft.world.item.enchantment.Enchantments.VANISHING_CURSE;}
    }

    public static final class world_item_trading_Merchant {
        public static void func_70932_a_(net.minecraft.world.item.trading.Merchant o, net.minecraft.world.entity.player.Player a0) throws Throwable {o.setTradingPlayer(a0);}
        public static void func_110297_a_(net.minecraft.world.item.trading.Merchant o, net.minecraft.world.item.ItemStack a0) throws Throwable {o.notifyTradeUpdated(a0);}
        public static net.minecraft.world.entity.player.Player func_70931_l_(net.minecraft.world.item.trading.Merchant o) throws Throwable {return o.getTradingPlayer();}
    }

    public static final class world_level_BaseCommandBlock {
        public static void func_184167_a(net.minecraft.world.level.BaseCommandBlock o, int a0) throws Throwable {o.setSuccessCount(a0);}
        public static net.minecraft.world.InteractionResult func_175574_a(net.minecraft.world.level.BaseCommandBlock o, net.minecraft.world.entity.player.Player a0) throws Throwable {return o.usedBy(a0);}
        public static boolean func_145755_a(net.minecraft.world.level.BaseCommandBlock o, net.minecraft.world.level.Level a0) throws Throwable {return o.performCommand(a0);}
        public static void func_145752_a(net.minecraft.world.level.BaseCommandBlock o, java.lang.String a0) throws Throwable {o.setCommand(a0);}
        public static void func_175573_a(net.minecraft.world.level.BaseCommandBlock o, boolean a0) throws Throwable {o.setTrackOutput(a0);}
        public static void func_145750_b(net.minecraft.world.level.BaseCommandBlock o, net.minecraft.network.chat.Component a0) throws Throwable {o.setLastOutput(a0);}
        public static void func_145756_e(net.minecraft.world.level.BaseCommandBlock o) throws Throwable {o.onUpdated();}
        public static int func_145760_g(net.minecraft.world.level.BaseCommandBlock o) throws Throwable {return o.getSuccessCount();}
        public static net.minecraft.network.chat.Component func_145749_h(net.minecraft.world.level.BaseCommandBlock o) throws Throwable {return o.getLastOutput();}
        public static java.lang.String func_145753_i(net.minecraft.world.level.BaseCommandBlock o) throws Throwable {return o.getCommand();}
        public static boolean func_175571_m(net.minecraft.world.level.BaseCommandBlock o) throws Throwable {return o.isTrackOutput();}
    }

    public static final class world_level_BaseSpawner {
        public static net.minecraft.nbt.CompoundTag func_189530_b(net.minecraft.world.level.BaseSpawner o, net.minecraft.nbt.CompoundTag a0) throws Throwable {return o.save(a0);}
        public static double func_177222_d(net.minecraft.world.level.BaseSpawner o) throws Throwable {return o.getSpin();}
        public static double func_177223_e(net.minecraft.world.level.BaseSpawner o) throws Throwable {return o.getoSpin();}
    }

    public static final class world_level_BlockGetter {
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.BlockGetter o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.BlockGetter o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_ChunkPos {
        public static int field_77276_a(net.minecraft.world.level.ChunkPos o) {return o.x;}
        public static int field_77275_b(net.minecraft.world.level.ChunkPos o) {return o.z;}
        public static net.minecraft.core.BlockPos func_180331_a(net.minecraft.world.level.ChunkPos o, int a0, int a1, int a2) throws Throwable {return o.getBlockAt(a0, a1, a2);}
        public static int func_180334_c(net.minecraft.world.level.ChunkPos o) throws Throwable {return o.getMinBlockX();}
        public static int func_180333_d(net.minecraft.world.level.ChunkPos o) throws Throwable {return o.getMinBlockZ();}
        public static int func_180332_e(net.minecraft.world.level.ChunkPos o) throws Throwable {return o.getMaxBlockX();}
        public static int func_180330_f(net.minecraft.world.level.ChunkPos o) throws Throwable {return o.getMaxBlockZ();}
    }

    public static final class world_level_ChunkPos_S {
        public static long func_77272_a(int a0, int a1) throws Throwable {return net.minecraft.world.level.ChunkPos.asLong(a0, a1);}
    }

    public static final class world_level_CollisionGetter {
        public static net.minecraft.world.level.border.WorldBorder func_175723_af(net.minecraft.world.level.CollisionGetter o) throws Throwable {return o.getWorldBorder();}
    }

    public static final class world_level_EmptyBlockGetter {
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.EmptyBlockGetter o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.EmptyBlockGetter o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_EntityGetter {
        public static net.minecraft.world.entity.player.Player func_190525_a(net.minecraft.world.level.EntityGetter o, double a0, double a1, double a2, double a3, java.util.function.Predicate a4) throws Throwable {return o.getNearestPlayer(a0, a1, a2, a3, a4);}
        public static java.util.List func_72839_b(net.minecraft.world.level.EntityGetter o, net.minecraft.world.entity.Entity a0, net.minecraft.world.phys.AABB a1) throws Throwable {return o.getEntities(a0, a1);}
        public static java.util.List func_175674_a(net.minecraft.world.level.EntityGetter o, net.minecraft.world.entity.Entity a0, net.minecraft.world.phys.AABB a1, java.util.function.Predicate a2) throws Throwable {return o.getEntities(a0, a1, a2);}
        public static java.util.List func_175647_a(net.minecraft.world.level.EntityGetter o, java.lang.Class a0, net.minecraft.world.phys.AABB a1, java.util.function.Predicate a2) throws Throwable {return o.getEntitiesOfClass(a0, a1, a2);}
    }

    public static final class world_level_Explosion {
        public static void func_77278_a(net.minecraft.world.level.Explosion o) throws Throwable {o.explode();}
        public static void func_77279_a(net.minecraft.world.level.Explosion o, boolean a0) throws Throwable {o.finalizeExplosion(a0);}
        public static java.util.Map func_77277_b(net.minecraft.world.level.Explosion o) throws Throwable {return o.getHitPlayers();}
        public static void func_180342_d(net.minecraft.world.level.Explosion o) throws Throwable {o.clearToBlow();}
        public static java.util.List func_180343_e(net.minecraft.world.level.Explosion o) throws Throwable {return o.getToBlow();}
    }

    public static final class world_level_FoliageColor_S {
        public static int func_77466_a() throws Throwable {return net.minecraft.world.level.FoliageColor.getEvergreenColor();}
        public static int func_77470_a(double a0, double a1) throws Throwable {return net.minecraft.world.level.FoliageColor.get(a0, a1);}
        public static void func_77467_a(int[] a0) throws Throwable {net.minecraft.world.level.FoliageColor.init(a0);}
        public static int func_77469_b() throws Throwable {return net.minecraft.world.level.FoliageColor.getBirchColor();}
        public static int func_77468_c() throws Throwable {return net.minecraft.world.level.FoliageColor.getDefaultColor();}
    }

    public static final class world_level_GameRules {
        public static net.minecraft.nbt.CompoundTag func_82770_a(net.minecraft.world.level.GameRules o) throws Throwable {return o.createTag();}
    }

    public static final class world_level_GameType {
        public static int func_77148_a(net.minecraft.world.level.GameType o) throws Throwable {return o.getId();}
        public static void func_77147_a(net.minecraft.world.level.GameType o, net.minecraft.world.entity.player.Abilities a0) throws Throwable {o.updatePlayerAbilities(a0);}
        public static java.lang.String func_77149_b(net.minecraft.world.level.GameType o) throws Throwable {return o.getName();}
        public static boolean func_82752_c(net.minecraft.world.level.GameType o) throws Throwable {return o.isBlockPlacingRestricted();}
        public static boolean func_77145_d(net.minecraft.world.level.GameType o) throws Throwable {return o.isCreative();}
        public static boolean func_77144_e(net.minecraft.world.level.GameType o) throws Throwable {return o.isSurvival();}
    }

    public static final class world_level_GameType_S {
        public static net.minecraft.world.level.GameType func_77146_a(int a0) throws Throwable {return net.minecraft.world.level.GameType.byId(a0);}
        public static net.minecraft.world.level.GameType func_77142_a(java.lang.String a0) throws Throwable {return net.minecraft.world.level.GameType.byName(a0);}
        public static net.minecraft.world.level.GameType func_185328_a(java.lang.String a0, net.minecraft.world.level.GameType a1) throws Throwable {return net.minecraft.world.level.GameType.byName(a0, a1);}
    }

    public static final class world_level_GrassColor_S {
        public static int func_77480_a(double a0, double a1) throws Throwable {return net.minecraft.world.level.GrassColor.get(a0, a1);}
        public static void func_77479_a(int[] a0) throws Throwable {net.minecraft.world.level.GrassColor.init(a0);}
    }

    public static final class world_level_Level {
        public static net.minecraft.util.RandomSource field_73012_v(net.minecraft.world.level.Level o) {return o.random;}
        public static boolean field_72995_K(net.minecraft.world.level.Level o) {return o.isClientSide;}
        public static void func_184134_a(net.minecraft.world.level.Level o, double a0, double a1, double a2, net.minecraft.sounds.SoundEvent a3, net.minecraft.sounds.SoundSource a4, float a5, float a6, boolean a7) throws Throwable {o.playLocalSound(a0, a1, a2, a3, a4, a5, a6, a7);}
        public static float func_72929_e(net.minecraft.world.level.Level o, float a0) throws Throwable {return o.getSunAngle(a0);}
        public static net.minecraft.world.entity.Entity func_73045_a(net.minecraft.world.level.Level o, int a0) throws Throwable {return o.getEntity(a0);}
        public static void func_175715_c(net.minecraft.world.level.Level o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.destroyBlockProgress(a0, a1, a2);}
        public static void func_72960_a(net.minecraft.world.level.Level o, net.minecraft.world.entity.Entity a0, byte a1) throws Throwable {o.broadcastEntityEvent(a0, a1);}
        public static java.util.List func_175674_a(net.minecraft.world.level.Level o, net.minecraft.world.entity.Entity a0, net.minecraft.world.phys.AABB a1, java.util.function.Predicate a2) throws Throwable {return o.getEntities(a0, a1, a2);}
        public static void func_184148_a(net.minecraft.world.level.Level o, net.minecraft.world.entity.player.Player a0, double a1, double a2, double a3, net.minecraft.sounds.SoundEvent a4, net.minecraft.sounds.SoundSource a5, float a6, float a7) throws Throwable {o.playSound(a0, a1, a2, a3, a4, a5, a6, a7);}
        public static boolean func_175660_a(net.minecraft.world.level.Level o, net.minecraft.world.entity.player.Player a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.mayInteract(a0, a1);}
        public static void func_184133_a(net.minecraft.world.level.Level o, net.minecraft.world.entity.player.Player a0, net.minecraft.core.BlockPos a1, net.minecraft.sounds.SoundEvent a2, net.minecraft.sounds.SoundSource a3, float a4, float a5) throws Throwable {o.playSound(a0, a1, a2, a3, a4, a5);}
        public static void func_175641_c(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.Block a1, int a2, int a3) throws Throwable {o.blockEvent(a0, a1, a2, a3);}
        public static void func_190524_a(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.Block a1, net.minecraft.core.BlockPos a2) throws Throwable {o.neighborChanged(a0, a1, a2);}
        public static void func_175695_a(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.Block a1, net.minecraft.core.Direction a2) throws Throwable {o.updateNeighborsAtExceptFromFacing(a0, a1, a2);}
        public static boolean func_175656_a(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1) throws Throwable {return o.setBlockAndUpdate(a0, a1);}
        public static boolean func_180501_a(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, int a2) throws Throwable {return o.setBlock(a0, a1, a2);}
        public static void func_184138_a(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, net.minecraft.world.level.block.state.BlockState a2, int a3) throws Throwable {o.sendBlockUpdated(a0, a1, a2, a3);}
        public static net.minecraft.CrashReportCategory func_72914_a(net.minecraft.world.level.Level o, net.minecraft.CrashReport a0) throws Throwable {return o.fillReportDetails(a0);}
        public static void func_184135_a(net.minecraft.world.level.Level o, net.minecraft.network.protocol.Packet a0) throws Throwable {o.sendPacketToServer(a0);}
        public static float func_72819_i(net.minecraft.world.level.Level o, float a0) throws Throwable {return o.getThunderLevel(a0);}
        public static void func_175669_a(net.minecraft.world.level.Level o, int a0, net.minecraft.core.BlockPos a1, int a2) throws Throwable {o.globalLevelEvent(a0, a1, a2);}
        public static void func_72891_a(net.minecraft.world.level.Level o, boolean a0, boolean a1) throws Throwable {o.setSpawnSettings(a0, a1);}
        public static int func_175657_ab(net.minecraft.world.level.Level o) throws Throwable {return o.getSkyDarken();}
        public static void func_147442_i(net.minecraft.world.level.Level o, float a0) throws Throwable {o.setThunderLevel(a0);}
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static void func_175666_e(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.Block a1) throws Throwable {o.updateNeighbourForOutputSignal(a0, a1);}
        public static float func_72867_j(net.minecraft.world.level.Level o, float a0) throws Throwable {return o.getRainLevel(a0);}
        public static net.minecraft.world.DifficultyInstance func_175649_E(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getCurrentDifficultyAt(a0);}
        public static void func_72894_k(net.minecraft.world.level.Level o, float a0) throws Throwable {o.setRainLevel(a0);}
        public static net.minecraft.world.level.border.WorldBorder func_175723_af(net.minecraft.world.level.Level o) throws Throwable {return o.getWorldBorder();}
        public static net.minecraft.world.level.storage.LevelData func_72912_H(net.minecraft.world.level.Level o) throws Throwable {return o.getLevelData();}
        public static boolean func_175701_a(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {return o.isInWorldBounds(a0);}
        public static net.minecraft.server.MinecraftServer func_73046_m(net.minecraft.world.level.Level o) throws Throwable {return o.getServer();}
        public static net.minecraft.world.level.chunk.LevelChunk func_175726_f(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getChunkAt(a0);}
        public static void func_175713_t(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {o.removeBlockEntity(a0);}
        public static boolean func_175727_C(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {return o.isRainingAt(a0);}
        public static net.minecraft.world.scores.Scoreboard func_96441_U(net.minecraft.world.level.Level o) throws Throwable {return o.getScoreboard();}
        public static boolean func_72935_r(net.minecraft.world.level.Level o) throws Throwable {return o.isDay();}
        public static java.lang.String func_72827_u(net.minecraft.world.level.Level o) throws Throwable {return o.gatherChunkSourceStats();}
        public static void func_72966_v(net.minecraft.world.level.Level o) throws Throwable {o.updateSkyBrightness();}
        public static void func_72882_A(net.minecraft.world.level.Level o) throws Throwable {o.disconnect();}
        public static long func_82737_E(net.minecraft.world.level.Level o) throws Throwable {return o.getGameTime();}
        public static long func_72820_D(net.minecraft.world.level.Level o) throws Throwable {return o.getDayTime();}
        public static net.minecraft.world.level.GameRules func_82736_K(net.minecraft.world.level.Level o) throws Throwable {return o.getGameRules();}
        public static boolean func_72911_I(net.minecraft.world.level.Level o) throws Throwable {return o.isThundering();}
        public static boolean func_72896_J(net.minecraft.world.level.Level o) throws Throwable {return o.isRaining();}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.Level o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
        public static int func_181545_F(net.minecraft.world.level.Level o) throws Throwable {return o.getSeaLevel();}
    }

    public static final class world_level_LevelAccessor {
        public static void func_184133_a(net.minecraft.world.level.LevelAccessor o, net.minecraft.world.entity.player.Player a0, net.minecraft.core.BlockPos a1, net.minecraft.sounds.SoundEvent a2, net.minecraft.sounds.SoundSource a3, float a4, float a5) throws Throwable {o.playSound(a0, a1, a2, a3, a4, a5);}
        public static net.minecraft.world.DifficultyInstance func_175649_E(net.minecraft.world.level.LevelAccessor o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getCurrentDifficultyAt(a0);}
        public static net.minecraft.world.level.storage.LevelData func_72912_H(net.minecraft.world.level.LevelAccessor o) throws Throwable {return o.getLevelData();}
        public static net.minecraft.world.level.chunk.ChunkSource func_72863_F(net.minecraft.world.level.LevelAccessor o) throws Throwable {return o.getChunkSource();}
        public static net.minecraft.world.Difficulty func_175659_aa(net.minecraft.world.level.LevelAccessor o) throws Throwable {return o.getDifficulty();}
    }

    public static final class world_level_LevelReader {
        public static boolean func_175707_a(net.minecraft.world.level.LevelReader o, net.minecraft.core.BlockPos a0, net.minecraft.core.BlockPos a1) throws Throwable {return o.hasChunksAt(a0, a1);}
        public static int func_175657_ab(net.minecraft.world.level.LevelReader o) throws Throwable {return o.getSkyDarken();}
        public static boolean func_72953_d(net.minecraft.world.level.LevelReader o, net.minecraft.world.phys.AABB a0) throws Throwable {return o.containsAnyLiquid(a0);}
        public static boolean func_175623_d(net.minecraft.world.level.LevelReader o, net.minecraft.core.BlockPos a0) throws Throwable {return o.isEmptyBlock(a0);}
        public static boolean func_175710_j(net.minecraft.world.level.LevelReader o, net.minecraft.core.BlockPos a0) throws Throwable {return o.canSeeSkyFromBelowWater(a0);}
        public static boolean func_175667_e(net.minecraft.world.level.LevelReader o, net.minecraft.core.BlockPos a0) throws Throwable {return o.hasChunkAt(a0);}
        public static int func_181545_F(net.minecraft.world.level.LevelReader o) throws Throwable {return o.getSeaLevel();}
    }

    public static final class world_level_LevelWriter {
        public static boolean func_180501_a(net.minecraft.world.level.LevelWriter o, net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.state.BlockState a1, int a2) throws Throwable {return o.setBlock(a0, a1, a2);}
        public static boolean func_175655_b(net.minecraft.world.level.LevelWriter o, net.minecraft.core.BlockPos a0, boolean a1) throws Throwable {return o.destroyBlock(a0, a1);}
    }

    public static final class world_level_PathNavigationRegion {
        public static net.minecraft.world.level.block.entity.BlockEntity func_175625_s(net.minecraft.world.level.PathNavigationRegion o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockEntity(a0);}
        public static net.minecraft.world.level.border.WorldBorder func_175723_af(net.minecraft.world.level.PathNavigationRegion o) throws Throwable {return o.getWorldBorder();}
        public static net.minecraft.world.level.block.state.BlockState func_180495_p(net.minecraft.world.level.PathNavigationRegion o, net.minecraft.core.BlockPos a0) throws Throwable {return o.getBlockState(a0);}
    }

    public static final class world_level_WorldGenLevel {
        public static long func_72905_C(net.minecraft.world.level.WorldGenLevel o) throws Throwable {return o.getSeed();}
    }

    public static final class world_level_biome_Biome {
        public static int func_185361_o(net.minecraft.world.level.biome.Biome o) throws Throwable {return o.getWaterColor();}
    }

    public static final class world_level_biome_Biome_S {
        public static net.minecraft.world.level.levelgen.synth.PerlinSimplexNoise field_180281_af() {return net.minecraft.world.level.biome.Biome.BIOME_INFO_NOISE;}
    }

    public static final class world_level_biome_Biome_Precipitation {
        public static java.lang.String func_176610_l(net.minecraft.world.level.biome.Biome.Precipitation o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_biome_Biome_TemperatureModifier {
        public static java.lang.String func_176610_l(net.minecraft.world.level.biome.Biome.TemperatureModifier o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_biome_BiomeSpecialEffects_GrassColorModifier {
        public static java.lang.String func_176610_l(net.minecraft.world.level.biome.BiomeSpecialEffects.GrassColorModifier o) throws Throwable {return o.getSerializedName();}
    }

    public static final class world_level_biome_Biomes_S {
        public static net.minecraft.resources.ResourceKey field_76771_b() {return net.minecraft.world.level.biome.Biomes.OCEAN;}
        public static net.minecraft.resources.ResourceKey field_76772_c() {return net.minecraft.world.level.biome.Biomes.PLAINS;}
        public static net.minecraft.resources.ResourceKey field_76769_d() {return net.minecraft.world.level.biome.Biomes.DESERT;}
        public static net.minecraft.resources.ResourceKey field_76767_f() {return net.minecraft.world.level.biome.Biomes.FOREST;}
        public static net.minecraft.resources.ResourceKey field_76768_g() {return net.minecraft.world.level.biome.Biomes.TAIGA;}
        public static net.minecraft.resources.ResourceKey field_76780_h() {return net.minecraft.world.level.biome.Biomes.SWAMP;}
        public static net.minecraft.resources.ResourceKey field_76781_i() {return net.minecraft.world.level.biome.Biomes.RIVER;}
        public static net.minecraft.resources.ResourceKey field_76779_k() {return net.minecraft.world.level.biome.Biomes.THE_END;}
        public static net.minecraft.resources.ResourceKey field_76776_l() {return net.minecraft.world.level.biome.Biomes.FROZEN_OCEAN;}
        public static net.minecraft.resources.ResourceKey field_76777_m() {return net.minecraft.world.level.biome.Biomes.FROZEN_RIVER;}
        public static net.minecraft.resources.ResourceKey field_76789_p() {return net.minecraft.world.level.biome.Biomes.MUSHROOM_FIELDS;}
        public static net.minecraft.resources.ResourceKey field_76787_r() {return net.minecraft.world.level.biome.Biomes.BEACH;}
        public static net.minecraft.resources.ResourceKey field_76782_w() {return net.minecraft.world.level.biome.Biomes.JUNGLE;}
        public static net.minecraft.resources.ResourceKey field_150575_M() {return net.minecraft.world.level.biome.Biomes.DEEP_OCEAN;}
        public static net.minecraft.resources.ResourceKey field_150577_O() {return net.minecraft.world.level.biome.Biomes.SNOWY_BEACH;}
        public static net.minecraft.resources.ResourceKey field_150583_P() {return net.minecraft.world.level.biome.Biomes.BIRCH_FOREST;}
        public static net.minecraft.resources.ResourceKey field_150585_R() {return net.minecraft.world.level.biome.Biomes.DARK_FOREST;}
        public static net.minecraft.resources.ResourceKey field_150584_S() {return net.minecraft.world.level.biome.Biomes.SNOWY_TAIGA;}
        public static net.minecraft.resources.ResourceKey field_150588_X() {return net.minecraft.world.level.biome.Biomes.SAVANNA;}
        public static net.minecraft.resources.ResourceKey field_150587_Y() {return net.minecraft.world.level.biome.Biomes.SAVANNA_PLATEAU;}
        public static net.minecraft.resources.ResourceKey field_150589_Z() {return net.minecraft.world.level.biome.Biomes.BADLANDS;}
        public static net.minecraft.resources.ResourceKey field_185440_P() {return net.minecraft.world.level.biome.Biomes.THE_VOID;}
        public static net.minecraft.resources.ResourceKey field_185441_Q() {return net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS;}
        public static net.minecraft.resources.ResourceKey field_185444_T() {return net.minecraft.world.level.biome.Biomes.FLOWER_FOREST;}
        public static net.minecraft.resources.ResourceKey field_185445_W() {return net.minecraft.world.level.biome.Biomes.ICE_SPIKES;}
        public static net.minecraft.resources.ResourceKey field_185437_ai() {return net.minecraft.world.level.biome.Biomes.ERODED_BADLANDS;}
    }

    public static final class world_level_block_AnvilBlock {
        public static void func_176502_a_(net.minecraft.world.level.block.AnvilBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.entity.item.FallingBlockEntity a4) throws Throwable {o.onLand(a0, a1, a2, a3, a4);}
        public static int func_189876_x(net.minecraft.world.level.block.AnvilBlock o, net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2) throws Throwable {return o.getDustColor(a0, a1, a2);}
    }

    public static final class world_level_block_AnvilBlock_S {
        public static net.minecraft.world.level.block.state.properties.DirectionProperty field_176506_a() {return net.minecraft.world.level.block.AnvilBlock.FACING;}
    }

    public static final class world_level_block_BannerBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_176448_b() {return net.minecraft.world.level.block.BannerBlock.ROTATION;}
    }

    public static final class world_level_block_BaseFireBlock {
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.BaseFireBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_BaseRailBlock {
        public static net.minecraft.world.level.block.state.properties.Property func_176560_l(net.minecraft.world.level.block.BaseRailBlock o) throws Throwable {return o.getShapeProperty();}
    }

    public static final class world_level_block_BedBlock {
        public static void func_176216_a(net.minecraft.world.level.block.BedBlock o, net.minecraft.world.level.BlockGetter a0, net.minecraft.world.entity.Entity a1) throws Throwable {o.updateEntityAfterFallOn(a0, a1);}
        public static void func_180633_a(net.minecraft.world.level.block.BedBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.BedBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_BedBlock_S {
        public static net.minecraft.world.level.block.state.properties.EnumProperty field_176472_a() {return net.minecraft.world.level.block.BedBlock.PART;}
        public static net.minecraft.world.level.block.state.properties.BooleanProperty field_176471_b() {return net.minecraft.world.level.block.BedBlock.OCCUPIED;}
    }

    public static final class world_level_block_BeehiveBlock {
        public static void func_180657_a(net.minecraft.world.level.block.BeehiveBlock o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.block.entity.BlockEntity a4, net.minecraft.world.item.ItemStack a5) throws Throwable {o.playerDestroy(a0, a1, a2, a3, a4, a5);}
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.BeehiveBlock o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
    }

    public static final class world_level_block_BeetrootBlock {
        public static int func_185526_g(net.minecraft.world.level.block.BeetrootBlock o) throws Throwable {return o.getMaxAge();}
    }

    public static final class world_level_block_BeetrootBlock_S {
        public static net.minecraft.world.level.block.state.properties.IntegerProperty field_185531_a() {return net.minecraft.world.level.block.BeetrootBlock.AGE;}
    }

    public static final class world_level_block_Block {
        public static void func_176216_a(net.minecraft.world.level.block.Block o, net.minecraft.world.level.BlockGetter a0, net.minecraft.world.entity.Entity a1) throws Throwable {o.updateEntityAfterFallOn(a0, a1);}
        public static boolean func_149659_a(net.minecraft.world.level.block.Block o, net.minecraft.world.level.Explosion a0) throws Throwable {return o.dropFromExplosion(a0);}
        public static void func_180657_a(net.minecraft.world.level.block.Block o, net.minecraft.world.level.Level a0, net.minecraft.world.entity.player.Player a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, net.minecraft.world.level.block.entity.BlockEntity a4, net.minecraft.world.item.ItemStack a5) throws Throwable {o.playerDestroy(a0, a1, a2, a3, a4, a5);}
        public static void func_180652_a(net.minecraft.world.level.block.Block o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.Explosion a2) throws Throwable {o.wasExploded(a0, a1, a2);}
        public static void func_180633_a(net.minecraft.world.level.block.Block o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.LivingEntity a3, net.minecraft.world.item.ItemStack a4) throws Throwable {o.setPlacedBy(a0, a1, a2, a3, a4);}
        public static net.minecraft.world.level.block.state.BlockState func_176208_a(net.minecraft.world.level.block.Block o, net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.world.entity.player.Player a3) throws Throwable {return o.playerWillDestroy(a0, a1, a2, a3);}
        public static void func_176206_d(net.minecraft.world.level.block.Block o, net.minecraft.world.level.LevelAccessor a0, net.minecraft.core.BlockPos a1, net.minecraft.world.level.block.state.BlockState a2) throws Throwable {o.destroy(a0, a1, a2);}
        public static float func_149638_a(net.minecraft.world.level.block.Block o) throws Throwable {return o.getExplosionResistance();}
        public static java.lang.String func_149739_a(net.minecraft.world.level.block.Block o) throws Throwable {return o.getDescriptionId();}
        public static net.minecraft.world.level.block.state.StateDefinition func_176194_O(net.minecraft.world.level.block.Block o) throws Throwable {return o.getStateDefinition();}
        public static net.minecraft.world.level.block.state.BlockState func_176223_P(net.minecraft.world.level.block.Block o) throws Throwable {return o.defaultBlockState();}
    }

    public static final class world_level_block_Block_S {
        public static net.minecraft.core.IdMapper field_176229_d() {return net.minecraft.world.level.block.Block.BLOCK_STATE_REGISTRY;}
        public static net.minecraft.world.level.block.Block func_149634_a(net.minecraft.world.item.Item a0) throws Throwable {return net.minecraft.world.level.block.Block.byItem(a0);}
        public static void func_180635_a(net.minecraft.world.level.Level a0, net.minecraft.core.BlockPos a1, net.minecraft.world.item.ItemStack a2) throws Throwable {net.minecraft.world.level.block.Block.popResource(a0, a1, a2);}
    }

    public static final class world_level_block_Blocks_S {
        public static net.minecraft.world.level.block.Block field_150350_a() {return net.minecraft.world.level.block.Blocks.AIR;}
        public static net.minecraft.world.level.block.Block field_150348_b() {return net.minecraft.world.level.block.Blocks.STONE;}
        public static net.minecraft.world.level.block.Block field_150346_d() {return net.minecraft.world.level.block.Blocks.DIRT;}
        public static net.minecraft.world.level.block.Block field_150347_e() {return net.minecraft.world.level.block.Blocks.COBBLESTONE;}
        public static net.minecraft.world.level.block.Block field_150357_h() {return net.minecraft.world.level.block.Blocks.BEDROCK;}
        public static net.minecraft.world.level.block.Block field_150355_j() {return net.minecraft.world.level.block.Blocks.WATER;}
        public static net.minecraft.world.level.block.Block field_150353_l() {return net.minecraft.world.level.block.Blocks.LAVA;}
        public static net.minecraft.world.level.block.Block field_150354_m() {return net.minecraft.world.level.block.Blocks.SAND;}
        public static net.minecraft.world.level.block.Block field_150351_n() {return net.minecraft.world.level.block.Blocks.GRAVEL;}
        public static net.minecraft.world.level.block.Block field_150352_o() {return net.minecraft.world.level.block.Blocks.GOLD_ORE;}
        public static net.minecraft.world.level.block.Block field_150366_p() {return net.minecraft.world.level.block.Blocks.IRON_ORE;}
        public static net.minecraft.world.level.block.Block field_150365_q() {return net.minecraft.world.level.block.Blocks.COAL_ORE;}
        public static net.minecraft.world.level.block.Block field_150360_v() {return net.minecraft.world.level.block.Blocks.SPONGE;}
        public static net.minecraft.world.level.block.Block field_150359_w() {return net.minecraft.world.level.block.Blocks.GLASS;}
        public static net.minecraft.world.level.block.Block field_150369_x() {return net.minecraft.world.level.block.Blocks.LAPIS_ORE;}
        public static net.minecraft.world.level.block.Block field_150368_y() {return net.minecraft.world.level.block.Blocks.LAPIS_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150367_z() {return net.minecraft.world.level.block.Blocks.DISPENSER;}
        public static net.minecraft.world.level.block.Block field_150322_A() {return net.minecraft.world.level.block.Blocks.SANDSTONE;}
        public static net.minecraft.world.level.block.Block field_150319_E() {return net.minecraft.world.level.block.Blocks.DETECTOR_RAIL;}
        public static net.minecraft.world.level.block.Block field_150320_F() {return net.minecraft.world.level.block.Blocks.STICKY_PISTON;}
        public static net.minecraft.world.level.block.Block field_150331_J() {return net.minecraft.world.level.block.Blocks.PISTON;}
        public static net.minecraft.world.level.block.Block field_150332_K() {return net.minecraft.world.level.block.Blocks.PISTON_HEAD;}
        public static net.minecraft.world.level.block.Block field_150338_P() {return net.minecraft.world.level.block.Blocks.BROWN_MUSHROOM;}
        public static net.minecraft.world.level.block.Block field_150337_Q() {return net.minecraft.world.level.block.Blocks.RED_MUSHROOM;}
        public static net.minecraft.world.level.block.Block field_150340_R() {return net.minecraft.world.level.block.Blocks.GOLD_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150339_S() {return net.minecraft.world.level.block.Blocks.IRON_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150335_W() {return net.minecraft.world.level.block.Blocks.TNT;}
        public static net.minecraft.world.level.block.Block field_150342_X() {return net.minecraft.world.level.block.Blocks.BOOKSHELF;}
        public static net.minecraft.world.level.block.Block field_150341_Y() {return net.minecraft.world.level.block.Blocks.MOSSY_COBBLESTONE;}
        public static net.minecraft.world.level.block.Block field_150343_Z() {return net.minecraft.world.level.block.Blocks.OBSIDIAN;}
        public static net.minecraft.world.level.block.Block field_150478_aa() {return net.minecraft.world.level.block.Blocks.TORCH;}
        public static net.minecraft.world.level.block.Block field_150480_ab() {return net.minecraft.world.level.block.Blocks.FIRE;}
        public static net.minecraft.world.level.block.Block field_150474_ac() {return net.minecraft.world.level.block.Blocks.SPAWNER;}
        public static net.minecraft.world.level.block.Block field_150476_ad() {return net.minecraft.world.level.block.Blocks.OAK_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150486_ae() {return net.minecraft.world.level.block.Blocks.CHEST;}
        public static net.minecraft.world.level.block.Block field_150488_af() {return net.minecraft.world.level.block.Blocks.REDSTONE_WIRE;}
        public static net.minecraft.world.level.block.Block field_150482_ag() {return net.minecraft.world.level.block.Blocks.DIAMOND_ORE;}
        public static net.minecraft.world.level.block.Block field_150484_ah() {return net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150462_ai() {return net.minecraft.world.level.block.Blocks.CRAFTING_TABLE;}
        public static net.minecraft.world.level.block.Block field_150464_aj() {return net.minecraft.world.level.block.Blocks.WHEAT;}
        public static net.minecraft.world.level.block.Block field_150458_ak() {return net.minecraft.world.level.block.Blocks.FARMLAND;}
        public static net.minecraft.world.level.block.Block field_150460_al() {return net.minecraft.world.level.block.Blocks.FURNACE;}
        public static net.minecraft.world.level.block.Block field_180413_ao() {return net.minecraft.world.level.block.Blocks.OAK_DOOR;}
        public static net.minecraft.world.level.block.Block field_150468_ap() {return net.minecraft.world.level.block.Blocks.LADDER;}
        public static net.minecraft.world.level.block.Block field_150448_aq() {return net.minecraft.world.level.block.Blocks.RAIL;}
        public static net.minecraft.world.level.block.Block field_150442_at() {return net.minecraft.world.level.block.Blocks.LEVER;}
        public static net.minecraft.world.level.block.Block field_150456_au() {return net.minecraft.world.level.block.Blocks.STONE_PRESSURE_PLATE;}
        public static net.minecraft.world.level.block.Block field_150454_av() {return net.minecraft.world.level.block.Blocks.IRON_DOOR;}
        public static net.minecraft.world.level.block.Block field_150450_ax() {return net.minecraft.world.level.block.Blocks.REDSTONE_ORE;}
        public static net.minecraft.world.level.block.Block field_150429_aA() {return net.minecraft.world.level.block.Blocks.REDSTONE_TORCH;}
        public static net.minecraft.world.level.block.Block field_150430_aB() {return net.minecraft.world.level.block.Blocks.STONE_BUTTON;}
        public static net.minecraft.world.level.block.Block field_150433_aE() {return net.minecraft.world.level.block.Blocks.SNOW;}
        public static net.minecraft.world.level.block.Block field_150432_aD() {return net.minecraft.world.level.block.Blocks.ICE;}
        public static net.minecraft.world.level.block.Block field_150434_aF() {return net.minecraft.world.level.block.Blocks.CACTUS;}
        public static net.minecraft.world.level.block.Block field_150435_aG() {return net.minecraft.world.level.block.Blocks.CLAY;}
        public static net.minecraft.world.level.block.Block field_150421_aI() {return net.minecraft.world.level.block.Blocks.JUKEBOX;}
        public static net.minecraft.world.level.block.Block field_180407_aO() {return net.minecraft.world.level.block.Blocks.OAK_FENCE;}
        public static net.minecraft.world.level.block.Block field_150423_aK() {return net.minecraft.world.level.block.Blocks.PUMPKIN;}
        public static net.minecraft.world.level.block.Block field_150424_aL() {return net.minecraft.world.level.block.Blocks.NETHERRACK;}
        public static net.minecraft.world.level.block.Block field_150425_aM() {return net.minecraft.world.level.block.Blocks.SOUL_SAND;}
        public static net.minecraft.world.level.block.Block field_150426_aN() {return net.minecraft.world.level.block.Blocks.GLOWSTONE;}
        public static net.minecraft.world.level.block.Block field_150427_aO() {return net.minecraft.world.level.block.Blocks.NETHER_PORTAL;}
        public static net.minecraft.world.level.block.Block field_150414_aQ() {return net.minecraft.world.level.block.Blocks.CAKE;}
        public static net.minecraft.world.level.block.Block field_150420_aW() {return net.minecraft.world.level.block.Blocks.BROWN_MUSHROOM_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150419_aX() {return net.minecraft.world.level.block.Blocks.RED_MUSHROOM_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150411_aY() {return net.minecraft.world.level.block.Blocks.IRON_BARS;}
        public static net.minecraft.world.level.block.Block field_150410_aZ() {return net.minecraft.world.level.block.Blocks.GLASS_PANE;}
        public static net.minecraft.world.level.block.Block field_150440_ba() {return net.minecraft.world.level.block.Blocks.MELON;}
        public static net.minecraft.world.level.block.Block field_150393_bb() {return net.minecraft.world.level.block.Blocks.PUMPKIN_STEM;}
        public static net.minecraft.world.level.block.Block field_150394_bc() {return net.minecraft.world.level.block.Blocks.MELON_STEM;}
        public static net.minecraft.world.level.block.Block field_150395_bd() {return net.minecraft.world.level.block.Blocks.VINE;}
        public static net.minecraft.world.level.block.Block field_180390_bo() {return net.minecraft.world.level.block.Blocks.OAK_FENCE_GATE;}
        public static net.minecraft.world.level.block.Block field_150389_bf() {return net.minecraft.world.level.block.Blocks.BRICK_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150390_bg() {return net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150391_bh() {return net.minecraft.world.level.block.Blocks.MYCELIUM;}
        public static net.minecraft.world.level.block.Block field_150386_bk() {return net.minecraft.world.level.block.Blocks.NETHER_BRICK_FENCE;}
        public static net.minecraft.world.level.block.Block field_150387_bl() {return net.minecraft.world.level.block.Blocks.NETHER_BRICK_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150388_bm() {return net.minecraft.world.level.block.Blocks.NETHER_WART;}
        public static net.minecraft.world.level.block.Block field_150381_bn() {return net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE;}
        public static net.minecraft.world.level.block.Block field_150382_bo() {return net.minecraft.world.level.block.Blocks.BREWING_STAND;}
        public static net.minecraft.world.level.block.Block field_150383_bp() {return net.minecraft.world.level.block.Blocks.CAULDRON;}
        public static net.minecraft.world.level.block.Block field_150384_bq() {return net.minecraft.world.level.block.Blocks.END_PORTAL;}
        public static net.minecraft.world.level.block.Block field_150378_br() {return net.minecraft.world.level.block.Blocks.END_PORTAL_FRAME;}
        public static net.minecraft.world.level.block.Block field_150377_bs() {return net.minecraft.world.level.block.Blocks.END_STONE;}
        public static net.minecraft.world.level.block.Block field_150380_bt() {return net.minecraft.world.level.block.Blocks.DRAGON_EGG;}
        public static net.minecraft.world.level.block.Block field_150379_bu() {return net.minecraft.world.level.block.Blocks.REDSTONE_LAMP;}
        public static net.minecraft.world.level.block.Block field_150375_by() {return net.minecraft.world.level.block.Blocks.COCOA;}
        public static net.minecraft.world.level.block.Block field_150372_bz() {return net.minecraft.world.level.block.Blocks.SANDSTONE_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150412_bA() {return net.minecraft.world.level.block.Blocks.EMERALD_ORE;}
        public static net.minecraft.world.level.block.Block field_150477_bB() {return net.minecraft.world.level.block.Blocks.ENDER_CHEST;}
        public static net.minecraft.world.level.block.Block field_150479_bC() {return net.minecraft.world.level.block.Blocks.TRIPWIRE_HOOK;}
        public static net.minecraft.world.level.block.Block field_150473_bD() {return net.minecraft.world.level.block.Blocks.TRIPWIRE;}
        public static net.minecraft.world.level.block.Block field_150475_bE() {return net.minecraft.world.level.block.Blocks.EMERALD_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150485_bF() {return net.minecraft.world.level.block.Blocks.SPRUCE_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150487_bG() {return net.minecraft.world.level.block.Blocks.BIRCH_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150481_bH() {return net.minecraft.world.level.block.Blocks.JUNGLE_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150483_bI() {return net.minecraft.world.level.block.Blocks.COMMAND_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150461_bJ() {return net.minecraft.world.level.block.Blocks.BEACON;}
        public static net.minecraft.world.level.block.Block field_150463_bK() {return net.minecraft.world.level.block.Blocks.COBBLESTONE_WALL;}
        public static net.minecraft.world.level.block.Block field_150457_bL() {return net.minecraft.world.level.block.Blocks.FLOWER_POT;}
        public static net.minecraft.world.level.block.Block field_150459_bM() {return net.minecraft.world.level.block.Blocks.CARROTS;}
        public static net.minecraft.world.level.block.Block field_150469_bN() {return net.minecraft.world.level.block.Blocks.POTATOES;}
        public static net.minecraft.world.level.block.Block field_150467_bQ() {return net.minecraft.world.level.block.Blocks.ANVIL;}
        public static net.minecraft.world.level.block.Block field_150447_bR() {return net.minecraft.world.level.block.Blocks.TRAPPED_CHEST;}
        public static net.minecraft.world.level.block.Block field_150445_bS() {return net.minecraft.world.level.block.Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE;}
        public static net.minecraft.world.level.block.Block field_150443_bT() {return net.minecraft.world.level.block.Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE;}
        public static net.minecraft.world.level.block.Block field_150453_bW() {return net.minecraft.world.level.block.Blocks.DAYLIGHT_DETECTOR;}
        public static net.minecraft.world.level.block.Block field_150451_bX() {return net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150438_bZ() {return net.minecraft.world.level.block.Blocks.HOPPER;}
        public static net.minecraft.world.level.block.Block field_150371_ca() {return net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150370_cb() {return net.minecraft.world.level.block.Blocks.QUARTZ_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150408_cc() {return net.minecraft.world.level.block.Blocks.ACTIVATOR_RAIL;}
        public static net.minecraft.world.level.block.Block field_150409_cd() {return net.minecraft.world.level.block.Blocks.DROPPER;}
        public static net.minecraft.world.level.block.Block field_150400_ck() {return net.minecraft.world.level.block.Blocks.ACACIA_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150401_cl() {return net.minecraft.world.level.block.Blocks.DARK_OAK_STAIRS;}
        public static net.minecraft.world.level.block.Block field_180399_cE() {return net.minecraft.world.level.block.Blocks.SLIME_BLOCK;}
        public static net.minecraft.world.level.block.Block field_180401_cv() {return net.minecraft.world.level.block.Blocks.BARRIER;}
        public static net.minecraft.world.level.block.Block field_180400_cw() {return net.minecraft.world.level.block.Blocks.IRON_TRAPDOOR;}
        public static net.minecraft.world.level.block.Block field_180397_cI() {return net.minecraft.world.level.block.Blocks.PRISMARINE;}
        public static net.minecraft.world.level.block.Block field_180398_cJ() {return net.minecraft.world.level.block.Blocks.SEA_LANTERN;}
        public static net.minecraft.world.level.block.Block field_150407_cf() {return net.minecraft.world.level.block.Blocks.HAY_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150405_ch() {return net.minecraft.world.level.block.Blocks.TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_150402_ci() {return net.minecraft.world.level.block.Blocks.COAL_BLOCK;}
        public static net.minecraft.world.level.block.Block field_150403_cj() {return net.minecraft.world.level.block.Blocks.PACKED_ICE;}
        public static net.minecraft.world.level.block.Block field_180395_cM() {return net.minecraft.world.level.block.Blocks.RED_SANDSTONE;}
        public static net.minecraft.world.level.block.Block field_180396_cN() {return net.minecraft.world.level.block.Blocks.RED_SANDSTONE_STAIRS;}
        public static net.minecraft.world.level.block.Block field_150333_U() {return net.minecraft.world.level.block.Blocks.STONE_SLAB;}
        public static net.minecraft.world.level.block.Block field_185771_cX() {return net.minecraft.world.level.block.Blocks.PURPUR_SLAB;}
        public static net.minecraft.world.level.block.Block field_180391_bp() {return net.minecraft.world.level.block.Blocks.SPRUCE_FENCE_GATE;}
        public static net.minecraft.world.level.block.Block field_180392_bq() {return net.minecraft.world.level.block.Blocks.BIRCH_FENCE_GATE;}
        public static net.minecraft.world.level.block.Block field_180386_br() {return net.minecraft.world.level.block.Blocks.JUNGLE_FENCE_GATE;}
        public static net.minecraft.world.level.block.Block field_180387_bt() {return net.minecraft.world.level.block.Blocks.ACACIA_FENCE_GATE;}
        public static net.minecraft.world.level.block.Block field_180385_bs() {return net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE_GATE;}
        public static net.minecraft.world.level.block.Block field_180408_aP() {return net.minecraft.world.level.block.Blocks.SPRUCE_FENCE;}
        public static net.minecraft.world.level.block.Block field_180404_aQ() {return net.minecraft.world.level.block.Blocks.BIRCH_FENCE;}
        public static net.minecraft.world.level.block.Block field_180403_aR() {return net.minecraft.world.level.block.Blocks.JUNGLE_FENCE;}
        public static net.minecraft.world.level.block.Block field_180405_aT() {return net.minecraft.world.level.block.Blocks.ACACIA_FENCE;}
        public static net.minecraft.world.level.block.Block field_180406_aS() {return net.minecraft.world.level.block.Blocks.DARK_OAK_FENCE;}
        public static net.minecraft.world.level.block.Block field_180414_ap() {return net.minecraft.world.level.block.Blocks.SPRUCE_DOOR;}
        public static net.minecraft.world.level.block.Block field_180412_aq() {return net.minecraft.world.level.block.Blocks.BIRCH_DOOR;}
        public static net.minecraft.world.level.block.Block field_180411_ar() {return net.minecraft.world.level.block.Blocks.JUNGLE_DOOR;}
        public static net.minecraft.world.level.block.Block field_180410_as() {return net.minecraft.world.level.block.Blocks.ACACIA_DOOR;}
        public static net.minecraft.world.level.block.Block field_180409_at() {return net.minecraft.world.level.block.Blocks.DARK_OAK_DOOR;}
        public static net.minecraft.world.level.block.Block field_185764_cQ() {return net.minecraft.world.level.block.Blocks.END_ROD;}
        public static net.minecraft.world.level.block.Block field_185765_cR() {return net.minecraft.world.level.block.Blocks.CHORUS_PLANT;}
        public static net.minecraft.world.level.block.Block field_185766_cS() {return net.minecraft.world.level.block.Blocks.CHORUS_FLOWER;}
        public static net.minecraft.world.level.block.Block field_185767_cT() {return net.minecraft.world.level.block.Blocks.PURPUR_BLOCK;}
        public static net.minecraft.world.level.block.Block field_185768_cU() {return net.minecraft.world.level.block.Blocks.PURPUR_PILLAR;}
        public static net.minecraft.world.level.block.Block field_185769_cV() {return net.minecraft.world.level.block.Blocks.PURPUR_STAIRS;}
        public static net.minecraft.world.level.block.Block field_185773_cZ() {return net.minecraft.world.level.block.Blocks.BEETROOTS;}
        public static net.minecraft.world.level.block.Block field_185775_db() {return net.minecraft.world.level.block.Blocks.END_GATEWAY;}
        public static net.minecraft.world.level.block.Block field_185776_dc() {return net.minecraft.world.level.block.Blocks.REPEATING_COMMAND_BLOCK;}
        public static net.minecraft.world.level.block.Block field_185777_dd() {return net.minecraft.world.level.block.Blocks.CHAIN_COMMAND_BLOCK;}
        public static net.minecraft.world.level.block.Block field_185778_de() {return net.minecraft.world.level.block.Blocks.FROSTED_ICE;}
        public static net.minecraft.world.level.block.Block field_189878_dg() {return net.minecraft.world.level.block.Blocks.NETHER_WART_BLOCK;}
        public static net.minecraft.world.level.block.Block field_189880_di() {return net.minecraft.world.level.block.Blocks.BONE_BLOCK;}
        public static net.minecraft.world.level.block.Block field_189881_dj() {return net.minecraft.world.level.block.Blocks.STRUCTURE_VOID;}
        public static net.minecraft.world.level.block.Block field_190976_dk() {return net.minecraft.world.level.block.Blocks.OBSERVER;}
        public static net.minecraft.world.level.block.Block field_190977_dl() {return net.minecraft.world.level.block.Blocks.WHITE_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190978_dm() {return net.minecraft.world.level.block.Blocks.ORANGE_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190979_dn() {return net.minecraft.world.level.block.Blocks.MAGENTA_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190980_do() {return net.minecraft.world.level.block.Blocks.LIGHT_BLUE_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190981_dp() {return net.minecraft.world.level.block.Blocks.YELLOW_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190982_dq() {return net.minecraft.world.level.block.Blocks.LIME_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190983_dr() {return net.minecraft.world.level.block.Blocks.PINK_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190984_ds() {return net.minecraft.world.level.block.Blocks.GRAY_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190986_du() {return net.minecraft.world.level.block.Blocks.CYAN_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190987_dv() {return net.minecraft.world.level.block.Blocks.PURPLE_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190988_dw() {return net.minecraft.world.level.block.Blocks.BLUE_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190989_dx() {return net.minecraft.world.level.block.Blocks.BROWN_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190990_dy() {return net.minecraft.world.level.block.Blocks.GREEN_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190991_dz() {return net.minecraft.world.level.block.Blocks.RED_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_190975_dA() {return net.minecraft.world.level.block.Blocks.BLACK_SHULKER_BOX;}
        public static net.minecraft.world.level.block.Block field_192427_dB() {return net.minecraft.world.level.block.Blocks.WHITE_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192428_dC() {return net.minecraft.world.level.block.Blocks.ORANGE_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192429_dD() {return net.minecraft.world.level.block.Blocks.MAGENTA_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192430_dE() {return net.minecraft.world.level.block.Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192431_dF() {return net.minecraft.world.level.block.Blocks.YELLOW_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192432_dG() {return net.minecraft.world.level.block.Blocks.LIME_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192433_dH() {return net.minecraft.world.level.block.Blocks.PINK_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192434_dI() {return net.minecraft.world.level.block.Blocks.GRAY_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192436_dK() {return net.minecraft.world.level.block.Blocks.CYAN_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192437_dL() {return net.minecraft.world.level.block.Blocks.PURPLE_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192438_dM() {return net.minecraft.world.level.block.Blocks.BLUE_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192439_dN() {return net.minecraft.world.level.block.Blocks.BROWN_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192440_dO() {return net.minecraft.world.level.block.Blocks.GREEN_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192441_dP() {return net.minecraft.world.level.block.Blocks.RED_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_192442_dQ() {return net.minecraft.world.level.block.Blocks.BLACK_GLAZED_TERRACOTTA;}
        public static net.minecraft.world.level.block.Block field_185779_df() {return net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK;}
    }
}
