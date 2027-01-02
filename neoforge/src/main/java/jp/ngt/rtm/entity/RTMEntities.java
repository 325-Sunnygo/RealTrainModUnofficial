package jp.ngt.rtm.entity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrain;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** エンティティの登録 */
public final class RTMEntities {
    /** 列車・台車・座席・運転士・NPC を画面側へ送る距離 [チャンク]。本家は 1024 ブロック。描画距離より先は送られない */
    private static final int FAR = 64;

    public static final DeferredRegister<EntityType<?>> REGISTER =
            DeferredRegister.create(Registries.ENTITY_TYPE, RealTrainModUnofficial.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityTrain>> TRAIN =
            REGISTER.register("rtm_train", () -> EntityType.Builder.<EntityTrain>of(EntityTrain::new, MobCategory.MISC)
                    .sized(EntityTrainBase.TRAIN_WIDTH, EntityTrainBase.TRAIN_HEIGHT)
                    .clientTrackingRange(FAR)
                    // 姿勢は TrainMotionPayload で送る
                    .updateInterval(20)
                    .setShouldReceiveVelocityUpdates(false)
                    .build("rtm_train"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBogie>> BOGIE =
            REGISTER.register("rtm_bogie", () -> EntityType.Builder.<EntityBogie>of(EntityBogie::new, MobCategory.MISC)
                    .sized(EntityTrainBase.TRAIN_WIDTH, EntityTrainBase.TRAIN_HEIGHT)
                    .clientTrackingRange(FAR)
                    // 姿勢は TrainMotionPayload で送る
                    .updateInterval(20)
                    .setShouldReceiveVelocityUpdates(false)
                    .build("rtm_bogie"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.train.parts.EntityFloor>> FLOOR =
            REGISTER.register("rtm_floor", () -> EntityType.Builder.<jp.ngt.rtm.entity.train.parts.EntityFloor>of(
                            jp.ngt.rtm.entity.train.parts.EntityFloor::new, MobCategory.MISC)
                    .sized(1.25F, 0.35F)
                    .clientTrackingRange(FAR)
                    .updateInterval(1)
                    .build("rtm_floor"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.npc.EntityMotorman>> MOTORMAN =
            REGISTER.register("rtm_motorman", () -> EntityType.Builder.<jp.ngt.rtm.entity.npc.EntityMotorman>of(jp.ngt.rtm.entity.npc.EntityMotorman::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(FAR)
                    .build("rtm_motorman"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBullet>> BULLET =
            REGISTER.register("rtm_bullet", () -> EntityType.Builder.<EntityBullet>of(
                            EntityBullet::new, MobCategory.MISC)
                    .sized(0.05F, 0.05F)
                    .clientTrackingRange(16)
                    .updateInterval(3)
                    .build("rtm_bullet"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.fluid.EntityFluid>> FLUID =
            REGISTER.register("rtm_fluid", () -> EntityType.Builder.<jp.ngt.rtm.entity.fluid.EntityFluid>of(
                            jp.ngt.rtm.entity.fluid.EntityFluid::new, MobCategory.MISC)
                    .sized(jp.ngt.rtm.entity.fluid.EntityFluid.SIZE, jp.ngt.rtm.entity.fluid.EntityFluid.SIZE)
                    .clientTrackingRange(4)
                    .updateInterval(1)
                    .build("rtm_fluid"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.train.parts.EntityContainer>> CONTAINER =
            REGISTER.register("rtm_container", () -> EntityType.Builder.<jp.ngt.rtm.entity.train.parts.EntityContainer>of(
                            jp.ngt.rtm.entity.train.parts.EntityContainer::new, MobCategory.MISC)
                    .sized(3.0F, 2.5F).clientTrackingRange(10).updateInterval(1)
                    .build("rtm_container"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.train.parts.EntityArtillery>> ARTILLERY =
            REGISTER.register("rtm_artillery", () -> EntityType.Builder.<jp.ngt.rtm.entity.train.parts.EntityArtillery>of(
                            jp.ngt.rtm.entity.train.parts.EntityArtillery::new, MobCategory.MISC)
                    .sized(3.0F, 2.5F).clientTrackingRange(10).updateInterval(1)
                    .build("rtm_artillery"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.train.parts.EntityTie>> TIE =
            REGISTER.register("rtm_tie", () -> EntityType.Builder.<jp.ngt.rtm.entity.train.parts.EntityTie>of(
                            jp.ngt.rtm.entity.train.parts.EntityTie::new, MobCategory.MISC)
                    .sized(3.0F, 0.125F).clientTrackingRange(10).updateInterval(1)
                    .build("rtm_tie"));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMMBoundingBox>> MM_BOUNDING_BOX =
            REGISTER.register("rtm_mm_bounding_box", () -> EntityType.Builder.<EntityMMBoundingBox>of(
                            EntityMMBoundingBox::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F).clientTrackingRange(8).updateInterval(1)
                    .build("rtm_mm_bounding_box"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.npc.EntityNPC>> NPC =
            REGISTER.register("rtm_npc", () -> EntityType.Builder.<jp.ngt.rtm.entity.npc.EntityNPC>of(
                            jp.ngt.rtm.entity.npc.EntityNPC::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F).clientTrackingRange(FAR).updateInterval(3)
                    .build("rtm_npc"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.vehicle.EntityCar>> NGTO_CAR =
            REGISTER.register("rtm_ngto_car", () -> EntityType.Builder.<jp.ngt.rtm.entity.vehicle.EntityCar>of(
                            jp.ngt.rtm.entity.vehicle.EntityCar::new, MobCategory.MISC)
                    .sized(1.5F, 1.5F).clientTrackingRange(10).updateInterval(3)
                    .build("rtm_ngto_car"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.vehicle.EntityShip>> NGTO_SHIP =
            REGISTER.register("rtm_ngto_ship", () -> EntityType.Builder.<jp.ngt.rtm.entity.vehicle.EntityShip>of(
                            jp.ngt.rtm.entity.vehicle.EntityShip::new, MobCategory.MISC)
                    .sized(1.5F, 1.5F).clientTrackingRange(10).updateInterval(3)
                    .build("rtm_ngto_ship"));

    public static final DeferredHolder<EntityType<?>, EntityType<jp.ngt.rtm.entity.vehicle.EntityPlane>> NGTO_PLANE =
            REGISTER.register("rtm_ngto_plane", () -> EntityType.Builder.<jp.ngt.rtm.entity.vehicle.EntityPlane>of(
                            jp.ngt.rtm.entity.vehicle.EntityPlane::new, MobCategory.MISC)
                    .sized(1.5F, 1.5F).clientTrackingRange(10).updateInterval(3)
                    .build("rtm_ngto_plane"));

    private RTMEntities() {
    }
}
