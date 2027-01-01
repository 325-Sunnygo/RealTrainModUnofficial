package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import jp.ngt.ngtlib.block.BlockLiquidBase;
import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.RTMCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 転炉の中身。0: 空, 1: 銑鉄, 2: 反応中, 3: 完成 */
public class TileEntityConverterCore extends TileEntityConverter {
    private static final int MAX_CAPACITY = 720;

    private byte direction;
    private int capacity;
    private int mode;
    private int count;
    private float pitch;
    public float prevPitch;
    public boolean powered;

    /** 先に作って後から置く */
    public TileEntityConverterCore() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.CONVERTER_CORE.get().defaultBlockState());
    }

    public TileEntityConverterCore(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.CONVERTER_CORE.get(), pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        this.direction = nbt.getByte("dir");
        this.capacity = nbt.getInt("capacity");
        this.mode = nbt.getInt("mode");
        this.count = nbt.getInt("count");
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putByte("dir", this.direction);
        nbt.putInt("capacity", this.capacity);
        nbt.putInt("mode", this.mode);
        nbt.putInt("count", this.count);
    }

    @Override
    public TileEntityConverterCore getCore() {
        return this;
    }

    @Override
    public void tick() {
        boolean power = this.powered;
        this.powered = false;
        int oldMode = this.mode;
        this.prevPitch = this.pitch;
        if (!power && this.pitch == 0.0F) {
            this.react();
        }
        if (this.mode == 0 || this.mode == 3) {
            this.pitch = Mth.clamp(this.pitch + (power ? 0.5F : -0.5F), 0.0F, 90.0F);
            if (power && this.pitch > 27.0F) {
                this.pour();
            }
        }
        if (!this.level.isClientSide && this.mode != oldMode) {
            this.sync();
            NGTLog.sendChatMessageToAll("message.converter.mode" + this.mode);
        }
    }

    private void react() {
        BlockPos above = this.worldPosition.above();
        BlockState state = this.level.getBlockState(above);
        if (state.is(RealTrainModUnofficialBlocks.PIG_IRON_L.get())) {
            if (this.capacity < MAX_CAPACITY) {
                this.capacity = Math.min(this.capacity + state.getValue(BlockLiquidBase.AMOUNT) + 1, MAX_CAPACITY);
                this.level.removeBlock(above, false);
                if (this.capacity > (int) (MAX_CAPACITY * 0.75F)) {
                    this.mode = 1;
                }
            }
        } else if (this.capacity > 0) {
            if (this.mode == 1) {
                this.mode = 2;
            } else if (this.mode == 2 && ++this.count > this.capacity * 16) {
                this.mode = 3;
                this.count = 0;
            }
        }
    }

    private void pour() {
        if (this.mode != 3) {
            return;
        }
        if (this.capacity <= 0) {
            this.mode = 0;
            return;
        }
        if (--this.capacity <= 0) {
            return;
        }
        Vec3 mouth = new Vec3(0.0D, 2.04805D, 2.9275D)
            .rotateAroundX(NGTMath.toRadians(-this.pitch))
            .rotateAroundY(NGTMath.toRadians(this.direction * -90.0F));
        double x = this.worldPosition.getX() + mouth.getX() + 0.5D, y = this.worldPosition.getY() + mouth.getY();
        double z = this.worldPosition.getZ() + mouth.getZ() + 0.5D;
        if (this.level.isClientSide) {
            RandomSource random = this.level.random;
            for (int i = 0; i < 10; i++) {
                RTMCore.proxy.spawnModParticle(this.level, x - 0.25D + random.nextFloat() * 0.5F, y - 0.25D + random.nextFloat() * 0.5F,
                    z - 0.25D + random.nextFloat() * 0.5F, 0.0D, -0.125D, 0.0D);
            }
            return;
        }
        Block steel = RealTrainModUnofficialBlocks.STEEL_L.get();
        BlockPos.MutableBlockPos pos = BlockPos.containing(x, y, z).mutable();
        for (BlockState state = this.level.getBlockState(pos); (state.isAir() || state.is(steel)) && pos.getY() >= this.level.getMinBuildHeight();
             state = this.level.getBlockState(pos)) {
            pos.move(0, -1, 0);
        }
        BlockLiquidBase.addLiquid(this.level, pos.getX(), pos.getY() + 1, pos.getZ(), steel, 1, true);
    }

    public float getPitch() {
        return this.pitch;
    }

    public int getMode() {
        return this.mode;
    }

    public byte getDirection() {
        return this.direction;
    }

    public void setDirection(byte direction) {
        this.direction = direction;
        this.sync();
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(this.worldPosition).inflate(3.0D);
    }

    private void sync() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
