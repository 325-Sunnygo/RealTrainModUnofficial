package jp.ngt.rtm.entity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** 地上子。通過時に onTrainPass を 1 回呼ぶ */
public class EntityTransponder extends EntityInstalledObject {
    public static final String TRAIN_PASS_EVENT = "onTrainPass";

    private final EntryTracker<UUID> trains = new EntryTracker<>();

    public EntityTransponder(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityTransponder(Object world) {
        this(com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.TRANSPONDER.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.updateTrainEntries();
        }
    }

    private void updateTrainEntries() {
        List<EntityTrainBase> current = this.level().getEntitiesOfClass(EntityTrainBase.class,
            this.getBoundingBox().inflate(0.0D, EntityTrainBase.TRAIN_HEIGHT, 0.0D));
        Set<UUID> entered = this.trains.update(current.stream().map(EntityTrainBase::getUUID).toList());
        for (EntityTrainBase train : current) {
            if (entered.contains(train.getUUID())) {
                this.getScriptExecuter().execScript(this, TRAIN_PASS_EVENT, this, train, this.getScriptExecuter());
            }
        }
    }

    /** 進行方向が地上子の向きか */
    public boolean isTrainFacingDirection(EntityTrainBase train) {
        return EntityTransponderKt.isTrainFacingTransponderDirection(this.getYRot(), train.getYRot(), train.getTrainDirection());
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if (result != InteractionResult.PASS) {
            return result;
        }
        InstalledObjectDefinition def = InstalledObjectRegistry.getById(this.getModelId());
        if (def != null && def.getCustomForm() != null && this.level().isClientSide()) {
            com.portofino.realtrainmodunofficial.ClientHooks.openEntityConfigScreen(this);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    @Override
    protected void dropItems() {
        this.spawnAtLocation(this.getItem());
    }

    @Override
    public String getSubType() {
        return "Transponder";
    }

    @Override
    protected String getDefaultName() {
        return "Transponder_01";
    }

    @Override
    protected ItemStack getItem() {
        return new ItemStack(RealTrainModUnofficialItems.TRANSPONDER_ITEM.get());
    }

    /** 無ければ null */
    public jp.ngt.rtm.modelpack.cfg.DataFormConfig getDataFormConfig() {
        var set = this.getModelSet();
        return set != null && set.getConfig() instanceof jp.ngt.rtm.modelpack.cfg.MachineConfig config ? config.customForm : null;
    }

    public String getDataFormPermission() {
        return jp.ngt.rtm.RTMCore.EDIT_RAIL;
    }
}
