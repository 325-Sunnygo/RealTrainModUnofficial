package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.client.renderer.RailCoreBlockEntityRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.RtmBogieRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.RtmTrainRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.TrainBogieEntityRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.TrainEntityRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.TrainSeatEntityRenderer;
import com.portofino.realtrainmodunofficial.client.TrainControlKeyMappings;
import com.portofino.realtrainmodunofficial.client.renderer.CarRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectBlockEntityRenderer;
import com.portofino.realtrainmodunofficial.client.sound.ExternalSoundPackBridge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RealTrainModUnofficialClientModEvents {
    private RealTrainModUnofficialClientModEvents() {
    }

    /** KaizPatchX customIconTexture */
    @SubscribeEvent
    public static void wrapCustomIconModels(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event) {
        int wrapped = 0;
        for (var entry : event.getModels().entrySet()) {
            net.minecraft.client.resources.model.ModelResourceLocation key = entry.getKey();
            if (!RealTrainModUnofficial.MODID.equals(key.id().getNamespace())) {
                continue;
            }
            // item model (block statemodel outer)
            if (!"inventory".equals(key.getVariant())) {
                continue;
            }
            entry.setValue(
                com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemModel
                    .wrap(entry.getValue()));
            wrapped++;
        }
        com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer.clear();
        RealTrainModUnofficial.LOGGER.debug(
            "[RTMU] customIconTexture 用にアイテムモデルを {} 個包みました", wrapped);
    }

    /** / variant */
    /** */
    @SubscribeEvent
    public static void registerScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(RealTrainModUnofficialMenus.WORK_BENCH.get(),
            com.portofino.realtrainmodunofficial.client.screen.WorkBenchScreen::new);
        event.register(RealTrainModUnofficialMenus.NPC.get(),
            com.portofino.realtrainmodunofficial.client.screen.NpcScreen::new);
    }

    @SubscribeEvent
    public static void registerItemProperties(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(RealTrainModUnofficialBlocks.MIRROR.get(), net.minecraft.client.renderer.RenderType.cutout());
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(RealTrainModUnofficialBlocks.MIRROR_CUBE.get(), net.minecraft.client.renderer.RenderType.cutout());
            net.minecraft.resources.ResourceLocation key =
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    RealTrainModUnofficial.MODID, "variant");
            // ★ClampedItemPropertyFunction value 0 1 var…
            net.minecraft.client.renderer.item.ItemPropertyFunction fn =
                (stack, level, entity, seed) -> {
                    Integer v = stack.get(
                        com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents
                            .ITEM_VARIANT.get());
                    return v == null ? 0.0F : v;
                };
            net.minecraft.client.renderer.item.ItemProperties.register(
                RealTrainModUnofficialItems.BULLET_ITEM.get(), key, fn);
            net.minecraft.client.renderer.item.ItemProperties.register(
                RealTrainModUnofficialItems.ITEM_CARGO.get(), key, fn);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // block ( generate )
        event.registerEntityRenderer(jp.ngt.rtm.entity.RTMEntities.NGTO_CAR.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NgtoVehicleRenderer::new);
        event.registerEntityRenderer(jp.ngt.rtm.entity.RTMEntities.NGTO_SHIP.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NgtoVehicleRenderer::new);
        event.registerEntityRenderer(jp.ngt.rtm.entity.RTMEntities.NGTO_PLANE.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NgtoVehicleRenderer::new);

        // NPC (original RenderNPC)
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.NPC.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NpcRenderer::new
        );

        // (original RenderContainer / RenderArtillery)
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.CONTAINER.get(),
            com.portofino.realtrainmodunofficial.client.renderer.CargoRenderer::new
        );
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.ARTILLERY.get(),
            com.portofino.realtrainmodunofficial.client.renderer.CargoRenderer::new
        );
        // for (original RenderTie: 2.5x0.125x2.5 )
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.TIE.get(),
            com.portofino.realtrainmodunofficial.client.renderer.TieRenderer::new
        );

        // / (original RenderFluid)
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.FLUID.get(),
            com.portofino.realtrainmodunofficial.client.renderer.FluidRenderer::new
        );

        // (original RenderBullet)
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.BULLET.get(),
            com.portofino.realtrainmodunofficial.client.renderer.BulletRenderer::new
        );


        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.MIRROR.get(),com.portofino.realtrainmodunofficial.client.mirror.MirrorBlockRenderer::new);
        // block (original RenderDecoration)
        event.registerBlockEntityRenderer(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.DECORATION.get(),
            com.portofino.realtrainmodunofficial.client.renderer.DecorationRenderer::new
        );

        // (neo mcte)
        event.registerBlockEntityRenderer(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.MINIATURE.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MiniatureBlockEntityRenderer::new
        );

        // rail blockentity register MQOmodelrendering jp.ngt.rtm.rai…
        event.registerBlockEntityRenderer(
            jp.ngt.rtm.rail.RTMRailBlockEntities.LARGE_RAIL_NORMAL_CORE.get(),
            RailCoreBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
            jp.ngt.rtm.rail.RTMRailBlockEntities.LARGE_RAIL_SWITCH_CORE.get(),
            RailCoreBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
            jp.ngt.rtm.rail.RTMRailBlockEntities.LARGE_RAIL_SLOPE_CORE.get(),
            RailCoreBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
            jp.ngt.rtm.rail.RTMRailBlockEntities.TURNTABLE_CORE.get(),
            RailCoreBlockEntityRenderer::new
        );
        // distance ( ) display
        event.registerBlockEntityRenderer(
            jp.ngt.rtm.rail.RTMRailBlockEntities.MARKER.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MarkerBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
            RealTrainModUnofficialBlockEntities.INSTALLED_OBJECT.get(),
            InstalledObjectBlockEntityRenderer::new
        );
        // jp.ngt.rtm.entity: original train/bogie (Phase 2 )
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.TRAIN.get(),
            RtmTrainRenderer::new
        );
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.BOGIE.get(),
            RtmBogieRenderer::new
        );
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.FLOOR.get(),
            com.portofino.realtrainmodunofficial.client.renderer.RtmFloorRenderer::new
        );
        if (RealTrainModUnofficialEntities.TRAIN.isBound()) {
            event.registerEntityRenderer(
                RealTrainModUnofficialEntities.TRAIN.get(),
                TrainEntityRenderer::new
            );
        }
        if (RealTrainModUnofficialEntities.TRAIN_BOGIE.isBound()) {
            event.registerEntityRenderer(
                RealTrainModUnofficialEntities.TRAIN_BOGIE.get(),
                TrainBogieEntityRenderer::new
            );
        }
        if (RealTrainModUnofficialEntities.TRAIN_SEAT.isBound()) {
            event.registerEntityRenderer(
                RealTrainModUnofficialEntities.TRAIN_SEAT.get(),
                TrainSeatEntityRenderer::new
            );
        }
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.CAR.get(),
            CarRenderer::new
        );
        // Legacy behavior.
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.ATC.get(),
            com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectEntityRenderer::new
        );
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRAIN_DETECTOR.get(),
            com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectEntityRenderer::new
        );
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities
                .BUMPING_POST_ENTITY.get(),
            com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectEntityRenderer::new
        );
        // Legacy behavior.
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.MOTORMAN.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MotormanRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        TrainControlKeyMappings.register(event);
        // key (keyconfig ) CameraKeyMappings reference
    }

    /** / for */
    @SubscribeEvent
    public static void registerShaders(net.neoforged.neoforge.client.event.RegisterShadersEvent event)
            throws java.io.IOException {
        com.portofino.realtrainmodunofficial.client.camera.CameraPostProcessor.registerShaders(event);
        com.portofino.realtrainmodunofficial.client.mirror.MirrorResolve.register(event);
        com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes.register(event);
    }

    @SubscribeEvent
    public static void registerPackFinders(AddPackFindersEvent event) {
        ExternalSoundPackBridge.register(event);
        // mods 1.7.10 block blockstate/model/text…
        com.portofino.realtrainmodunofficial.client.building.ExternalBuildingPackBridge.register(event);
    }

    // Legacy behavior.
    private static final int MARKER_COLOR = 0xFF3B30;        // 赤
    private static final int MARKER_SWITCH_COLOR = 0x0028C8; // 濃い青(本家寄り)

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
            (state, tintGetter, pos, tintIndex) -> MARKER_COLOR,
            jp.ngt.rtm.rail.RTMRailBlocks.MARKER.get()
        );
        event.register(
            (state, tintGetter, pos, tintIndex) -> MARKER_SWITCH_COLOR,
            jp.ngt.rtm.rail.RTMRailBlocks.MARKER_SWITCH.get()
        );
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
            (stack, tintIndex) -> MARKER_COLOR,
            RealTrainModUnofficialItems.MARKER_ITEM.get()
        );
        event.register(
            (stack, tintIndex) -> MARKER_SWITCH_COLOR,
            RealTrainModUnofficialItems.MARKER_SWITCH_ITEM.get()
        );
    }



}
