package jp.ngt.mccompat.gui;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.render.LegacyOverlay;
import jp.ngt.mccompat.Gui;
import jp.ngt.mccompat.ItemStackCompat;
import jp.ngt.mccompat.Minecraft;
import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.mccompat.input.Keyboard;
import jp.ngt.mccompat.input.Mouse;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 旧 GuiScreen。スクリプトも継承する */
public class GuiScreen extends Screen implements GuiDraw, jp.ngt.mccompat.client.LegacyCallbacks.YesNo {
    /** optionsBackground */
    public static final ResourceLocation field_110325_k = new ResourceLocation("textures/gui/options_background.png");

    /** mc */
    public final Minecraft field_146297_k = Minecraft.func_71410_x();
    /** fontRendererObj */
    public final Minecraft.FontRendererCompat field_146289_q = this.field_146297_k.field_71466_p;
    /** buttonList, labelList */
    public final List<Object> field_146292_n = new ArrayList<>(), field_146293_o = new ArrayList<>();
    /** allowUserInput */
    public boolean field_146291_p;
    /** zLevel */
    public float field_73735_i;

    /** 押したままのボタン */
    private GuiButton pressed;
    private int eventButton = -1;
    private long clickedAt;
    private final Set<Integer> down = new HashSet<>();
    /** 文字を待っているキー。無ければ -1 */
    private int waiting = -1;

    public GuiScreen() {
        super(Component.empty());
    }

    public int getField_146294_l() { return this.width; }

    public void setField_146294_l(int value) { this.width = value; }

    public int getField_146295_m() { return this.height; }

    public void setField_146295_m(int value) { this.height = value; }

    @Override
    public float depth() {
        return this.field_73735_i;
    }

    // ---- 上書きされる物

    /** initGui */
    public void func_73866_w_() {
    }

