package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.network.SpeakerPlayPayload;
import jp.ngt.rtm.entity.train.util.FormationManager;
import jp.ngt.rtm.sound.ClientSounds;
import net.minecraft.CrashReport;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.concurrent.atomic.AtomicReference;

/** サーバー側の処理 */
public class CommonProxy {
    static CommonProxy create() {
        return FMLEnvironment.dist == Dist.CLIENT ? Client.create() : new CommonProxy();
    }

    /** サーバーで読まない */
    private static final class Client {
        static CommonProxy create() {
            return new ClientProxy();
        }
    }

    private final AtomicReference<CrashReport> crashReport = new AtomicReference<>();
    private volatile boolean crashed;

    /** サーバーは次の tick で落とす */
    public void reportCrash(CrashReport report) {
        this.crashReport.compareAndSet(null, report);
    }

    /** もう落とした */
    public void postReportCrash() {
        this.crashed = true;
    }

    public CrashReport getCrashReport() {
        return this.crashReport.get();
    }

    public boolean canCrash() {
        return this.crashReport.get() != null && !this.crashed;
    }

    /** 乗り物の音。サーバーは null */
    public Object getSoundUpdater(Object vehicle) {
        return null;
    }

    /** 0:接続なし 1:接続完了 */
    public byte getConnectionState() {
        return 1;
    }

    public void setConnectionState(byte state) {
    }

    public float getFov(Object player, float fov) {
        return 1.0F;
    }

    public FormationManager getFormationManager() {
        return FormationManager.getInstance(false);
    }

    public void spawnModParticle(Object world, double x, double y, double z, double mX, double mY, double mZ) {
    }

    public void renderMissingModel() {
    }

    public void playSound(Object target, Object sound, float volume, float pitch) {
        this.playSound(target, sound, volume, pitch, 16.0F);
    }

    /** サーバーなら周囲 256m、クライアントなら自分だけ */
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

    /** 周囲 16m */
    public static void playSoundAtEntity(Entity entity, String sound) {
        if (entity != null && entity.level() instanceof ServerLevel level) {
            sendAround(level, 16.0D, atEntity(entity, sound));
        }
    }

    /** 本人だけ */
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
