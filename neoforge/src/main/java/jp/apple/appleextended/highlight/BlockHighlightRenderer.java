package jp.apple.appleextended.highlight;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/** 持った物に合うブロックに枠を出す。探すのは 10 tick に 1 回 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class BlockHighlightRenderer {
    private static final int SCAN_RADIUS = 16, INTERVAL = 10;

    private record Found(HighlightEntry entry, List<AABB> boxes) {
    }

    private static final List<Found> FOUND = new ArrayList<>();

    private BlockHighlightRenderer() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            FOUND.clear();
            return;
        }
        if (player.tickCount % INTERVAL != 0) {
            return;
        }
        FOUND.clear();
        if (player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) {
            return;
        }
        for (HighlightEntry entry : HighlightRegistry.getEntries()) {
            if (matches(entry, player.getMainHandItem()) || matches(entry, player.getOffhandItem())) {
                List<AABB> boxes = scan(player, entry);
                if (!boxes.isEmpty()) {
                    FOUND.add(new Found(entry, boxes));
                }
            }
        }
    }

    private static boolean matches(HighlightEntry entry, net.minecraft.world.item.ItemStack stack) {
        return !stack.isEmpty() && entry.itemPredicate.test(stack);
    }

    private static List<AABB> scan(LocalPlayer player, HighlightEntry entry) {
        List<AABB> boxes = new ArrayList<>();
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SCAN_RADIUS, -SCAN_RADIUS, -SCAN_RADIUS), center.offset(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS))) {
            var state = player.level().getBlockState(pos);
            if (!state.isAir() && entry.blockPredicate.test(state.getBlock())) {
                var shape = state.getShape(player.level(), pos);
                boxes.add((shape.isEmpty() ? new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D) : shape.bounds()).move(pos));
            }
        }
        return boxes;
    }

    @SubscribeEvent
    public static void onWorld(RenderLevelStageEvent event) {
        if (FOUND.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        LegacyOverlay.world(event.getPoseStack(), () -> {
            GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
            GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
            GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
            GL11Facade.glDepthMask(false);
            GL11Facade.glEnable(GL11Facade.GL_BLEND);
            for (Found found : FOUND) {
                HighlightEntry entry = found.entry;
                GL11Facade.glLineWidth(entry.lineWidth);
                NGTTessellator tessellator = NGTTessellator.instance;
                tessellator.startDrawing(GL11Facade.GL_LINES);
                tessellator.setColorRGBA_F(entry.r, entry.g, entry.b, entry.a);
                for (AABB box : found.boxes) {
                    NGTRenderer.addFrame(tessellator, (float) (box.minX - camera.x), (float) (box.minY - camera.y), (float) (box.minZ - camera.z),
                        (float) box.getXsize(), (float) box.getYsize(), (float) box.getZsize());
                }
                tessellator.draw();
            }
        });
    }
}
