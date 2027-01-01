package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.rtm.RTMCore;

/** 音を 1 回鳴らす */
public class PacketPlaySound extends PacketCustom implements IMessageHandler<PacketPlaySound, IMessage> {
    public PacketPlaySound() {
    }

    public PacketPlaySound(Object target, Object sound, float volume, float pitch) {
        this(target, sound, volume, pitch, 16.0F);
    }

    public PacketPlaySound(Object target, Object sound, float volume, float pitch, float range) {
        super(target);
        this.data.putString("Sound", String.valueOf(sound));
        this.data.putFloat("Volume", volume);
        this.data.putFloat("Pitch", pitch);
        this.data.putFloat("Range", range);
    }

    @Override
    public IMessage onMessage(PacketPlaySound message, MessageContext ctx) {
        Object target = message.getTarget(ctx.level());
        if (target != null) {
            RTMCore.proxy.playSound(target, message.data.getString("Sound"), message.data.getFloat("Volume"),
                message.data.getFloat("Pitch"), message.data.getFloat("Range"));
        }
        return null;
    }
}
