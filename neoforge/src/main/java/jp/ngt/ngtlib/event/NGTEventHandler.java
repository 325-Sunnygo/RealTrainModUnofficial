package jp.ngt.ngtlib.event;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.item.RtmWrenchItem;
import jp.ngt.mccompat.forge.AttackEntityEvent;
import jp.ngt.mccompat.forge.BlockEvent;
import jp.ngt.mccompat.forge.EntityInteractEvent;
import jp.ngt.mccompat.forge.ForgeEvents;
import jp.ngt.mccompat.forge.PlayerInteractEvent.Action;
import jp.ngt.ngtlib.protection.ProtectionManager;
import jp.ngt.ngtlib.util.PermissionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** 保護と権限の入口。旧イベントもここから流す */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID)
public final class NGTEventHandler {
    private NGTEventHandler() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        ProtectionManager.INSTANCE.loadData(event.getServer());
        PermissionManager.INSTANCE.load();
        jp.ngt.ngtlib.item.craft.RecipeManager.INSTANCE.apply(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ProtectionManager.INSTANCE.clear();
        TickProcessQueue.getInstance(jp.ngt.mccompat.forge.Side.SERVER).clear();
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        ProtectionManager.INSTANCE.sendDataToClient();
    }

    private static boolean post(Player player, Action action, BlockPos pos, Direction face) {
        return ForgeEvents.post(jp.ngt.mccompat.forge.PlayerInteractEvent.class, () ->
            new jp.ngt.mccompat.forge.PlayerInteractEvent(player, action, pos.getX(), pos.getY(), pos.getZ(),
                face == null ? 0 : face.get3DDataValue(), player.level()));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        boolean locked = ProtectionManager.INSTANCE.rightClickBlock(player, pos.getX(), pos.getY(), pos.getZ());
        if (post(player, Action.RIGHT_CLICK_BLOCK, pos, event.getFace()) | locked) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        boolean locked = ProtectionManager.INSTANCE.leftClickBlock(player, pos.getX(), pos.getY(), pos.getZ());
        boolean start = event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START;
        if (start && post(player, Action.LEFT_CLICK_BLOCK, pos, event.getFace()) | locked) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBreakBlock(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        BlockPos pos = event.getPos();
        if (ProtectionManager.INSTANCE.leftClickBlock(player, pos.getX(), pos.getY(), pos.getZ())
                || player.getMainHandItem().getItem() instanceof RtmWrenchItem
                || ForgeEvents.post(BlockEvent.BreakEvent.class, () ->
                    new BlockEvent.BreakEvent(player.level(), pos, event.getState().getBlock(), player))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (ProtectionManager.INSTANCE.rightClickEntity(player, event.getTarget())
                || ForgeEvents.post(EntityInteractEvent.class, () -> new EntityInteractEvent(player, event.getTarget()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        Player player = event.getEntity();
        if (ProtectionManager.INSTANCE.leftClickEntity(player, event.getTarget())
                || ForgeEvents.post(AttackEntityEvent.class, () -> new AttackEntityEvent(player, event.getTarget()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        TickProcessQueue queue = TickProcessQueue.getInstance(jp.ngt.mccompat.forge.Side.SERVER);
        if (!queue.isEmpty()) {
            event.getServer().getAllLevels().forEach(queue::onTick);
        }
    }
}
