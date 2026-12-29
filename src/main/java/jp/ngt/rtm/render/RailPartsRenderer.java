package jp.ngt.rtm.render;

import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore;

/** jp.ngt.rtm.render.RailPartsRenderer */
public class RailPartsRenderer extends PartsRenderer {
    public RailPartsRenderer() { this(new String[0]); }
    public RailPartsRenderer(String... args) {
        super(args);
    }

    public void renderRail(TileEntityLargeRailCore tile, double x, double y, double z,
                           float partialTicks, RenderPass pass) {
        this.currentPass = pass.id;
        if (pass == RenderPass.NORMAL) {
            this.renderRailStatic(tile, x, y, z, partialTicks, pass.id);
        }
        this.renderRailDynamic(tile, x, y, z, partialTicks, pass.id);
    }

    public void renderRailStatic(TileEntityLargeRailCore tile, double x, double y, double z, float partialTicks) {
        this.renderRailStatic(tile, x, y, z, partialTicks, this.currentPass);
    }

    public void renderRailDynamic(TileEntityLargeRailCore tile, double x, double y, double z, float partialTicks) {
        this.renderRailDynamic(tile, x, y, z, partialTicks, this.currentPass);
    }

    public double[] getRailWorldRenderOrigin(TileEntityLargeRailCore tile) {
        jp.ngt.rtm.rail.util.RailPosition rp = tile.getRailPositions()[0];
        return new double[]{tile.getBlockPos().getX() + rp.posX - rp.blockX,
                tile.getBlockPos().getZ() + rp.posZ - rp.blockZ};
    }

    /** One Nashorn-visible signature: mixed (Level,int..… */
    @Override
    public int getBrightness(Object world, double x, double y, double z) {
        return world instanceof net.minecraft.world.level.Level level
                ? brightnessAt(level, (int) x, (int) y, (int) z) : 0;
    }

    public void setBrightness(int brightness) {
        jp.ngt.ngtlib.renderer.GLHelper.setBrightness(brightness);
    }

    public int[] getRailBrightness(net.minecraft.world.level.Level level, int x, int y, int z, float[][] positions) {
        return getRailBrightness(level, new net.minecraft.core.BlockPos(x, y, z), positions);
    }

    /** currentrendering rail index (0= , 1..=subRails) */
    public int currentRailIndex;

    /** for: renderStaticParts rendering RailMap */
    public jp.ngt.rtm.rail.util.RailMap renderMapOverride;

    /** model group (renderKey calculate script ) */
    public String[] getAllObjNames() {
        ModelObject mo = this.getModelObject();
        if (mo == null || mo.model == null) {
            return new String[0];
        }
        return mo.model.getGroupObjects().stream()
                .map(g -> g.name)
                .toArray(String[]::new);
    }

    /** railrendering ( RailPosition block count) */
    public double[] getRailRenderOrigin(Object tileObj) {
        if (!(tileObj instanceof jp.ngt.rtm.rail.TileEntityLargeRailCore core)) {
            return new double[]{0.0D, 0.0D, 0.0D};
        }
        jp.ngt.rtm.rail.util.RailPosition[] rps = core.getRailPositions();
        if (rps == null || rps.length == 0 || rps[0] == null) {
            return new double[]{0.0D, 0.0D, 0.0D};
        }
        jp.ngt.rtm.rail.util.RailPosition rp = rps[0];
        return new double[]{
            rp.posX - (double) rp.blockX,
            rp.posY - (double) rp.blockY - 0.0625D,
            rp.posZ - (double) rp.blockZ
        };
    }

    public boolean isSwitchRail(Object tile) {
        return tile instanceof TileEntityLargeRailSwitchCore;
    }

    public void renderRailStatic(TileEntityLargeRailCore tile, double x, double y, double z, float partialTicks, int pass) {
        if (ScriptUtil.hasFunction(this.script, "renderRailStatic")) {
            ScriptUtil.doScriptFunction(this.script, "renderRailStatic", tile, x, y, z, partialTicks, pass);
        }
    }

