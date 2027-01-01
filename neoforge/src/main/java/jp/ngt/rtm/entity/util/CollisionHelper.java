package jp.ngt.rtm.entity.util;

import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.rtm.modelpack.IModelSelector;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.state.ResourceState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** 人とモデルの面の当たり判定 (1.12.2) */
public final class CollisionHelper {
    public static final CollisionHelper INSTANCE = new CollisionHelper();
    /** 人からモデルの中心までの遠さ */
    private static final double RANGE = 10.5D;
    /** collisionParts のあるモデルが読まれたか */
    private static volatile boolean used;

    private CollisionHelper() {
    }

    /** 判定の無いモデルなら null */
    public static CollisionObj load(ModelConfig config) {
        if (config.collisionParts == null || config.collisionParts.length == 0 || config.getModel() == null) {
            return null;
        }
        PolygonModel model = ModelLoader.shared("models/" + config.getModel().modelFile, null, com.portofino.realtrainmodunofficial.modelpack.ModelSpec.accuracy(config), 4);
        CollisionObj collision = model == null ? null : new CollisionObj(model, config);
        if (collision == null || collision.isEmpty()) {
            return null;
        }
        used = true;
        return collision;
    }

    /** 人が動く時に足す形 */
    public List<VoxelShape> shapes(Entity entity, AABB area, List<VoxelShape> others) {
        if (!(entity instanceof Player) || entity.isPassenger() || entity.noPhysics) {
            return others;
        }
        List<VoxelShape> result = null;
        for (Entity target : entity.level().getEntities(entity, area.inflate(RANGE), target -> target instanceof IModelSelector && target.isAlive())) {
            if (((IModelSelector) target).getResourceState() instanceof ResourceState state
                    && state.getResourceSet() instanceof ModelSetBase<?> set && set.getCollisionObj() != null) {
                for (AABB box : set.getCollisionObj().collect(entity, target, area, List.copyOf(state.exclusionParts))) {
                    if (result == null) {
                        result = new ArrayList<>(others);
                    }
                    result.add(Shapes.create(box));
                }
            }
        }
        return result == null ? others : result;
    }

    /** 使うモデルが無ければ何もしない */
    public static boolean isUsed() {
        return used;
    }

    /** モデルの上に立っているか */
    public boolean supports(Entity entity) {
        return used && !this.shapes(entity, entity.getBoundingBox().expandTowards(0.0D, -0.55D, 0.0D), List.of()).isEmpty();
    }
}
