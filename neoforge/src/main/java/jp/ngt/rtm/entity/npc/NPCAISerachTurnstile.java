package jp.ngt.rtm.entity.npc;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.IcCardItem;
import com.portofino.realtrainmodunofficial.item.TicketItem;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.pathfinder.Path;

/** 近い改札へ行って切符で開ける */
public class NPCAISerachTurnstile extends Goal {
    protected final EntityNPC npc;
    protected float moveSpeed;
    protected BlockPos targetBlockPos;
    protected Path path;
    public boolean openedTurnstile;

    public NPCAISerachTurnstile(EntityNPC npc, float moveSpeed) {
        this.npc = npc;
        this.moveSpeed = moveSpeed;
    }

    @Override
    public boolean canUse() {
        this.openedTurnstile = false;
        this.targetBlockPos = null;
        BlockPos origin = this.npc.blockPosition();
        int range = 32;
        double distance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-range, -8, -range), origin.offset(range, 16, range))) {
            if (this.npc.level().getBlockEntity(pos) instanceof InstalledObjectBlockEntity tile && tile.getCategory() == InstalledObjectCategory.TICKET_GATE) {
                double square = this.npc.distanceToSqr(pos.getX(), pos.getY(), pos.getZ());
                if (square < distance) {
                    this.targetBlockPos = pos.immutable();
                    distance = square;
                }
            }
        }
        if (this.targetBlockPos == null) {
            return false;
        }
        this.path = this.npc.getNavigation().createPath(this.targetBlockPos.getX() + 0.5D, this.targetBlockPos.getY(), this.targetBlockPos.getZ() + 0.5D, 1);
        return this.path != null;
    }

    @Override
    public boolean canContinueToUse() {
        boolean arrived = this.npc.getNavigation().isDone();
        if (arrived && this.useTicket()) {
            if (this.npc.level().getBlockEntity(this.targetBlockPos) instanceof InstalledObjectBlockEntity gate) {
                gate.openGate();
            }
            this.openedTurnstile = true;
            return false;
        }
        return !arrived;
    }

    private boolean useTicket() {
        ItemStack held = this.npc.getMainHandItem();
        if (held.getItem() instanceof TicketItem ticket) {
            this.npc.setItemInHand(InteractionHand.MAIN_HAND, ticket.consume(held));
            return true;
        }
        return held.getItem() instanceof IcCardItem;
    }

    @Override
    public void start() {
        this.npc.getNavigation().moveTo(this.path, this.moveSpeed);
    }
}
