package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.client.renderer.InstalledObjectBlockEntityRenderer;
import jp.ngt.mccompat.client.TileRendererCompat;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.rtm.modelpack.modelset.ModelSetWire;
import jp.ngt.rtm.render.WirePartsRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 碍子と架線の描画 */
public final class RenderElectricalWiring extends TileRendererCompat {
    public static final RenderElectricalWiring INSTANCE = new RenderElectricalWiring();

    private RenderElectricalWiring() {
    }

    /** 架線の端から先まで。相手が無ければ 0 */
    public Vec3 getConnectedTarget(Object tile, Connection connection, float partialTick) {
        BlockEntity owner = (BlockEntity) tile;
        net.minecraft.world.phys.Vec3 from = InstalledObjectBlockEntityRenderer.resolveWireAttachPoint(owner.getLevel(), owner.getBlockPos());
        net.minecraft.world.phys.Vec3 to = null;
        if (connection.type == Connection.ConnectionType.TO_PLAYER) {
            Player holder = connection.getPlayer(owner.getLevel());
            if (holder != null) {
                to = InstalledObjectBlockEntityRenderer.playerHandPos(holder, partialTick);
            }
        } else {
            to = InstalledObjectBlockEntityRenderer.resolveWireAttachPoint(owner.getLevel(), new BlockPos(connection.x, connection.y, connection.z));
        }
        return from == null || to == null ? new Vec3(0.0D, 0.0D, 0.0D) : new Vec3(to.x - from.x, to.y - from.y, to.z - from.z);
    }

    /** 碍子は描かず、架線だけ */
    public void renderAllWire(Object tile, double x, double y, double z, float partialTick, int pass) {
        InstalledObjectBlockEntity node = (InstalledObjectBlockEntity) tile;
        Vec3 at = node.getWirePos();
        if (at == null) {
            return;
        }
        GL11Facade.glPushMatrix();
        GL11Facade.glTranslatef(x + 0.5D + at.getX(), y + 0.5D + at.getY(), z + 0.5D + at.getZ());
        for (Connection connection : node.getConnectionList()) {
            ModelSetWire set = connection.isRoot && connection.type.isVisible ? connection.getModelSet() : null;
            if (set != null && set.getModelObj() != null && set.getModelObj().renderer instanceof WirePartsRenderer renderer) {
                renderer.renderWire(tile, connection, this.getConnectedTarget(tile, connection, partialTick), partialTick, pass);
            }
        }
        GL11Facade.glPopMatrix();
    }
}
