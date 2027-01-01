package com.portofino.realtrainmodunofficial.script.legacy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Map;

/** 入れ物・名札・窓・タイルの毎回の処理 */
@SuppressWarnings("unused")
public final class LegacyStockMembers {
    /** ブロックの名前 → (旧い題名, 旧い窓の名前) */
    private static final Map<String, String> TITLES = Map.ofEntries(Map.entry("chest", "container.chest"), Map.entry("trapped_chest", "container.chest"), Map.entry("furnace", "container.furnace"),
        Map.entry("brewing_stand", "container.brewing"), Map.entry("dispenser", "container.dispenser"), Map.entry("dropper", "container.dropper"), Map.entry("hopper", "container.hopper"),
        Map.entry("beacon", "container.beacon"), Map.entry("enchanting_table", "container.enchant"), Map.entry("ender_chest", "container.enderchest"), Map.entry("shulker_box", "container.shulkerBox"),
        Map.entry("banner", "banner"));

    private LegacyStockMembers() {
    }

    static void register(LegacyMembers.Registry registry) {
        registry.add(BeaconBlockEntity.class, OfBeacon.class, null);
        registry.add(BannerBlockEntity.class, OfBanner.class, null);
        registry.add(StructureBlockEntity.class, OfStructure.class, null);
        registry.add(RandomizableContainerBlockEntity.class, OfLoot.class, null);
        registry.add(BlockEntity.class, OfTile.class, TileStatics.class);
        registry.add(Container.class, OfContainer.class, null);
        registry.add(Nameable.class, OfNameable.class, null);
        registry.add(MenuProvider.class, OfMenus.class, null);
        registry.add(ContainerListener.class, OfListener.class, null);
        registry.add(ServerPlayer.class, OfServerPlayer.class, null);
        registry.add(LockCode.class, OfLock.class, null);
    }

    private static String custom(Object owner) {
        return owner instanceof Nameable named && named.hasCustomName() ? named.getCustomName().getString() : null;
    }

    private static String title(Object owner) {
        String custom = custom(owner);
        if (custom != null) return custom;
        return switch (owner) {
            case BlockEntity tile -> {
                String id = BlockEntityType.getKey(tile.getType()).getPath();
                yield TITLES.getOrDefault(id, "container." + id);
            }
            case CompoundContainer ignored -> "container.chestDouble";
            case CraftingContainer ignored -> "container.crafting";
            case MerchantContainer ignored -> "mob.villager";
            case ResultContainer ignored -> "Result";
            case Inventory ignored -> "container.inventory";
            case Nameable named -> named.getName().getString();
            default -> "container.chest";
        };
    }

    private static String window(Object owner) {
        if (owner instanceof CompoundContainer) return "minecraft:chest";
        if (!(owner instanceof BlockEntity tile)) return "minecraft:container";
        String id = BlockEntityType.getKey(tile.getType()).getPath();
        return "minecraft:" + (id.equals("trapped_chest") ? "chest" : id);
    }

    private static AbstractContainerMenu menu(Object owner, Inventory inventory, Player player) {
        if (owner instanceof net.minecraft.world.level.block.entity.EnchantingTableBlockEntity tile) return new EnchantmentMenu(0, inventory, ContainerLevelAccess.create(tile.getLevel(), tile.getBlockPos()));
        if (owner instanceof MenuProvider provider) return provider.createMenu(0, inventory, player);
        if (!(owner instanceof Container box)) return null;
        int rows = Math.clamp((box.getContainerSize() + 8) / 9, 1, 6);
        MenuType<?>[] types = {MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3, MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6};
        return new ChestMenu(types[rows - 1], 0, inventory, box, rows);
    }

