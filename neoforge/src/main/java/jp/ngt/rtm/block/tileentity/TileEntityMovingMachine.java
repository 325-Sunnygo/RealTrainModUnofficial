package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.block.NGTOUtil;
import jp.ngt.ngtlib.world.NGTWorld;
import jp.ngt.rtm.entity.EntityMMBoundingBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** 移動ブロックの動作 */
public class TileEntityMovingMachine extends BlockEntity implements jp.ngt.mccompat.tileentity.LegacyTile {

    public boolean guideVisibility = true;
    public int width = 1;
    public int height = 1;
    public int depth = 1;
    public int offsetX;
    public int offsetY;
    public int offsetZ;
    public float speed = 0.0625F;

    public int pairBlockX;
    public int pairBlockY;
    public int pairBlockZ;
    public boolean isCore;

    public double posX;
    public double posY;
    public double posZ;
    public double prevPosX;
    public double prevPosY;
    public double prevPosZ;

    public byte moveDir;

    private double motionX;
    private double motionY;
    private double motionZ;
    private final List<EntityMMBoundingBox> bbList = new ArrayList<>();

    public NGTObject blocksObject;
    public NGTWorld dummyWorld;
    public final com.portofino.realtrainmodunofficial.client.render.Drawn drawn = new com.portofino.realtrainmodunofficial.client.render.Drawn();

