package jp.ngt.rtm.gui;

import jp.ngt.mccompat.gui.GuiButton;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.modelpack.ResourceType;
import jp.ngt.rtm.modelpack.modelset.TextureSetBase;
import jp.ngt.rtm.modelpack.texture.SignBoardProperty;
import jp.ngt.rtm.modelpack.texture.TextureProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

/** 画像の選択ボタン */
public class GuiButtonSelectTexture extends GuiButton {
    /** 1.7.10 は TextureProperty、1.12.2 は TextureSetBase */
    public final Object property;
    public final ResourceType type;
    private final TextureProperty texture;

    public GuiButtonSelectTexture(int id, int x, int y, int width, int height, TextureProperty property) {
        super(id, x, y, width, height, "");
        this.property = this.texture = property;
        this.type = null;
    }

    public GuiButtonSelectTexture(int id, int x, int y, int width, int height, ResourceType type, TextureSetBase<?> set) {
        super(id, x, y, width, height, "");
        this.property = set;
        this.type = type;
        this.texture = TextureProperty.of(set.getConfig());
    }

    @Override
    public void func_146112_a(Object minecraft, int mouseX, int mouseY) {
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        NGTUtilClient.bindTexture(this.texture.getTexture());
        float x = this.field_146128_h, y = this.field_146129_i, right = x + this.field_146120_f, bottom = y + this.field_146121_g;
        float maxV = this.texture instanceof SignBoardProperty sign && sign.frame > 1 ? 1.0F / sign.frame : 1.0F;
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(right, bottom, this.field_73735_i, 1.0F, maxV);
        tessellator.addVertexWithUV(right, y, this.field_73735_i, 1.0F, 0.0F);
        tessellator.addVertexWithUV(x, y, this.field_73735_i, 0.0F, 0.0F);
        tessellator.addVertexWithUV(x, bottom, this.field_73735_i, 0.0F, maxV);
        tessellator.draw();
        if (this.type == null) {
            this.drawName();
        }
    }

    /** 'A' の幅で数えて折り返す */
    private void drawName() {
        Font font = Minecraft.getInstance().font;
        String name = this.texture.displayName;
        int perLine = font.width(name) > this.field_146120_f ? Math.max(1, this.field_146120_f / font.width("A")) : Math.max(1, name.length());
        int y = this.field_146129_i + this.field_146121_g + 16;
        for (int start = 0; start < name.length(); start += perLine, y += font.lineHeight) {
            this.func_73731_b(null, name.substring(start, Math.min(name.length(), start + perLine)), this.field_146128_h, y, 0xFFFFFF);
        }
    }

    public void moveButton(int moveY) {
        this.field_146129_i -= moveY;
    }
}
