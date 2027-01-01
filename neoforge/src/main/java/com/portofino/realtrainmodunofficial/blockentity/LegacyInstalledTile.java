package com.portofino.realtrainmodunofficial.blockentity;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.init.Blocks;
import jp.ngt.mccompat.tileentity.LegacyTile;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.block.OrnamentType;
import jp.ngt.rtm.electric.Connection;
import jp.ngt.rtm.electric.ElectricalWiringManager;
import jp.ngt.rtm.electric.MachineType;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** 本家で種類ごとのクラスが持っていたメソッド */
public interface LegacyInstalledTile extends LegacyTile {
    private InstalledObjectBlockEntity self() {
        return (InstalledObjectBlockEntity) this;
    }

    private static ModelConfig config(InstalledObjectBlockEntity tile) {
        InstalledObjectDefinition definition = tile.getDefinition();
        return definition == null ? null : definition.getConfig();
    }

    // ---- 機械

    /** 機械でなければ null */
    default MachineType getMachineType() {
        return switch (this.self().getCategory()) {
            case CROSSING -> MachineType.Gate;
            case POINT -> MachineType.Point;
            case TICKET_GATE -> MachineType.Turnstile;
            case TICKET_VENDOR -> MachineType.Vendor;
            case LIGHT -> MachineType.Light;
            case SPEAKER -> MachineType.Speaker;
            default -> null;
        };
    }

    /** 飾りでなければ null */
    default OrnamentType getOrnamentType() {
        return switch (this.self().getCategory()) {
            case FLUORESCENT -> OrnamentType.Lamp;
            case STAIR -> OrnamentType.Stair;
            case SCAFFOLD -> OrnamentType.Scaffold;
            case OVERHEAD_LINE_POLE -> OrnamentType.Pole;
            case PIPE -> OrnamentType.Pipe;
            case PLANT -> OrnamentType.Plant;
            default -> null;
        };
    }

    default String getSubType() {
        InstalledObjectCategory category = this.self().getCategory();
        Object type = this.getMachineType() != null ? this.getMachineType() : this.getOrnamentType();
        return type != null ? type.toString() : switch (category) {
            case INSULATOR -> "Relay";
            case CONNECTOR_INPUT -> "Input";
            case CONNECTOR_OUTPUT -> "Output";
            default -> "";
        };
    }

    /** 灯具は付いた面に合わせて回す */
    default Vec3 getNormal(float x, float y, float z, float pitch, float yaw) {
        Vec3 vec = new Vec3(x, y, z);
        if (this.self().getCategory() != InstalledObjectCategory.LIGHT) {
            return vec;
        }
        int side = this.self().getMountFace();
        if (side <= 1) {
            return vec.rotateAroundX(side == 1 ? -pitch : pitch).rotateAroundY(yaw);
        }
        vec = vec.rotateAroundX(90.0F - pitch).rotateAroundY(yaw);
        return switch (side) {
            case 2 -> vec.rotateAroundX(90.0F);
            case 3 -> vec.rotateAroundX(-90.0F);
            case 4 -> vec.rotateAroundZ(-90.0F);
            default -> vec.rotateAroundZ(90.0F);
        };
    }

    // ---- 描画の範囲

    /** 光るか透けるモデルは 2 回目も描く */
    @Override
    default boolean shouldRenderInPass(int pass) {
        InstalledObjectBlockEntity tile = this.self();
        if (pass <= 0) {
            return pass == 0;
        }
        if (glows(tile.getModelSet())) {
            return true;
        }
        for (Connection connection : tile.getConnectionList()) {
            if (glows(connection.getModelSet())) {
                return true;
            }
        }
        return false;
    }

    private static boolean glows(ModelSetBase<?> set) {
        var model = set == null ? null : set.getModelObject();
        return model != null && (model.light || model.alphaBlend);
    }

