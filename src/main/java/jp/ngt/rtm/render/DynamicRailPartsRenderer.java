package jp.ngt.rtm.render;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;
import jp.ngt.rtm.rail.util.Point;
import jp.ngt.rtm.rail.util.RailDir;
import jp.ngt.rtm.rail.util.RailMapSwitch;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** jp.ngt.rtm.render.DynamicRailPartsRenderer */
@SuppressWarnings("unused")
public class DynamicRailPartsRenderer extends RailPartsRenderer {
    private static final float TONG_MOVE = 0.35F;
    private static final float TONG_POS = 1.0F / 10.0F;
    private static final float HALF_GAUGE = 0.5647F;
    private static final float YAW_RATE = 450.0F;

    public Parts leftParts;
    public Parts rightParts;
    public Parts tongFL;
    public Parts tongBL;
    public Parts tongFR;
    public Parts tongBR;
    private List<String> dynamicPartNames;

    public DynamicRailPartsRenderer(String... args) {
        super(args);
    }

    public void init(Object par1, ModelObject par2) {
        this.leftParts = this.registerParts(new Parts("railL", "sideL"));
        this.rightParts = this.registerParts(new Parts("railR", "sideR"));
        this.tongFL = this.registerParts(new Parts("L0"));
        this.tongBL = this.registerParts(new Parts("L1"));
        this.tongFR = this.registerParts(new Parts("R0"));
        this.tongBR = this.registerParts(new Parts("R1"));

        this.dynamicPartNames = new ArrayList<>();
        NGTUtil.addArray(this.dynamicPartNames, this.leftParts.objNames);
        NGTUtil.addArray(this.dynamicPartNames, this.rightParts.objNames);
        NGTUtil.addArray(this.dynamicPartNames, this.tongFL.objNames);
        NGTUtil.addArray(this.dynamicPartNames, this.tongBL.objNames);
        NGTUtil.addArray(this.dynamicPartNames, this.tongFR.objNames);
        NGTUtil.addArray(this.dynamicPartNames, this.tongBR.objNames);

        super.init(par1, par2);
    }

    @Override
    public void renderRailStatic(TileEntityLargeRailCore tileEntity, double x, double y, double z, float partialTicks, int pass) {
        this.renderStaticParts(tileEntity, x, y, z);
    }

    @Override
    public void renderRailDynamic(TileEntityLargeRailCore tileEntity, double x, double y, double z, float partialTicks, int pass) {
        if (this.isSwitchRail(tileEntity)) {
            this.renderRailDynamic2((TileEntityLargeRailSwitchCore) tileEntity, x, y, z);
        }
    }

    @Override
    public boolean shouldRenderObject(TileEntityLargeRailCore tileEntity, String objName, double len, double pos) {
        if (this.dynamicPartNames == null) {
            return true;
        }
        if (this.isSwitchRail(tileEntity)) {
            return !this.dynamicPartNames.contains(objName);
        }
        return !this.dynamicPartNames.contains(objName)
                || this.leftParts.containsName(objName)
                || this.rightParts.containsName(objName);
    }

    private void renderRailDynamic2(TileEntityLargeRailSwitchCore tileEntity, double par2, double par4, double par6) {
        if (tileEntity.getSwitch() == null) {
            return;
        }
        GL11Facade.glPushMatrix();
        RailPosition rp = tileEntity.getRailPositions()[0];
        double x = rp.posX - (double) rp.blockX;
        double z = rp.posZ - (double) rp.blockZ;
        GL11Facade.glTranslatef((float) (par2 + x), (float) par4, (float) (par6 + z));

        ModelObject mo = this.getModelObject();
        if (mo != null && mo.textures != null && mo.textures.length > 0 && mo.textures[0] != null) {
            this.bindTexture(mo.textures[0].material.texture);
        }

        Arrays.stream(tileEntity.getSwitch().getPoints()).forEach(point -> this.renderPoint(tileEntity, point));
        GL11Facade.glPopMatrix();
    }

