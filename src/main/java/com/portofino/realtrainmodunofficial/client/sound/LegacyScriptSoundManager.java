package com.portofino.realtrainmodunofficial.client.sound;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.entity.TrainEntity;
import net.minecraft.world.entity.Entity;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LegacyScriptSoundManager {
    // Legacy behavior.
    private static final Map<String, TrainScriptSound> ACTIVE = new ConcurrentHashMap<>();
    private static final Map<UUID, AutoRunningSoundState> AUTO_RUNNING = new ConcurrentHashMap<>();
    // playOriginal positionkey keep (stopAt stop)
    private static final Map<String, jp.ngt.ngtlib.sound.MovingSoundBase> SPEAKER_SOUNDS = new ConcurrentHashMap<>();
    // train register frequency (play call count)
    private static int pruneCounter;

    /** safe NaN → 0 ( ) script (fadeCon )… */
    static float safeVolume(float v, float max) {
        if (Float.isNaN(v)) {
            return 0.0F;
        }
        return Mth.clamp(v, 0.0F, max);
    }

    /** safe NaN → 1.0 */
    static float safePitch(float p) {
        if (Float.isNaN(p)) {
            return 1.0F;
        }
        return Mth.clamp(p, 0.05F, 4.0F);
    }

    public static float rangeVolume(float volume,float master,double distance,float range) {
        if(!(range>0) || !Float.isFinite(range) || !Double.isFinite(distance))return 0;
        return safeVolume(volume*master,8F)*(float)Math.max(0,1-Math.max(0,distance)/range);
    }

    private LegacyScriptSoundManager() {
    }

    // ---- trainentity support ---- RTMU trainentity 2 :

    /** Entity train */
    public static boolean isTrain(Entity e) {
        return e instanceof TrainEntity || e instanceof jp.ngt.rtm.entity.train.EntityTrainBase;
    }

    /** client (player ) from distance block */
    public static boolean beyondCameraRange(Entity entity, double distance) {
        Minecraft mc = Minecraft.getInstance();
        Entity camera = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
        if (camera == null || entity == null) {
            return false;
        }
        return entity.distanceToSqr(camera) > distance * distance;
    }

    /** vehicle ID ( ModelTrain_*.json name) */
    private static String vehicleIdOf(Entity e) {
        if (e instanceof TrainEntity t) {
            return t.getVehicleId();
        }
        if (e instanceof jp.ngt.rtm.entity.train.EntityTrainBase t) {
            // Legacy behavior.
            return t.getModelName();
        }
        return "";
    }

    /** ( = , = ) */
    private static int notchOf(Entity e) {
        if (e instanceof TrainEntity t) {
            return t.getNotch();
        }
        if (e instanceof jp.ngt.rtm.entity.train.EntityTrainBase t) {
            return t.getNotch();
        }
        return 0;
    }

    /** speed */
    private static float speedOf(Entity e) {
        if (e instanceof TrainEntity t) {
            return t.getSpeed();
        }
        if (e instanceof jp.ngt.rtm.entity.train.EntityTrainBase t) {
            return t.getSpeed();
        }
        return 0.0F;
    }

    public static void play(Entity train, String namespace, String soundName, float volume, float pitch) {
        play(train, namespace, soundName, volume, pitch, true);
    }

    public static void playLegacyId(Entity train, String legacySoundId, float volume, float pitch, boolean looping) {
        playLegacyId(train, legacySoundId, volume, pitch, looping, false);
    }

    public static void playLegacyId(Entity train, String legacySoundId, float volume, float pitch,
                                    boolean looping, boolean bypassOneShotSuppression) {
        playLegacyId(train,legacySoundId,volume,pitch,looping,bypassOneShotSuppression,jp.ngt.rtm.RTMConfig.trainRunningSoundRange);
    }
    public static void playLegacyId(Entity train,String legacySoundId,float volume,float pitch,boolean looping,boolean bypassOneShotSuppression,float range) {
        if (legacySoundId == null || legacySoundId.isBlank()) return;
        String namespace = "rtm";
        String soundName = legacySoundId;
        int separator = legacySoundId.indexOf(':');
        if (separator >= 0) {
            namespace = legacySoundId.substring(0, separator);
            soundName = legacySoundId.substring(separator + 1);
        }
        play(train, namespace, soundName, volume, pitch, looping, bypassOneShotSuppression,range);
    }

    public static void play(Entity train, String namespace, String soundName, float volume, float pitch, boolean looping) {
        play(train, namespace, soundName, volume, pitch, looping, false);
    }

    /** ( / ) */
    private static boolean isNotchSound(ResourceLocation soundId) {
        String path = soundId.getPath().toLowerCase(java.util.Locale.ROOT);
        return path.contains("lever") || path.contains("notch");
    }

    /** server ( etc.) for */
    public static void play(Entity train, String namespace, String soundName, float volume, float pitch,
                            boolean looping, boolean bypassOneShotSuppression) {
        play(train,namespace,soundName,volume,pitch,looping,bypassOneShotSuppression,jp.ngt.rtm.RTMConfig.trainRunningSoundRange);
    }
    public static void play(Entity train,String namespace,String soundName,float volume,float pitch,boolean looping,boolean bypassOneShotSuppression,float audibleRange) {
        if (train == null || !train.level().isClientSide()) {
            return;
        }
        ResourceLocation soundId = toSoundId(namespace, soundName);
        if (soundId == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSoundManager() == null) {
            return;
        }
        // Legacy behavior.
        if (!looping) {
            TrainScriptSound once = new TrainScriptSound(train, soundId, false, audibleRange);
            once.update(volume, pitch, audibleRange);
            minecraft.getSoundManager().play(once);
            return;
        }
        // ---- original SoundUpdaterVehicle.playSound ----…
        String key = key(train.getUUID(), soundId);
        TrainScriptSound sound = ACTIVE.get(key);
        if (sound != null && !sound.isStopped()) {
            sound.update(volume, pitch,audibleRange);
            return;
        }
        if (sound != null) {
            // stop / train →
            ACTIVE.remove(key, sound);
        }
        // newcreate: 0 ( ) register playif
        if (!TrainScriptSound.audible(volume, audibleRange)) {
            return;
        }
        sound = new TrainScriptSound(train, soundId, looping, audibleRange);
        sound.update(volume, pitch,audibleRange);
        ACTIVE.put(key, sound);
        minecraft.getSoundManager().play(sound);
        // train register ( isStopped=false )
        if (++pruneCounter >= 256) {
            pruneCounter = 0;
            ACTIVE.entrySet().removeIf(entry -> !entry.getValue().train.isAlive());
        }
    }

    /** ClientProxy.playSound client processing: entity Mov */
    public static void playOriginal(int entityId, double x, double y, double z,
                                    String soundIdStr, float volume, float pitch, float range) {
        if (soundIdStr == null || soundIdStr.isBlank()) {
            return;
        }
        ResourceLocation soundId = ResourceLocation.tryParse(soundIdStr.trim().toLowerCase(java.util.Locale.ROOT));
        if (soundId == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSoundManager() == null || minecraft.level == null) {
            return;
        }
        float safeRange = Float.isFinite(range) ? Mth.clamp(range, 0.0F, 256.0F) : 16.0F;
        jp.ngt.ngtlib.sound.MovingSoundBase instance;
        if (entityId >= 0) {
            Entity entity = minecraft.level.getEntity(entityId);
            if (entity == null) {
                return;
            }
            instance = new jp.ngt.rtm.sound.MovingSoundEntity(entity, soundId, false, safeRange);
        } else {
            var blockEntity = minecraft.level
                    .getBlockEntity(net.minecraft.core.BlockPos.containing(x, y, z));
            if (blockEntity == null) {
                return;
            }
            instance = new jp.ngt.rtm.sound.MovingSoundTileEntity(blockEntity, soundId, false, safeRange);
        }
        if (volume >= 0.0F && instance instanceof jp.ngt.rtm.sound.MovingSoundCustom<?> moving) {
            moving.setVolume(volume);
            moving.setPitch(pitch);
        }
        String key = posKey(x, y, z);
        jp.ngt.ngtlib.sound.MovingSoundBase prev = SPEAKER_SOUNDS.put(key, instance);
        if (prev != null && !prev.isStopped()) {
            prev.stop();
        }
        minecraft.getSoundManager().play(instance);
    }

    /** position(block) playOriginal stop block call */
    public static void stopAt(double x, double y, double z) {
        jp.ngt.ngtlib.sound.MovingSoundBase s = SPEAKER_SOUNDS.remove(posKey(x, y, z));
        if (s != null) {
            s.stop();
        }
    }

    /** positionkey( countblockcoordinates) block play 1 */
    private static String posKey(double x, double y, double z) {
        return (int) Math.floor(x) + "," + (int) Math.floor(y) + "," + (int) Math.floor(z);
    }

    public static void tickJsonRunningSound(Entity train) {
        if (train == null || !train.level().isClientSide()) {
            return;
        }
        VehicleDefinition definition = VehicleRegistry.getById(vehicleIdOf(train));
        if (definition == null || definition.hasSoundScript() || !definition.hasJsonRunningSounds()) {
            stopAutoRunningSound(train);
            return;
        }

        AutoRunningSoundState state = AUTO_RUNNING.computeIfAbsent(train.getUUID(), ignored -> new AutoRunningSoundState());
        float speed = Math.abs(speedOf(train));
        boolean moving = speed > 0.0025F;
        boolean powering = notchOf(train) > 0;
        boolean accelerating = powering || speed > state.previousSpeed + 0.0005F;
        String sound = selectJsonRunningSound(definition, train, speed, moving, accelerating);
        state.previousSpeed = speed;

        if (sound == null || sound.isBlank()) {
            stopAutoRunningSound(train);
            return;
        }
        ResourceLocation soundId = toSoundIdFromLegacyString(sound);
        if (soundId == null) {
            stopAutoRunningSound(train);
            return;
        }
        if (state.currentSoundId != null && !state.currentSoundId.equals(soundId)) {
            stop(train, state.currentSoundId);
        }
        state.currentSoundId = soundId;

        // Legacy behavior.
        float pitch = runningSoundPitch(definition, speed);
        play(train, soundId.getNamespace(), soundId.getPath(), -1.0F, pitch, true);
    }

    /** SoundUpdaterTrain.getSound */
    private static String selectJsonRunningSound(VehicleDefinition definition, Entity train,
                                                 float speed, boolean moving, boolean ignoredAccelerating) {
        if (!moving) {
            return definition.getSoundStop();
        }
        float acceleration = jp.ngt.rtm.entity.train.util.EnumNotch.getAcceleration(notchOf(train), speed);
        if (speed < maxSpeedAt(definition, 0)) {
            return acceleration > 0.0F ? definition.getSoundStartAcceleration() : definition.getSoundDecelerationStop();
        }
        return acceleration > 0.0F ? definition.getSoundAcceleration() : definition.getSoundDeceleration();
    }

    /** MovingSoundTrain.func_73660_a */
    private static float runningSoundPitch(VehicleDefinition definition, float speed) {
        float low = maxSpeedAt(definition, 0);
        if (speed < low) {
            return 1.0F;
        }
        float high = maxSpeedAt(definition, 4);
        float range = high - low;
        if (!(range > 0.0F)) {
            return 1.0F;
        }
        return (speed - low) / range + 1.0F;
    }

    /** JSON maxSpeed[i] blocks/tick speed directly */
    private static float maxSpeedAt(VehicleDefinition definition, int index) {
        if (definition == null) {
            return 0.0F;
        }
        java.util.List<Float> speeds = definition.getNotchMaxSpeeds();
        if (speeds == null || speeds.isEmpty()) {
            return 0.0F;
        }
        Float value = speeds.get(Math.min(index, speeds.size() - 1));
        return value == null ? 0.0F : value;
    }


    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    /** SoundUpdaterVehicle.stopSound: register fromouter stop */
    public static void stop(Entity train, String namespace, String soundName) {
        if (train == null) {
            return;
        }
        stop(train, toSoundId(namespace, soundName));
    }

    private static void stop(Entity train, ResourceLocation soundId) {
        if (train == null || soundId == null) {
            return;
        }
        TrainScriptSound sound = ACTIVE.remove(key(train.getUUID(), soundId));
        if (sound != null) {
            sound.requestStop();
        }
    }

    public static void stopAll(Entity train) {
        if (train == null) {
            return;
        }
        String prefix = train.getUUID() + "|";
        ACTIVE.entrySet().removeIf(entry -> {
            if (!entry.getKey().startsWith(prefix)) {
                return false;
            }
            entry.getValue().requestStop();
            return true;
        });
        stopAutoRunningSound(train);
    }

    public static void stopAutoRunningSound(Entity train) {
        if (train == null) {
            return;
        }
        AutoRunningSoundState state = AUTO_RUNNING.remove(train.getUUID());
        if (state != null && state.currentSoundId != null) {
            stop(train, state.currentSoundId);
        }
    }

    private static long lastLeverClickMs = 0L;
    private static final long LEVER_CLICK_DEBOUNCE_MS = 70L;

    public static void playLeverClick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.getSoundManager() == null) {
            return;
        }
        // every tick/every frame fast
        long now = System.currentTimeMillis();
        if (now - lastLeverClickMs < LEVER_CLICK_DEBOUNCE_MS) {
            return;
        }
        lastLeverClickMs = now;
        ResourceLocation soundId = ResourceLocation.fromNamespaceAndPath("rtm", "train.lever");
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(soundId), 1.0F, 0.55F));
    }

    private static String key(UUID trainId, ResourceLocation soundId) {
        return trainId + "|" + soundId;
    }

    private static ResourceLocation toSoundId(String namespace, String soundName) {
        if (soundName == null || soundName.isBlank()) {
            return null;
        }
        // generate (ExternalSoundPackBridge) same safe …
        String resolvedNamespace = namespace == null || namespace.isBlank() ? "minecraft" : ExternalSoundPackBridge.sanitizeSoundPath(namespace);
        String resolvedPath = ExternalSoundPackBridge.sanitizeSoundPath(soundName.trim().replace('\\', '/'));
        if (resolvedPath.startsWith("sounds/")) {
            resolvedPath = resolvedPath.substring("sounds/".length());
        } else if (resolvedPath.startsWith("sound/")) {
            // 1.7.10 set sounds/ sound/ down
            resolvedPath = resolvedPath.substring("sound/".length());
        }
        if (resolvedPath.endsWith(".ogg")) {
            resolvedPath = resolvedPath.substring(0, resolvedPath.length() - ".ogg".length());
        }
        if (resolvedNamespace.equals("rtm") && resolvedPath.indexOf('/') >= 0) {
            resolvedPath = resolvedPath.replace('/', '.');
        }
        try {
            return ResourceLocation.fromNamespaceAndPath(resolvedNamespace, resolvedPath);
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("Invalid legacy sound id {}:{}", resolvedNamespace, soundName);
            return null;
        }
    }

    public static ResourceLocation resolveLegacySoundId(String soundId) { return toSoundIdFromLegacyString(soundId); }

    private static ResourceLocation toSoundIdFromLegacyString(String legacySoundId) {
        if (legacySoundId == null || legacySoundId.isBlank()) {
            return null;
        }
        String namespace = "rtm";
        String soundName = legacySoundId;
        int separator = legacySoundId.indexOf(':');
        if (separator >= 0) {
            namespace = legacySoundId.substring(0, separator);
            soundName = legacySoundId.substring(separator + 1);
        }
        return toSoundId(namespace, soundName);
    }

    private static final class AutoRunningSoundState {
        private ResourceLocation currentSoundId;
        private float previousSpeed;
    }

    /** MovingSoundEntity : train MovingSound */
    private static final class TrainScriptSound extends AbstractTickableSoundInstance {
        private final Entity train;
        private final boolean repeat;
        /** last script fromplay (ms) */
        private volatile long lastRequestMs;
        private float range;

        private TrainScriptSound(Entity train, ResourceLocation soundId, boolean repeat, float range) {
            super(SoundEvent.createVariableRangeEvent(soundId),
                    SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
            this.train = train;
            this.repeat = repeat;
            this.looping = repeat;
            this.delay = 0;
            this.range = Float.isFinite(range) ? Mth.clamp(range, 0.0F, 256.0F) : 16.0F;
            // Legacy behavior.
            this.volume = this.range / 16.0F;
            this.pitch = 1.0F;
            this.relative = false;
            this.attenuation = SoundInstance.Attenuation.LINEAR;
            this.lastRequestMs = System.currentTimeMillis();
            this.x = train.getX();
            this.y = train.getY();
            this.z = train.getZ();
        }

        /** newcreate ( register prevent) volume < 0 (range/16) */
        static boolean audible(float volume, float range) {
            float effective = volume < 0.0F
                    ? (Float.isFinite(range) ? Mth.clamp(range, 0.0F, 256.0F) : 16.0F) / 16.0F
                    : volume * jp.ngt.rtm.RTMConfig.trainSoundVol;
            return Float.isFinite(effective) && effective > 0.0F;
        }

        private void update(float volume, float pitch, float range) {
            this.range = Float.isFinite(range) ? Mth.clamp(range, 0.0F, 256.0F) : 0.0F;
            this.pitch = safePitch(pitch);
            this.lastRequestMs = System.currentTimeMillis();
            if (volume >= 0.0F && Float.isFinite(volume)) {
                // Legacy behavior.
                this.volume = Math.max(volume * jp.ngt.rtm.RTMConfig.trainSoundVol, 0.0F);
            }
            this.x = train.getX();
            this.y = train.getY();
            this.z = train.getZ();
        }

        @Override public boolean canStartSilent() { return true; }

        private void requestStop() {
            stop();
        }

        @Override
        public void tick() {
            // Legacy behavior.
            if (!train.isAlive()) {
                ACTIVE.remove(key(train.getUUID(), this.getLocation()), this);
                AUTO_RUNNING.remove(train.getUUID());
                stop();
                return;
            }
            // (chunk )
            if (this.repeat && System.currentTimeMillis() - this.lastRequestMs > 400L) {
                ACTIVE.remove(key(train.getUUID(), this.getLocation()), this);
                stop();
                return;
            }
            this.x = train.getX();
            this.y = train.getY();
            this.z = train.getZ();
        }
    }
}
