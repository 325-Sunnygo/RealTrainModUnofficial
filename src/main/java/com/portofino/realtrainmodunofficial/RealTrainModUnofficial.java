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

@Mod(RealTrainModUnofficial.MODID)
public class RealTrainModUnofficial {
    public static final String MODID = "realtrainmodunofficial";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** build server/client build */
    /** log jar (1.0.18 ) … */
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

    /** CreativeTabRTM.tabIndustry ( ) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> INDUSTRY_TAB =
        CREATIVE_MODE_TABS.register("industry_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.realtrainmodunofficial.industry"))
            .withTabsAfter(MAIN_TAB.getKey())
            .icon(() -> RealTrainModUnofficialItems.PIPE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> acceptIndustryTab(output)).build());

    /** CreativeTabRTM.tabRTMTools ( ) */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TOOLS_TAB =
        CREATIVE_MODE_TABS.register("tools_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.realtrainmodunofficial.tools"))
            .withTabsAfter(INDUSTRY_TAB.getKey())
            .icon(() -> RealTrainModUnofficialItems.WRENCH_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> acceptToolsTab(output)).build());

    // ★RTMU ( )

    /** RTM (1.7.10) same */
    private static void acceptMainTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        // ===== original tabRailway ===== ★ original register : RTMBloc…
        output.accept(RealTrainModUnofficialItems.IRON_PILLAR_ITEM.get());          // ironPillar
        output.accept(RealTrainModUnofficialItems.STATION_CORE_ITEM.get());         // stationCore
        output.accept(RealTrainModUnofficialItems.MARKER_ITEM.get());               // marker
        output.accept(RealTrainModUnofficialItems.MARKER_SWITCH_ITEM.get());        // markerSwitch
        output.accept(RealTrainModUnofficialItems.MARKER_STRAIGHT_ITEM.get());      // markerStraight
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_ITEM.get());     // signalConverter:0
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_RS_ITEM.get());  // signalConverter:1
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_INC_ITEM.get()); // signalConverter:2
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_DEC_ITEM.get()); // signalConverter:3
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONVERTER_WIRELESS_ITEM.get()); // signalConverter:4 (無線)
        output.accept(RealTrainModUnofficialItems.TRAIN_WORKBENCH_ITEM.get());      // trainWorkBench:0
        output.accept(RealTrainModUnofficialItems.RAIL_WORKBENCH_ITEM.get());       // trainWorkBench:1
        output.accept(RealTrainModUnofficialItems.MOVING_MACHINE_ITEM.get());       // movingMachine:0
        output.accept(RealTrainModUnofficialItems.VEHICLE_GENERATOR_ITEM.get());     // movingMachine:1

        // --- RTMItem.init() (RAILWAY) --- installedObject:…
        output.accept(RealTrainModUnofficialItems.FLUORESCENT_ITEM.get());     // FLUORESCENT(0)
        output.accept(RealTrainModUnofficialItems.PLANT_ITEM.get());           // PLANT(1)
        output.accept(RealTrainModUnofficialItems.INSULATOR_ITEM.get());       // INSULATOR(3)
        output.accept(RealTrainModUnofficialItems.PIPE_ITEM.get());            // PIPE(4)
        output.accept(RealTrainModUnofficialItems.CROSSING_GATE_ITEM.get());   // CROSSING(5)
        output.accept(RealTrainModUnofficialItems.RAILROAD_SIGN_ITEM.get());   // RAILLOAD_SIGN(6)
        output.accept(RealTrainModUnofficialItems.SIGNAL_ITEM.get());          // SIGNAL(7)
        output.accept(RealTrainModUnofficialItems.CONNECTOR_INPUT_ITEM.get()); // CONNECTOR_IN(8)
        output.accept(RealTrainModUnofficialItems.CONNECTOR_OUTPUT_ITEM.get());// CONNECTOR_OUT(9)
        output.accept(RealTrainModUnofficialItems.ATC_ITEM.get());             // ATC(10)
        output.accept(RealTrainModUnofficialItems.TRAIN_DETECTOR_ITEM.get()); // TRAIN_DETECTOR(11)
        output.accept(RealTrainModUnofficialItems.TICKET_GATE_ITEM.get());     // TURNSTILE(12)
        output.accept(RealTrainModUnofficialItems.BUMPING_POST_ITEM.get());    // BUMPING_POST(13)
        output.accept(RealTrainModUnofficialItems.OVERHEAD_LINE_POLE_ITEM.get());// LINEPOLE(14)
        output.accept(RealTrainModUnofficialItems.POINT_MACHINE_ITEM.get());   // POINT(16)
        output.accept(RealTrainModUnofficialItems.SIGNBOARD_ITEM.get());       // SIGNBOARD(17)
        output.accept(RealTrainModUnofficialItems.TICKET_VENDOR_ITEM.get());   // TICKET_VENDOR(18)
        output.accept(RealTrainModUnofficialItems.LIGHT_ITEM.get());           // LIGHT(19)
        output.accept(RealTrainModUnofficialItems.FLAG_ITEM.get());            // FLAG(20)
        output.accept(RealTrainModUnofficialItems.STAIR_ITEM.get());           // STAIR(21)
        output.accept(RealTrainModUnofficialItems.SCAFFOLD_ITEM.get());        // SCAFFOLD(22)
        output.accept(RealTrainModUnofficialItems.SPEAKER_ITEM.get());         // SPEAKER(23)
        output.accept(RealTrainModUnofficialItems.MECHANISM_ITEM.get());       // MECHANISM(24)

        // itemtrain: 0= 1= 2= 3= 127=
        output.accept(RealTrainModUnofficialItems.TRAIN_DIESEL_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_FREIGHT_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_TANKER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.TRAIN_TEST_ITEM.get());
        // itemMotorman: 0=driving 1=NPC
        output.accept(RealTrainModUnofficialItems.MOTORMAN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.NPC_ITEM.get());
        // itemCargo: 0= 1= 2= for
        for (int i = 0; i < 3; ++i) {
            output.accept(jp.ngt.rtm.item.ItemCargo.create(
                RealTrainModUnofficialItems.ITEM_CARGO.get(), i));
        }
        output.accept(RealTrainModUnofficialItems.RAIL_ITEM.get());            // itemLargeRail
        // itemLargeRail: original getSubItems — add one entry per rail model+ballast combo
        acceptRailItems(output);
        output.accept(RealTrainModUnofficialItems.CAR_ITEM.get());             // itemVehicle
        output.accept(RealTrainModUnofficialItems.WIRE_ITEM.get());            // itemWire
        output.accept(RealTrainModUnofficialItems.ITEM_DECORATION.get());      // decoration_block
        output.accept(RealTrainModUnofficialItems.BOGIE_ITEM.get());           // bogie material: メタ 0/1/2/3/4/8
        for (var entry : RealTrainModUnofficialItems.MATERIAL_ITEMS.entrySet()) {
            output.accept(entry.getValue().get());
        }
        output.accept(RealTrainModUnofficialItems.TICKET_ITEM.get());          // ticket
        output.accept(RealTrainModUnofficialItems.TICKET_BOOK_ITEM.get());     // ticketBook
        output.accept(RealTrainModUnofficialItems.IC_CARD_ITEM.get());         // icCard

        // ===== original tabIndustry ===== RTMU (…

        // ===== original tabRTMTools ===== original money RTMU …

        // ===== + RTMU ( ) ===== RTM_ …
        acceptNeoMcteTab(output);
    }

    /** RTMU RTM */
    /** tabIndustry */
    /** CreativeTabRTM.INDUSTRY */
    /** CreativeTabRTM.INDUSTRY */
    private static void acceptIndustryTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        // --- RTMBlock.init() (INDUSTRY) ---
        output.accept(RealTrainModUnofficialItems.STEEL_MATERIAL_ITEM.get());  // steelMaterial
        output.accept(RealTrainModUnofficialItems.SLOT_ITEM.get());            // slot
        output.accept(RealTrainModUnofficialItems.FIRE_BRICK_ITEM.get());      // fireBrick
        output.accept(RealTrainModUnofficialItems.HOT_STOVE_BRICK_ITEM.get()); // hotStoveBrick
        output.accept(RealTrainModUnofficialItems.BRICK_SLAB_ITEM.get());      // brickSlab --- RTMItem.init() (INDUSTRY) ---
        output.accept(RealTrainModUnofficialItems.MIRROR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MIRROR_CUBE_ITEM.get());
        // bucket_liquid: original getSubItems same /
        for (jp.ngt.rtm.entity.fluid.FluidType type : jp.ngt.rtm.item.ItemBucketLiquid.FLUID_LIST) {
            output.accept(jp.ngt.rtm.item.ItemBucketLiquid.getItem(
                type, jp.ngt.rtm.item.ItemBucketLiquid.MAX_COUNT - 1, type.meltingPoint));
        }
        output.accept(RealTrainModUnofficialItems.IRON_HACKSAW_ITEM.get());    // iron_hacksaw
        output.accept(RealTrainModUnofficialItems.PADDLE_ITEM.get());          // paddle
        output.accept(RealTrainModUnofficialItems.BELLOWS_ITEM.get());         // bellows
        output.accept(RealTrainModUnofficialItems.INGOT_STEEL_ITEM.get());     // steel_ingot
        output.accept(RealTrainModUnofficialItems.COKE_ITEM.get());            // coke
    }

    /** tabRTMTools */
    /** CreativeTabRTM.TOOLS */
    /** CreativeTabRTM.TOOLS RTMItem.init register */
    private static void acceptToolsTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        output.accept(RealTrainModUnofficialItems.CROWBAR_ITEM.get());         // crowbar
        output.accept(RealTrainModUnofficialItems.WRENCH_ITEM.get());          // wrench (本家tab=null・要望で表示)
        output.accept(RealTrainModUnofficialItems.PAINTER_ITEM.get());         // paintTool
        output.accept(RealTrainModUnofficialItems.NVD_ITEM.get());             // nvd
        output.accept(RealTrainModUnofficialItems.HANDGUN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.AUTOLOADING_RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SNIPER_RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.SMG_ITEM.get());
        output.accept(RealTrainModUnofficialItems.AMR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.CAMERA_ITEM.get());          // camera
        for (var entry : RealTrainModUnofficialItems.MONEY_ITEMS.entrySet()) {
            output.accept(entry.getValue().get());
        }
        output.accept(RealTrainModUnofficialItems.MAGAZINE_HANDGUN_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_RIFLE_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_ALR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_SR_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_SMG_ITEM.get());
        output.accept(RealTrainModUnofficialItems.MAGAZINE_AMR_ITEM.get());
        // bullet: / /
        jp.ngt.rtm.item.ItemAmmunition.forEachSubItem(
            output::accept, RealTrainModUnofficialItems.BULLET_ITEM.get());
    }

    /** Neo MCTE main fromcall */
    private static void acceptNeoMcteTab(net.minecraft.world.item.CreativeModeTab.Output output) {
        // SignalControllerMod (masa300) : signal positionset
        output.accept(RealTrainModUnofficialItems.SIGNAL_CONTROLLER_ITEM.get());
        output.accept(RealTrainModUnofficialItems.POS_SETTING_TOOL_0.get());
        output.accept(RealTrainModUnofficialItems.POS_SETTING_TOOL_1.get());
    }

    /**
     * Accept rail items — one entry per rail model+ballast combo (matches original RTM getSubItems behavior)
     */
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

    /** mods 1.7.10 mod from block dedicated */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXTERNAL_BUILDING_TAB =
        CREATIVE_MODE_TABS.register("external_building_tab", () -> CreativeModeTab.builder()
            .title(Component.literal("外部建材 (1.7.10)"))
            .withTabsAfter(TOOLS_TAB.getKey())
            .icon(() -> com.portofino.realtrainmodunofficial.building.ExternalBuildingBlocks.TAB_ITEMS.isEmpty()
                ? new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICKS)
                : com.portofino.realtrainmodunofficial.building.ExternalBuildingBlocks.TAB_ITEMS.get(0).get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                for (var item : com.portofino.realtrainmodunofficial.building.ExternalBuildingBlocks.TAB_ITEMS) {
                    output.accept(item.get());
                }
            }).build());

    public RealTrainModUnofficial(IEventBus modEventBus, ModContainer modContainer, Dist dist) {
        // build ( number reuse )
        LOGGER.info("[RTMU] {}", BUILD_TAG);
        // lightweight optimization: log INFO (rendering )
        try {
            org.apache.logging.log4j.core.config.Configurator.setLevel(
                "com.portofino.realtrainmodunofficial",
                org.apache.logging.log4j.Level.INFO
            );
        } catch (Throwable t) {
            LOGGER.warn("Failed to set log level for rtmu: {}", t.toString());
        }

        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, RTMUConfig.SPEC);
        modEventBus.addListener(RTMUConfig::onConfig);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) -> {
            if (jp.ngt.rtm.RTMConfig.deleteBat && event.getEntity() instanceof net.minecraft.world.entity.ambient.Bat) event.setCanceled(true);
        });
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) ->
            com.portofino.realtrainmodunofficial.modelpack.transfer.ServerPackSender.forget(event.getEntity().getUUID()));
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerNetwork);
        // Legacy behavior.
        modEventBus.addListener((net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent event) ->
            event.register(com.portofino.realtrainmodunofficial.world.TrainChunkLoader.CONTROLLER));

        RealTrainModUnofficialBlocks.BLOCKS.register(modEventBus);
        RealTrainModUnofficialMenus.MENUS.register(modEventBus);
        com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes.RECIPE_TYPES.register(modEventBus);
        com.portofino.realtrainmodunofficial.recipe.RealTrainModUnofficialRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        // mods 1.7.10 mod blocktexture queue …
        com.portofino.realtrainmodunofficial.building.ExternalBuildingBlocks.init(modEventBus);
        // jp.ngt.rtm.rail: original rail/ (Phase 1)
        jp.ngt.rtm.rail.RTMRailBlocks.REGISTER.register(modEventBus);
        jp.ngt.rtm.rail.RTMRailBlockEntities.REGISTER.register(modEventBus);
        jp.ngt.rtm.item.RTMItems.REGISTER.register(modEventBus);
        // jp.ngt.rtm.entity: original train/bogie (Phase 2)
        jp.ngt.rtm.entity.RTMEntities.REGISTER.register(modEventBus);
        RealTrainModUnofficialItems.ITEMS.register(modEventBus);
        RealTrainModUnofficialEntities.ENTITIES.register(modEventBus);
        com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.ENTITY_TYPES.register(modEventBus);
        RealTrainModUnofficialBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        RealTrainModUnofficialComponents.REGISTRAR.register(modEventBus);
        RealTrainModUnofficialSounds.SOUNDS.register(modEventBus);
        RealTrainModUnofficialArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        // WebCTC mod (RTMU-WebCTC_1.21.1, webctc …
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
            (net.neoforged.neoforge.event.server.ServerStartingEvent e) ->
                com.portofino.realtrainmodunofficial.installedobject.SpeakerSoundConfig.load());
        // block model (world ngt/rtm/decoration/*.json)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
            (net.neoforged.neoforge.event.server.ServerStartingEvent e) ->
                jp.ngt.rtm.block.decoration.DecorationStore.INSTANCE.loadModels(e.getServer()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
            (net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
                if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) {
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(sp,
                        new com.portofino.realtrainmodunofficial.network.SyncSpeakerSoundsPayload(
                            java.util.Arrays.asList(
                                com.portofino.realtrainmodunofficial.installedobject.SpeakerSoundConfig.snapshot())));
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
            // Legacy behavior.
            com.portofino.realtrainmodunofficial.pack.PackPrerequisiteCheck.verify();
            com.portofino.realtrainmodunofficial.script.TrainScriptSystem.getInstance().initialize();
        });
    }

    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        com.portofino.realtrainmodunofficial.network.RealTrainModUnofficialNetwork.registerPayloadHandlers(event);
    }



}