    private void renderPoint(TileEntityLargeRailSwitchCore tileEntity, Point point) {
        if (point.branchDir == RailDir.NONE) {
            RailMapSwitch rm = point.rmMain;
            int max = (int) (rm.getLength() * 2.0D);
            int halfMax = max / 2;
            int startIndex = point.mainDirIsPositive ? 0 : halfMax;
            int endIndex = point.mainDirIsPositive ? halfMax : max;
            this.renderRailMapStatic(tileEntity, rm, max, startIndex, endIndex, this.leftParts, this.rightParts);
        } else {
            int tongIndex = Mth.floor(point.rmMain.getLength() * 2.0D * (double) TONG_POS);
            float move = point.getMovement() * TONG_MOVE;
            this.renderRailMapDynamic(tileEntity, point.rmMain, point.branchDir,
                    point.mainDirIsPositive, move, tongIndex);

            move = (1.0F - point.getMovement()) * TONG_MOVE;
            this.renderRailMapDynamic(tileEntity, point.rmBranch, point.branchDir.invert(),
                    point.branchDirIsPositive, move, tongIndex);
        }
    }

    private void renderRailMapDynamic(TileEntityLargeRailSwitchCore tileEntity, RailMapSwitch rms, RailDir dir,
                                      boolean par3, float move, int tongIndex) {
        float railLength = (float) rms.getLength();
        int max = (int) (railLength * 2.0F);
        int halfMax = max / 2;
        int startIndex = par3 ? 0 : halfMax;
        int endIndex = par3 ? halfMax : max;

        double[] origPos = rms.getRailPos(max, 0);
        double[] origin = this.getRailWorldRenderOrigin(tileEntity);
        float moveX = (float) (origPos[1] - origin[0]);
        float moveZ = (float) (origPos[0] - origin[1]);
        float dirFixture = ((par3 && dir == RailDir.LEFT) || (!par3 && dir == RailDir.RIGHT)) ? -1.0F : 1.0F;

        for (int i = startIndex; i <= endIndex; ++i) {
            double[] p1 = rms.getRailPos(max, i);
            float x0 = moveX + (float) (p1[1] - origPos[1]);
            float z0 = moveZ + (float) (p1[0] - origPos[0]);
            float yaw = rms.getRailRotation(max, i);

            GL11Facade.glPushMatrix();
            GL11Facade.glTranslatef(x0, 0.0F, z0);
            GL11Facade.glRotatef(yaw, 0.0F, 1.0F, 0.0F);

            if ((par3 && dir == RailDir.LEFT) || (!par3 && dir == RailDir.RIGHT)) {
                this.rightParts.render(this);
            } else {
                this.leftParts.render(this);
            }

            float separateRate = (float) (par3 ? i : max - i) / (float) halfMax;
            separateRate = (1.0F - this.sigmoid2(separateRate)) * move * dirFixture;
            float halfGaugeMove = dirFixture * HALF_GAUGE;
            GL11Facade.glTranslatef(separateRate - halfGaugeMove, 0.0F, 0.0F);
            float yaw2 = separateRate * YAW_RATE / railLength * (par3 ? -1.0F : 1.0F);
            GL11Facade.glRotatef(yaw2, 0.0F, 1.0F, 0.0F);
            GL11Facade.glTranslatef(halfGaugeMove, 0.0F, 0.0F);

            if (dir == RailDir.LEFT) {
                if (par3) {
                    if (i == tongIndex) {
                        this.tongBL.render(this);
                    } else if (i > tongIndex) {
                        this.leftParts.render(this);
                    }
                } else {
                    if (i == max - tongIndex) {
                        this.tongFR.render(this);
                    } else if (i < max - tongIndex) {
                        this.rightParts.render(this);
                    }
                }
            } else {
                if (par3) {
                    if (i == tongIndex) {
                        this.tongBR.render(this);
                    } else if (i > tongIndex) {
                        this.rightParts.render(this);
                    }
                } else {
                    if (i == max - tongIndex) {
                        this.tongFL.render(this);
                    } else if (i < max - tongIndex) {
                        this.leftParts.render(this);
                    }
                }
            }

            GL11Facade.glPopMatrix();
        }
    }

    private float sigmoid2(float x) {
        double d0 = (double) x * 3.5D;
        double d1 = d0 / Math.sqrt(1.0D + d0 * d0);
        return (float) (d1 * 0.75D + 0.25D);
    }
}
