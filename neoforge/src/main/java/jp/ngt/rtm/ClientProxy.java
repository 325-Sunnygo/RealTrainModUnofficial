package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.client.RtmViewMode;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.FormationManager;
import jp.ngt.rtm.sound.ClientSounds;
import jp.ngt.rtm.sound.MovingSoundCustom;
import jp.ngt.rtm.sound.SoundUpdaterTrain;
import jp.ngt.rtm.sound.SoundUpdaterVehicle;
import net.minecraft.CrashReport;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/** 画面側の処理 */
public class ClientProxy extends CommonProxy {
    public static final byte ViewMode_Artillery = RtmViewMode.ARTILLERY;
    public static final byte ViewMode_SR = RtmViewMode.SR;
    public static final byte ViewMode_AMR = RtmViewMode.AMR;
    public static final byte ViewMode_NVD = RtmViewMode.NVD;
    public static final byte ViewMode_Camera = RtmViewMode.CAMERA;

    private byte connectionState;

    @Override
    public byte getConnectionState() {
        return this.connectionState;
    }

    @Override
    public void setConnectionState(byte state) {
        this.connectionState = state;
    }

    @Override
    public float getFov(Object player, float fov) {
        return switch (getViewMode()) {
            case ViewMode_Artillery, ViewMode_AMR -> 0.1F;
            case ViewMode_SR -> 0.25F;
            default -> fov;
        };
    }

    /** -1:なし */
    public static byte getViewMode() {
        return (byte) RtmViewMode.get();
    }

    /** 1.12.2。自分の画面だけ */
    public static byte getViewMode(Object player) {
        return PlayerCompat.unwrap(player) == Minecraft.getInstance().player ? getViewMode() : -1;
    }

    /** 1.12.2: 作った音を鳴らす */
    public static void playSound(MovingSoundCustom<?> sound, float vol, float pitch) {
        ClientSounds.start(sound, vol, pitch);
    }

    @Override
    public Object getSoundUpdater(Object vehicle) {
        return vehicle instanceof EntityTrainBase train ? new SoundUpdaterTrain(train) : new SoundUpdaterVehicle((Entity) vehicle);
    }

    @Override
    public void reportCrash(CrashReport report) {
        super.reportCrash(report);
        this.postReportCrash();
        Minecraft.getInstance().delayCrash(report);
    }

    @Override
    public FormationManager getFormationManager() {
        return FormationManager.getInstance(!NGTUtil.isServer());
    }

    /** 溶けた金属の火花 */
    @Override
    public void spawnModParticle(Object world, double x, double y, double z, double mX, double mY, double mZ) {
        if (jp.ngt.ngtlib.block.BlockUtil.toLevel(world) instanceof net.minecraft.client.multiplayer.ClientLevel) {
            Minecraft.getInstance().particleEngine.add(new jp.ngt.rtm.entity.EntityMeltedMetalFX(world, x, y, z, mX, mY, mZ));
        }
    }
}
