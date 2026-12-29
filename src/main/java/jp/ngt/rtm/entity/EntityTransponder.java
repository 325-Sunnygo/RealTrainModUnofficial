package jp.ngt.rtm.entity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** 本家 KaizPatchX EntityTransponder。列車が上に来た時に 1 回だけ onTrainPass を呼ぶ。 */
public class EntityTransponder extends EntityInstalledObject {
    public static final String TRAIN_PASS_EVENT = "onTrainPass";

    /** 今、上にいる列車 */
    private Set<UUID> active = Set.of();

    public EntityTransponder(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.updateTrainEntries();
        }
    }

    private void updateTrainEntries() {
        Set<UUID> current = new HashSet<>();
        for (EntityTrainBase train : this.level().getEntitiesOfClass(EntityTrainBase.class,
                this.getBoundingBox().inflate(0.0D, EntityTrainBase.TRAIN_HEIGHT, 0.0D))) {
            current.add(train.getUUID());
            if (!this.active.contains(train.getUUID())) {
                this.getScriptExecuter().execScript(this, TRAIN_PASS_EVENT, this, train, this.getScriptExecuter());
            }
        }
        this.active = current;
    }

    /** 車両の進行側が、この地上子の向きを向いているか */
    public boolean isTrainFacingDirection(EntityTrainBase train) {
        return isTrainFacingTransponderDirection(this.getYRot(), train.getYRot(), train.getTrainDirection());
    }

    static boolean isTrainFacingTransponderDirection(float transponderYaw, float trainYaw, int trainDirection) {
        float heading = trainYaw + (trainDirection == 1 ? 180.0F : 0.0F);
        return Math.abs(Mth.wrapDegrees(heading - (transponderYaw + 180.0F))) < 90.0F;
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
}