    public void renderRailDynamic(TileEntityLargeRailCore tile, double x, double y, double z, float partialTicks, int pass) {
        if (ScriptUtil.hasFunction(this.script, "renderRailDynamic")) {
            ScriptUtil.doScriptFunction(this.script, "renderRailDynamic", tile, x, y, z, partialTicks, pass);
        }
    }

    /** 毎フレームの描画 (renderRailDynamic) を持つか */
    public boolean hasDynamicParts() {
        return ScriptUtil.hasFunction(this.script, "renderRailDynamic");
    }

    /** object rendering ( ) */
    public boolean shouldRenderObject(TileEntityLargeRailCore tile, String objName, double len, double pos) {
        if (this.script == null) {
            return true;
        }
        Object result = ScriptUtil.doScriptIgnoreError(this.script, "shouldRenderObject", tile, objName, len, pos);
        if (result instanceof Boolean b) {
            return b;
        }
        return true;
    }

    /** rendering model object list (renderStaticParts for) */
    public java.util.Set<String> modelGroupNames = java.util.Set.of();

    /** defaultrailrendering renderer.renderStaticParts(tileEnt */
    /** renderRailMapStatic (GLRecorder ) */
    public void renderRailMapStatic(Object tileObj, Object railMapObj, int max, int startIndex, int endIndex, Parts... pArray) {
        if (!(tileObj instanceof jp.ngt.rtm.rail.TileEntityLargeRailSwitchCore tileEntity)
                || !(railMapObj instanceof jp.ngt.rtm.rail.util.RailMap rm)) {
            return;
        }
        jp.ngt.ngtlib.renderer.GLRecorder rec = jp.ngt.ngtlib.renderer.GLRecorder.active();
        if (rec == null || max < 1) {
            return;
        }
        double[] origPos = rm.getRailPos(max, 0);
        double origHeight = rm.getRailHeight(max, 0);
        // 呼び出し側 (スクリプト) が先にレール全体の始点へ移動しているので、始点からの差分だけを足す。
        double[] origin = this.getRailWorldRenderOrigin(tileEntity);
        float moveX = (float) (origPos[1] - origin[0]);
        float moveZ = (float) (origPos[0] - origin[1]);
        net.minecraft.world.level.Level level = tileEntity.getLevel();
        int brightnessY = tileEntity.getBlockPos().getY();

        for (int i = startIndex; i <= endIndex; i++) {
            double[] p1 = rm.getRailPos(max, i);
            double h = rm.getRailHeight(max, i);
            float x0 = moveX + (float) (p1[1] - origPos[1]);
            float y0 = (float) (h - origHeight);
            float z0 = moveZ + (float) (p1[0] - origPos[0]);
            float yaw = rm.getRailRotation(max, i);
            float pitch = rm.getRailPitch(max, i);
            this.setBrightness(this.getBrightness(level, net.minecraft.util.Mth.floor(p1[1]), brightnessY,
                net.minecraft.util.Mth.floor(p1[0])));
            rec.push();
            rec.translate(x0, y0, z0);
            rec.rotate(yaw, 0.0F, 1.0F, 0.0F);
            rec.rotate(-pitch, 1.0F, 0.0F, 0.0F);
            for (Parts parts : pArray) {
                if (parts != null) {
                    parts.render(this);
                }
            }
            rec.pop();
        }
    }

