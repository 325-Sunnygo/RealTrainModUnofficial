package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.rtm.block.tileentity.TileEntityTrainWorkBench;
import jp.ngt.rtm.entity.npc.EntityMotorman;
import jp.ngt.rtm.entity.npc.macro.TrainCommand;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.rail.TileEntityMarker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** サーバーで受ける */
public class PacketNoticeHandlerServer implements IMessageHandler<PacketNotice, IMessage> {
    private static final double REACH = 64.0D;

    @Override
    public IMessage onMessage(PacketNotice message, MessageContext ctx) {
        if ((message.type & 1) != PacketNotice.Side_SERVER) {
            return null;
        }
        ServerPlayer player = ctx.getServerHandler().player;
        Level world = player.level();
        String notice = message.notice;
        if (notice.equals("isConnected")) {
            return new PacketNotice(PacketNotice.Side_CLIENT, "setConnected");
        }
        if (notice.startsWith("speaker")) {
            jp.ngt.rtm.sound.SpeakerSounds.getInstance(true).onGetPacket(notice, false);
            return null;
        }
        Object target = message.forEntity() ? message.getEntity(world) : (message.type & 2) != 0 ? message.getTileEntity(world) : null;
        if (!ctx.canReach(target, REACH)) {
            return null;
        }
        if (notice.startsWith("StartCrafting") && target instanceof TileEntityTrainWorkBench bench) {
            bench.startCrafting(player.getAbilities().instabuild);
        } else if (notice.startsWith("TMacro") && target instanceof EntityMotorman motorman) {
            motorman.setMacro(notice.substring("TMacro".length() + TrainCommand.SEPARATOR.length()).split(TrainCommand.SEPARATOR));
        } else if (notice.startsWith("notch") && target instanceof EntityTrainBase train) {
            train.addNotch(player, Integer.parseInt(notice.split(":")[1]));
        } else if (notice.equals("marker_update") && target instanceof TileEntityMarker marker) {
            marker.updateMarkerRM(player);
        }
        return null;
    }
}