    @Override
    default AABB getRenderBoundingBox() {
        InstalledObjectBlockEntity tile = this.self();
        AABB box = switch (tile.getCategory()) {
            case FLAG -> INFINITE;
            case POINT -> new AABB(-1.0D, 0.0D, -1.0D, 2.0D, 1.0D, 2.0D);
            case PIPE, FLUORESCENT -> new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            case SCAFFOLD, STAIR, RAILROAD_SIGN, SIGNAL -> new AABB(0.0D, 0.0D, 0.0D, 1.0D, 2.0D, 1.0D);
            case SIGNBOARD -> signboardBox(tile.getDefinition());
            case INSULATOR, CONNECTOR_INPUT, CONNECTOR_OUTPUT, WIRE -> null;
            default -> modelBox(tile);
        };
        if (box == null) {
            return tile.getRenderBox();
        }
        return box == INFINITE ? box : box.move(tile.getBlockPos())
            .move(tile.getOffsetX(), tile.getOffsetY(), tile.getOffsetZ());
    }

    private static AABB signboardBox(InstalledObjectDefinition definition) {
        double width = definition == null ? 0.5D : Math.max(definition.getWidth(), definition.getDepth()) / 2.0D;
        double height = definition == null ? 0.5D : definition.getHeight() / 2.0D;
        return new AABB(-width, -height, -width, width + 1.0D, height + 1.0D, width + 1.0D);
    }

