package com.portofino.realtrainmodunofficial;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** ( ) register */
public final class RealTrainModUnofficialMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(BuiltInRegistries.MENU, RealTrainModUnofficial.MODID);


    /** コンテナの中身 */
    public static final DeferredHolder<MenuType<?>, MenuType<net.minecraft.world.inventory.ChestMenu>> CARGO_CONTAINER =
        MENUS.register("cargo_container", () -> IMenuTypeExtension.create(
            (id, inventory, data) -> new com.portofino.realtrainmodunofficial.menu.CargoContainerMenu(id, inventory)));

    /** RTM dedicated (5x5) ContainerRTMWorkBench */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.WorkBenchMenu>> WORK_BENCH =
        MENUS.register("work_bench", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.WorkBenchMenu(id, inv, false)));

    /** レール用の作業台 */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.WorkBenchMenu>> RAIL_WORK_BENCH =
        MENUS.register("rail_work_bench", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.WorkBenchMenu(id, inv, true)));

    /** レールアイテムの設定 */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.RailItemMenu>> RAIL_ITEM =
        MENUS.register("rail_item", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.RailItemMenu(id, inv)));

    /** 券売機 */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.TicketVendorMenu>> TICKET_VENDOR =
        MENUS.register("ticket_vendor", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.TicketVendorMenu(id, inv)));

    /** NPC ( ContainerNPC ) */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.NpcMenu>> NPC =
        MENUS.register("npc", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.NpcMenu(id, inv)));

    private RealTrainModUnofficialMenus() {
    }
}
