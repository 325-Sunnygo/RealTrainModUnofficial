package com.portofino.realtrainmodunofficial.client.sound;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.RtmuSettings;
import jp.apple.appleextended.train.PlayerCameraCant;
import jp.ngt.rtm.RTMConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 乗っている車両の音スクリプトの音を、波形から作って鳴らす。
 * スクリプトは tick ごとに音量と高さを指定する。普通の再生は指定のたびに段が付くので、ここでは 1 サンプルずつ滑らかに追う
 */
public final class RealtimeSound {
    /** 続いている音を普通の再生へ戻す時の受け取り手 */
    public interface Handback {
        void play(ResourceLocation sound, float volume, float pitch);
    }

    private static final int RATE = 44100;
    /** 1 回に作る長さ。20 ms */
    private static final int BLOCK = RATE / 50;
    /** 先に作っておく数。遅れは 60〜80 ms */
    private static final int QUEUED = 4;
    /** 指定へ近づく速さ (1 サンプルあたり)。時定数 30 ms */
    private static final float FOLLOW = (float) (1 - Math.exp(-1.0 / (RATE * 0.03)));
    /** 鳴り始めと止める時の速さ。時定数 8 ms */
    private static final float FADE = (float) (1 - Math.exp(-1.0 / (RATE * 0.008)));
    /** tick が来なくなって (ポーズ) から黙るまで [ns] */
    private static final long SILENT_AFTER = 200_000_000L;
    /** Minecraft の再生と同じ高さの範囲 */
    private static final float LOWEST = 0.5F, HIGHEST = 2.0F;

    /** 1 チャンネルにした波形 */
    private record Sample(float[] data, float rate) {
    }

    private static final class Voice {
        final boolean looping;
        /** 読み込むまで null */
        volatile Sample sample;
        /** スクリプトが指定した値 */
        volatile float volume, pitch;
        volatile boolean stopping;
        // ここから下は音のスレッドだけが触る
        double position;
        float gain = -1, speed, fade = 1;

        Voice(boolean looping) {
            this.looping = looping;
        }
    }

    private static final Map<ResourceLocation, Voice> voices = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Sample> samples = new ConcurrentHashMap<>();
    private static final Sample MISSING = new Sample(new float[0], RATE);
    private static volatile Entity owner;
    private static volatile long lastBeat;
    private static volatile float sourceX, sourceY, sourceZ, sourceRange = 16;
    private static volatile boolean broken;
    private static Thread thread;

    private RealtimeSound() {
    }

    /** この車両の音をここで鳴らすか。設定が入で、自分が乗っている車両だけ */
    public static boolean wants(Entity vehicle) {
        if (broken || !RtmuSettings.realtimeSound()) return false;
        var player = Minecraft.getInstance().player;
        if (player == null) return false;
        Entity ridden = PlayerCameraCant.findTrain(player);
        return (ridden != null ? ridden : player.getVehicle()) == vehicle;
    }

    /** ここで鳴らし始める */
    public static synchronized void begin(Entity vehicle) {
        if (owner != vehicle) {
            voices.clear();
            samples.clear();
        }
        owner = vehicle;
        lastBeat = System.nanoTime();
        if (thread == null) {
            thread = new Thread(RealtimeSound::run, "RTMU-Realtime-Sound");
            thread.setDaemon(true);
            thread.setPriority(Thread.MAX_PRIORITY - 1);
            thread.start();
        }
    }

    /** tick ごとに呼ぶ。来なくなったら黙る。音の出る位置と届く距離は普通の再生と同じ */
    public static void beat(double x, double y, double z, float range) {
        sourceX = (float) x;
        sourceY = (float) y;
        sourceZ = (float) z;
        sourceRange = range;
        lastBeat = System.nanoTime();
    }

