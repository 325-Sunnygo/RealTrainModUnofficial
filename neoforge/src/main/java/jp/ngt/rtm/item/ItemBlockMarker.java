package jp.ngt.rtm.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** マーカーのアイテム */
public abstract class ItemBlockMarker extends BlockItem {
    protected ItemBlockMarker(Block block, Properties properties) {
        super(block, properties);
    }

    public static final int MIN_HEIGHT = 0;
    public static final int MAX_HEIGHT = 15;

    /** 高さを決めた物は光る */
    public boolean hasEffect(Object stack, int pass) {
        return getMarkerHeight(stack) > MIN_HEIGHT;
    }

    public static int getMarkerHeight(Object stack) {
        return com.portofino.realtrainmodunofficial.item.MarkerItem.getMarkerHeight(jp.ngt.mccompat.ItemStackCompat.unwrap(stack));
    }

    public static void setMarkerHeight(Object stack, int height) {
        com.portofino.realtrainmodunofficial.item.MarkerItem.setMarkerHeight(jp.ngt.mccompat.ItemStackCompat.unwrap(stack), height);
    }

    public static int clampMarkerHeight(int height) {
        return net.minecraft.util.Mth.clamp(height, MIN_HEIGHT, MAX_HEIGHT);
    }
}
