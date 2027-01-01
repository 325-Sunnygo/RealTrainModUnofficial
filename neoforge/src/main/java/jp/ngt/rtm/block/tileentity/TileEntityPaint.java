package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlockEntities;
import jp.ngt.ngtlib.util.ColorUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 塗装。6 面 x 16 x 16 */
public class TileEntityPaint extends BlockEntity implements jp.ngt.mccompat.tileentity.LegacyTile {
    private static final int SIZE = 16, FACE = SIZE * SIZE;

    private final int[] colors = new int[6 * FACE];
    private final byte[] alphas = new byte[6 * FACE];
    private final boolean[] hasColor = new boolean[6];

    /** 先に作って後から置く */
    public TileEntityPaint() {
        this(BlockPos.ZERO, com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.PAINT.get().defaultBlockState());
    }

    public TileEntityPaint(BlockPos pos, BlockState state) {
        super(RealTrainModUnofficialBlockEntities.PAINT.get(), pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        int[] color = nbt.getIntArray("Colors");
        if (color.length == this.colors.length) {
            System.arraycopy(color, 0, this.colors, 0, color.length);
        }
        byte[] alpha = nbt.getByteArray("Alphas");
        if (alpha.length == this.alphas.length) {
            for (int i = 0; i < alpha.length; i++) {
                this.alphas[i] = (byte) (alpha[i] + 128);
            }
        }
        byte[] has = nbt.getByteArray("HasColor");
        for (int i = 0; i < has.length && i < 6; i++) {
            this.hasColor[i] = has[i] == 1;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putIntArray("Colors", this.colors.clone());
        byte[] alpha = new byte[this.alphas.length], has = new byte[6];
        for (int i = 0; i < alpha.length; i++) {
            alpha[i] = (byte) ((this.alphas[i] & 0xFF) - 128);
        }
        nbt.putByteArray("Alphas", alpha);
        for (int i = 0; i < 6; i++) {
            has[i] = (byte) (this.hasColor[i] ? 1 : 0);
        }
        nbt.putByteArray("HasColor", has);
    }

    private static int index(int p1, int p2, int dir) {
        return dir * FACE + p1 * SIZE + p2;
    }

    private static boolean outside(int p1, int p2) {
        return p1 < 0 || p1 >= SIZE || p2 < 0 || p2 >= SIZE;
    }

    /** p1, p2: 面の上の位置 */
    public void setColor(int color, int alpha, int p1, int p2, int dir) {
        if (outside(p1, p2)) {
            return;
        }
        int index = index(p1, p2, dir);
        int[] mixed = ColorUtil.alphaBlending(color, alpha, this.colors[index], this.alphas[index] & 0xFF);
        this.colors[index] = mixed[0];
        this.alphas[index] = (byte) mixed[1];
        this.hasColor[dir] = true;
    }

    public void clearColor(int p1, int p2, int dir) {
        if (outside(p1, p2)) {
            return;
        }
        this.colors[index(p1, p2, dir)] = 0;
        this.alphas[index(p1, p2, dir)] = 0;
    }

    public boolean hasColor(int dir) {
        return this.hasColor[dir];
    }

    public int getColor(int p1, int p2, int dir) {
        return this.colors[index(p1, p2, dir)];
    }

    public int getAlpha(int p1, int p2, int dir) {
        return this.alphas[index(p1, p2, dir)] & 0xFF;
    }

    /** 塗り終わり。何も残らなければ消える */
    public void markDirty() {
        this.setChanged();
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        boolean remains = false;
        for (int dir = 0; dir < 6; dir++) {
            boolean found = false;
            for (int i = dir * FACE; this.hasColor[dir] && !found && i < (dir + 1) * FACE; i++) {
                found = this.alphas[i] != 0;
            }
            this.hasColor[dir] = found;
            remains |= found;
        }
        if (remains) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
        } else {
            this.level.removeBlock(this.worldPosition, false);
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

    /** 中に重なる物より後に描く */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }
}
