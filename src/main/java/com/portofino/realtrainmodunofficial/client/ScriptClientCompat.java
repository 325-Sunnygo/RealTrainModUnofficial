package com.portofino.realtrainmodunofficial.client;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** 1.12.2 RTM script(SuperRailBuilder3 render script… */
public final class ScriptClientCompat {

    /** currentrendering partialTick */
    public static volatile float currentRenderPartialTick = 1.0F;

    /** entity position(PoseStack ) */
    public double renderPosX(Object e) { return renderPos(e, 0); }
    public double renderPosY(Object e) { return renderPos(e, 1); }
    public double renderPosZ(Object e) { return renderPos(e, 2); }

    private double renderPos(Object e, int axis) {
        if (!(e instanceof net.minecraft.world.entity.Entity ent)) {
            return 0.0D;
        }
        try {
            float pt = currentRenderPartialTick;
            return switch (axis) {
                case 0 -> net.minecraft.util.Mth.lerp(pt, ent.xOld, ent.getX());
                case 1 -> net.minecraft.util.Mth.lerp(pt, ent.yOld, ent.getY());
                default -> net.minecraft.util.Mth.lerp(pt, ent.zOld, ent.getZ());
            };
        } catch (Throwable t) {
            return axis == 0 ? ent.getX() : (axis == 1 ? ent.getY() : ent.getZ());
        }
    }

    /** client player( null) */
    public Object getPlayer() {
        try {
            return Minecraft.getInstance().player;
        } catch (Throwable t) {
            return null;
        }
    }

    /** current (GUI) null */
    public Object getCurrentScreen() {
        try {
            return Minecraft.getInstance().screen;
        } catch (Throwable t) {
            return null;
        }
    }

    /** client ( null) */
    public Object getLevel() {
        try {
            return Minecraft.getInstance().level;
        } catch (Throwable t) {
            return null;
        }
    }

    /** player (SRB BlockUtil.getMOPFromPlayer … */
    public RaycastResult raycast(double distance) {
        try {
            Minecraft mc = Minecraft.getInstance();
            net.minecraft.world.entity.player.Player p = mc.player;
            if (p == null || mc.level == null) {
                return null;
            }
            // originalNGT(BlockUtil.getMOPFromPlayer) : partialTick=…
            net.minecraft.world.phys.Vec3 eye = p.getEyePosition(1.0F);
            net.minecraft.world.phys.Vec3 look = p.getViewVector(1.0F);
            net.minecraft.world.phys.Vec3 end = eye.add(look.x * distance, look.y * distance, look.z * distance);
            net.minecraft.world.phys.BlockHitResult hit = mc.level.clip(new net.minecraft.world.level.ClipContext(
                eye, end, net.minecraft.world.level.ClipContext.Block.OUTLINE,
                net.minecraft.world.level.ClipContext.Fluid.NONE, p));
            if (hit != null && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                net.minecraft.world.phys.Vec3 loc = hit.getLocation();
                net.minecraft.core.BlockPos bp = hit.getBlockPos();
                return new RaycastResult(true, loc.x, loc.y, loc.z, bp.getX(), bp.getY(), bp.getZ());
            }
            // block ( )then null
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** result (JS from hitVec/BlockPos ) */
    public static final class RaycastResult {
        private final boolean hit;
        private final double hitX, hitY, hitZ;
        private final int blockX, blockY, blockZ;
        RaycastResult(boolean hit, double hitX, double hitY, double hitZ, int blockX, int blockY, int blockZ) {
            this.hit = hit; this.hitX = hitX; this.hitY = hitY; this.hitZ = hitZ;
            this.blockX = blockX; this.blockY = blockY; this.blockZ = blockZ;
        }
        public boolean isHit() { return hit; }
        public double getHitX() { return hitX; }
        public double getHitY() { return hitY; }
        public double getHitZ() { return hitZ; }
        public int getBlockX() { return blockX; }
        public int getBlockY() { return blockY; }
        public int getBlockZ() { return blockZ; }
    }

    /** LWJGL2 Mouse.isButtonDown (0=left,1=right,2= ) */
    public boolean isMouseDown(int button) {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getWindow() == null) {
                return false;
            }
            return GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), button) == GLFW.GLFW_PRESS;
        } catch (Throwable t) {
            return false;
        }
    }

    /** current ( "en_us") RTM getLanguageManager … */
    public String getLanguageCode() {
        try {
            String code = Minecraft.getInstance().getLanguageManager().getSelected();
            return code == null ? "en_us" : code.toLowerCase(java.util.Locale.ROOT);
        } catch (Throwable t) {
            return "en_us";
        }
    }
}
