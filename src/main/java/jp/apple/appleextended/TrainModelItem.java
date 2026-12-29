package jp.apple.appleextended;

import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge;
import com.portofino.realtrainmodunofficial.item.ModelSelectableItem;
import com.portofino.realtrainmodunofficial.item.SelectableModelInfo;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class TrainModelItem extends BlockItem implements ModelSelectableItem {
    /** レールの上に置いた時に車輪が乗る高さ */
    private static final float ON_RAIL_HEIGHT = 0.2325F;

    public TrainModelItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public List<SelectableModelInfo> getSelectableModels() {
        return List.of();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            ClientHooks.openTrainSelectScreen(player, player.getItemInHand(hand));
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack, BlockState state) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TrainModelBlockEntity block) {
            float yaw = player == null ? 0.0F : Math.round(Mth.positiveModulo(player.getYHeadRot(), 360.0F) / 45.0F) * 45.0F;
            boolean onRail = level.getBlockEntity(pos.below()) instanceof TileEntityLargeRailBase;
            String model = LegacyItemStackBridge.getSelectedModelId(stack);
            block.configure(model == null ? "" : model, new TrainModelBlockEntity.Placement(
                0.0F, onRail ? ON_RAIL_HEIGHT : 0.0F, 0.0F, 0.0F, yaw, 0.0F, 1.0F));
        }
        return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
    }
}
