package jp.ngt.ngtlib.renderer;

import com.portofino.realtrainmodunofficial.client.model.NgtoShapes;
import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.mccompat.IconCompat;
import jp.ngt.mccompat.client.BlockClientCompat;
import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.renderer.media.ElectricBulletinBoard;
import jp.ngt.ngtlib.renderer.media.ImageBase;
import jp.ngt.ngtlib.renderer.media.MediaBase;
import jp.ngt.ngtlib.renderer.model.ModelLoader;
import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;
import jp.ngt.ngtlib.world.NGTWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

/** 球・箱・ブロックの塊などの描画 */
@SuppressWarnings("unused")
public final class NGTRenderer {
    public NGTRenderer() {
    }

    public static void renderNGTObject(Object ngto, boolean changeLighting) {
        renderNGTObject(null, ngto, changeLighting, 0, 0);
    }

    /** mode: 0 ミニチュア, 1 彫刻。pass: 1 なら透ける物 */
    public static void renderNGTObject(Object world, Object ngto, boolean changeLighting, int mode, int pass) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null || !(ngto instanceof NGTObject object)) return;
        if (changeLighting) GLHelper.disableLighting();
        GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST);
        if (pass == 1) {
            GL11Facade.glAlphaFunc(GL11Facade.GL_GREATER, 0.1F);
            GL11Facade.glEnable(GL11Facade.GL_BLEND);
            OpenGlHelperCompat.func_148821_a(770, 771, 1, 0);
        }
        recorder.bindTexture(InventoryMenu.BLOCK_ATLAS);
        boolean sculpture = mode == 1 && object.xSize == object.ySize && object.xSize == object.zSize;
        recorder.renderGroups(null, NgtoShapes.model(object, sculpture), pass == 1 ? 1 : 0);
        if (pass == 1) GL11Facade.glDisable(GL11Facade.GL_BLEND);
        if (changeLighting) GLHelper.enableLighting();
    }

    public static void renderTileEntities(Object world, float partialTicks, int pass) {
        if (!(world instanceof NGTWorld ngto)) return;
        if (!ngto.tileEntityLoaded) {
            ngto.tileEntityLoaded = true;
            List<BlockEntity> tiles = new ArrayList<>();
            var dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
            ngto.blockObject.forEachBlock((set, x, y, z) -> {
                if (!set.state.hasBlockEntity()) return;
                BlockEntity tile = ngto.getBlockEntity(new BlockPos(x, y, z));
                if (tile != null && dispatcher.getRenderer(tile) != null) tiles.add(tile);
            });
            ngto.setTileEntityList(tiles);
        }
        for (BlockEntity tile : ngto.getTileEntityList()) {
            BlockPos pos = tile.getBlockPos();
            renderTileEntityByRenderer(tile, pos.getX(), pos.getY(), pos.getZ(), partialTicks, pass);
        }
    }

    /** 今の描画は 1 度で全部のパスを描く */
    public static void renderTileEntityByRenderer(Object tile, double x, double y, double z, float partialTicks, int pass) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder != null && pass <= 0 && tile instanceof BlockEntity entity) {
            recorder.renderTile(entity, (float) x, (float) y, (float) z, partialTicks);
        }
    }

    public static void renderEntities(Object world, float partialTicks, int pass) {
        if (!(world instanceof NGTWorld ngto)) return;
        for (Entity entity : ngto.getEntityList()) if (entity.isAlive()) renderEntityByRenderer(entity, partialTicks, pass);
    }

    public static void renderEntityByRenderer(Object target, float partialTicks, int pass) {
        GLRecorder recorder = GLRecorder.active();
        Entity entity = EntityCompatUtil.unwrapEntity(target);
        if (recorder == null || entity == null || pass > 0) return;
        recorder.renderEntity(entity, (float) Mth.lerp(partialTicks, entity.xOld, entity.getX()), (float) Mth.lerp(partialTicks, entity.yOld, entity.getY()),
            (float) Mth.lerp(partialTicks, entity.zOld, entity.getZ()), entity.getViewYRot(partialTicks), partialTicks);
    }

    public static void renderPole(Object tessellator, double r, double length, boolean useTexture) {
        if (!(tessellator instanceof NGTTessellator tess)) {
            return;
        }
        float[][] sp = ModelSolid.sphere;
        int steps = (int) (length * 16.0D);
        for (int l = 0; l < steps; ++l) {
            double y0 = l * 0.0625D;
            double y1 = y0 + 0.0625D;
            double minV = l * 0.0625D;
            double maxV = (l + 1) * 0.0625D;
            for (int i = 0; i < 16; ++i) {
                double minU = i * 0.0625D;
                double maxU = (i + 1) * 0.0625D;
                int a = 64 + i;
                int b = 64 + (i + 1) % 16;
                addPoleVertex(tess, useTexture, sp[a][0] * r, sp[a][1] * r + y0, sp[a][2] * r, maxU, maxV);
                addPoleVertex(tess, useTexture, sp[a][0] * r, sp[a][1] * r + y1, sp[a][2] * r, maxU, minV);
                addPoleVertex(tess, useTexture, sp[b][0] * r, sp[b][1] * r + y1, sp[b][2] * r, minU, minV);
                addPoleVertex(tess, useTexture, sp[b][0] * r, sp[b][1] * r + y0, sp[b][2] * r, minU, maxV);

                addPoleVertex(tess, useTexture, sp[b][0] * r, sp[b][1] * r + y0, sp[b][2] * r, maxU, maxV);
                addPoleVertex(tess, useTexture, sp[b][0] * r, sp[b][1] * r + y1, sp[b][2] * r, maxU, minV);
                addPoleVertex(tess, useTexture, sp[a][0] * r, sp[a][1] * r + y1, sp[a][2] * r, minU, minV);
                addPoleVertex(tess, useTexture, sp[a][0] * r, sp[a][1] * r + y0, sp[a][2] * r, minU, maxV);
            }
        }
    }

    private static void addPoleVertex(NGTTessellator tess, boolean useTexture,
                                      double x, double y, double z, double u, double v) {
        if (useTexture) {
            tess.addVertexWithUV((float) x, (float) y, (float) z, (float) u, (float) v);
        } else {
            tess.addVertex(x, y, z);
        }
    }

    public static void renderSphere(Object tessellator, double r) {
        if (!(tessellator instanceof NGTTessellator tess)) {
            return;
        }
        float[][] sp = ModelSolid.sphere;
        for (int row = 0; row < 8; ++row) {
            for (int col = 0; col < 16; ++col) {
                double minU = col * 0.0625D;
                double maxU = (col + 1) * 0.0625D;
                double minV = row * 0.125D;
                double maxV = (row + 1) * 0.125D;
                int i0 = row * 16 + col;
                int i1 = (row + 1) * 16 + col;
                int i2 = (row + 1) * 16 + (col + 1) % 16;
                int i3 = row * 16 + (col + 1) % 16;

                tess.addVertexWithUV((float) (sp[i0][0] * r), (float) (sp[i0][1] * r), (float) (sp[i0][2] * r), (float) maxU, (float) maxV);
                tess.addVertexWithUV((float) (sp[i1][0] * r), (float) (sp[i1][1] * r), (float) (sp[i1][2] * r), (float) maxU, (float) minV);
                tess.addVertexWithUV((float) (sp[i2][0] * r), (float) (sp[i2][1] * r), (float) (sp[i2][2] * r), (float) minU, (float) minV);
                tess.addVertexWithUV((float) (sp[i3][0] * r), (float) (sp[i3][1] * r), (float) (sp[i3][2] * r), (float) minU, (float) maxV);

                tess.addVertexWithUV((float) (sp[i3][0] * r), (float) (sp[i3][1] * r), (float) (sp[i3][2] * r), (float) maxU, (float) maxV);
                tess.addVertexWithUV((float) (sp[i2][0] * r), (float) (sp[i2][1] * r), (float) (sp[i2][2] * r), (float) maxU, (float) minV);
                tess.addVertexWithUV((float) (sp[i1][0] * r), (float) (sp[i1][1] * r), (float) (sp[i1][2] * r), (float) minU, (float) minV);
                tess.addVertexWithUV((float) (sp[i0][0] * r), (float) (sp[i0][1] * r), (float) (sp[i0][2] * r), (float) minU, (float) maxV);
            }
        }
    }

    public static void renderFrame(double minX, double minY, double minZ,
                                   double width, double height, double depth, int color, int alpha) {
        double maxX = minX + width;
        double maxY = minY + height;
        double maxZ = minZ + depth;
        NGTTessellator t = NGTTessellator.instance;
        t.startDrawing(1);
        t.setColorRGBA_I(color, alpha);

        edge(t, minX, minY, minZ, maxX, minY, minZ);
        edge(t, minX, minY, maxZ, maxX, minY, maxZ);
        edge(t, minX, minY, minZ, minX, minY, maxZ);
        edge(t, maxX, minY, minZ, maxX, minY, maxZ);

        edge(t, minX, minY, minZ, minX, maxY, minZ);
        edge(t, maxX, minY, minZ, maxX, maxY, minZ);
        edge(t, minX, minY, maxZ, minX, maxY, maxZ);
        edge(t, maxX, minY, maxZ, maxX, maxY, maxZ);

        edge(t, minX, maxY, minZ, maxX, maxY, minZ);
        edge(t, minX, maxY, maxZ, maxX, maxY, maxZ);
        edge(t, minX, maxY, minZ, minX, maxY, maxZ);
        edge(t, maxX, maxY, minZ, maxX, maxY, maxZ);

        t.draw();
    }

    private static void edge(NGTTessellator t, double x0, double y0, double z0, double x1, double y1, double z1) {
        t.addVertex(x0, y0, z0);
        t.addVertex(x1, y1, z1);
    }

    public static void renderBlock(double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
                                   Object renderer, Object block) {
        renderBlock(minX, minY, minZ, maxX, maxY, maxZ, renderer, block, 0);
    }

    public static void renderBlock(double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
                                   Object renderer, Object block, int meta) {
        renderBlock(minX, minY, minZ, maxX, maxY, maxZ, false, renderer, block, 0, 0, 0, meta);
    }

    public static void renderBlock(double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
                                   boolean inWorld, Object renderer, Object block, int x, int y, int z) {
        renderBlock(minX, minY, minZ, maxX, maxY, maxZ, inWorld, renderer, block, x, y, z, 0);
    }

    /** ブロックの画像の箱。inWorld なら始めた描画に頂点だけ足す */
    public static void renderBlock(double minX, double minY, double minZ, double maxX, double maxY, double maxZ,
                                   boolean inWorld, Object renderer, Object block, int x, int y, int z, int meta) {
        NGTTessellator tessellator = NGTTessellator.instance;
        float[] box = {(float) minX, (float) minY, (float) minZ, (float) maxX, (float) maxY, (float) maxZ};
        if (inWorld) {
            for (int side = 0; side < 6; side++) {
                float shade = side == 0 ? 0.5F : side == 1 ? 1.0F : side < 4 ? 0.8F : 0.6F;
                tessellator.setColorOpaque_F(shade, shade, shade);
                side(tessellator, box, x, y, z, side, BlockClientCompat.func_149691_a(block, side, meta));
            }
            return;
        }
        GL11Facade.glTranslatef(-0.5F, -0.5F, -0.5F);
        for (int side = 0; side < 6; side++) {
            tessellator.startDrawingQuads();
            float[] normal = jp.ngt.ngtlib.block.EnumFace.get(side).normal;
            tessellator.setNormal(normal[0], normal[1], normal[2]);
            side(tessellator, box, 0, 0, 0, side, BlockClientCompat.func_149691_a(block, side, meta));
            tessellator.draw();
        }
        GL11Facade.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    /** 箱の角 (0: 小さい方, 1: 大きい方) */
    private static final int[][][] CORNERS = {
        {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}}, {{1, 1, 1}, {1, 1, 0}, {0, 1, 0}, {0, 1, 1}},
        {{0, 1, 0}, {1, 1, 0}, {1, 0, 0}, {0, 0, 0}}, {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
        {{0, 1, 1}, {0, 1, 0}, {0, 0, 0}, {0, 0, 1}}, {{1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}}};

    /** 本家 RenderBlocks.renderFace。北と東は画像が左右逆 */
    public static void side(NGTTessellator tessellator, float[] box, float x, float y, float z, int side, IconCompat icon) {
        for (int[] corner : CORNERS[side]) {
            float px = box[corner[0] * 3], py = box[1 + corner[1] * 3], pz = box[2 + corner[2] * 3];
            float u = switch (side) {
                case 2 -> box[(1 - corner[0]) * 3];
                case 4 -> pz;
                case 5 -> box[2 + (1 - corner[2]) * 3];
                default -> px;
            };
            float v = side < 2 ? pz : 1.0F - py;
            tessellator.addVertexWithUV(x + px, y + py, z + pz,
                Mth.lerp(u, icon.func_94209_e(), icon.func_94212_f()), Mth.lerp(v, icon.func_94206_g(), icon.func_94210_h()));
        }
    }

    /** 1.12.2: 枠の頂点 */
    public static void addFrame(Object target, float minX, float minY, float minZ, float width, float height, float depth) {
        NGTTessellator tessellator = (NGTTessellator) target;
        float[] xs = {minX, minX + width};
        float[] ys = {minY, minY + height};
        float[] zs = {minZ, minZ + depth};
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                tessellator.addVertex(xs[0], ys[i], zs[j]);
                tessellator.addVertex(xs[1], ys[i], zs[j]);
                tessellator.addVertex(xs[i], ys[0], zs[j]);
                tessellator.addVertex(xs[i], ys[1], zs[j]);
                tessellator.addVertex(xs[i], ys[j], zs[0]);
                tessellator.addVertex(xs[i], ys[j], zs[1]);
            }
        }
    }

    /** 1.12.2: 出せない物なら何も描かない */
    private static void renderMedia(MediaBase.MediaType type, String key, float width, float height, boolean fitAspectRatio) {
        MediaBase media = MediaBase.getMedia(type, key);
        if (media != null) media.render(width, height, fitAspectRatio);
    }

    public static void renderDesktop(float width, float height, boolean fitAspectRatio) {
        renderMedia(MediaBase.MediaType.CAPTURE, "default", width, height, fitAspectRatio);
    }

    public static void renderPicture(float width, float height, boolean fitAspectRatio, String url) {
        renderPicture(width, height, fitAspectRatio, url, 0.0F, 0.0F, 1.0F, 1.0F);
    }

    public static void renderPicture(float width, float height, boolean fitAspectRatio, String url, float minU, float minV, float maxU, float maxV) {
        if (MediaBase.getMedia(MediaBase.MediaType.PICTURE, url) instanceof ImageBase image) {
            image.setUV(minU, minV, maxU, maxV);
            image.render(width, height, fitAspectRatio);
        }
    }

    public static void renderTweet(float width, float height, boolean fitAspectRatio, String keyword) {
        renderMedia(MediaBase.MediaType.TWEET, keyword, width, height, fitAspectRatio);
    }

    public static void renderWebCamera(float width, float height, boolean fitAspectRatio, int cameraId) {
        renderMedia(MediaBase.MediaType.CAMERA, String.valueOf(cameraId), width, height, fitAspectRatio);
    }

    public static void renderEBB(float width, float height, boolean fitAspectRatio, String name, int resolution, int offsetU, int offsetV) {
        if (MediaBase.getMedia(MediaBase.MediaType.EBB, name) instanceof ElectricBulletinBoard board) {
            board.setParameter(resolution, offsetU, offsetV);
            board.render(width, height, fitAspectRatio);
        }
    }

    private static PolygonModel fire;

    /** 1.12.2: 噴射の炎。色は内側ほど白い */
    public static void renderFire(float scaleXY, float scaleZ, int color, int rep) {
        if (fire == null) fire = ModelLoader.loadModel("ngtlib:models/fire.mqo", VecAccuracy.MEDIUM);
        GL11Facade.glPushMatrix();
        GLHelper.disableLighting();
        GLHelper.setLightmapMaxBrightness();
        GL11Facade.glDisable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE);
        GL11Facade.glDepthMask(false);
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        float r = (color >> 16 & 255) / 255.0F, g = (color >> 8 & 255) / 255.0F, b = (color & 255) / 255.0F;
        NGTTessellator tessellator = NGTTessellator.instance;
        for (int i = 0; i < rep; i++) {
            float inner = (float) i / rep, size = 1.0F - inner;
            GL11Facade.glPushMatrix();
            GL11Facade.glScalef(size * scaleXY, size * scaleXY, size * scaleZ / 4.1375F);
            tessellator.startDrawing(GL11Facade.GL_TRIANGLES);
            tessellator.setColorRGBA_F((1.0F - r) * inner + r, (1.0F - g) * inner + g, (1.0F - b) * inner + b, 0.125F);
            fire.tessellateAll(tessellator, false);
            tessellator.draw();
            GL11Facade.glPopMatrix();
        }
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glDepthMask(true);
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
        GL11Facade.glEnable(GL11Facade.GL_ALPHA_TEST);
        GL11Facade.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GLHelper.enableLighting();
        GL11Facade.glPopMatrix();
    }
}
