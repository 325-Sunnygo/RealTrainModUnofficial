package jp.ngt.rtm.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 車止め */
public class EntityBumpingPost extends EntityInstalledObject {

    public EntityBumpingPost(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityBumpingPost(Object world) {
        this(com.portofino.realtrainmodunofficial.registry.RealTrainModUnofficialEntities.BUMPING_POST_ENTITY.get(), jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    @Override
    protected void dropItems() {
        this.spawnAtLocation(new ItemStack(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.BUMPING_POST_ITEM.get()));
    }

    @Override
    public String getSubType() {
        return "BumpingPost";
    }

    @Override
    protected String getDefaultName() {
        return "BumpingPost_Type2";
    }

    @Override
    protected ItemStack getItem() {
        return new ItemStack(
            com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems.BUMPING_POST_ITEM.get());
    }
}
