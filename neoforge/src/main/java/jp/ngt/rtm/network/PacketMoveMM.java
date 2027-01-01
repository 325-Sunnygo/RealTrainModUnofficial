package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;
import jp.ngt.rtm.entity.EntityMMBoundingBox;
import net.minecraft.world.level.Level;

/** 可動装置の移動 */
public class PacketMoveMM extends NbtMessage implements IMessageHandler<PacketMoveMM, IMessage> {
    public PacketMoveMM() {
    }

    public PacketMoveMM(int[] ids, double x, double y, double z) {
        this.data.putIntArray("Ids", ids);
        this.data.putDouble("X", x);
        this.data.putDouble("Y", y);
        this.data.putDouble("Z", z);
    }

    @Override
    public IMessage onMessage(PacketMoveMM message, MessageContext ctx) {
        Level world = ctx.level();
        if (world != null) {
            EntityMMBoundingBox.handleMMMovement(world, message.data.getIntArray("Ids"),
                message.data.getDouble("X"), message.data.getDouble("Y"), message.data.getDouble("Z"));
        }
        return null;
    }
}