    /** 設定の renderAABB を置いた向きに回す */
    private static AABB modelBox(InstalledObjectBlockEntity tile) {
        ModelConfig config = config(tile);
        float[] box = config == null || config.renderAABB == null || config.renderAABB.length != 6
            ? new float[]{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F} : config.renderAABB;
        double minX = Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            Vec3 vec = new Vec3(box[i / 2 * 3] - 0.5D, 0.0D, box[i % 2 * 3 + 2] - 0.5D)
                .rotateAroundX(tile.getRotationPitch()).rotateAroundY(tile.getRotationYaw()).rotateAroundZ(tile.getRotationRoll());
            minX = Math.min(minX, vec.getX() + 0.5D);
            maxX = Math.max(maxX, vec.getX() + 0.5D);
            minZ = Math.min(minZ, vec.getZ() + 0.5D);
            maxZ = Math.max(maxZ, vec.getZ() + 0.5D);
        }
        return new AABB(minX, box[1], minZ, maxX, box[4], maxZ);
    }

    // ---- 飾り

    /** 付いた面を覚えるのはパイプだけ */
    default void setAttachedSide(byte side) {
        if (this.self().getCategory() == InstalledObjectCategory.PIPE) {
            this.self().setMountFace(side);
        }
    }

    /** 送らずにモデルだけ変える */
    default void setModelNameNoSync(String name) {
        InstalledObjectBlockEntity tile = this.self();
        InstalledObjectDefinition definition = InstalledObjectRegistry.getById(name);
        if (definition == null) {
            definition = InstalledObjectRegistry.getByBareName(name, tile.getCategory());
        }
        if (definition != null) {
            tile.setDefinition(definition.getId(), definition.getCategory(), tile.getYaw());
        }
    }

    /** 歩く歩道の流れ */
    default Vec3 getMotionVec() {
        InstalledObjectDefinition definition = this.self().getDefinition();
        float speed = definition == null ? 0.0F : definition.getConveyorSpeed();
        return speed == 0.0F ? Vec3.ZERO : new Vec3(0.0D, 0.0D, speed).rotateAroundY(180.0F - this.self().getDir() * 90.0F);
    }

    /** パイプの 6 面。0 なし、1 ブロック、2 パイプ、3 スロット */
    default byte[] getConnection() {
        byte[] connection = new byte[6];
        for (int side = 0; side < 6; side++) {
            connection[side] = pipeConnection(this.self(), side);
        }
        return connection;
    }

    static byte pipeConnection(InstalledObjectBlockEntity tile, int side) {
        if (tile.getLevel() == null || tile.getCategory() != InstalledObjectCategory.PIPE) {
            return 0;
        }
        BlockPos pos = tile.getBlockPos().relative(Direction.from3DDataValue(side));
        var state = tile.getLevel().getBlockState(pos);
        return (byte) (state.getBlock() instanceof jp.ngt.rtm.block.BlockSlot ? 3
            : tile.getLevel().getBlockEntity(pos) instanceof InstalledObjectBlockEntity other && other.getCategory() == InstalledObjectCategory.PIPE ? 2
            : state.canOcclude() ? 1 : 0);
    }

    /** 繋がりは見るたびに調べるので、送り直すだけ */
    default void searchConnection() {
        this.self().setChanged();
        this.sendPacket();
    }

    default void refresh() {
        this.searchConnection();
    }

    /** 旗の揺れ */
    default float getWave() {
        InstalledObjectBlockEntity tile = this.self();
        long time = tile.getLevel() == null ? 0L : tile.getLevel().getGameTime();
        return (time * 10L + (tile.getBlockPos().hashCode() & 0xFFFF) % 360) % 360L;
    }

    // ---- 配線

    default void onBlockBreaked() {
        InstalledObjectBlockEntity tile = this.self();
        if (tile.getLevel() != null && !tile.getLevel().isClientSide()) {
            ElectricalWiringManager.get(tile.getLevel()).propagateSignal(tile, 0);
        }
    }

    default boolean isBlockTile() {
        return true;
    }

    /** 1.12.2: 届いた信号を先へ流す */
    default void onGetElectricity(int x, int y, int z, int level, int counter) {
        InstalledObjectBlockEntity tile = this.self();
        if (tile.getLevel() != null && !tile.getLevel().isClientSide() && level >= 0
                && tile.getCategory() != InstalledObjectCategory.CONNECTOR_OUTPUT) {
            ElectricalWiringManager.get(tile.getLevel()).propagateSignal(tile, level);
        }
    }

    default void sendPacket() {
        BlockEntity tile = this.self();
        if (tile.getLevel() != null && !tile.getLevel().isClientSide()) {
            tile.getLevel().sendBlockUpdated(tile.getBlockPos(), tile.getBlockState(), tile.getBlockState(), 3);
        }
    }

    // ---- 信号機・スピーカー

    default void setElectricity(int x, int y, int z, int level) {
        InstalledObjectBlockEntity tile = this.self();
        if (tile.getLevel() == null || !tile.getLevel().isClientSide()) {
            tile.setElectricity(level);
        }
    }

    /** 信号機を付けた元のブロック。分からなければ架線柱 */
    default Block getRenderBlock() {
        var state = this.self().getSignalOrigBlock();
        return state == null ? com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks.LINE_POLE.get()
            : this.getOrigTileEntity() instanceof InstalledObjectBlockEntity base ? jp.ngt.rtm.block.BlockInstalled.view(base).getBlock()
            : Blocks.canonical(state.getBlock());
    }

    /** 無ければ null */
    BlockEntity getOrigTileEntity();

    /** 元のブロックへ戻す */
    default void setOrigBlock() {
        InstalledObjectBlockEntity tile = this.self();
        if (tile.getLevel() != null) {
            com.portofino.realtrainmodunofficial.block.InstalledObjectBlock.restoreSignalBase(tile.getLevel(), tile.getBlockPos(), tile);
        }
    }

    /** side: 付けた面の向き (0～3) */
    default void setSignalProperty(String name, Block block, int side, Object player, Object original) {
        InstalledObjectBlockEntity tile = this.self();
        InstalledObjectDefinition definition = InstalledObjectRegistry.getByBareName(name, InstalledObjectCategory.SIGNAL);
        tile.setDefinition(definition == null ? "" : definition.getId(), InstalledObjectCategory.SIGNAL, side * 90.0F);
        BlockEntity base = original instanceof BlockEntity entity ? entity : null;
        tile.setSignalOrigBlock(base != null ? base.getBlockState() : Blocks.stateFor(block, 0));
        tile.setSignalOrigTileNbt(base == null ? null : base.saveWithFullMetadata(jp.ngt.mccompat.tileentity.TileEntityCompat.registries(base)));
        tile.setRotation(player, PlayerCompat.unwrap(player).isShiftKeyDown() ? 1.0F : 15.0F, false);
        this.sendPacket();
    }
}
