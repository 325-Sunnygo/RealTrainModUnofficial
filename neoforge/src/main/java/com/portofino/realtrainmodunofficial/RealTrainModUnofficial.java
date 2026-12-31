package com.portofino.realtrainmodunofficial;

import net.neoforged.api.distmarker.Dist;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** mod 本体 */
@Mod(RealTrainModUnofficial.MODID)
public class RealTrainModUnofficial {
    public static final String MODID = "realtrainmodunofficial";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final String BUILD_TAG = net.neoforged.fml.ModList.get()
        .getModContainerById(MODID)
        .map(c -> c.getModInfo().getVersion().toString())
        .orElse("dev");

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
        CREATIVE_MODE_TABS.register("main_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.realtrainmodunofficial"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> RealTrainModUnofficialItems.RAIL_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> acceptMainTab(output)).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> INDUSTRY_TAB =
        CREATIVE_MODE_TABS.register("industry_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.realtrainmodunofficial.industry"))
            .withTabsAfter(MAIN_TAB.getKey())
            .icon(() -> RealTrainModUnofficialItems.PIPE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> acceptIndustryTab(output)).build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOOLS_TAB =
        CREATIVE_MODE_TABS.register("tools_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.realtrainmodunofficial.tools"))
            .withTabsAfter(INDUSTRY_TAB.getKey())
            .icon(() -> RealTrainModUnofficialItems.WRENCH_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> acceptToolsTab(output)).build());

    private static void acceptMainTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        output.accept(RealTrainModUnofficialItems.IRON_PILLAR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.STATION_CORE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MARKER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MARKER_SWITCH_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MARKER_STRAIGHT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_RS_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_INC_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_DEC_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_WIRELESS_ITEM.get()); // 無線
        output.accept(RealTrainModUnofficialItems.TRAIN_WORKBENCH_ITEM.get());
        output.accept(RealTrainModUnofficialItems.RAIL_WORKBENCH_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MOVING_MACHINE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.VEHICLE_GENERATOR_ITEM.get());

        output.accept(RealTrainModUnofficialItems.FLUORESCENT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.PLANT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.INSULATOR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.PIPE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.CROSSING_GATE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.RAILROAD_SIGN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNAL_ITEM.get());
        output.accept(RealTrainModUnofficialItems.CONNECTOR_INPUT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.CONNECTOR_OUTPUT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.ATC_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_DETECTOR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TICKET_GATE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.BUMPING_POST_ITEM.get());
        output.accept(RealTrainModUnofficialItems.OVERHEAD_LINE_POLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.POINT_MACHINE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SIGNBOARD_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TICKET_VENDOR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.LIGHT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.FLAG_ITEM.get());
        output.accept(RealTrainModUnofficialItems.STAIR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SCAFFOLD_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SPEAKER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRANSPONDER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MECHANISM_ITEM.get());

        output.accept(RealTrainModUnofficialItems.TRAIN_DIESEL_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_FREIGHT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_TANKER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_TEST_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MOTORMAN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.NPC_ITEM.get());
        for (int i = 0; i < 3; ++i) {
            output.accept(jp.ngt.rtm.item.ItemCargo.create(
                RealTrainModUnofficialItems.ITEM_CARGO.get(), i));
        }
        output.accept(RealTrainModUnofficialItems.RAIL_ITEM.get());
        acceptRailItems(output);
        output.accept(RealTrainModUnofficialItems.CAR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.WIRE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.ITEM_DECORATION.get());
        output.accept(RealTrainModUnofficialItems.BOGIE_ITEM.get()); // メタ値 0, 1, 2, 3, 4, 8
        for (var entry : RealTrainModUnofficialItems.MATERIAL_ITEMS.entrySet()) {
            output.accept(entry.getValue().get());
        }
        output.accept(RealTrainModUnofficialItems.TICKET_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TICKET_BOOK_ITEM.get());
        output.accept(RealTrainModUnofficialItems.IC_CARD_ITEM.get());
    }

    private static void acceptIndustryTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        output.accept(RealTrainModUnofficialItems.STEEL_MATERIAL_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SLOT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.FIRE_BRICK_ITEM.get());
        output.accept(RealTrainModUnofficialItems.HOT_STOVE_BRICK_ITEM.get());
        output.accept(RealTrainModUnofficialItems.BRICK_SLAB_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MIRROR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MIRROR_CUBE_ITEM.get());
        for (jp.ngt.rtm.entity.fluid.FluidType type : jp.ngt.rtm.item.ItemBucketLiquid.FLUID_LIST) {
            output.accept(jp.ngt.rtm.item.ItemBucketLiquid.getItem(
                type, jp.ngt.rtm.item.ItemBucketLiquid.MAX_COUNT - 1, type.meltingPoint));
        }
        output.accept(RealTrainModUnofficialItems.IRON_HACKSAW_ITEM.get());
        output.accept(RealTrainModUnofficialItems.PADDLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.BELLOWS_ITEM.get());
        output.accept(RealTrainModUnofficialItems.INGOT_STEEL_ITEM.get());
        output.accept(RealTrainModUnofficialItems.COKE_ITEM.get());
    }

    private static void acceptToolsTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        output.accept(RealTrainModUnofficialItems.EFFECT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.CROWBAR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.WRENCH_ITEM.get());
        output.accept(RealTrainModUnofficialItems.PAINTER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.NVD_ITEM.get());
        output.accept(RealTrainModUnofficialItems.HANDGUN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.AUTOLOADING_RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SNIPER_RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SMG_ITEM.get());
        output.accept(RealTrainModUnofficialItems.AMR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.CAMERA_ITEM.get());
        for (var entry : RealTrainModUnofficialItems.MONEY_ITEMS.entrySet()) {
            output.accept(entry.getValue().get());
        }
        output.accept(RealTrainModUnofficialItems.MAGAZINE_HANDGUN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_ALR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_SR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_SMG_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_AMR_ITEM.get());
        jp.ngt.rtm.item.ItemAmmunition.forEachSubItem(
            output::accept, RealTrainModUnofficialItems.BULLET_ITEM.get());
    }

    private static void acceptRailItems(net.minecraft.world.item.CreativeModeTab.Output output) {
        java.util.List<com.portofino.realtrainmodunofficial.rail.RailDefinition> defs =
            com.portofino.realtrainmodunofficial.rail.RailRegistry.getAll();
        if (defs.isEmpty()) {
            output.accept(RealTrainModUnofficialItems.RAIL_ITEM.get());
            return;
        }
        for (var def : defs) {
            net.minecraft.world.item.ItemStack stack =
                new net.minecraft.world.item.ItemStack(RealTrainModUnofficialItems.RAIL_ITEM.get());
            stack.set(com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get(), def.getId());
            var ballastSets = def.getBallastSets();
            if (ballastSets != null && !ballastSets.isEmpty()) {
                stack.set(com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents.SELECTED_BALLAST.get(),
                    ballastSets.get(0).blockId());
            }
            output.accept(stack);
        }
    }

    public RealTrainModUnofficial(IEventBus modEventBus, ModContainer modContainer, Dist dist) {
        LOGGER.info("[RTMU] {}", BUILD_TAG);
        try {
            org.apache.logging.log4j.core.config.Configurator.setLevel(
                "com.portofino.realtrainmodunofficial",
                org.apache.logging.log4j.Level.INFO
            );
        } catch (Throwable t) {
            LOGGER.warn("Failed to set log level for rtmu: {}", t.toString());
        }

        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, RTMUConfig.SPEC);
        modEventBus.addListener(net.neoforged.fml.event.config.ModConfigEvent.class, RTMUConfig::onConfig);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, event -> {
            if (jp.ngt.rtm.RTMConfig.deleteBat && event.getEntity() instanceof net.minecraft.world.entity.ambient.Bat) event.setCanceled(true);
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackSender.forget(event.getEntity().getUUID());
            jp.ngt.rtm.entity.train.EntityTrainBase.leaveOnLogout(event.getEntity());
            if (event.getEntity().level() instanceof net.minecraft.server.level.ServerLevel level) {
                jp.ngt.rtm.electric.ElectricalWiringManager.get(level).removePlayerConnections(event.getEntity());
            }
        });
        modEventBus.addListener(FMLCommonSetupEvent.class, this::commonSetup);
        modEventBus.addListener(RegisterPayloadHandlersEvent.class, this::registerNetwork);
        modEventBus.addListener(net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent.class, event ->
            {
                event.register(com.portofino.realtrainmodunofficial.world.TrainChunkLoader.CONTROLLER);
                event.register(com.portofino.realtrainmodunofficial.world.WirelessChunkLoader.CONTROLLER);
            });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStartedEvent.class,
            event -> com.portofino.realtrainmodunofficial.world.WirelessChunkLoader.start(event.getServer()));

        RealTrainModUnofficialBlocks.BLOCKS.register(modEventBus);
        jp.apple.appleextended.AppleExtended.register(modEventBus);
        RealTrainModUnofficialMenus.MENUS.register(modEventBus);
        com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes.RECIPE_TYPES.register(modEventBus);
        com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        jp.ngt.rtm.rail.RTMRailBlocks.REGISTER.register(modEventBus);
        jp.ngt.rtm.rail.RTMRailBlockEntities.REGISTER.register(modEventBus);
        jp.ngt.rtm.item.RTMItems.REGISTER.register(modEventBus);
        jp.ngt.rtm.entity.RTMEntities.REGISTER.register(modEventBus);
        RealTrainModUnofficialItems.ITEMS.register(modEventBus);
        com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.ENTITY_TYPES.register(modEventBus);
        RealTrainModUnofficialBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        RealTrainModUnofficialComponents.REGISTRAR.register(modEventBus);
        RealTrainModUnofficialSounds.SOUNDS.register(modEventBus);
        RealTrainModUnofficialArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStartingEvent.class,
             e ->
                jp.ngt.rtm.block.decoration.DecorationStore.INSTANCE.loadModels(e.getServer()));
        // 前のワールドの編成を残さない
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStoppedEvent.class,
             e -> {
                jp.ngt.rtm.entity.train.util.FormationManager.getInstance().clearFormations();
                jp.ngt.rtm.electric.ElectricalWiringManager.clearAll();
                jp.ngt.rtm.electric.TileEntitySignalConverter.clearWireless();
            });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class,
             e -> {
                if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) {
                    jp.ngt.rtm.block.decoration.DecorationStore.INSTANCE.syncAllTo(sp);
                }
            });

    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BundledPackInstaller.installDefaultPacks();
            com.portofino.realtrainmodunofficial.rail.RailPackLoader.load();
            com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader.load();
            com.portofino.realtrainmodunofficial.installedobject.InstalledObjectPackLoader.load();
        });
    }

    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        com.portofino.realtrainmodunofficial.network.RealTrainModUnofficialNetwork.registerPayloadHandlers(event);
    }

}
