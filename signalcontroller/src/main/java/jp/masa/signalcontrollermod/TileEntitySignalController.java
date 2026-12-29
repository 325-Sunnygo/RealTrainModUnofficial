package jp.masa.signalcontrollermod;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** SignalControllerMod ( : masa300, https://github.… */
public class TileEntitySignalController extends BlockEntity {
    private SignalType signalType = SignalType.signal3;
    private List<BlockPos> nextSignal = new ArrayList<>();
    private List<BlockPos> displayPos = new ArrayList<>();
    private boolean above;
    private boolean last;
    private boolean repeat;
    private boolean reducedSpeed;

    private static final int MAX_SIGNAL_LEVEL = 6;
    private static final int SEARCH_HEIGHT = 32;
    /** 真上の信号機を探し直す間隔。見つけた信号機が残っている間は使い回す。 */
    private static final int SEARCH_INTERVAL = 20;

    private InstalledObjectBlockEntity aboveSignal;
    private long nextSearch = Long.MIN_VALUE;

    public TileEntitySignalController(BlockPos pos, BlockState state) {
        super(SignalControllerMod.SIGNAL_CONTROLLER_ENTITY.get(), pos, state);
    }

    /** updateEntity (Server Only) */
    public void tick() {
        Level world = this.getLevel();
        if (world == null || world.isClientSide) {
            return;
        }
        int signalLevel = this.isPowered(world) ? 1 : this.levelFor(this.nextSignalLevel(world));

        if (this.above) {
            show(this.findSignalAbove(world), signalLevel);
        }
        for (BlockPos pos : this.displayPos) {
            if (!pos.equals(BlockPos.ZERO)) {
                show(signalAt(world, pos), signalLevel);
            }
        }
    }

    private int nextSignalLevel(Level world) {
        if (this.last) {
            return 1;
        }
        int level = 0;
        for (BlockPos pos : this.nextSignal) {
            InstalledObjectBlockEntity signal = signalAt(world, pos);
            if (signal != null) {
                level = Math.max(level, signal.getLegacySignalState());
            }
        }
        return level;
    }

    private int levelFor(int next) {
        int level = this.repeat && (next == 3 || next == 4) ? next : this.signalType.upSignalLevel(next);
        return Math.min(level, MAX_SIGNAL_LEVEL);
    }

    private boolean isPowered(Level world) {
        return world.hasNeighborSignal(this.worldPosition) || world.getDirectSignalTo(this.worldPosition) > 0;
    }

    private static void show(InstalledObjectBlockEntity signal, int level) {
        if (signal != null && signal.getLegacySignalState() != level) {
            signal.setElectricity(level);
        }
    }

    private static InstalledObjectBlockEntity signalAt(Level world, BlockPos pos) {
        return world.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
                && be.getCategory() == InstalledObjectCategory.SIGNAL ? be : null;
    }

    /** searchSignalAboveY: 真上 32 ブロック以内で最も近い信号機 */
    private InstalledObjectBlockEntity findSignalAbove(Level world) {
        boolean lost = this.aboveSignal != null && this.aboveSignal.isRemoved();
        if (lost || world.getGameTime() >= this.nextSearch) {
            this.nextSearch = world.getGameTime() + SEARCH_INTERVAL;
            this.aboveSignal = null;
            for (int i = 1; i <= SEARCH_HEIGHT && this.aboveSignal == null; i++) {
                this.aboveSignal = signalAt(world, this.worldPosition.above(i));
            }
        }
        return this.aboveSignal;
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        this.signalType = SignalType.getType(nbt.getString("signalType"));
        this.last = nbt.getBoolean("last");
        this.repeat = nbt.getBoolean("repeat");
        this.reducedSpeed = nbt.getBoolean("reducedSpeed");
        this.nextSignal.clear();
        this.displayPos.clear();
        ListTag nextSignalList = nbt.getList("nextSignalList", Tag.TAG_COMPOUND);
        for (int i = 0; i < nextSignalList.size(); i++) {
            CompoundTag tag = nextSignalList.getCompound(i);
            this.nextSignal.add(new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z")));
        }
        ListTag displayPosList = nbt.getList("displayPosList", Tag.TAG_COMPOUND);
        for (int i = 0; i < displayPosList.size(); i++) {
            CompoundTag tag = displayPosList.getCompound(i);
            this.displayPos.add(new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z")));
        }
        this.above = nbt.getBoolean("above");
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putString("signalType", this.signalType.toString());
        nbt.putBoolean("last", this.last);
        nbt.putBoolean("repeat", this.repeat);
        nbt.putBoolean("reducedSpeed", this.reducedSpeed);
        ListTag nextSignalList = new ListTag();
        this.nextSignal.forEach(pos -> nextSignalList.add(writePos(pos)));
        nbt.put("nextSignalList", nextSignalList);
        ListTag displayPosList = new ListTag();
        this.displayPos.forEach(pos -> displayPosList.add(writePos(pos)));
        nbt.put("displayPosList", displayPosList);
        nbt.putBoolean("above", this.above);
    }

    private static CompoundTag writePos(BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("X", pos.getX());
        tag.putInt("Y", pos.getY());
        tag.putInt("Z", pos.getZ());
        return tag;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void syncToClient() {
        if (this.level != null && !this.level.isClientSide) {
            this.setChanged();
            BlockState st = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, st, st, 3);
        }
    }

    // ===== accessor / =====

    public SignalType getSignalType() {
        return (this.signalType == null) ? this.signalType = SignalType.signal3 : this.signalType;
    }

    public void setSignalType(SignalType signalType) {
        this.signalType = signalType;
    }

    public List<BlockPos> getNextSignal() {
        return nextSignal;
    }

    public boolean addNextSignal(BlockPos nextSignalPos) {
        for (BlockPos pos : this.nextSignal) {
            if (pos.equals(nextSignalPos)) {
                return false;
            }
        }
        this.nextSignal.removeIf(p -> p.getX() == 0 && p.getY() == 0 && p.getZ() == 0);
        this.nextSignal.add(nextSignalPos);
        return true;
    }

    public List<BlockPos> getDisplayPos() {
        return displayPos;
    }

    public boolean addDisplayPos(BlockPos displayPosNew) {
        for (BlockPos pos : this.displayPos) {
            if (pos.equals(displayPosNew)) {
                return false;
            }
        }
        this.displayPos.removeIf(p -> p.getX() == 0 && p.getY() == 0 && p.getZ() == 0);
        this.displayPos.add(displayPosNew);
        return true;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }

    public boolean isRepeat() {
        return repeat;
    }

    public void setRepeat(boolean repeat) {
        this.repeat = repeat;
    }

    public boolean isReducedSpeed() {
        return reducedSpeed;
    }

    public void setReducedSpeed(boolean reducedSpeed) {
        this.reducedSpeed = reducedSpeed;
    }

    public boolean isAbove() {
        return above;
    }

    public void setAbove(boolean above) {
        this.above = above;
    }
}
