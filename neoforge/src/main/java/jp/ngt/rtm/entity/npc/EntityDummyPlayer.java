package jp.ngt.rtm.entity.npc;

import com.mojang.authlib.GameProfile;
import jp.ngt.ngtlib.block.BlockUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/** NPC が操作する時のプレイヤー役 */
public class EntityDummyPlayer extends Player {
    public final EntityNPC npc;

    public EntityDummyPlayer(Object world, EntityNPC npc) {
        super(BlockUtil.toLevel(world), npc.blockPosition(), npc.getYRot(), new GameProfile(UUID.randomUUID(), "HogeHoge"));
        this.npc = npc;
        this.getAbilities().instabuild = true;
    }

    @Override
    public void displayClientMessage(Component message, boolean overlay) {
    }

    @Override
    protected int getPermissionLevel() {
        return 0;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions size = super.getDefaultDimensions(pose);
        return size.withEyeHeight(size.height() * 0.85F);
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return true;
    }
}
