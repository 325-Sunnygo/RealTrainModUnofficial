package jp.ngt.rtm.gui;

import jp.ngt.mccompat.ResourceLocation;
import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.mccompat.gui.GuiTextField;
import jp.ngt.ngtlib.gui.GuiScreenCustom;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.ColorUtil;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.item.PaintProperty;
import jp.ngt.rtm.item.PaintProperty.EnumPaintType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 塗装ツールの設定 */
public class GuiPaintTool extends GuiScreenCustom {
    private static final ResourceLocation TEXTURE = new ResourceLocation("rtm", "textures/gui/paintTool.png");

    private final Player player;
    private final ItemStack item;
    private final PaintProperty property;
    private GuiTextField red, green, blue, hex, alpha, radius;

    public GuiPaintTool(Object player) {
        this.player = PlayerCompat.unwrap(player);
        this.item = this.player.getMainHandItem();
        this.property = PaintProperty.getProperty(this.item);
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        int half = this.width / 2, bottom = this.height - 28;
        this.field_146292_n.clear();
        this.field_146292_n.add(new GuiButton(0, half - 155, bottom, 150, 20, I18n.get("gui.done")));
        this.field_146292_n.add(new GuiButton(1, half + 5, bottom, 150, 20, I18n.get("gui.cancel")));
        this.field_146292_n.add(new TypeButton(100, half + 40, 20));
        this.textFields.clear();
        this.red = this.setTextField(half - 80, 20, 60, 20, "");
        this.green = this.setTextField(half - 80, 40, 60, 20, "");
        this.blue = this.setTextField(half - 80, 60, 60, 20, "");
        this.hex = this.setTextField(half - 80, 85, 60, 20, "");
        this.alpha = this.setTextField(half - 80, 110, 60, 20, String.valueOf(this.property.alpha));
        this.radius = this.setTextField(half + 28, 60, 40, 20, String.valueOf(this.property.radius));
        this.setColor(this.property.color, null);
    }

    /** edited: 打っている欄はそのまま */
    private void setColor(int color, GuiTextField edited) {
        this.property.color = color;
        show(this.red, String.valueOf(ColorUtil.getR(color)), edited);
        show(this.green, String.valueOf(ColorUtil.getG(color)), edited);
        show(this.blue, String.valueOf(ColorUtil.getB(color)), edited);
        show(this.hex, ColorUtil.toString(color), edited);
    }

    private static void show(GuiTextField field, String text, GuiTextField edited) {
        if (field != edited) {
            field.func_146180_a(text);
        }
    }

    @Override
    public void func_146284_a(GuiButton button) {
        switch (button.field_146127_k) {
            case 0 -> {
                this.property.setProperty(this.item);
                NGTUtil.sendPacketToServer(this.player, this.item);
                Minecraft.getInstance().setScreen(null);
            }
            case 1 -> Minecraft.getInstance().setScreen(null);
            case 100 -> this.property.type = (this.property.type + 1) % EnumPaintType.values().length;
            default -> { }
        }
    }

    @Override
    public void func_73869_a(char c, int key) {
        super.func_73869_a(c, key);
        GuiTextField field = this.getCurrentTextField();
        if (field == null) {
            return;
        }
        try {
            String text = field.func_146179_b();
            int color = this.property.color;
            if (field == this.hex) {
                this.setColor(ColorUtil.toInteger(text), field);
            } else if (field == this.alpha) {
                this.property.alpha = Integer.parseInt(text);
            } else if (field == this.radius) {
                this.property.radius = Integer.parseInt(text);
            } else {
                int value = Integer.parseInt(text);
                this.setColor(ColorUtil.encode(field == this.red ? value : ColorUtil.getR(color), field == this.green ? value : ColorUtil.getG(color),
                    field == this.blue ? value : ColorUtil.getB(color)), field);
            }
        } catch (NumberFormatException ignored) {
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
        int half = this.width / 2;
        this.func_73732_a(this.field_146289_q, "R", half - 90, 25, 0xFF0000);
        this.func_73732_a(this.field_146289_q, "G", half - 90, 45, 0x00FF00);
        this.func_73732_a(this.field_146289_q, "B", half - 90, 65, 0x0000FF);
        this.func_73732_a(this.field_146289_q, "Hex", half - 90, 90, 0xFFFFFF);
        this.func_73732_a(this.field_146289_q, "Alpha", half - 95, 115, 0xFFFFFF);
        this.func_73732_a(this.field_146289_q, "Radius", half + 12, 65, 0xFFFFFF);
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(this.property.color, 0xFF);
        tessellator.addVertex(half + 8, 20, 0);
        tessellator.addVertex(half + 8, 52, 0);
        tessellator.addVertex(half + 40, 52, 0);
        tessellator.addVertex(half + 40, 20, 0);
        tessellator.draw();
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
    }

    private final class TypeButton extends GuiButton {
        TypeButton(int id, int x, int y) {
            super(id, x, y, 32, 32, "");
        }

        @Override
        public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
            EnumPaintType type = EnumPaintType.values()[Math.clamp(GuiPaintTool.this.property.type, 0, 4)];
            NGTUtilClient.bindTexture(TEXTURE);
            GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
            GL11Facade.glEnable(GL11Facade.GL_BLEND);
            GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
            this.func_73729_b(this.field_146128_h, this.field_146129_i, type.iconU, type.iconV, this.field_146120_f, this.field_146121_g);
        }
    }
}
