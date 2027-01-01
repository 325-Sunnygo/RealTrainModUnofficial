package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.entity.train.util.FormationManager;
import net.minecraft.world.level.Level;

/** 編成 */
public class PacketFormation extends NbtMessage implements IMessageHandler<PacketFormation, IMessage> {
    public PacketFormation() {
    }

    public PacketFormation(Formation formation) {
        this.data.putLong("FormationId", formation.id);
        formation.writeToNBT(this.data, true);
    }

    @Override
    public IMessage onMessage(PacketFormation message, MessageContext ctx) {
        Level world = ctx.level();
        if (world != null) {
            Formation formation = Formation.readFromNBT(message.data, world, true);
            FormationManager.getInstance(true).setFormation(message.data.getLong("FormationId"), formation);
        }
        return null;
    }
}
