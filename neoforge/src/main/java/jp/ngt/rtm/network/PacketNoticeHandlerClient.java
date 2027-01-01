package jp.ngt.rtm.network;

import com.portofino.realtrainmodunofficial.network.ClientNoticePayload;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.rtm.block.tileentity.TileEntityMovingMachine;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.TileEntityTurnTableCore;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** 画面側で受ける */
public class PacketNoticeHandlerClient implements IMessageHandler<PacketNotice, IMessage> {
    @Override
    public IMessage onMessage(PacketNotice message, MessageContext ctx) {
        if ((message.type & 1) != PacketNotice.Side_CLIENT) {
            return null;
        }
        String notice = message.notice;
        Level world = ctx.level();
        Player player = jp.ngt.mccompat.PlayerCompat.unwrap(jp.ngt.ngtlib.util.NGTUtil.getClientPlayer());
        if (notice.equals("setConnected")) {
            ConnectionManager.INSTANCE.onConnectedToServer(false);
        } else if (notice.startsWith("speaker")) {
            jp.ngt.rtm.sound.SpeakerSounds.getInstance(false).onGetPacket(notice, false);
        } else if (notice.startsWith("fire") && message.getEntity(world) instanceof EntityArtillery artillery) {
            artillery.recoilCount = EntityArtillery.MaxRecoilCount;
        } else if (notice.startsWith("marker") && message.getTileEntity(world) instanceof TileEntityMarker marker) {
            marker.setDisplayMode(Byte.parseByte(notice.split(",")[1]));
        } else if (notice.startsWith("MM") && message.getTileEntity(world) instanceof TileEntityMovingMachine machine) {
            machine.setMovement(Byte.parseByte(notice.split(",")[1]));
        } else if (notice.startsWith("TT") && message.getTileEntity(world) instanceof TileEntityTurnTableCore table) {
            table.setRotation(Float.parseFloat(notice.split(":")[1]));
        } else if (notice.startsWith("use1122marker")) {
            new ClientNoticePayload(ClientNoticePayload.USE_1122_MARKER, notice.split(",")[1]).apply(player);
        } else if (notice.startsWith("flySpeed")) {
            new ClientNoticePayload(ClientNoticePayload.FLY_SPEED, notice.split(",")[1]).apply(player);
        } else if (notice.startsWith("openGui")) {
            int[] args = java.util.Arrays.stream(notice.split(",")).skip(1).mapToInt(Integer::parseInt).toArray();
            jp.ngt.rtm.gui.RTMGuiHandler.INSTANCE.open(args[0], player, world, args[1], args[2], args[3]);
        }
        return null;
    }
}
