package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.rtm.entity.train.EntityTrainBase;

/** 車両の状態 */
public class PacketSetTrainState extends PacketCustom implements IMessageHandler<PacketSetTrainState, IMessage> {
    private static final double REACH = 64.0D;

    public PacketSetTrainState() {
    }

    public PacketSetTrainState(EntityTrainBase train, int id, byte state) {
        super(train);
        this.data.putInt("State", id);
        this.data.putByte("Value", state);
    }

    @Override
    public IMessage onMessage(PacketSetTrainState message, MessageContext ctx) {
        if (message.getEntity(ctx.level()) instanceof EntityTrainBase train && ctx.canReach(train, REACH)) {
            train.setTrainStateData(message.data.getInt("State"), message.data.getByte("Value"));
        }
        return null;
    }
}
