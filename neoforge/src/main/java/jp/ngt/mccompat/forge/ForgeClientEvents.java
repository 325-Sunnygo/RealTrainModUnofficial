package jp.ngt.mccompat.forge;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import jp.ngt.mccompat.client.ScaledResolutionCompat;
import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.mccompat.input.Keyboard;
import jp.ngt.mccompat.input.Mouse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.glfw.GLFW;

import java.util.function.Function;

/** 画面側の旧イベント */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    private static float partialTicks() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();
        var queue = jp.ngt.ngtlib.event.TickProcessQueue.getInstance(Side.CLIENT);
        if (minecraft.level != null && !queue.isEmpty()) {
            queue.onTick(minecraft.level);
        }
        for (TickEvent.Phase phase : TickEvent.Phase.values()) {
            ForgeEvents.post(TickEvent.ClientTickEvent.class, () -> new TickEvent.ClientTickEvent(phase));
            if (minecraft.player != null) {
                ForgeEvents.post(TickEvent.PlayerTickEvent.class, () -> new TickEvent.PlayerTickEvent(phase, minecraft.player));
            }
        }
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre event) {
        for (TickEvent.Phase phase : TickEvent.Phase.values()) {
            ForgeEvents.post(TickEvent.RenderTickEvent.class, () -> new TickEvent.RenderTickEvent(phase, partialTicks()));
        }
    }

    /** 画面が出ている間は画面だけが受け取る */
    private static boolean playing() {
        var screen = Minecraft.getInstance().screen;
        return screen == null || screen instanceof GuiScreen legacy && legacy.field_146291_p;
    }

    @SubscribeEvent
    public static void onInput(net.neoforged.neoforge.client.event.InputEvent.Key event) {
        if (playing()) {
            Keyboard.event((char) 0, Keyboard.fromGlfw(event.getKey()), event.getAction() != GLFW.GLFW_RELEASE);
            ForgeEvents.post(InputEvent.KeyInputEvent.class, InputEvent.KeyInputEvent::new);
        }
    }

    /** 取り消されたら true */
    private static boolean mouse(int button, boolean state, int wheel) {
        if (!playing()) {
            return false;
        }
        Mouse.event(button, state, wheel);
        if (MinecraftForge.EVENT_BUS.listens(MouseEvent.class)
                && MinecraftForge.EVENT_BUS.post(new MouseEvent(Mouse.getEventX(), Mouse.getEventY(), button, state, wheel))) {
            return true;
        }
        ForgeEvents.post(InputEvent.MouseInputEvent.class, InputEvent.MouseInputEvent::new);
        return false;
    }

    @SubscribeEvent
    public static void onMouse(net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre event) {
        if (mouse(event.getButton(), event.getAction() != GLFW.GLFW_RELEASE, 0)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onWheel(net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent event) {
        int wheel = Mouse.wheel(event.getScrollDeltaY());
        if (wheel != 0 && mouse(-1, false, wheel)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onWorld(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL && MinecraftForge.EVENT_BUS.listens(RenderWorldLastEvent.class)) {
            LegacyOverlay.world(event.getPoseStack(), () ->
                MinecraftForge.EVENT_BUS.post(new RenderWorldLastEvent(Minecraft.getInstance().levelRenderer, partialTicks())));
        }
    }

    @SubscribeEvent
    public static void onGui(RenderGuiEvent.Pre event) {
        overlay(event.getGuiGraphics(), RenderGameOverlayEvent.Pre.class, parent ->
            new RenderGameOverlayEvent[]{new RenderGameOverlayEvent.Pre(parent, RenderGameOverlayEvent.ElementType.ALL)});
    }

    @SubscribeEvent
    public static void onGui(RenderGuiEvent.Post event) {
        overlay(event.getGuiGraphics(), RenderGameOverlayEvent.Post.class, parent -> {
            var types = RenderGameOverlayEvent.ElementType.values();
            var events = new RenderGameOverlayEvent[types.length];
            // ALL は最後
            for (int i = 0; i < types.length; i++) {
                events[i] = new RenderGameOverlayEvent.Post(parent, types[(i + 1) % types.length]);
            }
            return events;
        });
    }

    private static void overlay(GuiGraphics graphics, Class<? extends RenderGameOverlayEvent> type,
                                Function<RenderGameOverlayEvent, RenderGameOverlayEvent[]> events) {
        if (!MinecraftForge.EVENT_BUS.listens(type)) {
            return;
        }
        var mouse = Minecraft.getInstance().mouseHandler;
        var window = Minecraft.getInstance().getWindow();
        var parent = new RenderGameOverlayEvent(partialTicks(), new ScaledResolutionCompat(null),
            (int) (mouse.xpos() / window.getGuiScale()), (int) (mouse.ypos() / window.getGuiScale()));
        LegacyOverlay.gui(graphics, () -> {
            for (RenderGameOverlayEvent event : events.apply(parent)) {
                MinecraftForge.EVENT_BUS.post(event);
            }
        });
    }
}
