package jp.ngt.mccompat.client;

import jp.ngt.mccompat.IconCompat;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** 1.7.10 の RenderBlocks。形の決まったブロックは今のモデルで描く */
public class RenderBlocksCompat {
    private static final RenderBlocksCompat INSTANCE = new RenderBlocksCompat();
    /** blockAccess */
    public Object field_147845_a;
    /** fancyGrass, useInventoryTint, flipTexture, renderAllFaces, renderFromInside */
    public static boolean field_147843_b = true;
    public boolean field_147844_c = true, field_147842_e, field_147837_f, field_147838_g;
    /** overrideBlockTexture */
    public Object field_147840_d;
    /** renderMinX～MaxZ */
    public double field_147859_h, field_147855_j, field_147851_l, field_147861_i = 1.0D, field_147857_k = 1.0D, field_147853_m = 1.0D;
    /** lockBlockBounds, partialRenderBounds, enableAO */
    public boolean field_147847_n, field_147849_o, field_147863_w;
    /** uvRotate: 東西南北上下 */
    public int field_147875_q, field_147873_r, field_147871_s, field_147869_t, field_147867_u, field_147865_v;

    public RenderBlocksCompat() {
    }

    public RenderBlocksCompat(Object world) {
        this.field_147845_a = world;
    }

    /** getInstance */
    public static RenderBlocksCompat getInstance() { return INSTANCE; }

    /** setOverrideBlockTexture, clearOverrideBlockTexture, hasOverrideBlockTexture */
    public void func_147757_a(Object icon) { this.field_147840_d = icon; }

    public void func_147771_a() { this.field_147840_d = null; }

    public boolean func_147744_b() { return this.field_147840_d != null; }

    /** setRenderFromInside, setRenderAllFaces */
    public void func_147786_a(boolean inside) { this.field_147838_g = inside; }

    public void func_147753_b(boolean all) { this.field_147837_f = all; }

    /** setRenderBounds */
    public void func_147782_a(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        if (!this.field_147847_n) {
            this.field_147859_h = minX;
            this.field_147855_j = minY;
            this.field_147851_l = minZ;
            this.field_147861_i = maxX;
            this.field_147857_k = maxY;
            this.field_147853_m = maxZ;
            this.field_147849_o = minX > 0.0D || maxX < 1.0D || minY > 0.0D || maxY < 1.0D || minZ > 0.0D || maxZ < 1.0D;
        }
    }

