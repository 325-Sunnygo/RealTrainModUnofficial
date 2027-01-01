package jp.apple.appleextended.gui;

import com.portofino.realtrainmodunofficial.ClientHooks;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 位置合わせの画面を開く */
public final class AppleGuiHelper {
    private AppleGuiHelper() {
    }

    public static void openOffsetGui(BlockEntity tile) {
        if (tile.getLevel() != null && tile.getLevel().isClientSide()) {
            if (tile instanceof jp.apple.appleextended.TrainModelBlockEntity) {
                ClientHooks.openAppleScreen(tile);
            } else {
                ClientHooks.openChangeOffsetScreen(tile);
            }
        }
    }
}
