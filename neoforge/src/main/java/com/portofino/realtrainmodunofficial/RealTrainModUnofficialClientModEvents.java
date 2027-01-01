package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.client.renderer.RailCoreBlockEntityRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.RtmBogieRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.RtmTrainRenderer;
import com.portofino.realtrainmodunofficial.client.TrainControlKeyMappings;
import com.portofino.realtrainmodunofficial.client.renderer.CarRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectBlockEntityRenderer;
import com.portofino.realtrainmodunofficial.client.sound.ExternalSoundPackBridge;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.RTMRailBlocks;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/** 描画・色・画面の登録 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RealTrainModUnofficialClientModEvents {
    private RealTrainModUnofficialClientModEvents() {
    }

    @SubscribeEvent
    public static void wrapCustomIconModels(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event) {
        int wrapped = 0;
        for (var entry : event.getModels().entrySet()) {
            net.minecraft.client.resources.model.ModelResourceLocation key = entry.getKey();
            if (!RealTrainModUnofficial.MODID.equals(key.id().getNamespace())) {
                continue;
            }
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

    @SubscribeEvent
    public static void registerScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(RealTrainModUnofficialMenus.CARGO_CONTAINER.get(),
            net.minecraft.client.gui.screens.inventory.ContainerScreen::new);
        event.<com.portofino.realtrainmodunofficial.menu.WorkBenchMenu, com.portofino.realtrainmodunofficial.client.screen.WorkBenchScreen>register(RealTrainModUnofficialMenus.WORK_BENCH.get(),
            com.portofino.realtrainmodunofficial.client.screen.WorkBenchScreen::new);
        event.<com.portofino.realtrainmodunofficial.menu.WorkBenchMenu, com.portofino.realtrainmodunofficial.client.screen.WorkBenchScreen>register(RealTrainModUnofficialMenus.RAIL_WORK_BENCH.get(),
            com.portofino.realtrainmodunofficial.client.screen.WorkBenchScreen::new);
        event.<com.portofino.realtrainmodunofficial.menu.RailItemMenu, com.portofino.realtrainmodunofficial.client.screen.RailItemScreen>register(RealTrainModUnofficialMenus.RAIL_ITEM.get(),
            com.portofino.realtrainmodunofficial.client.screen.RailItemScreen::new);
        event.<com.portofino.realtrainmodunofficial.menu.TicketVendorMenu, com.portofino.realtrainmodunofficial.client.screen.TicketVendorScreen>register(RealTrainModUnofficialMenus.TICKET_VENDOR.get(),
            com.portofino.realtrainmodunofficial.client.screen.TicketVendorScreen::new);
        event.<com.portofino.realtrainmodunofficial.menu.NpcMenu, com.portofino.realtrainmodunofficial.client.screen.NpcScreen>register(RealTrainModUnofficialMenus.NPC.get(),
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
            // 船・飛行機・トロッコ・リフトの絵
            net.minecraft.client.renderer.item.ItemProperties.register(RealTrainModUnofficialItems.CAR_ITEM.get(), key,
                (stack, level, entity, seed) -> jp.ngt.mccompat.LegacyItemForms.damage(stack));
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(jp.ngt.rtm.entity.RTMEntities.NGTO_CAR.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NgtoVehicleRenderer::new);
        event.registerEntityRenderer(jp.ngt.rtm.entity.RTMEntities.NGTO_SHIP.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NgtoVehicleRenderer::new);
        event.registerEntityRenderer(jp.ngt.rtm.entity.RTMEntities.NGTO_PLANE.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NgtoVehicleRenderer::new);

        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.NPC.get(),
            com.portofino.realtrainmodunofficial.client.renderer.NpcRenderer::new
        );

        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.CONTAINER.get(),
            com.portofino.realtrainmodunofficial.client.renderer.CargoRenderer::new
        );
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.ARTILLERY.get(),
            com.portofino.realtrainmodunofficial.client.renderer.CargoRenderer::new
        );
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.TIE.get(),
            com.portofino.realtrainmodunofficial.client.renderer.TieRenderer::new
        );

        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.FLUID.get(),
            com.portofino.realtrainmodunofficial.client.renderer.FluidRenderer::new
        );

        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.BULLET.get(),
            com.portofino.realtrainmodunofficial.client.renderer.BulletRenderer::new
        );

        jp.apple.appleextended.client.AppleClient.registerRenderers(event);
        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.EFFECT.get(),com.portofino.realtrainmodunofficial.client.renderer.EffectRenderer::new);
        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.MOVING_MACHINE.get(),com.portofino.realtrainmodunofficial.client.renderer.MovingMachineRenderer::new);
        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.CONVERTER_CORE.get(),com.portofino.realtrainmodunofficial.client.renderer.ConverterRenderer::new);
        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.PAINT.get(),com.portofino.realtrainmodunofficial.client.renderer.PaintRenderer::new);
        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.MIRROR.get(),com.portofino.realtrainmodunofficial.client.mirror.MirrorBlockRenderer::new);
        event.registerBlockEntityRenderer(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.DECORATION.get(),
            com.portofino.realtrainmodunofficial.client.renderer.DecorationRenderer::new
        );

        event.registerBlockEntityRenderer(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.MINIATURE.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MiniatureBlockEntityRenderer::new
        );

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
        event.registerBlockEntityRenderer(
            jp.ngt.rtm.rail.RTMRailBlockEntities.MARKER.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MarkerBlockEntityRenderer::new
        );
        event.registerBlockEntityRenderer(
            RealTrainModUnofficialBlockEntities.INSTALLED_OBJECT.get(),
            InstalledObjectBlockEntityRenderer::new
        );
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
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.CAR.get(),
            CarRenderer::new
        );
        event.registerEntityRenderer(com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.LIFT.get(), CarRenderer::new);
        event.registerEntityRenderer(com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TROLLEY.get(),
            com.portofino.realtrainmodunofficial.client.renderer.TrolleyRenderer::new);
        event.registerBlockEntityRenderer(RealTrainModUnofficialBlockEntities.MECHANISM.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MechanismRenderer::new);
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.ATC.get(),
            com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectEntityRenderer::new
        );
        event.registerEntityRenderer(
            com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRANSPONDER.get(),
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
        event.registerEntityRenderer(
            jp.ngt.rtm.entity.RTMEntities.MOTORMAN.get(),
            com.portofino.realtrainmodunofficial.client.renderer.MotormanRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        TrainControlKeyMappings.register(event);
    }

    @SubscribeEvent
    public static void registerShaders(net.neoforged.neoforge.client.event.RegisterShadersEvent event)
            throws java.io.IOException {
        com.portofino.realtrainmodunofficial.client.camera.CameraPostProcessor.registerShaders(event);
        com.portofino.realtrainmodunofficial.client.mirror.MirrorResolve.register(event);
        com.portofino.realtrainmodunofficial.client.render.LegacyRenderTypes.register(event);
        jp.apple.appleextended.train.render.TrainFrontLightRenderer.register(event);
    }

    @SubscribeEvent
    public static void registerPackFinders(AddPackFindersEvent event) {
        ExternalSoundPackBridge.register(event);
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> ((BlockMarker) state.getBlock()).getColor(),
            RTMRailBlocks.MARKER.get(), RTMRailBlocks.MARKER_SWITCH.get(), RTMRailBlocks.MARKER_STRAIGHT.get(), RTMRailBlocks.MARKER_VOID.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> 0xFF000000 | ((BlockMarker) Block.byItem(stack.getItem())).getColor(),
            RealTrainModUnofficialItems.MARKER_ITEM.get(), RealTrainModUnofficialItems.MARKER_SWITCH_ITEM.get(),
            RealTrainModUnofficialItems.MARKER_STRAIGHT_ITEM.get(), RealTrainModUnofficialItems.MARKER_VOID_ITEM.get());
    }
}
