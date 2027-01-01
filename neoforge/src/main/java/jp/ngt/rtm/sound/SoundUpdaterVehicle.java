package jp.ngt.rtm.sound;

import com.portofino.realtrainmodunofficial.entity.CarEntity;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetVehicleBaseClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 音スクリプトの実行 */
public class SoundUpdaterVehicle implements jp.ngt.rtm.entity.vehicle.IUpdateVehicle {
    protected final Entity theVehicle;

    protected boolean silent;
    protected ResourceLocation prevSoundResource;
    protected MovingSoundVehicle prevSound;

    protected final List<MovingSoundVehicle> playingSounds = new ArrayList<>();
    protected Map<Integer, Object> dataMap;

    public SoundUpdaterVehicle(Entity vehicle) {
        this.theVehicle = vehicle;
    }

    public SoundUpdaterVehicle(Object soundHandler, Entity vehicle) {
        this(vehicle);
    }

    protected static SoundManager soundManager() {
        return Minecraft.getInstance().getSoundManager();
    }

    protected final ModelSetVehicleBaseClient<?> modelSet() {
        Object set = this.theVehicle instanceof EntityVehicleBase<?> vehicle ? vehicle.getModelSet()
                : this.theVehicle instanceof CarEntity car ? car.getModelSet() : null;
        return set instanceof ModelSetVehicleBaseClient<?> client ? client : null;
    }

    @Override
    public void update() {
        ModelSetVehicleBaseClient<?> modelset = this.modelSet();
        if (modelset == null) {
            return;
        }
        if (modelset.se != null) {
            ScriptUtil.doScriptIgnoreError(modelset.se, "onUpdate", this);
            return;
        }
        if (this.theVehicle.isRemoved()) {
            if (this.prevSound != null) {
                this.prevSound.stop();
            }
            return;
        }

        ResourceLocation newSound = this.getSound(modelset);
        if (newSound == null || !newSound.equals(this.prevSoundResource)) {
            if (this.prevSound != null) {
                this.prevSound.stop();
            }
            this.prevSoundResource = newSound;
            this.silent = true;
        }

        if (this.silent && this.prevSoundResource != null
                && (this.prevSound == null || !soundManager().isActive(this.prevSound))) {
            MovingSoundVehicle sound = createMovingSound(this.theVehicle, this.prevSoundResource, true, this.changePitch());
            soundManager().play(sound);
            this.prevSound = sound;
            this.silent = false;
        }
    }

    protected static MovingSoundVehicle createMovingSound(Entity vehicle, ResourceLocation sound,
                                                          boolean repeat, boolean changePitch) {
        return vehicle instanceof EntityTrainBase train
                ? new MovingSoundTrain(train, sound, repeat, changePitch)
                : new MovingSoundVehicle(vehicle, sound, repeat, changePitch);
    }

    private float speed() {
        return this.theVehicle instanceof EntityVehicleBase<?> vehicle ? vehicle.getSpeed()
                : this.theVehicle instanceof CarEntity car ? car.getSpeed() : 0.0F;
    }

    protected ResourceLocation getSound(ModelSetVehicleBaseClient<?> modelset) {
        return this.speed() > 0 ? modelset.sound_Acceleration : modelset.sound_Stop;
    }

    protected boolean changePitch() {
        return true;
    }

    public float getSpeed() {
        return this.speed() * 72.0F;
    }

    public boolean inTunnel() {
        Level world = this.theVehicle.level();
        BlockPos pos = this.theVehicle.blockPosition();
        return !world.canSeeSky(pos.offset(1, 0, 1))
                && !world.canSeeSky(pos.offset(-1, 0, 1))
                && !world.canSeeSky(pos.offset(1, 0, -1))
                && !world.canSeeSky(pos.offset(-1, 0, -1));
    }

    /** くり返す */
    public void playSound(String domain, String path, float volume, float pitch) {
        this.playSound(domain, path, volume, pitch, true);
    }

    public void playSound(String domain, String path, float volume, float pitch, boolean repeat) {
        ResourceLocation resource = ClientSounds.location(domain, path);
        MovingSoundVehicle sound = this.getPlayingSound(resource);
        boolean flag = sound == null;
        if (flag) {
            sound = new MovingSoundVehicle(this.theVehicle, resource, repeat, false, RTMConfig.trainRunningSoundRange);
        }
        sound.setVolume(volume);
        sound.setPitch(pitch);
        if (flag) {
            soundManager().play(sound);
            this.playingSounds.add(sound);
        }
    }

    public void stopSound(String domain, String path) {
        MovingSoundVehicle playing = this.getPlayingSound(ClientSounds.location(domain, path));
        if (playing != null) {
            playing.stop();
            this.playingSounds.remove(playing);
        }
    }

    public void stopAllSounds() {
        this.playingSounds.forEach(MovingSoundEntity::stop);
        if (this.prevSound != null) {
            this.prevSound.stop();
        }
    }

    private MovingSoundVehicle getPlayingSound(ResourceLocation resource) {
        for (MovingSoundVehicle sound : this.playingSounds) {
            if (sound.getLocation().equals(resource)) {
                return sound;
            }
        }
        return null;
    }

    @Override
    public void onModelChanged() {
        this.stopAllSounds();
    }

    public Object getData(int id) {
        return this.dataMap == null ? 0 : this.dataMap.getOrDefault(id, 0);
    }

    public void setData(int id, Object value) {
        if (this.dataMap == null) {
            this.dataMap = new HashMap<>();
        }
        this.dataMap.put(id, value);
    }

    public Entity getEntity() {
        return this.theVehicle;
    }
}
