package jp.ngt.mccompat.client;

import jp.ngt.ngtlib.renderer.GL11Facade;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/** スクリプトが new する標準のモデル */
public final class VanillaModels {
    private VanillaModels() {
    }

    private static ModelRendererCompat at(ModelRendererCompat box, float x, float y, float z) {
        box.func_78793_a(x, y, z);
        return box;
    }

    /** ModelBiped.ArmPose */
    public enum ArmPose { EMPTY, ITEM, BLOCK, BOW_AND_ARROW }

    /** ModelBiped */
    public static class Biped extends ModelBaseCompat {
        /** bipedHead, Headwear, Body, RightArm, LeftArm, RightLeg, LeftLeg */
        public ModelRendererCompat field_78116_c, field_178720_f, field_78115_e, field_178723_h, field_178724_i, field_178721_j, field_178722_k;
        /** bipedEars, bipedCloak */
        public ModelRendererCompat field_78121_j, field_78122_k;
        /** isSneak, aimedBow */
        public boolean field_78117_n, field_78118_o;
        /** leftArmPose, rightArmPose, heldItemLeft, heldItemRight */
        public ArmPose field_187075_l = ArmPose.EMPTY, field_187076_m = ArmPose.EMPTY;
        public int field_78119_l, field_78120_m;

        public Biped() {
            this(0.0F);
        }

        public Biped(float inflate) {
            this(inflate, 0.0F, 64, 32);
        }

        public Biped(float inflate, float y, int width, int height) {
            this.field_78090_t = width;
            this.field_78089_u = height;
            this.field_78091_s = false;
            this.field_78122_k = this.part(0, 0, -5, 0, -1, 10, 16, 1, inflate, 0, 0);
            this.field_78121_j = this.part(24, 0, -3, -6, -1, 6, 6, 1, inflate, 0, 0);
            this.field_78116_c = this.part(0, 0, -4, -8, -4, 8, 8, 8, inflate, 0, y);
            this.field_178720_f = this.part(32, 0, -4, -8, -4, 8, 8, 8, inflate + 0.5F, 0, y);
            this.field_78115_e = this.part(16, 16, -4, 0, -2, 8, 12, 4, inflate, 0, y);
            this.field_178723_h = this.part(40, 16, -3, -2, -2, 4, 12, 4, inflate, -5, 2 + y);
            this.field_178721_j = this.part(0, 16, -2, 0, -2, 4, 12, 4, inflate, -1.9F, 12 + y);
            this.field_178724_i = this.mirrored(40, 16, -1, -2, -2, inflate, 5, 2 + y);
            this.field_178722_k = this.mirrored(0, 16, -2, 0, -2, inflate, 1.9F, 12 + y);
        }

        private ModelRendererCompat part(int u, int v, float x, float y, float z, int width, int height, int depth, float inflate, float px, float py) {
            ModelRendererCompat box = at(new ModelRendererCompat(this, u, v), px, py, 0);
            box.func_78790_a(x, y, z, width, height, depth, inflate);
            return box;
        }

        private ModelRendererCompat mirrored(int u, int v, float x, float y, float z, float inflate, float px, float py) {
            ModelRendererCompat box = at(new ModelRendererCompat(this, u, v), px, py, 0);
            box.field_78809_i = true;
            box.func_78790_a(x, y, z, 4, 12, 4, inflate);
            return box;
        }

        /** 1.7.10 の名前 */
        public ModelRendererCompat getField_78114_d() { return this.field_178720_f; }
        public ModelRendererCompat getField_78112_f() { return this.field_178723_h; }
        public ModelRendererCompat getField_78113_g() { return this.field_178724_i; }
        public ModelRendererCompat getField_78123_h() { return this.field_178721_j; }
        public ModelRendererCompat getField_78124_i() { return this.field_178722_k; }

        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            this.func_78087_a(swing, amount, age, yaw, pitch, scale, entity);
            GL11Facade.glPushMatrix();
            if (this.field_78117_n) {
                GL11Facade.glTranslatef(0.0F, 0.2F, 0.0F);
            }
            for (ModelRendererCompat box : this.parts()) {
                box.func_78785_a(scale);
            }
            GL11Facade.glPopMatrix();
        }

