package jp.apple.appleextended.highlight;

import jp.ngt.rtm.block.BlockCrossingGate;
import jp.ngt.rtm.block.BlockLight;
import jp.ngt.rtm.electric.BlockConnector;
import jp.ngt.rtm.electric.BlockInsulator;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** 枠を出す組の一覧。最初の 6 つは本家にある物 */
public final class HighlightRegistry {
    private static final List<HighlightEntry> ENTRIES = new CopyOnWriteArrayList<>();

    static {
        register(HighlightEntry.builder().item(HighlightItemChecker::isConnectorItem).block(block -> block instanceof BlockConnector).build());
        register(HighlightEntry.builder().item(stack -> HighlightItemChecker.isInsulatorItem(stack) || HighlightItemChecker.isWireItem(stack))
            .block(block -> block instanceof BlockInsulator).build());
        register(HighlightEntry.builder().item(HighlightItemChecker::isCrossingItem).block(block -> block instanceof BlockCrossingGate)
            .color(1.0F, 1.0F, 0.0F).build());
        register(HighlightEntry.builder().item(HighlightItemChecker::isLightItem).block(block -> block instanceof BlockLight)
            .color(1.0F, 0.8F, 0.0F).build());
        register(HighlightEntry.builder().item(HighlightItemChecker::isMiniatureItem)
            .block(block -> block instanceof com.portofino.realtrainmodunofficial.block.MiniatureBlock).color(0.5F, 0.0F, 1.0F).build());
        register(HighlightEntry.builder().item(HighlightItemChecker::isItemBlockTrainModel)
            .block(block -> block instanceof jp.apple.appleextended.TrainModelBlock).color(0.0F, 0.8F, 1.0F).build());
    }

    private HighlightRegistry() {
    }

    public static void register(HighlightEntry entry) {
        ENTRIES.add(entry);
    }

    public static List<HighlightEntry> getEntries() {
        return Collections.unmodifiableList(ENTRIES);
    }
}
