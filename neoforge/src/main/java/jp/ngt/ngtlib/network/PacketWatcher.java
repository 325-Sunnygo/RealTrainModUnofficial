package jp.ngt.ngtlib.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.DataWatcher;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.util.NGTUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** スクリプトが足した DataWatcher の値を画面側へ */
public class PacketWatcher implements IMessage, IMessageHandler<PacketWatcher, IMessage> {
    private int entity;
    private List<DataWatcher.Watchable> values = List.of();

    public PacketWatcher() {
    }

    public PacketWatcher(Entity entity, int id, Object value) {
        this.entity = entity.getId();
        this.values = List.of(new DataWatcher.Watchable(DataWatcher.type(value), id, value));
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.entity);
        write(this.values, buffer);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.entity = buffer.readInt();
        this.values = read(buffer);
    }

    @Override
    public IMessage onMessage(PacketWatcher message, MessageContext ctx) {
        Entity found = NGTUtil.getClientWorld() instanceof Level level ? level.getEntity(message.entity) : null;
        if (found != null) {
            DataWatcher watcher = new DataWatcher(found);
            message.values.forEach(each -> watcher.receive(each.func_75672_a(), each.func_75669_b()));
        }
        return null;
    }

    /** 型と番号を 1 バイトに、終わりは 127 */
    public static void write(List<?> values, ByteBuf buffer) {
        for (Object each : values) {
            DataWatcher.Watchable watch = (DataWatcher.Watchable) each;
            buffer.writeByte(watch.func_75674_c() << 5 | watch.func_75672_a() & 31);
            switch (watch.func_75669_b()) {
                case Byte value -> buffer.writeByte(value);
                case Short value -> buffer.writeShort(value);
                case Integer value -> buffer.writeInt(value);
                case Float value -> buffer.writeFloat(value);
                case ItemStack value -> ByteBufUtils.writeItemStack(buffer, value);
                case BlockPos value -> buffer.writeLong(value.asLong());
                default -> ByteBufUtils.writeUTF8String(buffer, watch.func_75669_b().toString());
            }
        }
        buffer.writeByte(127);
    }

    public static List<DataWatcher.Watchable> read(ByteBuf buffer) {
        List<DataWatcher.Watchable> result = new ArrayList<>();
        for (int head = buffer.readByte(); head != 127; head = buffer.readByte()) {
            int type = (head & 0xE0) >> 5;
            Object value = switch (type) {
                case 0 -> buffer.readByte();
                case 1 -> buffer.readShort();
                case 2 -> buffer.readInt();
                case 3 -> buffer.readFloat();
                case 5 -> ItemStackCompat.unwrap(ByteBufUtils.readItemStack(buffer));
                case 6 -> BlockPos.of(buffer.readLong());
                default -> ByteBufUtils.readUTF8String(buffer);
            };
            result.add(new DataWatcher.Watchable(type, head & 31, value));
        }
        return result;
    }
}
