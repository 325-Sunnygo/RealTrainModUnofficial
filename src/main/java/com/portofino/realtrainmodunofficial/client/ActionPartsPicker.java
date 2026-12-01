package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.ngtlib.io.ScriptUtil;
import jp.ngt.rtm.render.ActionParts;
import jp.ngt.rtm.render.ActionType;
import jp.ngt.rtm.render.Parts;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import javax.script.ScriptEngine;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** PartsRenderer ActionParts (PICK path + onRi */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class ActionPartsPicker {

    private static final class Context {
        final ActionPartsHost host;
        final List<ActionParts> parts;

        Context(ActionPartsHost host, List<ActionParts> parts) {
            this.host = host;
            this.parts = parts;
        }
    }

    private static final Map<Object, Context> CONTEXTS =
        Collections.synchronizedMap(new WeakHashMap<>());

    private static Object hoveredEntity;
    private static int hoveredId = -1;

    private static Object activeEntity;
    private static ActionParts activeParts;
    private static boolean dragging;
    private static double dragStart;

    /** frame front ( multiple distance ) */
    private static Object bestEntity;
    private static int bestId = -1;
    private static double bestDistSq = Double.MAX_VALUE;

    /** (entity/block) distance */
    private static final double MAX_PICK_DISTANCE = 8.0D;

    /** frame rendering object #setHoveredId … */
    @SubscribeEvent
    public static void onRenderFramePre(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
        bestEntity = null;
        bestId = -1;
        bestDistSq = Double.MAX_VALUE;
        hoveredEntity = null;
        hoveredId = -1;
    }

    private ActionPartsPicker() {
    }

    /** player vehicle ( train) */
    private static Object riddenVehicle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return null;
        }
        Object v = mc.player.getVehicle();
        if (v instanceof com.portofino.realtrainmodunofficial.entity.TrainSeatEntity seat) {
            return seat.getTrain();
        }
        return v;
    }

    /** rendering call: ActionParts list (ID ) */
    public static void record(Object entity, Matrix4f ignoredLocalToCamera, ActionPartsHost host) {
        if (entity == null || host == null) {
            return;
        }
        List<Parts> targets = host.getTargetsList();
        if (targets == null || targets.isEmpty()) {
            CONTEXTS.remove(entity);
            return;
        }
        List<ActionParts> parts = new ArrayList<>(targets.size());
        for (Parts p : targets) {
            if (p instanceof ActionParts ap) {
                parts.add(ap);
            }
        }
        if (parts.isEmpty()) {
            CONTEXTS.remove(entity);
            return;
        }
        CONTEXTS.put(entity, new Context(host, parts));
    }

    /** object ActionParts color */
    public static boolean shouldCapture(Object entity, ActionPartsHost host) {
        if (entity == null || host == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return false;
        }
        List<Parts> targets = host.getTargetsList();
        if (targets == null) {
            return false;
        }
        boolean hasActionParts = false;
        for (Parts p : targets) {
            if (p instanceof ActionParts) {
                hasActionParts = true;
                break;
            }
        }
        if (!hasActionParts) {
            return false;
        }
        Object ridden = riddenVehicle();
        if (ridden == entity) {
            return true;
        }
        // driving ( )
        if (ridden != null) {
            return false;
        }
        // ★ : front
        if (entity instanceof jp.ngt.rtm.entity.EntityInstalledObject
                || entity instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity) {
            return isNearAndInFront(mc, entity);
        }
        return false;
    }

    /** host ( block renderingcache fromcall) */
    public static boolean shouldCapture(Object entity) {
        Context ctx = CONTEXTS.get(entity);
        return ctx != null && shouldCapture(entity, ctx.host);
    }

    /** host return (color start ) */
    public static ActionPartsHost hostOf(Object entity) {
        Context ctx = CONTEXTS.get(entity);
        return ctx == null ? null : ctx.host;
    }

    /** player front ( 60 inner) */
    private static boolean isNearAndInFront(Minecraft mc, Object entity) {
        net.minecraft.world.phys.Vec3 target = centerOf(entity);
        if (target == null || mc.player == null) {
            return false;
        }
        net.minecraft.world.phys.Vec3 eye = mc.player.getEyePosition();
        net.minecraft.world.phys.Vec3 to = target.subtract(eye);
        double dist = to.length();
        if (dist > MAX_PICK_DISTANCE) {
            return false;
        }
        if (dist < 1.0E-4D) {
            return true;
        }
        return to.scale(1.0D / dist).dot(mc.player.getViewVector(1.0F)) > 0.5D;
    }

    /** entity/block coordinates ( null) */
    private static net.minecraft.world.phys.Vec3 centerOf(Object entity) {
        if (entity instanceof net.minecraft.world.entity.Entity e) {
            return new net.minecraft.world.phys.Vec3(
                e.getX(), e.getY() + e.getBbHeight() * 0.5D, e.getZ());
        }
        if (entity instanceof net.minecraft.world.level.block.entity.BlockEntity be) {
            net.minecraft.core.BlockPos p = be.getBlockPos();
            return new net.minecraft.world.phys.Vec3(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D);
        }
        return null;
    }

    /** player from to distance */
    private static double candidateDistanceSq(Object entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return Double.MAX_VALUE;
        }
        net.minecraft.world.phys.Vec3 target = centerOf(entity);
        if (target == null) {
            return Double.MAX_VALUE;
        }
        return mc.player.getEyePosition().distanceToSqr(target);
    }

    /** color FBO result ( ID) reflect */
    public static void setHoveredId(Object entity, int id) {
        Context ctx = CONTEXTS.get(entity);
        if (ctx == null) {
            return;
        }
        ActionParts hit = null;
        if (id > 0) {
            for (ActionParts ap : ctx.parts) {
                if (ap.id == id) {
                    hit = ap;
                    break;
                }
            }
        }
        if (hit == null) {
            // : current down
            if (bestEntity == entity) {
                bestEntity = null;
                bestId = -1;
                bestDistSq = Double.MAX_VALUE;
                ctx.host.setHoveredParts(entity, null);
                hoveredEntity = null;
                hoveredId = -1;
            }
            return;
        }
        double distSq = candidateDistanceSq(entity);
        if (distSq > bestDistSq) {
            // already front
            ctx.host.setHoveredParts(entity, null);
            return;
        }
        if (bestEntity != null && bestEntity != entity) {
            Context prev = CONTEXTS.get(bestEntity);
            if (prev != null) {
                prev.host.setHoveredParts(bestEntity, null);
            }
        }
        bestEntity = entity;
        bestId = id;
        bestDistSq = distSq;
        hoveredEntity = entity;
        hoveredId = id;
        ctx.host.setHoveredParts(entity, hit);
    }

    /** color ActionParts ( null) */
    private static ActionParts currentHit(Context ctx) {
        if (hoveredEntity == null || hoveredId <= 0) {
            return null;
        }
        for (ActionParts ap : ctx.parts) {
            if (ap.id == hoveredId) {
                return ap;
            }
        }
        return null;
    }

    /** right onRightClick true */
    public static boolean onRightClick(Minecraft mc) {
        if (mc.player == null) {
            return false;
        }
        // driving frontframe
        Object target = hoveredEntity;
        if (target == null) {
            return false;
        }
        Context ctx = CONTEXTS.get(target);
        if (ctx == null) {
            return false;
        }
        ActionParts hit = currentHit(ctx);
        if (hit == null) {
            return false;
        }
        activeEntity = target;
        activeParts = hit;
        dragStart = hit.behavior == ActionType.DRAG_Y ? mc.mouseHandler.ypos() : mc.mouseHandler.xpos();
        if (hit.behavior == ActionType.TOGGLE) {
            dragging = false;
            dispatch(ctx.host, "onRightClick", target, hit);
        } else {
            // DRAG_X / DRAG_Y: original down onRightClick (onRi…
            dragging = true;
        }
        return true;
    }

    /** client tick: down onRightDrag */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (activeParts == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            clear();
            return;
        }
        long window = mc.getWindow().getWindow();
        boolean rightDown =
            GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (!rightDown || !dragging || activeEntity == null || CONTEXTS.get(activeEntity) == null) {
            clear();
            return;
        }
        double x = mc.mouseHandler.xpos();
        double y = mc.mouseHandler.ypos();
        int move = activeParts.behavior == ActionType.DRAG_Y ? (int) (y - dragStart) : (int) (x - dragStart);
        if (move == 0) {
            return;
        }
        Context ctx = CONTEXTS.get(activeEntity);
        if (ctx == null) {
            clear();
            return;
        }
        dispatch(ctx.host, "onRightDrag", activeEntity, activeParts, move);
    }

    private static void clear() {
        activeEntity = null;
        activeParts = null;
        dragging = false;
    }

    private static void dispatch(ActionPartsHost host, String func, Object... args) {
        ScriptEngine se = host.getScript();
        if (se == null) {
            return;
        }
        try {
            ScriptUtil.doScriptFunction(se, func, args);
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            if (!(cause instanceof NoSuchMethodException)) {
                RealTrainModUnofficial.LOGGER.debug("[RTMU] ActionParts {} failed: {}", func, cause.toString());
            }
        }
    }
}