        private ModelRendererCompat[] parts() {
            return new ModelRendererCompat[]{this.field_78116_c, this.field_178720_f, this.field_78115_e, this.field_178723_h, this.field_178724_i, this.field_178721_j, this.field_178722_k};
        }

        @Override
        public void func_78087_a(float swing, float amount, float age, float yaw, float pitch, float scale, Object target) {
            this.field_78116_c.field_78796_g = (float) Math.toRadians(yaw);
            this.field_78116_c.field_78795_f = (float) Math.toRadians(pitch);
            float walk = swing * 0.6662F;
            this.field_178723_h.field_78795_f = Mth.cos(walk + Mth.PI) * amount;
            this.field_178724_i.field_78795_f = Mth.cos(walk) * amount;
            this.field_178721_j.field_78795_f = Mth.cos(walk) * 1.4F * amount;
            this.field_178722_k.field_78795_f = Mth.cos(walk + Mth.PI) * 1.4F * amount;
            this.field_178721_j.field_78796_g = this.field_178722_k.field_78796_g = 0.0F;
            if (this.field_78093_q) {
                this.field_178723_h.field_78795_f -= Mth.PI / 5.0F;
                this.field_178724_i.field_78795_f -= Mth.PI / 5.0F;
                this.field_178721_j.field_78795_f = this.field_178722_k.field_78795_f = -1.4137167F;
                this.field_178721_j.field_78796_g = Mth.PI / 10.0F;
                this.field_178722_k.field_78796_g = -Mth.PI / 10.0F;
            }
            hold(this.field_178723_h, this.field_187076_m, this.field_78120_m, -1);
            hold(this.field_178724_i, this.field_187075_l, this.field_78119_l, 1);
            float sway = Mth.cos(age * 0.09F) * 0.05F + 0.05F, lift = Mth.sin(age * 0.067F) * 0.05F;
            this.field_178723_h.field_78808_h = sway;
            this.field_178724_i.field_78808_h = -sway;
            this.field_178723_h.field_78795_f += lift;
            this.field_178724_i.field_78795_f -= lift;
            if (this.field_78118_o || this.field_187076_m == ArmPose.BOW_AND_ARROW || this.field_187075_l == ArmPose.BOW_AND_ARROW) {
                this.field_178723_h.field_78796_g = this.field_78116_c.field_78796_g - 0.1F;
                this.field_178724_i.field_78796_g = this.field_78116_c.field_78796_g + 0.5F;
                this.field_178723_h.field_78795_f = this.field_178724_i.field_78795_f = this.field_78116_c.field_78795_f - Mth.HALF_PI;
            }
            func_178685_a(this.field_78116_c, this.field_178720_f);
        }

        /** 持ち方。held: 1 持つ, 3 防ぐ */
        private static void hold(ModelRendererCompat arm, ArmPose pose, int held, int side) {
            arm.field_78796_g = 0.0F;
            if (pose == ArmPose.BLOCK || held == 3) {
                arm.field_78795_f = arm.field_78795_f * 0.5F - 0.9424779F;
                arm.field_78796_g = side * Mth.PI / 6.0F;
            } else if (pose == ArmPose.ITEM || held != 0) {
                arm.field_78795_f = arm.field_78795_f * 0.5F - Mth.PI / 10.0F * Math.max(held, 1);
            }
        }

        /** renderEars, renderCloak */
        public void func_78110_b(float scale) {
            func_178685_a(this.field_78116_c, this.field_78121_j);
            this.field_78121_j.func_78785_a(scale);
        }

        public void func_78111_c(float scale) { this.field_78122_k.func_78785_a(scale); }

