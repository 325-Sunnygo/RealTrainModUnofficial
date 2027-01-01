package jp.ngt.rtm.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import net.minecraft.world.item.ItemStack;

/** 開いている画面の欄にアイテムを入れる。自分の画面で、クリエイティブの時だけ */
public class PacketSyncItem implements IMessage, IMessageHandler<PacketSyncItem, IMessage> {
    private ItemStack item = ItemStack.EMPTY;
    public int slotNumber;

    public PacketSyncItem() {
    }

    public PacketSyncItem(Object player, Object item, int slot) {
        this.item = ItemStackCompat.unwrap(item);
        this.slotNumber = slot;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeItemStack(buffer, this.item);
        buffer.writeInt(this.slotNumber);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.item = ByteBufUtils.readItemStack(buffer);
        this.slotNumber = buffer.readInt();
    }

    @Override
    public IMessage onMessage(PacketSyncItem message, MessageContext ctx) {
        apply(message, ctx.getServerHandler().player);
        return null;
    }

    private static void apply(PacketSyncItem message, net.minecraft.server.level.ServerPlayer player) {
        if (player.getAbilities().instabuild && message.slotNumber >= 0 && message.slotNumber < player.containerMenu.slots.size()) {
            player.containerMenu.getSlot(message.slotNumber).set(message.item);
            player.containerMenu.broadcastChanges();
        }
    }
}