    /** drawScreen */
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        for (int i = 0; i < this.field_146292_n.size(); i++) {
            if (this.field_146292_n.get(i) instanceof GuiButton button) {
                button.func_146112_a(this.field_146297_k, mouseX, mouseY);
            }
        }
        for (int i = 0; i < this.field_146293_o.size(); i++) {
            if (this.field_146293_o.get(i) instanceof GuiLabel label) {
                label.func_146159_a(this.field_146297_k, mouseX, mouseY);
            }
        }
    }

    /** keyTyped */
    public void func_73869_a(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            this.minecraft.setScreen(null);
        }
    }

    /** mouseClicked */
    public void func_73864_a(int x, int y, int button) {
        if (button != 0) {
            return;
        }
        for (int i = 0; i < this.field_146292_n.size(); i++) {
            if (this.field_146292_n.get(i) instanceof GuiButton hit && hit.func_146116_c(this.field_146297_k, x, y)) {
                this.pressed = hit;
                hit.func_146113_a(this.field_146297_k.func_147118_V());
                this.func_146284_a(hit);
            }
        }
    }

    /** mouseMovedOrUp */
    public void func_146286_b(int x, int y, int button) {
        if (this.pressed != null && button == 0) {
            this.pressed.func_146118_a(x, y);
            this.pressed = null;
        }
    }

    /** mouseClickMove */
    public void func_146273_a(int x, int y, int button, long time) {
    }

    /** actionPerformed */
    public void func_146284_a(GuiButton button) {
    }

    /** updateScreen */
    public void func_73876_c() {
    }

    /** onGuiClosed */
    public void func_146281_b() {
    }

    /** doesGuiPauseGame */
    public boolean func_73868_f() {
        return true;
    }

    /** confirmClicked */
    public void func_73878_a(boolean result, int id) {
    }

    /** handleMouseInput */
    public void func_146274_d() {
        int x = Mouse.getEventX() * this.width / Math.max(this.field_146297_k.field_71443_c, 1);
        int y = this.height - Mouse.getEventY() * this.height / Math.max(this.field_146297_k.field_71440_d, 1) - 1;
        int button = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            this.eventButton = button;
            this.clickedAt = System.currentTimeMillis();
            this.func_73864_a(x, y, button);
        } else if (button != -1) {
            this.eventButton = -1;
            this.func_146286_b(x, y, button);
        } else if (this.eventButton != -1 && this.clickedAt > 0L) {
            this.func_146273_a(x, y, this.eventButton, System.currentTimeMillis() - this.clickedAt);
        }
    }

    /** handleKeyboardInput */
    public void func_146282_l() {
        if (Keyboard.getEventKeyState()) {
            this.func_73869_a(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        }
    }

    // ---- 呼ぶ物

    /** setWorldAndResolution */
    public void func_146280_a(Object minecraft, int width, int height) {
        this.init(net.minecraft.client.Minecraft.getInstance(), width, height);
    }

    /** drawDefaultBackground */
    public void func_146276_q_() {
        this.func_146270_b(0);
    }

    /** drawWorldBackground */
    public void func_146270_b(int tint) {
        if (this.minecraft.level == null) {
            this.func_146278_c(tint);
        } else {
            this.func_73733_a(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        }
    }

    /** drawBackground */
    public void func_146278_c(int tint) {
        NGTUtilClient.bindTexture(field_110325_k);
        GL11Facade.glColor4f(0.25D, 0.25D, 0.25D, 1.0D);
        GuiDraw.quad(0, 0, this.width, this.height, 0, 0, tint, this.width / 32.0D, this.height / 32.0D + tint);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
    }

    /** drawHoveringText */
    public void func_146283_a(List<?> lines, int x, int y) {
        this.drawHoveringText(lines, x, y, this.field_146289_q);
    }

    public void drawHoveringText(List<?> lines, int x, int y, Object font) {
        this.tooltip(lines, x, y, this.width, this.height);
    }

    /** drawCreativeTabHoveringText */
    public void func_146279_a(String text, int x, int y) {
        this.func_146283_a(List.of(text), x, y);
    }

    /** renderToolTip */
    public void func_146285_a(Object item, int x, int y) {
        ItemStack stack = ItemStackCompat.unwrap(item);
        if (stack != null && !stack.isEmpty()) {
            this.func_146283_a(getTooltipFromItem(this.minecraft, stack).stream().map(Component::getString).toList(), x, y);
        }
    }

    /** drawRect */
    public void drawRect(int left, int top, int right, int bottom, int color) {
        Gui.func_73734_a(left, top, right, bottom, color);
    }

    /** isCtrlKeyDown */
    public static boolean func_146271_m() { return hasControlDown(); }

    /** isShiftKeyDown */
    public static boolean func_146272_n() { return hasShiftDown(); }

    /** isAltKeyDown */
    public static boolean func_175283_s() { return hasAltDown(); }

    /** getClipboardString */
    public static String func_146277_j() {
        return net.minecraft.client.Minecraft.getInstance().keyboardHandler.getClipboard();
    }

    /** setClipboardString */
    public static void func_146275_d(String text) {
        if (!text.isEmpty()) {
            net.minecraft.client.Minecraft.getInstance().keyboardHandler.setClipboard(text);
        }
    }

    // ---- 今の画面から旧い形へ

    /** 失敗したら閉じる */
    private void run(Runnable body) {
        try {
            body.run();
        } catch (RuntimeException | LinkageError broken) {
            RealTrainModUnofficial.LOGGER.error("[RTMU] 画面 {} を閉じます", this.getClass().getName(), broken);
            if (this.minecraft != null && this.minecraft.screen == this) {
                this.minecraft.setScreen(null);
            }
        }
    }

    @Override
    protected void init() {
        Minecraft.refresh();
        this.field_146292_n.clear();
        this.field_146293_o.clear();
        this.run(this::func_73866_w_);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft.refresh();
        this.run(() -> LegacyOverlay.gui(graphics, () -> this.func_73863_a(mouseX, mouseY, partialTick)));
    }

    @Override
    public void tick() {
        this.flushKey();
        this.run(this::func_73876_c);
    }

    @Override
    public void removed() {
        this.run(this::func_146281_b);
    }

    @Override
    public boolean isPauseScreen() {
        return this.func_73868_f();
    }

    private void mouse(int button, boolean state, int wheel) {
        Minecraft.refresh();
        Mouse.event(button, state, wheel);
        this.run(this::func_146274_d);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        this.mouse(button, true, 0);
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        this.mouse(button, false, 0);
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) {
        this.mouse(-1, false, 0);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        // mouseMoved が先に来ている
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        int wheel = Mouse.wheel(dy);
        if (wheel != 0) {
            this.mouse(-1, false, wheel);
        }
        return true;
    }

    private void key(char c, int key, boolean state) {
        Keyboard.event(c, key, state);
        this.run(this::func_146282_l);
    }

    /** 文字が来なかったキー */
    private void flushKey() {
        if (this.waiting >= 0) {
            int key = this.waiting;
            this.waiting = -1;
            this.key((char) 0, key, true);
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        this.flushKey();
        if (!this.down.add(key) && !Keyboard.areRepeatEventsEnabled()) {
            return true;
        }
        int code = Keyboard.fromGlfw(key);
        boolean control = (modifiers & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0;
        if (control && key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) {
            this.key((char) (key - GLFW.GLFW_KEY_A + 1), code, true);
        } else if (key == GLFW.GLFW_KEY_SPACE || GLFW.glfwGetKeyName(key, scan) != null) {
            this.waiting = code;
        } else {
            this.key(switch (key) {
                case GLFW.GLFW_KEY_ESCAPE -> (char) 27;
                case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> '\r';
                case GLFW.GLFW_KEY_BACKSPACE -> '\b';
                case GLFW.GLFW_KEY_TAB -> '\t';
                default -> (char) 0;
            }, code, true);
        }
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scan, int modifiers) {
        this.flushKey();
        this.down.remove(key);
        this.key((char) 0, Keyboard.fromGlfw(key), false);
        return true;
    }

    @Override
    public boolean charTyped(char c, int modifiers) {
        int key = Math.max(this.waiting, 0);
        boolean repeated = this.waiting < 0 && !Keyboard.areRepeatEventsEnabled() && !this.down.isEmpty();
        this.waiting = -1;
        if (!repeated) {
            this.key(c, key, true);
        }
        return true;
    }

    private boolean focus;

    /** setFocused, isFocused */
    public void func_193975_a(boolean value) { this.focus = value; }

    public boolean func_193976_p() { return this.focus; }

    /** setGuiSize, onResize */
    public void func_183500_a(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void func_175273_b(Object minecraft, int width, int height) { this.func_146280_a(minecraft, width, height); }

    /** handleInput。入力は今の画面が渡す */
    public void func_146269_k() { }

    /** handleComponentClick */
    public boolean func_175276_a(net.minecraft.network.chat.Component text) { return text != null && this.handleComponentClicked(text.getStyle()); }

    /** sendChatMessage */
    public void func_175275_f(String text) { this.func_175281_b(text, true); }

    public void func_175281_b(String text, boolean remember) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (remember) {
            mc.gui.getChat().addRecentChat(text);
        }
        if (mc.getConnection() == null) {
            return;
        }
        if (text.startsWith("/")) {
            mc.getConnection().sendCommand(text.substring(1));
        } else {
            mc.getConnection().sendChat(text);
        }
    }

    /** isKeyComboCtrlX, V, C, A */
    private static boolean combo(int key, int wanted) { return key == wanted && hasControlDown() && !hasShiftDown() && !hasAltDown(); }

    public static boolean func_175277_d(int key) { return combo(key, 45); }

    public static boolean func_175279_e(int key) { return combo(key, 47); }

    public static boolean func_175280_f(int key) { return combo(key, 46); }

    public static boolean func_175278_g(int key) { return combo(key, 30); }
}