    /** rail 1 brightness rail up (MutableBlockPos 再利用版) */
    private static int sampleBrightness(net.minecraft.world.level.Level level,
                                        net.minecraft.core.BlockPos.MutableBlockPos sp,
                                        double wx, double wy, double wz) {
        if (level == null) {
            return 0;
        }
        int bx = net.minecraft.util.Mth.floor(wx);
        int by = net.minecraft.util.Mth.floor(wy + 0.25D);
        int bz = net.minecraft.util.Mth.floor(wz);
        sp.set(bx, by, bz);
        int light = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, sp);
        if (light == 0) {
            sp.setY(by + 1);
            light = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, sp);
        }
        if (light == 0) {
            sp.setY(by + 2);
            light = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, sp);
        }
        return light;
    }

    public static int sampleBrightness(net.minecraft.world.level.Level level, double x, double y, double z) {
        return sampleBrightness(level, new net.minecraft.core.BlockPos.MutableBlockPos(), x, y, z);
    }

    /** RailPartsRendererBase.createRailPos */
    public float[][] createRailPos(TileEntityLargeRailCore tile) {
        jp.ngt.rtm.rail.util.RailMap[] rms = tile.getAllRailMaps();
        if (rms == null || rms.length == 0) {
            return null;
        }
        double[] origin = this.getRailWorldRenderOrigin(tile);
        java.util.List<float[]> list = new java.util.ArrayList<>();
        for (jp.ngt.rtm.rail.util.RailMap rm : rms) {
            if (rm == null) {
                continue;
            }
            int max=LegacyRailSampling.split(rm.getLength(),tile.getRailRenderMinimumSplit());
            if(max<1) continue;
            double[] stPoint = rm.getRailPos(max, 0);
            double startH = rm.getStartRP().posY;
            float moveX = (float) (stPoint[1] - origin[0]);
            float moveZ = (float) (stPoint[0] - origin[1]);
            for (int i = 0; i <= LegacyRailSampling.lastIndex(max,tile.getRailRenderEndOffset()); ++i) {
                double[] cur = rm.getRailPos(max, i);
                list.add(new float[]{
                    moveX + (float) (cur[1] - stPoint[1]),
                    (float) (rm.getRailHeight(max, i) - startH),
                    moveZ + (float) (cur[0] - stPoint[0]),
                    rm.getRailRotation(max, i),
                    -rm.getRailPitch(max, i),
                    rm.getCant(max, i)});
            }
        }
        return list.isEmpty() ? null : list.toArray(new float[0][]);
    }

    /** getRailBrightness position brightness */
    public static int[] getRailBrightness(net.minecraft.world.level.Level level,
                                          net.minecraft.core.BlockPos origin, float[][] rp) {
        int[] out = new int[rp.length];
        if (level == null) {
            return out;
        }
        for (int i = 0; i < rp.length; i++) {
            int x = origin.getX() + net.minecraft.util.Mth.floor(rp[i][0]);
            int y = origin.getY() + net.minecraft.util.Mth.floor(rp[i][1]);
            int z = origin.getZ() + net.minecraft.util.Mth.floor(rp[i][2]);
            out[i] = brightnessAt(level, x, y, z);
        }
        return out;
    }

    /** getBrightness: 0 1 up */
    private static int brightnessAt(net.minecraft.world.level.Level level, int x, int y, int z) {
        net.minecraft.core.BlockPos p = new net.minecraft.core.BlockPos(x, y, z);
        int b = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, p);
        if (b <= 0) {
            b = net.minecraft.client.renderer.LevelRenderer.getLightColor(level, p.above());
        }
        return b;
    }

    /** KaizPatchX createStaticRenderKey */
    public static int createStaticRenderKey(float[][] fa, int[] brightness, int modelKey) {
        int key = 31 * java.util.Arrays.deepHashCode(fa) + java.util.Arrays.hashCode(brightness);
        return 31 * key + modelKey;
    }

    public void renderStaticParts(Object tileObj, double x, double y, double z) {
        if (!(tileObj instanceof TileEntityLargeRailCore tile)) {
            return;
        }
        jp.ngt.ngtlib.renderer.GLRecorder rec = jp.ngt.ngtlib.renderer.GLRecorder.active();
        if (rec == null) {
            return;
        }
        // ★original createRailPos same RailMap 1 call
        jp.ngt.rtm.rail.util.RailMap[] maps;
        if (this.renderMapOverride != null) {
            maps = new jp.ngt.rtm.rail.util.RailMap[]{this.renderMapOverride};
        } else {
            maps = tile.getAllRailMaps();
            if (maps == null || maps.length == 0) {
                jp.ngt.rtm.rail.util.RailMap single = tile.getRailMap(null);
                if (single == null) {
                    return;
                }
                maps = new jp.ngt.rtm.rail.util.RailMap[]{single};
            }
        }
        net.minecraft.core.BlockPos origin = tile.getBlockPos();
        net.minecraft.world.level.Level level = tile.getLevel();
        net.minecraft.core.BlockPos.MutableBlockPos mutablePos = new net.minecraft.core.BlockPos.MutableBlockPos();
        boolean startCap = tile.shouldRenderRailStartCap();
        boolean endCap = tile.shouldRenderRailEndCap();
        int minSplit = tile.getRailRenderMinimumSplit();
        int endOffset = tile.getRailRenderEndOffset();

        int logicalCount = 0;
        for (var map : maps) if (map != null) {
            int split = LegacyRailSampling.split(map.getLength(), minSplit);
            if (split > 0) logicalCount += LegacyRailSampling.lastIndex(split, endOffset) + 1;
        }
        if (logicalCount <= 0) {
            return;
        }

        // スクリプト無しの場合は中間セグメントの許可グループ集合を事前計算して使い回す
        java.util.Set<String> plainMiddleAllowed = null;
        if (this.script == null) {
            java.util.Set<String> mid = new java.util.LinkedHashSet<>();
            for (String name : this.modelGroupNames) {
                if (!name.startsWith("side")) {
                    mid.add(name.trim().toLowerCase(java.util.Locale.ROOT));
                }
            }
            plainMiddleAllowed = mid;
        }

        int logicalIndex = 0;
        for (jp.ngt.rtm.rail.util.RailMap map : maps) {
            if (map == null) {
                continue;
            }
            double length = map.getLength();
            int max = LegacyRailSampling.split(length, minSplit);
            if (max < 1) continue;
            int lastIdx = LegacyRailSampling.lastIndex(max, endOffset);
            for (int i = 0; i <= lastIdx; i++, logicalIndex++) {
                java.util.Set<String> allowed;
                if (plainMiddleAllowed != null && logicalIndex > 0 && logicalIndex < logicalCount - 1) {
                    allowed = plainMiddleAllowed;
                } else {
                    allowed = new java.util.LinkedHashSet<>();
                    for (String name : this.modelGroupNames) {
                        if (LegacyRailSampling.crossSection(name, logicalIndex, logicalCount, startCap, endCap)
                                && this.shouldRenderObject(tile, name, logicalCount, logicalIndex)) {
                            allowed.add(name.trim().toLowerCase(java.util.Locale.ROOT));
                        }
                    }
                }
                if (allowed.isEmpty()) {
                    continue;
                }
                double[] p1 = map.getRailPos(max, i);
                double h = map.getRailHeight(max, i);
                float yaw = map.getRailYaw(max, i);
                float pitch = map.getRailPitch(max, i);
                float roll = map.getRailRoll(max, i);

                // rendering blockPos x/y/z script set
                float relX = (float) (x + p1[1] - origin.getX());
                float relY = (float) (y + h - origin.getY() - 0.0625D);
                float relZ = (float) (z + p1[0] - origin.getZ());

                double lightX = origin.getX() + relX, lightY = origin.getY() + relY, lightZ = origin.getZ() + relZ;
                rec.sampledBrightness(sampleBrightness(level, mutablePos, lightX, lightY, lightZ), lightX, lightY, lightZ);
                rec.push();
                rec.translate(relX, relY, relZ);
                rec.rotate(yaw, 0.0F, 1.0F, 0.0F);
                rec.rotate(-pitch, 1.0F, 0.0F, 0.0F);
                rec.rotate(roll, 0.0F, 0.0F, 1.0F);
                rec.renderGroups(jp.ngt.ngtlib.renderer.GLRecorder.sharedNames(allowed));
                rec.pop();
            }
        }
    }
}
