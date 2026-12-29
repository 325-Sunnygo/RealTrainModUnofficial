package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;

import java.util.concurrent.ThreadLocalRandom;

/** 本家 RTMBlock.soundTypeMetal2 と、各ブロックの setStepSound */
public final class RTMSoundTypes {
    private static final SoundEvent BLOCK_METAL =
        SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("rtm", "block.metal"));

    public static final SoundType METAL2 = new SoundType(1.0F, 1.0F,
            BLOCK_METAL, BLOCK_METAL, BLOCK_METAL, BLOCK_METAL, SoundEvents.STONE_FALL) {
        private final float[] pitches = {0.875F, 0.9375F, 1.0F, 1.0625F, 1.125F};

        @Override
        public float getPitch() {
            return this.pitches[ThreadLocalRandom.current().nextInt(this.pitches.length)];
        }
    };

    private RTMSoundTypes() {
    }

    public static SoundType of(InstalledObjectCategory category) {
        return switch (category) {
            case LIGHT, FLUORESCENT, CROSSING, SPEAKER -> SoundType.GLASS;
            case PIPE, SCAFFOLD, STAIR -> METAL2;
            default -> SoundType.STONE;
        };
    }

    /** 設置音 (func_150496_b) */
    public static void playPlace(Level level, BlockPos pos, SoundType type) {
        level.playSound(null, pos, type.getPlaceSound(), SoundSource.BLOCKS,
            (type.getVolume() + 1.0F) / 2.0F, type.getPitch() * 0.8F);
    }
}
