package jp.ngt.ngtlib.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** 何もしないブロック */
public class BlockDummy extends Block {
    public BlockDummy() {
        this(BlockBehaviour.Properties.of().strength(0.0F));
    }

    public BlockDummy(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
