package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.network.SpeakerPlayPayload;
import jp.ngt.rtm.sound.ClientSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/** 本家 CommonProxy / ClientProxy の音。リピートなし。 */
public class RTMProxy {

    public void playSound(Object target, Object sound, float volume, float pitch) {
        this.playSound(target, sound, volume, pitch, 16.0F);
    }

    /** サーバーなら周囲 256m のプレイヤー全員に、クライアントなら自分だけに鳴らす。 */
    public void playSound(Object target, Object sound, float volume, float pitch, float range) {
        if (sound == null) {
            return;
        }
        if (target instanceof Entity entity) {
            if (entity.level() instanceof ServerLevel level) {
                sendAround(level, 256.0D, new SpeakerPlayPayload(entity.getId(), entity.getX(), entity.getY(), entity.getZ(),
                        sound.toString(), volume, pitch, range));
            } else {
                ClientSounds.play(entity, sound, volume, pitch, range);
            }
        } else if (target instanceof BlockEntity tile && tile.getLevel() != null) {
            if (tile.getLevel() instanceof ServerLevel level) {
                var pos = tile.getBlockPos();
                sendAround(level, 256.0D, new SpeakerPlayPayload(SpeakerPlayPayload.TILE, pos.getX(), pos.getY(), pos.getZ(),
                        sound.toString(), volume, pitch, range));
            } else {
                ClientSounds.play(tile, sound, volume, pitch, range);
            }
        }
    }

    /** World.playSoundAtEntity: エンティティの今の位置に置く音。周囲 16m に届く。 */
    public static void playSoundAtEntity(Entity entity, String sound) {
        if (entity != null && entity.level() instanceof ServerLevel level) {
            sendAround(level, 16.0D, atEntity(entity, sound));
        }
    }

    /** EntityPlayerSP.playSound: 本人にだけ聞こえる音。 */
    public static void playSoundTo(ServerPlayer player, String sound) {
        PacketDistributor.sendToPlayer(player, atEntity(player, sound));
    }

    private static SpeakerPlayPayload atEntity(Entity entity, String sound) {
        return new SpeakerPlayPayload(SpeakerPlayPayload.POSITION, entity.getX(), entity.getY(), entity.getZ(),
                sound, 1.0F, 1.0F, 16.0F);
    }

    private static void sendAround(ServerLevel level, double distance, SpeakerPlayPayload payload) {
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(payload.x(), payload.y(), payload.z()) < distance * distance) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }
}