    /** setRenderBoundsFromBlock */
    public void func_147775_a(Block block) {
        var shape = block.defaultBlockState().getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        AABB box = shape.isEmpty() ? new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D) : shape.bounds();
        this.func_147782_a(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    /** overrideBlockBounds, unlockBlockBounds */
    public void func_147770_b(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this.field_147847_n = false;
        this.func_147782_a(minX, minY, minZ, maxX, maxY, maxZ);
        this.field_147847_n = true;
    }

    public void func_147762_c() { this.field_147847_n = false; }

    /** getBlockIcon～ */
    public IconCompat func_147745_b(Object block) { return this.func_147787_a(block, 1, 0); }

    public IconCompat func_147777_a(Object block, int side) { return this.func_147787_a(block, side, 0); }

    public IconCompat func_147787_a(Object block, int side, int meta) { return BlockClientCompat.func_149691_a(block, side, meta); }

    public IconCompat func_147793_a(Object block, Object world, int x, int y, int z, int side) { return this.func_147787_a(block, side, this.meta(world, x, y, z)); }

    /** getIconSafe */
    public IconCompat func_147758_b(Object icon) {
        return icon == null ? BlockClientCompat.missing() : icon instanceof TextureAtlasSprite sprite
            ? new IconCompat(sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1()) : (IconCompat) icon;
    }

    private int meta(Object world, int x, int y, int z) {
        Level level = BlockUtil.toLevel(world);
        return level == null ? 0 : jp.ngt.mccompat.init.Blocks.metaOf(level.getBlockState(new BlockPos(x, y, z)));
    }

    /** 面を 1 枚。0～5 = 下上北南西東 */
    private void face(int side, double x, double y, double z, Object icon) {
        float[] box = {(float) this.field_147859_h, (float) this.field_147855_j, (float) this.field_147851_l,
            (float) this.field_147861_i, (float) this.field_147857_k, (float) this.field_147853_m};
        NGTRenderer.side(NGTTessellator.instance, box, (float) x, (float) y, (float) z, side,
            this.func_147758_b(this.field_147840_d != null ? this.field_147840_d : icon));
    }

    public void func_147768_a(Object block, double x, double y, double z, Object icon) { this.face(0, x, y, z, icon); }
    public void func_147806_b(Object block, double x, double y, double z, Object icon) { this.face(1, x, y, z, icon); }
    public void func_147761_c(Object block, double x, double y, double z, Object icon) { this.face(2, x, y, z, icon); }
    public void func_147734_d(Object block, double x, double y, double z, Object icon) { this.face(3, x, y, z, icon); }
    public void func_147798_e(Object block, double x, double y, double z, Object icon) { this.face(4, x, y, z, icon); }
    public void func_147764_f(Object block, double x, double y, double z, Object icon) { this.face(5, x, y, z, icon); }

    /** renderStandardBlock～: 面ごとに陰を付ける */
    public boolean func_147784_q(Object block, int x, int y, int z) {
        int color = block instanceof Block real && BlockUtil.toLevel(this.field_147845_a) instanceof Level level
            ? net.minecraft.client.Minecraft.getInstance().getBlockColors().getColor(real.defaultBlockState(), level, new BlockPos(x, y, z), 0) : -1;
        return this.func_147736_d(block, x, y, z, (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
    }

    public boolean func_147736_d(Object block, int x, int y, int z, float r, float g, float b) {
        Level level = BlockUtil.toLevel(this.field_147845_a);
        BlockPos at = new BlockPos(x, y, z);
        int meta = this.meta(level, x, y, z);
        boolean drawn = false;
        for (int side = 0; side < 6; side++) {
            BlockPos next = at.relative(net.minecraft.core.Direction.from3DDataValue(side));
            if (!this.field_147837_f && !this.field_147849_o && level != null && level.getBlockState(next).isSolidRender(level, next)) {
                continue;
            }
            float shade = side == 0 ? 0.5F : side == 1 ? 1.0F : side < 4 ? 0.8F : 0.6F;
            NGTTessellator.instance.setColorOpaque_F(r * shade, g * shade, b * shade);
            if (level != null) {
                NGTTessellator.instance.setBrightness(net.minecraft.client.renderer.LevelRenderer.getLightColor(level, this.field_147849_o ? at : next));
            }
            this.face(side, x, y, z, this.func_147787_a(block, side, meta));
            drawn = true;
        }
        return drawn;
    }

    public boolean func_147751_a(Object block, int x, int y, int z, float r, float g, float b) { return this.func_147736_d(block, x, y, z, r, g, b); }
    public boolean func_147808_b(Object block, int x, int y, int z, float r, float g, float b) { return this.func_147736_d(block, x, y, z, r, g, b); }

    /** renderBlockAllFaces, renderBlockUsingTexture */
    public void func_147769_a(Object block, int x, int y, int z) {
        this.field_147837_f = true;
        this.func_147805_b(block, x, y, z);
        this.field_147837_f = false;
    }

    public void func_147792_a(Object block, int x, int y, int z, Object icon) {
        this.func_147757_a(icon);
        this.func_147805_b(block, x, y, z);
        this.func_147771_a();
    }

    /** renderBlockByRenderType。画像や大きさを変えていなければ今のモデル */
    public boolean func_147805_b(Object block, int x, int y, int z) {
        Level level = BlockUtil.toLevel(this.field_147845_a);
        if (!(block instanceof Block real)) {
            return false;
        }
        if (this.field_147840_d != null || this.field_147847_n) {
            return this.func_147784_q(block, x, y, z);
        }
        GLRecorder recorder = GLRecorder.active();
        if (recorder != null) {
            BlockState state = level == null ? real.defaultBlockState() : level.getBlockState(new BlockPos(x, y, z));
            float[] shift = NGTTessellator.instance.translation();
            recorder.renderBlock(state.is(real) ? state : real.defaultBlockState(), x + shift[0], y + shift[1], z + shift[2]);
        }
        return true;
    }

    /** renderBlockAsItem: 中心が原点 */
    public void func_147800_a(Object block, int meta, float brightness) {
        GLRecorder recorder = GLRecorder.active();
        if (!(block instanceof Block real)) {
            return;
        }
        if (this.field_147840_d != null || this.field_147847_n) {
            NGTRenderer.renderBlock(this.field_147859_h, this.field_147855_j, this.field_147851_l, this.field_147861_i, this.field_147857_k, this.field_147853_m, this, block, meta);
        } else if (recorder != null) {
            recorder.renderBlock(jp.ngt.mccompat.init.Blocks.stateFor(real, meta), -0.5F, -0.5F, -0.5F);
        }
    }

    /** renderBlockSandFalling */
    public void func_147749_a(Object block, Object world, int x, int y, int z, int meta) { this.func_147800_a(block, meta, 1.0F); }

    /** drawCrossedSquares */
    public void func_147765_a(Object source, double x, double y, double z, float scale) {
        IconCompat icon = this.func_147758_b(this.field_147840_d != null ? this.field_147840_d : source);
        double half = 0.45D * scale;
        double[][] planes = {{-half, -half, half, half}, {half, half, -half, -half}, {-half, half, half, -half}, {half, -half, -half, half}};
        for (double[] p : planes) {
            double x0 = x + 0.5D + p[0], z0 = z + 0.5D + p[1], x1 = x + 0.5D + p[2], z1 = z + 0.5D + p[3];
            vertex(x0, y + scale, z0, icon.func_94209_e(), icon.func_94206_g());
            vertex(x0, y, z0, icon.func_94209_e(), icon.func_94210_h());
            vertex(x1, y, z1, icon.func_94212_f(), icon.func_94210_h());
            vertex(x1, y + scale, z1, icon.func_94212_f(), icon.func_94206_g());
        }
    }

    private static void vertex(double x, double y, double z, float u, float v) {
        NGTTessellator.instance.addVertexWithUV((float) x, (float) y, (float) z, u, v);
    }

    /** renderItemIn3d: 立体で持つ形か */
    public static boolean func_147739_a(int renderType) {
        return renderType == 0 || renderType == 10 || renderType == 11 || renderType == 13 || renderType == 16 || renderType == 21 || renderType == 22
            || renderType == 26 || renderType == 27 || renderType == 31 || renderType == 32 || renderType == 34 || renderType == 35 || renderType == 39;
    }

    /** getAoBrightness, mixAoBrightness */
    public int func_147778_a(int a, int b, int c, int base) {
        return ((a == 0 ? base : a) + (b == 0 ? base : b) + (c == 0 ? base : c) + base) >> 2 & 0xFF00FF;
    }

    public int func_147727_a(int a, int b, int c, int d, double wa, double wb, double wc, double wd) {
        int sky = (int) ((a >> 16 & 255) * wa + (b >> 16 & 255) * wb + (c >> 16 & 255) * wc + (d >> 16 & 255) * wd) & 255;
        int block = (int) ((a & 255) * wa + (b & 255) * wb + (c & 255) * wc + (d & 255) * wd) & 255;
        return sky << 16 | block;
    }

    /** renderTorchAtAngle */
    public void func_147747_a(Object block, double x, double y, double z, double tiltX, double tiltZ, int meta) {
        GL11Facade.glPushMatrix();
        GL11Facade.glTranslatef(x + tiltX, y, z + tiltZ);
        this.func_147805_b(block, 0, 0, 0);
        GL11Facade.glPopMatrix();
    }

    /** 形ごとの描き方。全部今のモデル */
    public boolean func_147721_p(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147722_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147723_f(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147724_m(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147725_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147726_j(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147733_k(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147735_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147741_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147742_r(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147743_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147746_l(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147748_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147752_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147755_t(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147756_g(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147759_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147760_u(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147766_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147767_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147772_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147773_v(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147774_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147776_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147779_s(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147781_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147783_o(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147785_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147788_h(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147790_e(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147791_c(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147794_i(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147796_n(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147797_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147801_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147802_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147803_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147807_a(Object block, int x, int y, int z) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147754_e(Object block, int x, int y, int z, float r, float g, float b) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147731_b(Object block, int x, int y, int z, boolean extended) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147809_c(Object block, int x, int y, int z, boolean extended) { return this.func_147805_b(block, x, y, z); }
    public boolean func_147780_a(Object block, int x, int y, int z, int meta) { return this.func_147805_b(block, x, y, z); }
    public void func_147732_a(Object block, int x, int y, int z, int meta) { this.func_147805_b(block, x, y, z); }
    public void func_147804_d(Object block, int x, int y, int z) { this.func_147805_b(block, x, y, z); }
    public void func_147730_a(Object block, int meta, double height, double x, double y, double z) { this.at(block, x, y, z); }
    public void func_147740_a(Object block, int meta, int side, double height, double x, double y, double z) { this.at(block, x, y, z); }
    public void func_147795_a(Object block, int meta, double x, double y, double z) { this.at(block, x, y, z); }
    private void at(Object block, double x, double y, double z) { this.func_147805_b(block, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z)); }
    public void func_147750_a(Object block, int x, int y, int z, boolean extended) { this.func_147805_b(block, x, y, z); }
}
