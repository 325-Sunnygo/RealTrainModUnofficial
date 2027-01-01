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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** モデルの選択 */
public class PacketSelectModel extends NbtMessage implements IMessageHandler<PacketSelectModel, IMessage> {
    private static final double REACH = 64.0D;

    public PacketSelectModel() {
    }

    public PacketSelectModel(IModelSelector selector, String name) {
        if (selector instanceof BlockEntity tile) {
            this.data.putLong("Pos", tile.getBlockPos().asLong());
        } else if (selector instanceof Entity entity) {
            this.data.putInt("EntityId", entity.getId());
        }
        this.data.putString("Name", name);
        if (selector.getResourceState() instanceof ResourceState state) {
            this.data.put("State", state.writeToNBT());
        }
    }

    @Override
    public IMessage onMessage(PacketSelectModel message, MessageContext ctx) {
        var player = ctx.getServerHandler().player;
        Level world = player.level();
        Object target = message.data.contains("Pos") ? world.getBlockEntity(BlockPos.of(message.data.getLong("Pos")))
            : world.getEntity(message.data.getInt("EntityId"));
        if (!(target instanceof IModelSelector selector) || !ctx.canReach(target, REACH)
                || !PermissionManager.INSTANCE.hasPermission(player, RTMCore.CHANGE_MODEL)) {
            return null;
        }
        selector.setModelName(message.data.getString("Name"));
        if (selector.getResourceState() instanceof ResourceState state) {
            state.readFromNBT(message.data.getCompound("State"));
        }
        if (target instanceof BlockEntity tile) {
            tile.setChanged();
            world.sendBlockUpdated(tile.getBlockPos(), tile.getBlockState(), tile.getBlockState(), 3);
        }
        return null;
    }
}
