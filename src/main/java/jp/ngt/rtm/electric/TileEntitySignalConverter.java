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

public class TileEntitySignalConverter extends BlockEntity implements IProvideElectricity {

    /** comparator RSOut */
    private ComparatorType comparator = ComparatorType.EQUAL;
    /** signalOnTrue: RS_ON value / RSOut value / */
    private int signalOnTrue;
    /** signalOnFalse: RS_OFF value / chunkloadrange */
    private int signalOnFalse;
    /** signal: convert value (RSOut result 0/1) */
    private int signal;

    /** RSIn previousvalue */
    private int prevInputSignal = Integer.MIN_VALUE;

    public TileEntitySignalConverter(BlockPos pos, BlockState state) {
        super(com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities.SIGNAL_CONVERTER.get(),
            pos, state);
    }

    public SignalConverterType getConverterType() {
        return SignalConverterType.getType(this.getBlockState().getValue(BlockSignalConverter.TYPE));
    }

    // ───── original readFromNBT / writeToNBT ─────

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);
        // Legacy behavior.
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

    // ───── original getComparator / getSignalLevel / setSign…

    public ComparatorType getComparator() {
        return this.comparator;
    }

    /** getSignalLevel: {RS_ON , RS_OFF } */
    public int[] getSignalLevel() {
        return new int[]{this.signalOnTrue, this.signalOnFalse};
    }

    /** setSignalProp */
    public void setSignalProp(int par1, int par2, ComparatorType par3) {
        this.signalOnTrue = par1;
        this.signalOnFalse = par2;
        this.comparator = par3;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            if (this.getConverterType() == SignalConverterType.Wireless) {
                this.registerWireless();   // 本家 updateAntennaList (チャンネル変更で入り直す)
            }
            // Legacy behavior.
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            // set value (original read reflect )
            this.prevInputSignal = Integer.MIN_VALUE;
        }
    }

    /** GUI packet for ( id) */
    public void setSignalProp(int onTrue, int onFalse, int comparatorId) {
        this.setSignalProp(onTrue, onFalse, ComparatorType.getType(comparatorId));
    }

    // ───── original getElectricity / setElectricity (type ) ─…

    /** TileEntitySC_*.getElectricity */
    @Override
    public int getElectricity() {
        return switch (this.getConverterType()) {
            // Legacy behavior.
            case RSIn -> this.isPoweredBySide() ? this.signalOnTrue : this.signalOnFalse;
            // Legacy behavior.
            case RSOut -> 0;
            default -> this.signal;
        };
    }

    /** TileEntitySC_RSIn.getElectricity world.isSid */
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

    /** TileEntitySC_*.setElectricity */
    @Override
    public void setElectricity(int x, int y, int z, int level) {
        switch (this.getConverterType()) {
            case RSIn -> {
                // Legacy behavior.
            }
            case RSOut -> {
                // Legacy behavior.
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
                        // Legacy behavior.
                        this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
                    }
                }
            }
            // Legacy behavior.
            case Increment -> this.signal = level > 0 ? level + 1 : 0;
            // Legacy behavior.
            case Decrement -> this.signal = level > 1 ? level - 1 : level;
            case Wireless -> {
                // Legacy behavior.
                this.signal = level;
                if (this.level != null && !this.level.isClientSide()) {
                    broadcastWireless(this, level);
                }
            }
        }
    }

    /** getRSOutput: convert */
    public int getRSOutput() {
        // Legacy behavior.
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
            WireManager.propagate(level, pos, out);
        }
    }

    // ───── original TileEntitySC_Wireless ─────

    /** ADAPTER_MAP key + */
    private static final Map<String, Set<TileEntitySignalConverter>> WIRELESS_MAP = new ConcurrentHashMap<>();
    /** RTMU */
    private static boolean broadcasting;
    private String wirelessKey;

    /** getChannel: signalOnTrue (GUI up ) */
    public int getChannel() {
        return this.signalOnTrue;
    }

    /** getChunkLoadRange: signalOnFalse (GUI down ) */
    public int getChunkLoadRange() {
        return this.signalOnFalse;
    }

    public boolean isChunkLoaderEnable() {
        return this.getChunkLoadRange() > 0;
    }

    private String wirelessMapKey() {
        if (this.level == null) {
            return null;
        }
        return this.level.dimension().location() + "#" + this.getChannel();
    }

    private void registerWireless() {
        String key = this.wirelessMapKey();
        if (key == null) {
            return;
        }
        if (this.wirelessKey != null && !this.wirelessKey.equals(key)) {
            Set<TileEntitySignalConverter> old = WIRELESS_MAP.get(this.wirelessKey);
            if (old != null) {
                old.remove(this);
            }
        }
        WIRELESS_MAP.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet()).add(this);
        this.wirelessKey = key;
    }

    private void unregisterWireless() {
        if (this.wirelessKey != null) {
            Set<TileEntitySignalConverter> set = WIRELESS_MAP.get(this.wirelessKey);
            if (set != null) {
                set.remove(this);
            }
            this.wirelessKey = null;
        }
    }

    /** setElectricity → setWirelessSignal */
    private static void broadcastWireless(TileEntitySignalConverter sender, int level) {
        if (broadcasting) {
            return;
        }
        Set<TileEntitySignalConverter> set = WIRELESS_MAP.get(sender.wirelessMapKey());
        if (set == null) {
            return;
        }
        broadcasting = true;
        try {
            for (TileEntitySignalConverter receiver : set) {
                if (receiver == sender || receiver.isRemoved() || receiver.level == null) {
                    continue;
                }
                receiver.signal = level;   // 本家 setWirelessSignal 本家はここで終わり (受け手の getElectrici…
                WireManager.propagate(receiver.level, receiver.worldPosition, level);
            }
        } finally {
            broadcasting = false;
        }
    }

    // ★onLoad NeoForge (Fabric)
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

    /** TileEntitySignalConverter.ComparatorType */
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
}
