package com.portofino.realtrainmodunofficial.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.ShimEventBus;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** Fabric の入口。NeoForge のイベントを流す */
public class RtmuFabricInit implements ModInitializer {

    /** NeoForge の MOD バス */
    public static final ShimEventBus MOD_BUS = new ShimEventBus();

    private static com.portofino.realtrainmodunofficial.RealTrainModUnofficial instance;

    @Override
    public void onInitialize() {
        ModContainer container = new ModContainer();

        // 本体を作ると登録される
        Dist dist = net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()
            == net.fabricmc.api.EnvType.CLIENT ? Dist.CLIENT : Dist.DEDICATED_SERVER;
        instance = new com.portofino.realtrainmodunofficial.RealTrainModUnofficial(
            MOD_BUS, container, dist);

        RtmuSubscribers.registerCommon();

        // 起動時に 1 回
        container.getConfigs().forEach(config ->
            MOD_BUS.post(new net.neoforged.fml.event.config.ModConfigEvent.Loading(config)));
        SpawnDataPayload.register();
        MOD_BUS.post(new RegisterPayloadHandlersEvent());
        MOD_BUS.post(new FMLCommonSetupEvent());

        // 体力など
        var attrEvent = new net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent();
        MOD_BUS.post(attrEvent);
        attrEvent.getAttributes().forEach((type, supplier) ->
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry
                .register(type, supplier));

        // サーバーの動き
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            // getCurrentServer 用
            ServerLifecycleHooks.setCurrentServer(server);
            NeoForge.EVENT_BUS.post(new ServerStartingEvent(server));
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server ->
            NeoForge.EVENT_BUS.post(new ServerStartedEvent(server)));
        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.server.ServerStoppingEvent(server)));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.server.ServerStoppedEvent(server));
            ServerLifecycleHooks.setCurrentServer(null);
        });

        ServerTickEvents.END_SERVER_TICK.register(server ->
            NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(server)));

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) ->
            NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(dispatcher, registry,
                env == net.minecraft.commands.Commands.CommandSelection.DEDICATED
                    ? net.minecraft.commands.Commands.CommandSelection.DEDICATED
                    : net.minecraft.commands.Commands.CommandSelection.ALL)));

        // onLoad など
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents.BLOCK_ENTITY_LOAD
            .register((be, level) -> be.onLoad());
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            entity.onAddedToLevel();
            if (NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityJoinLevelEvent(entity)).isCanceled()) {
                entity.discard();
            }
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_UNLOAD
            .register((entity, level) -> entity.onRemovedFromLevel());

        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, be) ->
            !NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, player))
                .isCanceled());

        AttackBlockCallback.EVENT.register((player, level, hand, pos, side) ->
            interact(level, new PlayerInteractEvent.LeftClickBlock(player, pos, side)));
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
            interact(level, new PlayerInteractEvent.RightClickBlock(player, hit.getBlockPos(), hit.getDirection())));
        // 当たった位置つきの 2 回目は数えない
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
            hit != null ? InteractionResult.PASS : interact(level, new PlayerInteractEvent.EntityInteract(player, entity)));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
            interact(level, new AttackEntityEvent(player, entity)));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(handler.getPlayer())));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(handler.getPlayer())));

        com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.info(
            "[RTMU/Fabric] 共通初期化が完了しました");
    }

    /** 画面側で FAIL を返すとサーバーに届かない */
    private static InteractionResult interact(Level level, ICancellableEvent event) {
        boolean canceled = ((ICancellableEvent) NeoForge.EVENT_BUS.post((net.neoforged.bus.api.Event) event)).isCanceled();
        return !canceled ? InteractionResult.PASS : level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    public static com.portofino.realtrainmodunofficial.RealTrainModUnofficial instance() {
        return instance;
    }
}
