package jp.apple.appleextended;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** 周囲 3 ブロックの車両に音を付ける */
public class SounderBlockEntity extends SyncedBlockEntity {
    static final String SOUND_KEY = "arse_sound";
    static final String LOOP_KEY = "arse_loop";
    private static final String DEFAULT_SOUND = "minecraft:block.note_block.pling";
    static final int MAX_SOUND_LENGTH = 512;

    private String sound = DEFAULT_SOUND;
    private String soundOff = DEFAULT_SOUND;
    private boolean redstoneSwitch;
    private boolean loop = true;

    /** 先に作って後から置く */
    public SounderBlockEntity() {
        this(BlockPos.ZERO, AppleExtended.SOUNDER.get().defaultBlockState());
    }

    public SounderBlockEntity(BlockPos pos, BlockState state) {
        super(AppleExtended.SOUNDER_ENTITY.get(), pos, state);
    }

    static AABB range(BlockPos pos) {
        return new AABB(pos).inflate(3.0D);
    }

    static void tick(Level level, BlockPos pos, BlockState state, SounderBlockEntity sounder) {
        String target = !sounder.redstoneSwitch || level.hasNeighborSignal(pos) ? sounder.sound : sounder.soundOff;
        for (EntityTrainBase train : level.getEntitiesOfClass(EntityTrainBase.class, range(pos))) {
            attach(train, target, sounder.loop);
        }
    }

    static void attach(EntityTrainBase train, String sound, boolean loop) {
        CompoundTag data = train.getPersistentData();
        if (!data.getString(SOUND_KEY).equals(sound)) {
            data.putString(SOUND_KEY, sound);
            data.putBoolean(LOOP_KEY, loop);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(train,
                new TrainLoopSoundPayload(train.getId(), sound, loop));
        }
    }

    public String getSound() {
        return this.sound;
    }

    public String getSoundOff() {
        return this.soundOff;
    }

    public boolean isRedstoneSwitch() {
        return this.redstoneSwitch;
    }

    public boolean isLoop() {
        return this.loop;
    }

    public void configure(String sound, String soundOff, boolean loop, boolean redstoneSwitch) {
        this.sound = sound.isEmpty() ? DEFAULT_SOUND : sound;
        this.soundOff = soundOff.isEmpty() ? DEFAULT_SOUND : soundOff;
        this.loop = loop;
        this.redstoneSwitch = redstoneSwitch;
        this.changed();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("SelectedSound", this.sound);
        tag.putString("SelectedSound2", this.soundOff);
        tag.putBoolean("UseRSIF", this.redstoneSwitch);
        tag.putBoolean("Loop", this.loop);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.sound = tag.getString("SelectedSound").isEmpty() ? DEFAULT_SOUND : tag.getString("SelectedSound");
        this.soundOff = tag.getString("SelectedSound2").isEmpty() ? DEFAULT_SOUND : tag.getString("SelectedSound2");
        this.redstoneSwitch = tag.getBoolean("UseRSIF");
        this.loop = tag.getBoolean("Loop");
    }

    /** 本家の名前 */
    public String getSelectedSound() {
        return this.sound;
    }

    public void setSelectedSound(String sound) {
        this.configure(sound, this.soundOff, this.loop, this.redstoneSwitch);
    }

    /** 赤石の入力が無い時の音 */
    public String getSelectedSound2() {
        return this.soundOff;
    }

    public void setSelectedSound2(String sound) {
        this.configure(this.sound, sound, this.loop, this.redstoneSwitch);
    }

    public void setLoop(boolean loop) {
        this.configure(this.sound, this.soundOff, loop, this.redstoneSwitch);
    }

    public boolean isUseRSIF() {
        return this.redstoneSwitch;
    }

    public void setUseRSIF(boolean use) {
        this.configure(this.sound, this.soundOff, this.loop, use);
    }
}
