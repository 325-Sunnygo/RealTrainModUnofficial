package jp.ngt.rtm.item;

import jp.ngt.mccompat.ItemStackCompat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 切符 (0)・回数券 (1)・IC カード (2) */
public abstract class ItemTicket extends Item {
    public final int ticketType;

    protected ItemTicket(int ticketType, Properties properties) {
        super(properties);
        this.ticketType = ticketType;
    }

    /** 改札を通した後の切符。無くなれば null */
    public static ItemStackCompat consumeTicket(Object stack) {
        ItemStack item = ItemStackCompat.unwrap(stack);
        if (!(item.getItem() instanceof com.portofino.realtrainmodunofficial.item.TicketItem ticket)) {
            return new ItemStackCompat(item);
        }
        ItemStack used = ticket.consume(item);
        item.shrink(1);
        return used.isEmpty() ? null : new ItemStackCompat(used);
    }
}
