package jp.ngt.rtm.sound;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 動く音を作る (1.12.2)。無い音なら null */
public final class MovingSoundMaker {
    private MovingSoundMaker() {
    }

    /** target: エンティティか TileEntity */
    public static MovingSoundCustom<?> create(Object target, String sound, boolean repeat) {
        ResourceLocation location = ClientSounds.location(sound);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSoundManager().getSoundEvent(location) == null && minecraft.getResourceManager().getResource(location).isEmpty()) {
            NGTLog.debug("[MovingSound] Invalid sound : %s", sound);
            return null;
        }
        if (target instanceof BlockEntity tile) {
            return new MovingSoundTileEntity(tile, location, repeat);
        }
        return target instanceof EntityTrainBase train ? new MovingSoundTrain(train, location, repeat, false)
            : new MovingSoundEntity(jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(target), location, repeat);
    }
}
