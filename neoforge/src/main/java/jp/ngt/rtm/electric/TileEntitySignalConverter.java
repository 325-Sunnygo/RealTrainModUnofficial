package jp.ngt.rtm.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 信号変換器の動作 */
public class TileEntitySignalConverter extends BlockEntity implements IProvideElectricity, jp.ngt.mccompat.tileentity.LegacyTile {

    private ComparatorType comparator = ComparatorType.EQUAL;
    private int signalOnTrue;
    private int signalOnFalse;
    private int signal;

    /** 旧版の電線へ最後に流した値 */
    private int prevInputSignal = Integer.MIN_VALUE;

    /** 先に作って後から置く */
    public TileEntitySignalConverter() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.SIGNAL_CONVERTER.get().defaultBlockState());
    }

    public TileEntitySignalConverter(BlockPos pos, BlockState state) {
        super(com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.SIGNAL_CONVERTER.get(),
            pos, state);
    }

    public SignalConverterType getConverterType() {
        return SignalConverterType.getType(this.getBlockState().getValue(BlockSignalConverter.TYPE));
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);
        int index = nbt.contains("comparatorIndex") ? nbt.getInt("comparatorIndex") : nbt.getInt("comparator");
        int i0 = nbt.contains("signal_0") ? nbt.getInt("signal_0")
            : (nbt.contains("signalOnTrue") ? nbt.getInt("signalOnTrue") : 15);
        int i1 = nbt.contains("signal_1") ? nbt.getInt("signal_1") : nbt.getInt("signalOnFalse");
        this.comparator = ComparatorType.getType(index);
        this.signalOnTrue = i0;
        this.signalOnFalse = i1;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.saveAdditional(nbt, provider);
        nbt.putInt("comparatorIndex", this.comparator.id);
        nbt.putInt("signal_0", this.signalOnTrue);
        nbt.putInt("signal_1", this.signalOnFalse);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveWithoutMetadata(provider);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public ComparatorType getComparator() {
        return this.comparator;
    }

    public int[] getSignalLevel() {
        return new int[]{this.signalOnTrue, this.signalOnFalse};
    }

    public void setSignalProp(int par1, int par2, ComparatorType par3) {
        this.signalOnTrue = par1;
        this.signalOnFalse = par2;
        this.comparator = par3;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            if (this.getConverterType() == SignalConverterType.Wireless) {
                this.registerWireless(); // チャンネルが変われば入り直す
                com.portofino.realtrainmodunofficial.world.WirelessChunkLoader.set(
                    (net.minecraft.server.level.ServerLevel) this.level, this.worldPosition, this.getChunkLoadRange());
            }
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            this.prevInputSignal = Integer.MIN_VALUE;
        }
    }

    public void setSignalProp(int onTrue, int onFalse, int comparatorId) {
        this.setSignalProp(onTrue, onFalse, ComparatorType.getType(comparatorId));
    }

    @Override
    public int getElectricity() {
        return switch (this.getConverterType()) {
            case RSIn -> this.isPoweredBySide() ? this.signalOnTrue : this.signalOnFalse;
            case RSOut -> 0;
            default -> this.signal;
        };
    }

    private boolean isPoweredBySide() {
        if (this.level == null) {
            return false;
        }
        for (Direction side : Direction.values()) {
            if (this.level.getSignal(this.worldPosition.relative(side), side) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void setElectricity(int x, int y, int z, int level) {
        switch (this.getConverterType()) {
            case RSIn -> {
            }
            case RSOut -> {
                int i0 = switch (this.comparator) {
                    case EQUAL -> level == this.signalOnTrue ? 1 : 0;
                    case GREATER_EQUAL -> level >= this.signalOnTrue ? 1 : 0;
                    case GREATER_THAN -> level > this.signalOnTrue ? 1 : 0;
                    case LESS_EQUAL -> level <= this.signalOnTrue ? 1 : 0;
                    case LESS_THAN -> level < this.signalOnTrue ? 1 : 0;
                    case NOT_EQUAL -> level != this.signalOnTrue ? 1 : 0;
                };
                if (i0 != this.signal) {
                    this.signal = i0;
                    if (this.level != null && !this.level.isClientSide()) {
                        this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
                    }
                }
            }
            case Increment -> this.signal = level > 0 ? level + 1 : 0;
            case Decrement -> this.signal = level > 1 ? level - 1 : level;
            case Wireless -> {
                if (this.level != null && !this.level.isClientSide()) {
                    broadcastWireless(this, level);
                }
            }
        }
    }

    public int getRSOutput() {
        return this.getConverterType() == SignalConverterType.RSOut && this.signal == 1 ? 15 : 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TileEntitySignalConverter be) {
        if (level.isClientSide()) {
            return;
        }
        if (be.getConverterType() != SignalConverterType.RSIn) {
            return;
        }
        int out = be.getElectricity();
        if (out != be.prevInputSignal) {
            be.prevInputSignal = out;
            ElectricalWiringManager.get(level).propagateFromOldWire(level, pos, out);
        }
    }

    /** ディメンションをまたいで届く (本家) */
    private static final Map<Integer, Set<TileEntitySignalConverter>> WIRELESS_MAP = new ConcurrentHashMap<>();
    private static boolean broadcasting;
    private Integer registeredChannel;

    /** サーバー終了時 */
    public static void clearWireless() {
        WIRELESS_MAP.clear();
    }

    public int getChannel() {
        return this.signalOnTrue;
    }

    public int getChunkLoadRange() {
        return this.signalOnFalse;
    }

    public boolean isChunkLoaderEnable() {
        return this.getChunkLoadRange() > 0;
    }

    /** 読み込む範囲を今の設定にする */
    public void forceChunkLoading(Object... chunk) {
        if (this.getConverterType() == SignalConverterType.Wireless && this.level instanceof net.minecraft.server.level.ServerLevel server) {
            com.portofino.realtrainmodunofficial.world.WirelessChunkLoader.set(server, this.worldPosition, this.getChunkLoadRange());
        }
    }

    private void registerWireless() {
        this.unregisterWireless();
        this.registeredChannel = this.getChannel();
        WIRELESS_MAP.computeIfAbsent(this.registeredChannel, k -> ConcurrentHashMap.newKeySet()).add(this);
    }

    private void unregisterWireless() {
        if (this.registeredChannel != null) {
            Set<TileEntitySignalConverter> set = WIRELESS_MAP.get(this.registeredChannel);
            if (set != null) {
                set.remove(this);
            }
            this.registeredChannel = null;
        }
    }

    /** 同じチャンネルの全員が値を持つ */
    private static void broadcastWireless(TileEntitySignalConverter sender, int signal) {
        Set<TileEntitySignalConverter> set = WIRELESS_MAP.get(sender.getChannel());
        if (set == null || broadcasting) {
            return;
        }
        broadcasting = true;
        try {
            for (TileEntitySignalConverter receiver : set) {
                receiver.signal = signal;
                if (receiver != sender && receiver.level != null) {
                    ElectricalWiringManager.get(receiver.level)
                        .propagateFromOldWire(receiver.level, receiver.worldPosition, signal);
                }
            }
        } finally {
            broadcasting = false;
        }
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        if (this.level != null && !this.level.isClientSide()
                && this.getConverterType() == SignalConverterType.Wireless) {
            this.registerWireless();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.unregisterWireless();
    }

    public enum ComparatorType {
        EQUAL(0, "=="),
        GREATER_THAN(1, ">"),
        GREATER_EQUAL(2, ">="),
        LESS_THAN(3, "<"),
        LESS_EQUAL(4, "<="),
        NOT_EQUAL(5, "!=");

        public final byte id;
        public final String operator;

        ComparatorType(int par1, String par2) {
            this.id = (byte) par1;
            this.operator = par2;
        }

        public static ComparatorType getType(int par1) {
            for (ComparatorType type : values()) {
                if (type.id == par1) {
                    return type;
                }
            }
            return EQUAL;
        }
    }

    public void setComparator(ComparatorType par1) {
        this.setSignalProp(this.signalOnTrue, this.signalOnFalse, par1);
    }

    public void setSignalLevel(int par1, int par2) {
        this.setSignalProp(par1, par2, this.comparator);
    }

    public static TileEntitySignalConverter createTileEntity(int type) {
        return new TileEntitySignalConverter(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.SIGNAL_CONVERTER.get()
            .defaultBlockState().setValue(BlockSignalConverter.TYPE, (int) SignalConverterType.getType(type).id));
    }
}
