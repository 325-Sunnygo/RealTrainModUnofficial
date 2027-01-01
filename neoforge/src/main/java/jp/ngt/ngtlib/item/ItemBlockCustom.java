package jp.ngt.ngtlib.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** ブロックのアイテム */
public class ItemBlockCustom extends BlockItem {
    public ItemBlockCustom(Block block, Item.Properties properties) {
        super(block, properties);
    }
}
