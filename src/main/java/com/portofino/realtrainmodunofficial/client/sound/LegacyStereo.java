package com.portofino.realtrainmodunofficial.client.sound;

import com.mojang.blaze3d.audio.SoundBuffer;
import com.portofino.realtrainmodunofficial.mixin.SoundBufferAccessor;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.resources.ResourceLocation;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;

/**
 * ステレオの音の距離減衰。1.7.10 は距離から音量を自分で計算するので、ステレオも左右の広がりを保ったまま遠くで小さくなる。
 * 今のエンジンは OpenAL 任せで、ステレオだと全く小さくならない。RTM とパックの音だけ 1.7.10 の計算に戻す。
 */
public final class LegacyStereo {
    private static final Set<SoundBuffer> BUFFERS = Collections.synchronizedSet(
            Collections.newSetFromMap(new WeakHashMap<>()));

    private LegacyStereo() {
    }

    private static boolean isLegacy(ResourceLocation id) {
        String namespace = id.getNamespace();
        return namespace.equals("rtm") || namespace.startsWith("sound_")
                || !namespace.equals("minecraft") && ExternalSoundPackBridge.generatedNamespaces().contains(namespace);
    }

    public static CompletableFuture<SoundBuffer> markBuffer(ResourceLocation id, CompletableFuture<SoundBuffer> original) {
        return !isLegacy(id) ? original : original.thenApply(buffer -> {
            AudioFormat format = ((SoundBufferAccessor) buffer).rtmu$format();
            if (format != null && format.getChannels() == 2) {
                BUFFERS.add(buffer);
            }
            return buffer;
        });
    }

    public static CompletableFuture<AudioStream> markStream(ResourceLocation id, CompletableFuture<AudioStream> original) {
        return !isLegacy(id) ? original : original.thenApply(
                stream -> stream.getFormat().getChannels() == 2 ? new Stream(stream) : stream);
    }

    public static boolean isStereo(SoundBuffer buffer) {
        return BUFFERS.contains(buffer);
    }

    public record Stream(AudioStream parent) implements AudioStream {
        @Override
        public AudioFormat getFormat() {
            return this.parent.getFormat();
        }

        @Override
        public ByteBuffer read(int size) throws IOException {
            return this.parent.read(size);
        }

        @Override
        public void close() throws IOException {
            this.parent.close();
        }
    }
}
