package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.ngtlib.util.PermissionManager;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.modelpack.texture.ITextureHolder;

/** 画像の選択 */
public class PacketTextureHolder extends PacketCustom implements IMessageHandler<PacketTextureHolder, IMessage> {
    private static final double REACH = 64.0D;

    public PacketTextureHolder() {
    }

    public PacketTextureHolder(String texture, Object holder) {
        super(holder);
        this.data.putString("Texture", texture);
    }

    @Override
    public IMessage onMessage(PacketTextureHolder message, MessageContext ctx) {
        Object target = message.getTarget(ctx.level());
        ITextureHolder holder = ctx.canReach(target, REACH) ? ITextureHolder.of(target) : null;
        if (holder != null && PermissionManager.INSTANCE.hasPermission(ctx.getServerHandler().player, RTMCore.CHANGE_MODEL)) {
            holder.setTexture(message.data.getString("Texture"));
        }
        return null;
    }
}
