package net.neoforged.neoforge.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;

/** ブロックと相手への操作 */
public class PlayerInteractEvent extends PlayerEvent implements ICancellableEvent {
    private final BlockPos pos;
    private final Direction face;
    private InteractionResult cancellationResult = InteractionResult.PASS;

    protected PlayerInteractEvent(Player player, BlockPos pos, Direction face) {
        super(player);
        this.pos = pos;
        this.face = face;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    /** 相手がブロックでなければ null */
    public Direction getFace() {
        return this.face;
    }

    public InteractionResult getCancellationResult() {
        return this.cancellationResult;
    }

    public void setCancellationResult(InteractionResult result) {
        this.cancellationResult = result;
    }

    public static class RightClickBlock extends PlayerInteractEvent {
        public RightClickBlock(Player player, BlockPos pos, Direction face) {
            super(player, pos, face);
        }
    }

    public static class LeftClickBlock extends PlayerInteractEvent {
        public enum Action {
            START
        }

        public LeftClickBlock(Player player, BlockPos pos, Direction face) {
            super(player, pos, face);
        }

        public Action getAction() {
            return Action.START;
        }
    }

    public static class EntityInteract extends PlayerInteractEvent {
        private final Entity target;

        public EntityInteract(Player player, Entity target) {
            super(player, target.blockPosition(), null);
            this.target = target;
        }

        public Entity getTarget() {
            return this.target;
        }
    }
}