    /** 先に作って後から置く */
    public TileEntityMovingMachine() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.MOVING_MACHINE.get().defaultBlockState());
    }

    public TileEntityMovingMachine(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.MOVING_MACHINE.get(), pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        this.width = nbt.getInt("width");
        this.height = nbt.getInt("height");
        this.depth = nbt.getInt("depth");
        this.offsetX = nbt.getInt("offsetX");
        this.offsetY = nbt.getInt("offsetY");
        this.offsetZ = nbt.getInt("offsetZ");
        this.speed = nbt.contains("speed") ? nbt.getFloat("speed") : 0.0625F;
        this.guideVisibility = !nbt.contains("guide") || nbt.getBoolean("guide");
        this.pairBlockX = nbt.getInt("pairX");
        this.pairBlockY = nbt.getInt("pairY");
        this.pairBlockZ = nbt.getInt("pairZ");
        this.isCore = nbt.getBoolean("isCore");
        this.posX = nbt.getDouble("posX");
        this.posY = nbt.getDouble("posY");
        this.posZ = nbt.getDouble("posZ");
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.moveDir = nbt.getByte("moveDir");
        if (nbt.contains("VNGTO")) {
            this.vngto = jp.ngt.rtm.entity.vehicle.VehicleNGTO.readFromNBT(nbt.getCompound("VNGTO"), true);
        } else {
            this.vngto.type = nbt.getInt("vehicleType");
        }
        if (nbt.contains("blocks")) {
            this.blocksObject = NGTObject.readFromNBT(nbt.getCompound("blocks"));
            // 途中で閉じたら、その場に置いてから動き直す
            if (this.level == null && this.moveDir != 0) this.moveDir = -2;
        } else {
            this.blocksObject = null;
        }
        this.updateMotion();
    }

    private void updateMotion() {
        Vec3 motion = new Vec3(this.pairBlockX, this.pairBlockY, this.pairBlockZ).normalize()
            .scale(Math.abs(this.moveDir) == 1 ? this.speed * this.moveDir : 0.0D);
        this.motionX = motion.x;
        this.motionY = motion.y;
        this.motionZ = motion.z;
    }

    /** 動いている物の中。クライアントだけ */
    public NGTWorld getDummyWorld() {
        if (this.blocksObject == null) {
            this.dummyWorld = null;
        } else if (this.dummyWorld == null || this.dummyWorld.blockObject != this.blocksObject) {
            this.dummyWorld = new NGTWorld(this.level, this.blocksObject, this.getBlockPos().getX() + 1 + (int) this.posX,
                this.getBlockPos().getY() + 1 + (int) this.posY, this.getBlockPos().getZ() + 1 + (int) this.posZ);
        }
        return this.dummyWorld;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putInt("width", this.width);
        nbt.putInt("height", this.height);
        nbt.putInt("depth", this.depth);
        nbt.putInt("offsetX", this.offsetX);
        nbt.putInt("offsetY", this.offsetY);
        nbt.putInt("offsetZ", this.offsetZ);
        nbt.putFloat("speed", this.speed);
        nbt.putBoolean("guide", this.guideVisibility);
        nbt.putInt("pairX", this.pairBlockX);
        nbt.putInt("pairY", this.pairBlockY);
        nbt.putInt("pairZ", this.pairBlockZ);
        nbt.putBoolean("isCore", this.isCore);
        nbt.putDouble("posX", this.posX);
        nbt.putDouble("posY", this.posY);
        nbt.putDouble("posZ", this.posZ);
        nbt.putByte("moveDir", this.moveDir);
        nbt.put("VNGTO", this.vngto.writeToNBT());
        if (this.blocksObject != null) {
            nbt.put("blocks", this.blocksObject.writeToNBT());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        this.saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        com.portofino.realtrainmodunofficial.ClientHooks.placed(this, this.drawn);
    }

    public void tick() {
        if (!this.isCore || this.level == null) {
            return;
        }

        if (this.moveDir == 1 || this.moveDir == -1) {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.posX += this.motionX;
            this.posY += this.motionY;
            this.posZ += this.motionZ;

            boolean arrived = false;
            if (this.moveDir == 1) {
                if (Math.abs(this.posX) > Math.abs(this.pairBlockX)) { this.posX = this.pairBlockX; arrived = true; }
                if (Math.abs(this.posY) > Math.abs(this.pairBlockY)) { this.posY = this.pairBlockY; arrived = true; }
                if (Math.abs(this.posZ) > Math.abs(this.pairBlockZ)) { this.posZ = this.pairBlockZ; arrived = true; }
            } else {
                if (Math.abs(this.pairBlockX - this.posX) > Math.abs(this.pairBlockX)) { this.posX = 0.0D; arrived = true; }
                if (Math.abs(this.pairBlockY - this.posY) > Math.abs(this.pairBlockY)) { this.posY = 0.0D; arrived = true; }
                if (Math.abs(this.pairBlockZ - this.posZ) > Math.abs(this.pairBlockZ)) { this.posZ = 0.0D; arrived = true; }
            }

            this.moveEntities();

            if (arrived && !this.level.isClientSide()) {
                this.setMovement((byte) 0);
            }
        } else if (this.moveDir == -2) {
            this.moveDir = 0;
            this.editBlock(1);
            this.onBlockChanged();
        }
    }

    private void moveEntities() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        double mX = this.posX - this.prevPosX;
        double mY = this.posY - this.prevPosY;
        double mZ = this.posZ - this.prevPosZ;
        for (EntityMMBoundingBox entity : this.bbList) {
            entity.setPos(entity.getX() + mX, entity.getY() + mY, entity.getZ() + mZ);
        }
        for (EntityMMBoundingBox entity : this.bbList) {
            entity.moveMM(mX, mY, mZ);
        }
    }

    public void onBlockChanged() {
        if (!this.hasPair() || this.level == null) {
            return;
        }
        if (!this.isCore) {
            TileEntityMovingMachine core = this.getCore();
            if (core != this) {
                core.onBlockChanged();
            }
            return;
        }
        boolean atStart = this.level.hasNeighborSignal(this.getBlockPos());
        boolean atEnd = this.level.hasNeighborSignal(
            this.getBlockPos().offset(this.pairBlockX, this.pairBlockY, this.pairBlockZ));
        byte md = 0;
        if (atEnd && !atStart) {
            md = 1;
        } else if (atStart && !atEnd) {
            md = -1;
        }
        if (this.moveDir != md) {
            this.setMovement(md);
        }
    }

    public void setMovement(byte dir) {
        this.moveDir = dir;
        if (dir == 0) {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.editBlock(1);
        } else {
            this.editBlock(0);
        }
        this.updateMotion();
        this.sync();
    }

    private void editBlock(int mode) {
        if (this.level == null || (mode == 1 && this.blocksObject == null)) {
            return;
        }
        int x0 = this.getBlockPos().getX() + (int) this.posX + 1 + this.offsetX;
        int y0 = this.getBlockPos().getY() + (int) this.posY + 1 + this.offsetY;
        int z0 = this.getBlockPos().getZ() + (int) this.posZ + 1 + this.offsetZ;

        if (mode == 0) {
            if (this.level.isClientSide()) return;
            this.blocksObject = NGTOUtil.copyBlocks(this.level, x0, y0, z0, this.width, this.height, this.depth);
            this.blocksObject.forEachBlock((set, x, y, z) -> this.spawnBoundingBox(new BlockPos(x0 + x, y0 + y, z0 + z)));
            NGTOUtil.deleteBlocks(this.level, x0, y0, z0, this.width, this.height, this.depth, 3);
        } else {
            if (!this.level.isClientSide()) {
                NGTOUtil.setBlocks(this.level, x0, y0, z0, this.blocksObject, 3);
                for (EntityMMBoundingBox entity : this.bbList) entity.discard();
                this.bbList.clear();
            }
            this.blocksObject = null;
        }
    }

    private void spawnBoundingBox(BlockPos pos) {
        BlockState state = this.level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        VoxelShape shape = state.getCollisionShape(this.level, pos);
        if (shape.isEmpty()) {
            return;
        }
        AABB aabb = shape.bounds();
        boolean topFree = this.level.getBlockState(pos.above()).isAir();
        EntityMMBoundingBox entity = new EntityMMBoundingBox(this.level);
        entity.setPos(pos.getX(), pos.getY(), pos.getZ());
        entity.setShape(aabb, topFree);
        this.level.addFreshEntity(entity);
        this.bbList.add(entity);
    }

    public void setData(int w, int h, int d, int ox, int oy, int oz, float speed, boolean guide) {
        this.width = Math.max(1, w);
        this.height = Math.max(1, h);
        this.depth = Math.max(1, d);
        this.offsetX = ox;
        this.offsetY = oy;
        this.offsetZ = oz;
        this.speed = speed;
        this.guideVisibility = guide;
        this.sync();
    }

    public void setData(int width, int height, int depth, float speed, boolean visible) {
        this.setData(width, height, depth, this.offsetX, this.offsetY, this.offsetZ, speed, visible);
    }

    public boolean hasPair() {
        return !(this.pairBlockX == 0 && this.pairBlockY == 0 && this.pairBlockZ == 0);
    }

    public TileEntityMovingMachine getPair() {
        if (this.level == null) {
            return null;
        }
        BlockPos pos = this.getBlockPos().offset(this.pairBlockX, this.pairBlockY, this.pairBlockZ);
        return this.level.getBlockEntity(pos) instanceof TileEntityMovingMachine tile ? tile : null;
    }

    public void setPair(TileEntityMovingMachine other) {
        this.pairBlockX = other.getBlockPos().getX() - this.getBlockPos().getX();
        this.pairBlockY = other.getBlockPos().getY() - this.getBlockPos().getY();
        this.pairBlockZ = other.getBlockPos().getZ() - this.getBlockPos().getZ();
        this.sync();
    }

    /** 相手の居ない一番近い装置と組む */
    public void searchMM() {
        if (this.level == null) {
            return;
        }
        BlockPos self = this.getBlockPos();
        TileEntityMovingMachine found = null;
        for (int cx = self.getX() - 128 >> 4; cx <= self.getX() + 127 >> 4; cx++) {
            for (int cz = self.getZ() - 128 >> 4; cz <= self.getZ() + 127 >> 4; cz++) {
                var chunk = this.level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity tile : chunk.getBlockEntities().values()) {
                    if (tile != this && tile instanceof TileEntityMovingMachine machine && !machine.hasPair()
                            && (found == null || tile.getBlockPos().distSqr(self) < found.getBlockPos().distSqr(self))) {
                        found = machine;
                    }
                }
            }
        }
        if (found != null) {
            this.isCore = true;
            this.setPair(found);
            found.setPair(this);
        }
    }

    public void searchMM(int x, int y, int z) {
        this.searchMM();
    }

    public TileEntityMovingMachine getCore() {
        if (this.isCore || !this.hasPair()) {
            return this;
        }
        TileEntityMovingMachine pair = this.getPair();
        return pair == null ? this : pair;
    }

    public void reset(boolean withPair) {
        if (withPair && this.hasPair()) {
            TileEntityMovingMachine pair = this.getPair();
            if (pair != null) {
                pair.reset(false);
            }
        }
        if (this.blocksObject != null) {
            this.editBlock(1);
        }
        this.isCore = false;
        this.pairBlockX = this.pairBlockY = this.pairBlockZ = 0;
        this.posX = this.posY = this.posZ = 0.0D;
        this.motionX = this.motionY = this.motionZ = 0.0D;
        this.moveDir = 0;
        this.sync();
    }

    public Vec3 getRenderOffset(float partialTick) {
        return new Vec3(
            this.prevPosX + (this.posX - this.prevPosX) * partialTick,
            this.prevPosY + (this.posY - this.prevPosY) * partialTick,
            this.prevPosZ + (this.posZ - this.prevPosZ) * partialTick);
    }

    /** 作る乗り物の種類・位置・大きさ */
    public jp.ngt.rtm.entity.vehicle.VehicleNGTO vngto = new jp.ngt.rtm.entity.vehicle.VehicleNGTO(null, 0.5F, 0.5F, 0.5F, 1.0F);

    public void generateVehicle(net.minecraft.world.entity.player.Player player) {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        int startX = this.getBlockPos().getX() + 1 + this.offsetX;
        int startY = this.getBlockPos().getY() + 1 + this.offsetY;
        int startZ = this.getBlockPos().getZ() + 1 + this.offsetZ;

        NGTObject ngto = NGTOUtil.copyBlocks(this.level, startX, startY, startZ, this.width, this.height, this.depth);
        NGTOUtil.deleteBlocks(this.level, startX, startY, startZ, this.width, this.height, this.depth, 3);

        jp.ngt.rtm.entity.vehicle.EntityVehicle vehicle = switch (this.vngto.type) {
            case 1 -> new jp.ngt.rtm.entity.vehicle.EntityShip(this.level);
            case 2 -> new jp.ngt.rtm.entity.vehicle.EntityPlane(this.level);
            default -> new jp.ngt.rtm.entity.vehicle.EntityCar(this.level);
        };
        vehicle.setPos(this.getBlockPos().getX() + 0.5D,
            this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D);
        jp.ngt.rtm.entity.vehicle.VehicleNGTO obj =
            new jp.ngt.rtm.entity.vehicle.VehicleNGTO(ngto, this.vngto.offsetX, this.vngto.offsetY, this.vngto.offsetZ, this.vngto.scale);
        obj.riderPosX = this.vngto.riderPosX;
        obj.riderPosY = this.vngto.riderPosY != 0.0F ? this.vngto.riderPosY : this.height + 0.5F;
        obj.riderPosZ = this.vngto.riderPosZ;
        vehicle.setNGTO(obj);
        this.level.addFreshEntity(vehicle);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityMovingMachine tile) {
        tile.tick();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileEntityMovingMachine tile) {
        tile.tick();
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return INFINITE;
    }

    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass >= 0;
    }

    @Override
    public double func_145833_n() {
        return Double.MAX_VALUE;
    }
}
