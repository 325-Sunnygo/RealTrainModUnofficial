package jp.ngt.mccompat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import jp.ngt.ngtlib.renderer.GL11Facade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.dragon.DragonHeadModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.state.properties.WoodType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 旧い名前の生き物などのモデル。箱と動きは今の物を写す */
@SuppressWarnings("unused")
public final class MobModels {
    private static final Map<String, Class<?>> TYPES = Arrays.stream(MobModels.class.getClasses()).collect(Collectors.toMap(Class::getSimpleName, type -> type));

    private MobModels() {
    }

    /** ModelXxx。無ければ null */
    public static Class<?> find(String name) { return TYPES.get(name); }

    /** 今のモデル 1 つ分の箱 */
    private static final class Copy {
        private final ModelBaseCompat owner;
        private final ModelPart root;
        private final Model model;
        private final float inflate;
        private final Map<ModelPart, ModelRendererCompat> parts = new LinkedHashMap<>();
        private final List<ModelRendererCompat> tops = new ArrayList<>();

        Copy(ModelBaseCompat owner, ModelLayerLocation layer, Function<ModelPart, ? extends Model> make, float inflate) {
            this.owner = owner;
            this.inflate = inflate;
            this.root = Minecraft.getInstance().getEntityModels().bakeLayer(layer);
            this.model = make == null ? null : make.apply(this.root);
            for (String name : this.children(this.root)) {
                this.tops.add(this.copy(this.root.getChild(name)));
            }
        }

        private Set<String> children(ModelPart part) {
            Set<String> names = new LinkedHashSet<>();
            part.visit(new PoseStack(), (pose, path, index, cube) -> {
                if (!path.isEmpty()) names.add(path.substring(1).split("/")[0]);
            });
            return names;
        }

        private ModelRendererCompat copy(ModelPart part) {
            ModelRendererCompat box = new ModelRendererCompat(this.owner);
            part.visit(new PoseStack(), (pose, path, index, cube) -> {
                if (path.isEmpty()) box.field_78804_l.add(new ModelBoxCompat(cube, this.inflate));
            });
            this.parts.put(part, box);
            this.children(part).forEach(name -> box.func_78792_a(this.copy(part.getChild(name))));
            place(part, box);
            return box;
        }

        private static void place(ModelPart part, ModelRendererCompat box) {
            box.func_78793_a(part.x, part.y, part.z);
            box.field_78795_f = part.xRot;
            box.field_78796_g = part.yRot;
            box.field_78808_h = part.zRot;
        }

        /** a/b で子 */
        ModelRendererCompat part(String path) {
            ModelPart part = this.root;
            for (String name : path.split("/")) {
                part = part.getChild(name);
            }
            return this.parts.get(part);
        }

        /** 今のモデルを動かして写す。合わない Entity なら動かせた所まで */
        @SuppressWarnings("unchecked")
        void pose(Object target, float swing, float amount, float age, float yaw, float pitch) {
            if (!(this.model instanceof EntityModel<?> any)) {
                return;
            }
            EntityModel<Entity> model = (EntityModel<Entity>) any;
            model.attackTime = this.owner.field_78095_p;
            model.riding = this.owner.field_78093_q;
            model.young = this.owner.field_78091_s;
            try {
                model.setupAnim(target instanceof Entity entity ? entity : null, swing, amount, age, yaw, pitch);
            } catch (ClassCastException | NullPointerException ignored) {
            }
            this.sync();
        }

        void sync() { this.parts.forEach(Copy::place); }

        void draw(float scale) { this.tops.forEach(box -> box.func_78785_a(scale)); }
    }

    /** 今のモデルを写しただけの物 */
    public abstract static class Mob extends ModelBaseCompat {
        final Copy copy;

        Mob(ModelLayerLocation layer, Function<ModelPart, ? extends Model> make) {
            this(layer, make, 0.0F);
        }

        Mob(ModelLayerLocation layer, Function<ModelPart, ? extends Model> make, float inflate) {
            this.field_78091_s = false;
            this.copy = new Copy(this, layer, make, inflate);
        }