    public static final class OfContainer {
        /** getInventoryName, isCustomInventoryName */
        public static String func_145825_b(Container c) { return title(c); }
        public static String func_70005_c_(Container c) { return title(c); }
        public static boolean func_145818_k_(Container c) { return custom(c) != null; }
        public static Component func_145748_c_(Container c) { String custom = custom(c); return custom != null ? Component.literal(custom) : Component.translatable(title(c)); }
        /** openChest, closeChest: ふたを動かす */
        public static void func_70295_k_(Container c) { lid(c, 1); }
        public static void func_70305_f(Container c) { lid(c, 0); }
        private static void lid(Object c, int open) {
            if ((c instanceof ChestBlockEntity || c instanceof EnderChestBlockEntity) && c instanceof BlockEntity tile && tile.hasLevel()) tile.getLevel().blockEvent(tile.getBlockPos(), tile.getBlockState().getBlock(), 1, open);
            if (c instanceof BarrelBlockEntity barrel && barrel.hasLevel()) barrel.getLevel().setBlock(barrel.getBlockPos(), barrel.getBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.OPEN, open == 1), 3);
        }
        /** getGuiID, createContainer */
        public static String func_174875_k(Container c) { return window(c); }
        public static Object func_174876_a(Container c, Inventory inventory, Player player) { return menu(c, inventory, player); }
    }

    public static final class OfNameable {
        public static String func_70005_c_(Nameable n) { return title(n); }
        public static boolean func_145818_k_(Nameable n) { return n.hasCustomName(); }
        public static Component func_145748_c_(Nameable n) { return n.getDisplayName(); }
        public static String func_174875_k(Nameable n) { return window(n); }
        public static Object func_174876_a(Nameable n, Inventory inventory, Player player) { return menu(n, inventory, player); }
    }

    public static final class OfMenus {
        public static String func_70005_c_(MenuProvider m) { return m.getDisplayName().getString(); }
        public static boolean func_145818_k_(MenuProvider m) { return m.getDisplayName() != null; }
        public static Component func_145748_c_(MenuProvider m) { return m.getDisplayName(); }
        public static String func_174875_k(MenuProvider m) { return window(m); }
        public static Object func_174876_a(MenuProvider m, Inventory inventory, Player player) { return menu(m, inventory, player); }
    }

    public static final class OfTile {
        /** update: 1 回分進める */
        public static void func_73660_a(BlockEntity t) { tick(t); }
        private static <T extends BlockEntity> void tick(T tile) {
            Level level = tile.getLevel();
            if (level == null) return;
            BlockState state = level.getBlockState(tile.getBlockPos());
            @SuppressWarnings("unchecked")
            BlockEntityTicker<T> ticker = state.getTicker(level, (BlockEntityType<T>) tile.getType());
            if (ticker != null) ticker.tick(level, tile.getBlockPos(), state, tile);
        }
        /** getDisplayName: 名札が無い物は null */
        public static Component func_145748_c_(BlockEntity t) { return t instanceof Nameable named ? named.getDisplayName() : null; }
        public static String func_70005_c_(BlockEntity t) { return title(t); }
        /** rotate */
        public static void func_189667_a(BlockEntity t, Rotation rotation) {
            if (t.hasLevel()) t.getLevel().setBlock(t.getBlockPos(), t.getBlockState().rotate(rotation), 3);
        }
        public static String func_174875_k(BlockEntity t) { return window(t); }
        public static Object func_174876_a(BlockEntity t, Inventory inventory, Player player) { return menu(t, inventory, player); }
    }

    public static final class TileStatics {
        /** create(World, NBT) */
        public static Object func_190200_a(Level w, CompoundTag tag) {
            BlockPos pos = BlockEntity.getPosFromTag(tag);
            return BlockEntity.loadStatic(pos, w.getBlockState(pos), tag, w.registryAccess());
        }
    }

    /** 今のビーコンは中身を持たない */
    public static final class OfBeacon {
        public static int func_70302_i_(BeaconBlockEntity b) { return 1; }
        public static ItemStack func_70301_a(BeaconBlockEntity b, int slot) { return ItemStack.EMPTY; }
        public static ItemStack func_70298_a(BeaconBlockEntity b, int slot, int count) { return ItemStack.EMPTY; }
        public static ItemStack func_70304_b(BeaconBlockEntity b, int slot) { return ItemStack.EMPTY; }
        public static void func_70299_a(BeaconBlockEntity b, int slot, ItemStack stack) { }
        public static String func_145825_b(BeaconBlockEntity b) { return title(b); }
        public static int func_70297_j_(BeaconBlockEntity b) { return 1; }
        public static boolean func_70300_a(BeaconBlockEntity b, Player player) { return player.distanceToSqr(b.getBlockPos().getCenter()) <= 64.0D; }
        public static boolean func_94041_b(BeaconBlockEntity b, int slot, ItemStack stack) { return stack.is(net.minecraft.tags.ItemTags.BEACON_PAYMENT_ITEMS); }
        public static boolean func_191420_l(BeaconBlockEntity b) { return true; }
        public static void func_70295_k_(BeaconBlockEntity b) { }
        public static void func_70305_f(BeaconBlockEntity b) { }
        public static void func_174889_b(BeaconBlockEntity b, Player player) { }
        public static void func_174886_c(BeaconBlockEntity b, Player player) { }
        public static void func_174888_l(BeaconBlockEntity b) { }
        public static int[] func_180463_a(BeaconBlockEntity b, Object side) { return new int[0]; }
        public static boolean func_180462_a(BeaconBlockEntity b, int slot, ItemStack stack, Object side) { return false; }
        public static boolean func_180461_b(BeaconBlockEntity b, int slot, ItemStack stack, Object side) { return false; }
    }

    public static final class OfBanner {
        public static ItemStack func_190615_l(BannerBlockEntity b) { return b.getItem(); }
    }

    public static final class OfStructure {
        /** load */
        public static boolean func_184412_n(StructureBlockEntity s) { return func_189714_c(s, true); }
        public static boolean func_189714_c(StructureBlockEntity s, boolean same) {
            if (!(s.getLevel() instanceof ServerLevel level)) return false;
            if (same) return s.placeStructureIfSameSize(level);
            if (!s.loadStructureInfo(level)) return false;
            s.placeStructure(level);
            return true;
        }
    }

    public static final class OfLoot {
        public static Object func_184276_b(RandomizableContainerBlockEntity t) { return t.getLootTable() == null ? null : t.getLootTable().location(); }
    }

    public static final class OfListener {
        /** sendAllContents, sendWindowProperty */
        public static void func_71110_a(ContainerListener l, AbstractContainerMenu menu, List<?> items) {
            for (int i = 0; i < items.size(); i++) l.slotChanged(menu, i, (ItemStack) LegacyValues.unwrap(items.get(i)));
        }
        public static void func_71112_a(ContainerListener l, AbstractContainerMenu menu, int id, int value) { l.dataChanged(menu, id, value); }
        public static void func_175173_a(ContainerListener l, AbstractContainerMenu menu, Container box) { }
    }

    public static final class OfServerPlayer {
        /** sendSlotContents, sendAllContents, sendWindowProperty */
        public static void func_71111_a(ServerPlayer p, AbstractContainerMenu menu, int slot, ItemStack stack) {
            p.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, menu.incrementStateId(), slot, stack));
        }
        public static void func_71110_a(ServerPlayer p, AbstractContainerMenu menu, List<?> items) {
            NonNullList<ItemStack> list = NonNullList.create();
            items.forEach(item -> list.add((ItemStack) LegacyValues.unwrap(item)));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket(menu.containerId, menu.incrementStateId(), list, menu.getCarried()));
        }
        public static void func_71112_a(ServerPlayer p, AbstractContainerMenu menu, int id, int value) {
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket(menu.containerId, id, value));
        }
        public static void func_175173_a(ServerPlayer p, AbstractContainerMenu menu, Container box) { menu.sendAllDataToRemote(); }
    }

    public static final class OfLock {
        public static boolean func_180160_a(LockCode l) { return l.key().isEmpty(); }
    }
}
