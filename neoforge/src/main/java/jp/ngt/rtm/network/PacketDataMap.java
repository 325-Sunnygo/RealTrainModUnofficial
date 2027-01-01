package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.Side;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.rtm.modelpack.state.DataEntry;
import jp.ngt.rtm.modelpack.state.DataMap;

/** 持たせた値 1 個の同期 */
public class PacketDataMap extends PacketCustom implements IMessageHandler<PacketDataMap, IMessage> {
    private static final double REACH = 64.0D;

    public PacketDataMap() {
    }

    private PacketDataMap(Object target, boolean remove, String namespace, String key, int flag, DataEntry<?> entry) {
        super(target);
        this.data.putBoolean("Remove", remove);
        this.data.putString("Namespace", namespace);
        this.data.putString("Key", key);
        if (entry != null) {
            entry.writeToNBT(this.data);
        }
        this.data.putInt("Flag", flag);
    }

    public static PacketDataMap set(Object target, String namespace, String key, DataEntry<?> value) {
        return new PacketDataMap(target, false, namespace, key, value.flag, value);
    }

    public static PacketDataMap remove(Object target, String namespace, String key, int flag) {
        return new PacketDataMap(target, true, namespace, key, flag, null);
    }

    @Override
    public IMessage onMessage(PacketDataMap message, MessageContext ctx) {
        Object target = message.getTarget(ctx.level());
        DataMap map = ctx.canReach(target, REACH) ? DataMap.of(target) : null;
        if (map == null) {
            return null;
        }
        // 受けた側からは送り返さない
        int flag = message.data.getInt("Flag") & (ctx.side == Side.CLIENT ? DataMap.SAVE_FLAG : DataMap.SAVE_FLAG | DataMap.SYNC_FLAG);
        String namespace = message.data.getString("Namespace"), key = message.data.getString("Key");
        if (message.data.getBoolean("Remove")) {
            map.namespace(namespace).remove(key, flag);
            return null;
        }
        DataEntry<?> entry = DataEntry.getEntry(message.data.getString("Type"), "", flag);
        if (entry != null) {
            entry.readFromNBT(message.data);
            map.setEntry(namespace, key, entry, flag);
        }
        return null;
    }
}