    /** やめる。続いている音は back へ渡す */
    public static void end(Entity vehicle, Handback back) {
        if (owner != vehicle) return;
        voices.forEach((sound, voice) -> {
            if (voice.looping && !voice.stopping) back.play(sound, voice.volume, voice.pitch);
            voice.stopping = true;
        });
        owner = null;
    }

    /** volume と pitch はスクリプトが指定した値 */
    public static void play(ResourceLocation sound, float volume, float pitch, boolean repeat) {
        Voice voice = voices.get(sound);
        if (voice != null && voice.stopping && voice.looping && repeat) {
            // 止めかけのくり返しは、そのまま続ける
            voice.stopping = false;
        }
        if (voice == null || voice.stopping) {
            voice = new Voice(repeat);
            Sample known = samples.get(sound);
            if (known != null) {
                voice.sample = known;
            } else {
                Voice waiting = voice;
                Util.backgroundExecutor().execute(() -> waiting.sample = samples.computeIfAbsent(sound, RealtimeSound::load));
            }
            voice.volume = volume;
            voice.pitch = pitch;
            voices.put(sound, voice);
        } else {
            voice.volume = volume;
            voice.pitch = pitch;
        }
    }

    public static void stop(ResourceLocation sound) {
        Voice voice = voices.get(sound);
        if (voice != null) voice.stopping = true;
    }

    public static void stopAll() {
        voices.values().forEach(voice -> voice.stopping = true);
    }

    /** sounds.json の名前から ogg を読む */
    private static Sample load(ResourceLocation sound) {
        Minecraft minecraft = Minecraft.getInstance();
        try {
            WeighedSoundEvents event = minecraft.getSoundManager().getSoundEvent(sound);
            ResourceLocation file = event == null ? sound.withPath(path -> "sounds/" + path + ".ogg")
                : event.getSound(RandomSource.create()).getPath();
            var resource = minecraft.getResourceManager().getResource(file);
            if (resource.isEmpty()) return MISSING;
            try (InputStream in = resource.get().open(); JOrbisAudioStream stream = new JOrbisAudioStream(in)) {
                int channels = stream.getFormat().getChannels();
                ByteBuffer pcm = stream.readAll();
                float[] data = new float[pcm.remaining() / 2 / channels];
                for (int i = 0; i < data.length; i++) {
                    float sum = 0;
                    for (int c = 0; c < channels; c++) sum += pcm.getShort((i * channels + c) * 2);
                    data[i] = sum / (channels * 32768F);
                }
                return new Sample(data, stream.getFormat().getSampleRate());
            }
        } catch (Exception e) {
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 音を読めません: {}", sound, e);
            return MISSING;
        }
    }

    // ---- 音のスレッド ----

    private static void run() {
        ShortBuffer block = BufferUtils.createShortBuffer(BLOCK);
        float[] mix = new float[BLOCK];
        ArrayDeque<Integer> spare = new ArrayDeque<>();
        int source = 0;
        float level = 0;
        try {
            while (true) {
                if (voices.isEmpty() || ALC10.alcGetCurrentContext() == 0) {
                    Thread.sleep(50);
                    continue;
                }
                // 音の装置が作り直されたら、こちらも作り直す
                if (source == 0 || !AL10.alIsSource(source)) {
                    source = AL10.alGenSources();
                    AL10.alSourcei(source, AL10.AL_SOURCE_RELATIVE, AL10.AL_FALSE);
                    AL10.alSourcef(source, AL10.AL_ROLLOFF_FACTOR, 1);
                    AL10.alSourcef(source, AL10.AL_REFERENCE_DISTANCE, 0);
                    spare.clear();
                    for (int i = 0; i < QUEUED; i++) spare.add(AL10.alGenBuffers());
                }
                // 離れると小さくなるのも、左右の向きも Minecraft の音と同じ (直線で減る)
                AL10.alSource3f(source, AL10.AL_POSITION, sourceX, sourceY, sourceZ);
                AL10.alSourcef(source, AL10.AL_MAX_DISTANCE, sourceRange);
                for (int done = AL10.alGetSourcei(source, AL10.AL_BUFFERS_PROCESSED); done > 0; done--) {
                    spare.add(AL10.alSourceUnqueueBuffers(source));
                }
                while (!spare.isEmpty()) {
                    level = render(mix, level);
                    block.clear();
                    for (float value : mix) block.put((short) (limit(value) * 32767F));
                    block.flip();
                    int buffer = spare.poll();
                    AL10.alBufferData(buffer, AL10.AL_FORMAT_MONO16, block, RATE);
                    AL10.alSourceQueueBuffers(source, buffer);
                }
                if (AL10.alGetSourcei(source, AL10.AL_SOURCE_STATE) != AL10.AL_PLAYING) AL10.alSourcePlay(source);
                Thread.sleep(4);
            }
        } catch (Throwable e) {
            // 普通の再生へ戻る
            broken = true;
            RealTrainModUnofficial.LOGGER.warn("[RTMU] 走行音の波形生成を止めました", e);
        }
    }