        /** setVisible */
        public void func_178719_a(boolean visible) {
            for (ModelRendererCompat box : this.parts()) {
                box.field_78806_j = visible;
            }
        }

        /** postRenderArm */
        public void func_187073_a(float scale, HumanoidArm side) { this.func_187074_a(side).func_78794_c(scale); }

        /** getArmForSide, getMainHand */
        public ModelRendererCompat func_187074_a(HumanoidArm side) { return side == HumanoidArm.LEFT ? this.field_178724_i : this.field_178723_h; }

        public HumanoidArm func_187072_a(Entity entity) { return entity instanceof LivingEntity living ? living.getMainArm() : HumanoidArm.RIGHT; }
    }

    /** ModelChest */
    public static class Chest extends ModelBaseCompat {
        /** chestLid, chestBelow, chestKnob */
        public ModelRendererCompat field_78234_a, field_78232_b, field_78233_c;

        public Chest() {
            this(1, 16, 64);
        }

        /** tiles: つながっている数 */
        protected Chest(int tiles, float knob, int width) {
            this.field_78090_t = width;
            this.field_78089_u = 64;
            int size = tiles * 16 - 2;
            this.field_78234_a = at(new ModelRendererCompat(this, 0, 0).func_78789_a(0, -5, -14, size, 5, 14), 1, 7, 15);
            this.field_78233_c = at(new ModelRendererCompat(this, 0, 0).func_78789_a(-1, -2, -15, 2, 4, 1), knob / 2.0F, 7, 15);
            this.field_78232_b = at(new ModelRendererCompat(this, 0, 19).func_78789_a(0, 0, 0, size, 10, 14), 1, 6, 1);
        }

        /** renderAll */
        public void func_78231_a() {
            this.field_78233_c.field_78795_f = this.field_78234_a.field_78795_f;
            this.field_78234_a.func_78785_a(0.0625F);
            this.field_78233_c.func_78785_a(0.0625F);
            this.field_78232_b.func_78785_a(0.0625F);
        }
    }

    /** ModelLargeChest */
    public static class LargeChest extends Chest {
        public LargeChest() {
            super(2, 32, 128);
        }
    }

    /** ModelMinecart */
    public static class Minecart extends ModelBaseCompat {
        /** sideModels */
        public final ModelRendererCompat[] field_78154_a = new ModelRendererCompat[7];

        public Minecart() {
            float half = Mth.HALF_PI;
            this.field_78154_a[0] = this.side(0, 10, -10, -8, 20, 16, 0, 4, 0, half, 0);
            this.field_78154_a[1] = this.side(0, 0, -8, -9, 16, 8, -9, 4, 0, 0, Mth.PI * 1.5F);
            this.field_78154_a[2] = this.side(0, 0, -8, -9, 16, 8, 9, 4, 0, 0, half);
            this.field_78154_a[3] = this.side(0, 0, -8, -9, 16, 8, 0, 4, -7, 0, Mth.PI);
            this.field_78154_a[4] = this.side(0, 0, -8, -9, 16, 8, 0, 4, 7, 0, 0);
            this.field_78154_a[5] = at(new ModelRendererCompat(this, 44, 10).func_78789_a(-9, -7, -1, 18, 14, 1), 0, 4, 0);
            this.field_78154_a[5].field_78795_f = -half;
        }

        private ModelRendererCompat side(int u, int v, float x, float y, int width, int height, float px, float py, float pz, float pitch, float yaw) {
            ModelRendererCompat box = at(new ModelRendererCompat(this, u, v).func_78789_a(x, y, -1, width, height, 2), px, py, pz);
            box.field_78795_f = pitch;
            box.field_78796_g = yaw;
            return box;
        }

        @Override
        public void func_78088_a(Object entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
            this.field_78154_a[5].field_78797_d = 4.0F - age;
            for (int i = 0; i < 6; i++) {
                this.field_78154_a[i].func_78785_a(scale);
            }
        }
    }
}
