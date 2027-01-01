package jp.ngt.rtm.network;

import com.portofino.realtrainmodunofficial.item.MarkerItem;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;
import net.minecraft.world.item.ItemStack;

/** マーカーアイテムの高さ */
public class PacketMarkerItemSettings extends NbtMessage implements IMessageHandler<PacketMarkerItemSettings, IMessage> {
    public PacketMarkerItemSettings() {
    }

    public PacketMarkerItemSettings(int hotbarSlot, int height) {
        this.data.putInt("Slot", hotbarSlot);
        this.data.putInt("Height", height);
    }

    @Override
    public IMessage onMessage(PacketMarkerItemSettings message, MessageContext ctx) {
        var inventory = ctx.getServerHandler().player.getInventory();
        ItemStack stack = inventory.getSelected();
        if (inventory.selected == message.data.getInt("Slot") && stack.getItem() instanceof MarkerItem) {
            MarkerItem.setMarkerHeight(stack, message.data.getInt("Height"));
        }
        return null;
    }
}
