package com.portofino.realtrainmodunofficial.blockentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import jp.ngt.mcte.item.ItemMiniature;
import jp.ngt.ngtlib.block.NGTObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** ミニチュアの値 */
public class MiniatureBlockEntity extends BlockEntity {

    private CompoundTag miniature = new CompoundTag();
    private float rotation;
    private byte attachSide;

    private NGTObject cachedObject;
    private boolean cacheBuilt;
    private jp.ngt.ngtlib.world.NGTWorld world;
    public final com.portofino.realtrainmodunofficial.client.render.Drawn drawn = new com.portofino.realtrainmodunofficial.client.render.Drawn();

    public MiniatureBlockEntity(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.MINIATURE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        com.portofino.realtrainmodunofficial.ClientHooks.placed(this, this.drawn);
    }

    public void setMiniatureTag(CompoundTag tag) {
        this.miniature = tag == null ? new CompoundTag() : tag.copy();
        this.cacheBuilt = false;
        this.cachedObject = null;
        this.drawn.reset();
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    public CompoundTag getMiniatureTag() {
        return miniature.copy();
    }

    public void setPlacement(float rotation, byte attachSide) {
        this.rotation = rotation;
        this.attachSide = attachSide;
        this.drawn.reset();
        setChanged();
    }

    public float getRotation() {
        return rotation;
    }

    public byte getAttachSide() {
        return attachSide;
    }

    public float getScale() {
        return ItemMiniature.getScale(miniature);
    }

    public float[] getOffset() {
        return ItemMiniature.getOffset(miniature);
    }

    public ItemMiniature.MiniatureMode getMode() {
        return ItemMiniature.getMode(miniature);
    }

    public int getLightValue() {
        return ItemMiniature.getLightValue(miniature);
    }

    public NGTObject getNGTObject() {
        if (!cacheBuilt) {
            cacheBuilt = true;
            cachedObject = ItemMiniature.getNGTObject(miniature);
        }
        return cachedObject;
    }

    /** 中のワールド。明るさはここの場所 */
    public jp.ngt.ngtlib.world.NGTWorld getMiniatureWorld() {
        NGTObject object = this.getNGTObject();
        if (object == null) return null;
        if (this.world == null || this.world.blockObject != object) {
            this.world = new jp.ngt.ngtlib.world.NGTWorld(this.level, object, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
        }
        return this.world;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Miniature", miniature.copy());
        tag.putFloat("Rotation", rotation);
        tag.putByte("AttachSide", attachSide);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        miniature = tag.contains("Miniature") ? tag.getCompound("Miniature").copy() : new CompoundTag();
        rotation = tag.getFloat("Rotation");
        attachSide = tag.getByte("AttachSide");
        cacheBuilt = false;
        cachedObject = null;
        drawn.reset();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public AABB getRenderBoundingBox() {
        NGTObject obj = getNGTObject();
        BlockPos p = getBlockPos();
        if (obj == null) {
            return new AABB(p);
        }
        float s = Math.max(0.001F, getScale());
        double w = Math.max(obj.xSize, Math.max(obj.ySize, obj.zSize)) * s + 1.0D;
        return new AABB(p).inflate(w);
    }
}
