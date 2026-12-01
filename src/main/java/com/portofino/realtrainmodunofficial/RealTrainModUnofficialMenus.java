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


    /** RTM dedicated (5x5) ContainerRTMWorkBench */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.WorkBenchMenu>> WORK_BENCH =
        MENUS.register("work_bench", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.WorkBenchMenu(id, inv)));

    /** NPC ( ContainerNPC ) */
    public static final DeferredHolder<MenuType<?>, MenuType<com.portofino.realtrainmodunofficial.menu.NpcMenu>> NPC =
        MENUS.register("npc", () -> IMenuTypeExtension.create(
            (id, inv, buf) -> new com.portofino.realtrainmodunofficial.menu.NpcMenu(id, inv)));

    private RealTrainModUnofficialMenus() {
    }
}