        final ModelRendererCompat part(String path) { return this.copy.part(path); }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) { this.copy.pose(entity, swing, amount, age, yaw, pitch); }

        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            this.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
            this.copy.draw(scale);
        }
    }

    /** 人の形の物 */
    public abstract static class Human extends VanillaModels.Biped {
        final Copy copy;

        Human(ModelLayerLocation layer, Function<ModelPart, ? extends Model> make, float inflate) {
            super(inflate);
            this.field_78092_r.clear();
            this.copy = new Copy(this, layer, make, inflate);
            this.field_78116_c = this.copy.part("head");
            this.field_178720_f = this.copy.part("hat");
            this.field_78115_e = this.copy.part("body");
            this.field_178723_h = this.copy.part("right_arm");
            this.field_178724_i = this.copy.part("left_arm");
            this.field_178721_j = this.copy.part("right_leg");
            this.field_178722_k = this.copy.part("left_leg");
        }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) {
            if (this.copy.model instanceof HumanoidModel<?> model) {
                model.crouching = this.field_78117_n;
                model.leftArmPose = now(this.field_187075_l);
                model.rightArmPose = now(this.field_187076_m);
            }
            this.copy.pose(entity, swing, amount, age, yaw, pitch);
        }

        private static HumanoidModel.ArmPose now(VanillaModels.ArmPose pose) { return HumanoidModel.ArmPose.valueOf(pose.name()); }

        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            this.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
            GL11Facade.glPushMatrix();
            if (this.field_78117_n) {
                GL11Facade.glTranslatef(0.0F, 0.2F, 0.0F);
            }
            this.copy.draw(scale);
            GL11Facade.glPopMatrix();
        }
    }

    /** 4 本足 */
    public static class ModelQuadruped extends ModelBaseCompat {
        /** head, body, leg1-4 */
        public ModelRendererCompat field_78150_a, field_78148_b, field_78149_c, field_78146_d, field_78147_e, field_78144_f;
        /** childYOffset, childZOffset */
        protected float field_78145_g = 8.0F, field_78151_h = 4.0F;
        private final Copy copy;

        public ModelQuadruped(int height, float inflate) {
            this.copy = null;
            this.field_78091_s = false;
            this.field_78150_a = this.part(0, 0, -4, -4, -8, 8, 8, 8, inflate, 0, 18 - height, -6);
            this.field_78148_b = this.part(28, 8, -5, -10, -7, 10, 16, 8, inflate, 0, 17 - height, 2);
            this.field_78149_c = this.part(0, 16, -2, 0, -2, 4, height, 4, inflate, -3, 24 - height, 7);
            this.field_78146_d = this.part(0, 16, -2, 0, -2, 4, height, 4, inflate, 3, 24 - height, 7);
            this.field_78147_e = this.part(0, 16, -2, 0, -2, 4, height, 4, inflate, -3, 24 - height, -5);
            this.field_78144_f = this.part(0, 16, -2, 0, -2, 4, height, 4, inflate, 3, 24 - height, -5);
        }

        ModelQuadruped(ModelLayerLocation layer, Function<ModelPart, ? extends Model> make, float inflate, float childY, float childZ) {
            this.copy = new Copy(this, layer, make, inflate);
            this.field_78091_s = false;
            this.field_78150_a = this.copy.part("head");
            this.field_78148_b = this.copy.part("body");
            this.field_78149_c = this.copy.part("right_hind_leg");
            this.field_78146_d = this.copy.part("left_hind_leg");
            this.field_78147_e = this.copy.part("right_front_leg");
            this.field_78144_f = this.copy.part("left_front_leg");
            this.field_78145_g = childY;
            this.field_78151_h = childZ;
        }

        private ModelRendererCompat part(int u, int v, float x, float y, float z, int width, int height, int depth, float inflate, float px, float py, float pz) {
            ModelRendererCompat box = new ModelRendererCompat(this, u, v);
            box.func_78790_a(x, y, z, width, height, depth, inflate);
            box.func_78793_a(px, py, pz);
            return box;
        }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) {
            if (this.copy != null) {
                this.copy.pose(entity, swing, amount, age, yaw, pitch);
                return;
            }
            this.field_78150_a.field_78795_f = (float) Math.toRadians(pitch);
            this.field_78150_a.field_78796_g = (float) Math.toRadians(yaw);
            this.field_78148_b.field_78795_f = Mth.HALF_PI;
            this.field_78149_c.field_78795_f = this.field_78144_f.field_78795_f = Mth.cos(swing * 0.6662F) * 1.4F * amount;
            this.field_78146_d.field_78795_f = this.field_78147_e.field_78795_f = Mth.cos(swing * 0.6662F + Mth.PI) * 1.4F * amount;
        }

        /** 子供は体だけ半分 */
        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            this.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
            if (!this.field_78091_s) {
                for (ModelRendererCompat box : new ModelRendererCompat[]{this.field_78150_a, this.field_78148_b, this.field_78149_c, this.field_78146_d, this.field_78147_e, this.field_78144_f}) {
                    box.func_78785_a(scale);
                }
                return;
            }
            GL11Facade.glPushMatrix();
            GL11Facade.glTranslatef(0.0F, this.field_78145_g * scale, this.field_78151_h * scale);
            this.field_78150_a.func_78785_a(scale);
            GL11Facade.glPopMatrix();
            GL11Facade.glPushMatrix();
            GL11Facade.glScalef(0.5F, 0.5F, 0.5F);
            GL11Facade.glTranslatef(0.0F, 24.0F * scale, 0.0F);
            for (ModelRendererCompat box : new ModelRendererCompat[]{this.field_78148_b, this.field_78149_c, this.field_78146_d, this.field_78147_e, this.field_78144_f}) {
                box.func_78785_a(scale);
            }
            GL11Facade.glPopMatrix();
        }
    }

    public static class ModelPig extends ModelQuadruped {
        public ModelPig() { this(0.0F); }

        public ModelPig(float inflate) {
            super(6, inflate);
            this.field_78150_a.func_78784_a(16, 16).func_78790_a(-2.0F, 0.0F, -9.0F, 4, 3, 1, inflate);
            this.field_78145_g = 4.0F;
        }
    }

    public static class ModelCow extends ModelQuadruped {
        public ModelCow() { super(ModelLayers.COW, CowModel::new, 0.0F, 8.0F, 6.0F); }
    }

    /** 毛 */
    public static class ModelSheep1 extends ModelQuadruped {
        public ModelSheep1() { super(ModelLayers.SHEEP_FUR, SheepFurModel::new, 0.0F, 8.0F, 4.0F); }
    }

    /** 体 */
    public static class ModelSheep2 extends ModelQuadruped {
        public ModelSheep2() { super(ModelLayers.SHEEP, SheepModel::new, 0.0F, 8.0F, 4.0F); }
    }

    public static class ModelPolarBear extends ModelQuadruped {
        public ModelPolarBear() { super(ModelLayers.POLAR_BEAR, PolarBearModel::new, 0.0F, 16.0F, 4.0F); }
    }

    public static class ModelBat extends Mob {
        public ModelBat() { super(ModelLayers.BAT, BatModel::new); }

        /** getBatSize */
        public int func_82889_a() { return 36; }
    }

    public static class ModelBlaze extends Mob {
        public ModelBlaze() { super(ModelLayers.BLAZE, BlazeModel::new); }

        /** 版 */
        public int func_78104_a() { return 8; }
    }

    public static class ModelBoat extends Mob implements LegacyCallbacks.Multipass {
        /** boatSides, paddles, noWater */
        public ModelRendererCompat[] field_78103_a = {this.part("bottom"), this.part("back"), this.part("front"), this.part("right"), this.part("left")};
        public ModelRendererCompat[] field_187057_b = {this.part("left_paddle"), this.part("right_paddle")};
        public ModelRendererCompat field_187058_c = this.part("water_patch");

        public ModelBoat() {
            super(ModelLayers.createBoatModelName(Boat.Type.OAK), BoatModel::new);
            this.field_187058_c.field_78806_j = false;
        }

        /** renderMultipass: 中に水を描かない */
        @Override
        public void func_187054_b(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            GL11Facade.glColorMask(false, false, false, false);
            this.field_187058_c.field_78806_j = true;
            this.field_187058_c.func_78785_a(scale);
            this.field_187058_c.field_78806_j = false;
            GL11Facade.glColorMask(true, true, true, true);
        }
    }

    public static class ModelBook extends Mob {
        /** coverRight, coverLeft, pagesRight, pagesLeft, flippingPageRight, flippingPageLeft, bookSpine */
        public ModelRendererCompat field_78102_a = this.part("left_lid"), field_78100_b = this.part("right_lid"), field_78101_c = this.part("left_pages"),
            field_78098_d = this.part("right_pages"), field_78099_e = this.part("flip_page1"), field_78096_f = this.part("flip_page2"), field_78097_g = this.part("seam");

        public ModelBook() { super(ModelLayers.BOOK, BookModel::new); }

        /** 時間, 右のめくり, 左のめくり, 開き具合 */
        @Override
        public void func_78087_a(float time, float right, float left, float open, float pitch, float scale, Object entity) {
            ((BookModel) this.copy.model).setupAnim(time, right, left, open);
            this.copy.sync();
        }
    }

    public static class ModelChicken extends Mob {
        /** head, body, rightLeg, leftLeg, rightWing, leftWing, bill, chin */
        public ModelRendererCompat field_78142_a = this.part("head"), field_78140_b = this.part("body"), field_78141_c = this.part("right_leg"), field_78138_d = this.part("left_leg"),
            field_78139_e = this.part("right_wing"), field_78136_f = this.part("left_wing"), field_78137_g = this.part("beak"), field_78143_h = this.part("red_thing");

        public ModelChicken() { super(ModelLayers.CHICKEN, ChickenModel::new); }
    }

    public static class ModelCreeper extends Mob {
        /** head, creeperArmor, body, leg1-4 */
        public ModelRendererCompat field_78135_a = this.part("head"), field_78133_b = new ModelRendererCompat(this, 32, 0), field_78134_c = this.part("body"),
            field_78131_d = this.part("right_hind_leg"), field_78132_e = this.part("left_hind_leg"), field_78129_f = this.part("right_front_leg"), field_78130_g = this.part("left_front_leg");

        public ModelCreeper() { this(0.0F); }

        public ModelCreeper(float inflate) {
            super(ModelLayers.CREEPER, CreeperModel::new, inflate);
            this.field_78133_b.func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, inflate + 0.5F);
            this.field_78133_b.func_78793_a(0.0F, 6.0F, 0.0F);
        }
    }

    public static class ModelDragon extends Mob {
        public ModelDragon() { this(0.0F); }

        public ModelDragon(float inflate) { super(ModelLayers.ENDER_DRAGON, EnderDragonRenderer.DragonModel::new, inflate); }
    }

    public static class ModelDragonHead extends Mob {
        public ModelDragonHead(float inflate) { super(ModelLayers.DRAGON_SKULL, DragonHeadModel::new, inflate); }

        /** 口の動き, 向き */
        @Override
        public void func_78087_a(float mouth, float amount, float age, float yaw, float pitch, float scale, Object entity) {
            ((DragonHeadModel) this.copy.model).setupAnim(mouth, yaw, pitch);
            this.copy.sync();
        }
    }

    public static class ModelElytra extends Mob {
        public ModelElytra() { super(ModelLayers.ELYTRA, ElytraModel::new); }
    }

    public static class ModelEnderCrystal extends Mob {
        private final ModelRendererCompat base = this.part("base"), glass = this.part("glass"), cube = this.part("cube");
        private final boolean bottom;

        public ModelEnderCrystal(float inflate, boolean bottom) {
            super(ModelLayers.END_CRYSTAL, null, inflate);
            this.bottom = bottom;
        }

        @Override
        public void func_78088_a(Object entity, float swing, float turn, float height, float yaw, float pitch, float scale) {
            GL11Facade.glPushMatrix();
            GL11Facade.glScalef(2.0F, 2.0F, 2.0F);
            GL11Facade.glTranslatef(0.0F, -0.5F, 0.0F);
            if (this.bottom) {
                this.base.func_78785_a(scale);
            }
            GL11Facade.glRotatef(turn, 0.0F, 1.0F, 0.0F);
            GL11Facade.glTranslatef(0.0F, 0.8F + height, 0.0F);
            GL11Facade.glRotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
            this.glass.func_78785_a(scale);
            for (ModelRendererCompat box : new ModelRendererCompat[]{this.glass, this.cube}) {
                GL11Facade.glScalef(0.875F, 0.875F, 0.875F);
                GL11Facade.glRotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
                GL11Facade.glRotatef(turn, 0.0F, 1.0F, 0.0F);
                box.func_78785_a(scale);
            }
            GL11Facade.glPopMatrix();
        }
    }

    public static class ModelEnderMite extends Mob {
        public ModelEnderMite() { super(ModelLayers.ENDERMITE, EndermiteModel::new); }
    }

    public static class ModelEnderman extends Human {
        /** isCarrying, isAttacking */
        public boolean field_78126_a, field_78125_b;

        public ModelEnderman(float inflate) { super(ModelLayers.ENDERMAN, EndermanModel::new, inflate); }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) {
            ((EndermanModel<?>) this.copy.model).carrying = this.field_78126_a;
            ((EndermanModel<?>) this.copy.model).creepy = this.field_78125_b;
            super.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
        }
    }

    public static class ModelEvokerFangs extends Mob {
        public ModelEvokerFangs() { super(ModelLayers.EVOKER_FANGS, EvokerFangsModel::new); }
    }

    public static class ModelGhast extends Mob {
        public ModelGhast() { super(ModelLayers.GHAST, GhastModel::new); }
    }

    public static class ModelGuardian extends Mob {
        public ModelGuardian() { super(ModelLayers.GUARDIAN, GuardianModel::new); }
    }

    public static class ModelHorse extends Mob {
        public ModelHorse() { super(ModelLayers.HORSE, HorseModel::new); }
    }

    public static class ModelIllager extends Mob {
        /** head, hat, body, arms, leg0, leg1, nose, rightArm, leftArm */
        public ModelRendererCompat field_191217_a = this.part("head"), field_193775_b = this.part("head/hat"), field_191218_b = this.part("body"), field_191219_c = this.part("arms"),
            field_191220_d = this.part("right_leg"), field_191221_e = this.part("left_leg"), field_191222_f = this.part("head/nose"), field_191223_g = this.part("right_arm"), field_191224_h = this.part("left_arm");

        public ModelIllager(float inflate, float y, int width, int height) {
            super(ModelLayers.EVOKER, IllagerModel::new, inflate);
            this.field_193775_b.field_78806_j = false;
        }

        /** getArm */
        public ModelRendererCompat func_191216_a(HumanoidArm side) { return side == HumanoidArm.LEFT ? this.field_191224_h : this.field_191223_g; }
    }

    public static class ModelIronGolem extends Mob {
        /** 頭, 体, 右腕, 左腕, 左足, 右足 */
        public ModelRendererCompat field_78178_a = this.part("head"), field_78176_b = this.part("body"), field_78177_c = this.part("right_arm"), field_78174_d = this.part("left_arm"),
            field_78175_e = this.part("right_leg"), field_78173_f = this.part("left_leg");

        public ModelIronGolem() { this(0.0F); }

        public ModelIronGolem(float inflate) { super(ModelLayers.IRON_GOLEM, IronGolemModel::new, inflate); }

        public ModelIronGolem(float inflate, float y) { this(inflate); }
    }

    public static class ModelLeashKnot extends Mob {
        /** knotRenderer */
        public ModelRendererCompat field_110723_a = this.part("knot");

        public ModelLeashKnot() { super(ModelLayers.LEASH_KNOT, LeashKnotModel::new); }
    }

    public static class ModelLlama extends Mob {
        public ModelLlama(float inflate) { super(ModelLayers.LLAMA, LlamaModel::new, inflate); }
    }

    public static class ModelLlamaSpit extends Mob {
        public ModelLlamaSpit() { super(ModelLayers.LLAMA_SPIT, LlamaSpitModel::new); }

        public ModelLlamaSpit(float inflate) { super(ModelLayers.LLAMA_SPIT, LlamaSpitModel::new, inflate); }
    }

    public static class ModelMagmaCube extends Mob {
        public ModelMagmaCube() { super(ModelLayers.MAGMA_CUBE, LavaSlimeModel::new); }
    }

    public static class ModelOcelot extends Mob {
        public ModelOcelot() { super(ModelLayers.OCELOT, OcelotModel::new); }
    }

    public static class ModelParrot extends Mob {
        public ModelParrot() { super(ModelLayers.PARROT, ParrotModel::new); }
    }

    public static class ModelRabbit extends Mob {
        public ModelRabbit() { super(ModelLayers.RABBIT, RabbitModel::new); }
    }

    public static class ModelShulker extends Mob {
        /** base, lid, head */
        public final ModelRendererCompat field_187067_b = this.part("base"), field_187068_c = this.part("lid");
        public ModelRendererCompat field_187066_a = this.part("head");

        public ModelShulker() { super(ModelLayers.SHULKER, ShulkerModel::new); }
    }

    public static class ModelShulkerBullet extends Mob {
        /** renderer */
        public ModelRendererCompat field_187069_a = this.part("main");

        public ModelShulkerBullet() { super(ModelLayers.SHULKER_BULLET, ShulkerBulletModel::new); }
    }

    public static class ModelSilverfish extends Mob {
        public ModelSilverfish() { super(ModelLayers.SILVERFISH, SilverfishModel::new); }
    }

    /** size: 0 なら外側の膜、それ以外は中身 */
    public static class ModelSlime extends Mob {
        public ModelSlime(int size) { super(size > 0 ? ModelLayers.SLIME : ModelLayers.SLIME_OUTER, SlimeModel::new); }
    }

    public static class ModelSnowMan extends Mob {
        /** body, bottomBody, head, rightHand, leftHand */
        public ModelRendererCompat field_78196_a = this.part("upper_body"), field_78194_b = this.part("lower_body"), field_78195_c = this.part("head"),
            field_78192_d = this.part("left_arm"), field_78193_e = this.part("right_arm");

        public ModelSnowMan() { super(ModelLayers.SNOW_GOLEM, SnowGolemModel::new); }
    }

    public static class ModelSpider extends Mob {
        /** 頭, 首, 体, 足 1-8 */
        public ModelRendererCompat field_78209_a = this.part("head"), field_78207_b = this.part("body0"), field_78208_c = this.part("body1"),
            field_78205_d = this.part("right_hind_leg"), field_78206_e = this.part("left_hind_leg"), field_78203_f = this.part("right_middle_hind_leg"), field_78204_g = this.part("left_middle_hind_leg"),
            field_78212_h = this.part("right_middle_front_leg"), field_78213_i = this.part("left_middle_front_leg"), field_78210_j = this.part("right_front_leg"), field_78211_k = this.part("left_front_leg");

        public ModelSpider() { super(ModelLayers.SPIDER, SpiderModel::new); }
    }

    public static class ModelSquid extends Mob {
        public ModelSquid() { super(ModelLayers.SQUID, SquidModel::new); }
    }

    public static class ModelVex extends Human {
        public ModelVex() { this(0.0F); }

        public ModelVex(float inflate) { super(ModelLayers.ZOMBIE, ZombieModel::new, inflate); }

        /** getModelVersion */
        public int func_191228_a() { return 23; }
    }

    public static class ModelVillager extends Mob {
        /** 頭, 体, 腕, 右足, 左足, 鼻 */
        public ModelRendererCompat field_78191_a = this.part("head"), field_78189_b = this.part("body"), field_78190_c = this.part("arms"),
            field_78187_d = this.part("right_leg"), field_78188_e = this.part("left_leg"), field_82898_f = this.part("head/nose");

        public ModelVillager(float inflate) { this(ModelLayers.VILLAGER, VillagerModel::new, inflate); }

        public ModelVillager(float inflate, float y, int width, int height) { this(inflate); }

        ModelVillager(ModelLayerLocation layer, Function<ModelPart, ? extends Model> make, float inflate) { super(layer, make, inflate); }
    }

    public static class ModelWitch extends ModelVillager {
        /** holdingItem */
        public boolean field_82900_g;

        public ModelWitch(float inflate) { super(ModelLayers.WITCH, WitchModel::new, inflate); }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) {
            ((WitchModel<?>) this.copy.model).setHoldingItem(this.field_82900_g);
            super.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
        }
    }

    public static class ModelWither extends Mob {
        public ModelWither() { this(0.0F); }

        public ModelWither(float inflate) { super(ModelLayers.WITHER, WitherBossModel::new, inflate); }

        /** 版 */
        public int func_82903_a() { return 32; }
    }

    public static class ModelWolf extends Mob {
        /** 頭, 体, 足 1-4 */
        public ModelRendererCompat field_78185_a = this.part("head"), field_78183_b = this.part("body"), field_78184_c = this.part("right_hind_leg"), field_78181_d = this.part("left_hind_leg"),
            field_78182_e = this.part("right_front_leg"), field_78179_f = this.part("left_front_leg");

        public ModelWolf() { super(ModelLayers.WOLF, WolfModel::new); }
    }

    public static class ModelZombie extends Human {
        public ModelZombie() { this(0.0F, false); }

        public ModelZombie(float inflate, boolean small) { super(ModelLayers.ZOMBIE, ZombieModel::new, inflate); }
    }

    public static class ModelSkeleton extends Human {
        public ModelSkeleton() { this(0.0F, false); }

        public ModelSkeleton(float inflate, boolean wide) { super(wide ? ModelLayers.ZOMBIE : ModelLayers.SKELETON, SkeletonModel::new, inflate); }
    }

    public static class ModelZombieVillager extends Human {
        public ModelZombieVillager() { this(0.0F, 0.0F, false); }

        public ModelZombieVillager(float inflate, float y, boolean small) { super(ModelLayers.ZOMBIE_VILLAGER, ZombieVillagerModel::new, inflate); }

        /** 版 */
        public int func_82897_a() { return 10; }
    }

    public static class ModelArmorStandArmor extends Human {
        public ModelArmorStandArmor() { this(0.0F); }

        public ModelArmorStandArmor(float inflate) { super(ModelLayers.ARMOR_STAND_INNER_ARMOR, ArmorStandArmorModel::new, inflate); }
    }

    public static class ModelArmorStand extends Human {
        /** standRightSide, standLeftSide, standWaist, standBase */
        public ModelRendererCompat field_178740_a = this.copy.part("right_body_stick"), field_178738_b = this.copy.part("left_body_stick"),
            field_178739_c = this.copy.part("shoulder_stick"), field_178737_d = this.copy.part("base_plate");

        public ModelArmorStand() { this(0.0F); }

        public ModelArmorStand(float inflate) { super(ModelLayers.ARMOR_STAND, ArmorStandModel::new, inflate); }
    }

    public static class ModelPlayer extends Human {
        /** 左袖, 右袖, 左すそ, 右すそ, 上着 */
        public ModelRendererCompat field_178734_a = this.copy.part("left_sleeve"), field_178732_b = this.copy.part("right_sleeve"), field_178733_c = this.copy.part("left_pants"),
            field_178731_d = this.copy.part("right_pants"), field_178730_v = this.copy.part("jacket");

        public ModelPlayer(float inflate, boolean slim) {
            super(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER, part -> new PlayerModel<>(part, slim), inflate);
            this.field_78121_j = this.copy.part("ear");
            this.field_78122_k = this.copy.part("cloak");
            this.field_78121_j.field_78806_j = this.field_78122_k.field_78806_j = false;
        }

        /** renderDeadmau5Head, renderCape */
        public void func_178727_b(float scale) {
            func_178685_a(this.field_78116_c, this.field_78121_j);
            this.single(this.field_78121_j, scale);
        }

        public void func_178728_c(float scale) { this.single(this.field_78122_k, scale); }

        private void single(ModelRendererCompat box, float scale) {
            box.field_78806_j = true;
            box.func_78785_a(scale);
            box.field_78806_j = false;
        }
    }

    public static class ModelShield extends Mob {
        /** plate, handle */
        public ModelRendererCompat field_187063_a = this.part("plate"), field_187064_b = this.part("handle");

        public ModelShield() { super(ModelLayers.SHIELD, null); }

        /** render */
        public void func_187062_a() { this.copy.draw(0.0625F); }
    }

    public static class ModelSign extends Mob {
        /** signBoard, signStick */
        public ModelRendererCompat field_78166_a = this.part("sign"), field_78165_b = this.part("stick");

        public ModelSign() { super(ModelLayers.createSignModelName(WoodType.OAK), null); }

        /** renderSign */
        public void func_78164_a() { this.copy.draw(0.0625F); }
    }

    public static class ModelBanner extends Mob {
        /** bannerSlate, bannerStand, bannerTop */
        public ModelRendererCompat field_178690_a = this.part("flag"), field_178688_b = this.part("pole"), field_178689_c = this.part("bar");

        public ModelBanner() {
            super(ModelLayers.BANNER, null);
            this.field_178690_a.field_78797_d = -32.0F;
        }

        /** renderBanner */
        public void func_178687_a() { this.copy.draw(0.0625F); }
    }

    public static class ModelBed extends ModelBaseCompat {
        private final Copy head = new Copy(this, ModelLayers.BED_HEAD, null, 0.0F), foot = new Copy(this, ModelLayers.BED_FOOT, null, 0.0F);
        /** headPiece, footPiece, legs */
        public ModelRendererCompat field_193772_a = this.head.part("main"), field_193773_b = this.foot.part("main");
        public ModelRendererCompat[] field_193774_c = {this.foot.part("left_leg"), this.head.part("left_leg"), this.foot.part("right_leg"), this.head.part("right_leg")};

        /** getModelVersion, render, preparePiece */
        public int func_193770_a() { return 51; }

        public void func_193771_b() {
            this.head.draw(0.0625F);
            this.foot.draw(0.0625F);
        }

        public void func_193769_a(boolean head) {
            this.head.tops.forEach(box -> box.field_78806_j = head);
            this.foot.tops.forEach(box -> box.field_78806_j = !head);
        }
    }

    public static class ModelSkeletonHead extends ModelBaseCompat {
        /** skeletonHead */
        public ModelRendererCompat field_82896_a;

        public ModelSkeletonHead() { this(0, 35, 64, 64); }

        public ModelSkeletonHead(int u, int v, int width, int height) {
            this.field_78090_t = width;
            this.field_78089_u = height;
            this.field_82896_a = new ModelRendererCompat(this, u, v);
            this.field_82896_a.func_78789_a(-4.0F, -8.0F, -4.0F, 8, 8, 8);
        }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object entity) {
            this.field_82896_a.field_78796_g = (float) Math.toRadians(yaw);
            this.field_82896_a.field_78795_f = (float) Math.toRadians(pitch);
        }

        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            this.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
            this.field_82896_a.func_78785_a(scale);
        }
    }

    /** 帽子も描く */
    public static class ModelHumanoidHead extends ModelSkeletonHead {
        private final ModelRendererCompat hat = new ModelRendererCompat(this, 32, 0);

        public ModelHumanoidHead() {
            super(0, 0, 64, 64);
            this.hat.func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.25F);
        }

        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            super.func_78088_a(entity, swing, amount, age, yaw, pitch, scale);
            func_178685_a(this.field_82896_a, this.hat);
            this.hat.func_78785_a(scale);
        }
    }
}