    /** 1 回分を作る。level: 全体の音量 (ポーズで 0 へ)。新しい値を返す */
    private static float render(float[] out, float level) {
        java.util.Arrays.fill(out, 0);
        boolean silent = System.nanoTime() - lastBeat > SILENT_AFTER;
        if (silent && level < 1e-4F) return 0;
        float volumeScale = RTMConfig.trainSoundVol;
        for (var entry : voices.entrySet()) {
            Voice voice = entry.getValue();
            Sample sample = voice.sample;
            if (sample == null) continue;
            if (sample.data.length == 0 || !add(out, voice, sample, volumeScale)) voices.remove(entry.getKey(), voice);
        }
        float target = silent ? 0 : 1;
        for (int i = 0; i < out.length; i++) {
            level += (target - level) * FADE;
            out[i] *= level;
        }
        return level;
    }

    /** 1 つの音を足す。鳴り終わったら false */
    private static boolean add(float[] out, Voice voice, Sample sample, float volumeScale) {
        float[] data = sample.data;
        int length = data.length;
        float wantedGain = Math.clamp(voice.volume * volumeScale, 0, 1);
        float wantedSpeed = Math.clamp(voice.pitch, LOWEST, HIGHEST) * sample.rate / RATE;
        if (voice.gain < 0) {
            // 鳴り始めは指定の値から
            voice.gain = wantedGain;
            voice.speed = wantedSpeed;
        }
        float wantedFade = voice.stopping ? 0 : 1;
        for (int i = 0; i < out.length; i++) {
            voice.gain += (wantedGain - voice.gain) * FOLLOW;
            voice.speed += (wantedSpeed - voice.speed) * FOLLOW;
            voice.fade += (wantedFade - voice.fade) * FADE;
            if (voice.position >= length) {
                if (!voice.looping) return false;
                voice.position %= length;
            }
            int at = (int) voice.position;
            float t = (float) (voice.position - at);
            // 前後 4 点でなめらかに補う
            float a = at(data, at - 1, length, voice.looping), b = data[at], c = at(data, at + 1, length, voice.looping),
                d = at(data, at + 2, length, voice.looping);
            float value = b + 0.5F * t * (c - a + t * (2 * a - 5 * b + 4 * c - d + t * (3 * (b - c) + d - a)));
            out[i] += value * voice.gain * voice.fade;
            voice.position += voice.speed;
        }
        return !(voice.stopping && voice.fade < 1e-4F);
    }

    private static float at(float[] data, int index, int length, boolean looping) {
        if (index >= 0 && index < length) return data[index];
        return looping ? data[Math.floorMod(index, length)] : 0;
    }

    /** 0.8 までそのまま、そこから上は丸める */
    private static float limit(float value) {
        float size = Math.abs(value);
        if (size <= 0.8F) return value;
        return Math.signum(value) * (0.8F + 0.2F * (float) Math.tanh((size - 0.8F) / 0.2F));
    }
}
