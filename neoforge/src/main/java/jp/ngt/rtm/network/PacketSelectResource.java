package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.core.BlockPos;

/** モデルの選択 (1.12.2) */
public class PacketSelectResource extends NbtMessage implements IMessageHandler<PacketSelectResource, IMessage> {
    private static final double REACH = 64.0D;

    public PacketSelectResource() {
    }

    public PacketSelectResource(IModelSelector selector) {
        this.data.putIntArray("Pos", selector.getSelectorPos());
        this.data.putString("Name", selector.getModelName());
        if (selector.getResourceState() instanceof ResourceState state) {
            this.data.put("State", state.writeToNBT());
        }
    }

    @Override
    public IMessage onMessage(PacketSelectResource message, MessageContext ctx) {
        int[] pos = message.data.getIntArray("Pos");
        if (pos.length != 3) {
            return null;
        }
        // entity は {id, -1, 0}
        Object target = pos[1] == -1 && ctx.level().getEntity(pos[0]) instanceof IModelSelector ? ctx.level().getEntity(pos[0])
            : ctx.level().getBlockEntity(new BlockPos(pos[0], pos[1], pos[2]));
        if (!(target instanceof IModelSelector selector) || !ctx.canReach(target, REACH)) {
            return null;
        }
        if (PermissionManager.INSTANCE.hasPermission(ctx.getServerHandler().player, RTMCore.CHANGE_MODEL)) {
            String name = message.data.getString("Name");
            if (!name.isEmpty()) {
                selector.setModelName(name);
            }
            if (selector.getResourceState() instanceof ResourceState state) {
                state.readFromNBT(message.data.getCompound("State"));
            }
        }
        selector.updateResourceState();
        return null;
    }
}
