package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.client.model.MqoModelLoader;
import com.portofino.realtrainmodunofficial.script.PackScriptSource;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehiclePackLoader;
import jp.ngt.ngtlib.io.ScriptUtil;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import javax.script.ScriptEngine;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** ModelConfig.guiScriptPath (KaizPatchX ModelSet */
public final class VehicleGuiScripts {

    private VehicleGuiScripts() {
    }

    /** guiScriptPath engine */
    public static ScriptEngine get(VehicleDefinition def) {
        if (def == null || !def.hasGuiScript()) {
            return null;
        }
        Object set = jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.getTrainModelSet(def.getId());
        if (set instanceof jp.ngt.rtm.modelpack.modelset.ModelSetBase<?> base) {
            return base.guiSE;
        }
        return null;
    }

    /** for: ModelSet */
    public static void forget(String id) {
        if (id != null) {
            jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.forgetModelSet(id);
        }
    }

    public static final class Gui {
        private final GuiGraphics graphics;
        private final Font font;
        /** script gui.width / gui.height directly */
        public final int width;
        public final int height;
        /** Gui.zLevel */
        public final float zLevel = 0.0F;
        /** GuiScreen.mc (1.21 Minecraft) */
        public final Object mc = net.minecraft.client.Minecraft.getInstance();
        /** GuiScreen.fontRendererObj */
        public final FontRendererCompat fontRendererObj;
        private ResourceLocation texture;

        public Gui(GuiGraphics graphics, Font font, int width, int height, ResourceLocation texture) {
            this.graphics = graphics;
            this.font = font;
            this.width = width;
            this.height = height;
            this.texture = texture;
            this.fontRendererObj = new FontRendererCompat(graphics, font);
        }

        public int getWidth() {
            return this.width;
        }

        public int getHeight() {
            return this.height;
        }

        /** GuiScreen.bindTexture / 1.7.10 TextureManager */
        public void bindTexture(ResourceLocation rl) {
            if (rl != null) {
                this.texture = rl;
            }
        }

        /** (1.12 ) GuiScreen.drawRectangle(x, y, u, v, w */
        public void drawRectangle(int x, int y, int u, int v, int w, int h, int pxl) {
            if (this.texture == null || w <= 0 || h <= 0) {
                return;
            }
            int tex = pxl > 0 ? pxl : 512;
            this.graphics.blit(this.texture, x, y, (float) u, (float) v, w, h, tex, tex);
        }

        /** 本家 GuiIngameCustom は 512x512 の画像として描く */
        public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h) {
            this.drawRectangle(x, y, u, v, w, h, 512);
        }

        public void drawString(String s, int x, int y, int color) {
            this.graphics.drawString(this.font, s == null ? "" : s, x, y, color,
                com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
        }

        public void drawCenteredString(String s, int x, int y, int color) {
            String text = s == null ? "" : s;
            this.graphics.drawString(this.font, text, x - this.font.width(text) / 2, y, color,
                com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
        }

        /** GuiScreen.drawRect */
        public void drawRect(int x1, int y1, int x2, int y2, int color) {
            this.graphics.fill(x1, y1, x2, y2, color);
        }

        public int getStringWidth(String s) {
            return this.font.width(s == null ? "" : s);
        }

        public Font getFontRenderer() {
            return this.font;
        }

        // ---- original GuiScreen/Gui method (gui scriptcompatibility) ----

        /** GuiScreen.drawHorizontalLine */
        public void drawHorizontalLine(int x1, int x2, int y, int color) {
            this.graphics.hLine(Math.min(x1, x2), Math.max(x1, x2), y, color);
        }

        /** GuiScreen.drawVerticalLine */
        public void drawVerticalLine(int x, int y1, int y2, int color) {
            this.graphics.vLine(x, Math.min(y1, y2), Math.max(y1, y2), color);
        }

        /** GuiScreen.drawGradientRect */
        public void drawGradientRect(int x1, int y1, int x2, int y2, int color1, int color2) {
            this.graphics.fillGradient(x1, y1, x2, y2, color1, color2);
        }

        /** Gui.drawModalRectWithCustomSizedTexture */
        public void drawModalRectWithCustomSizedTexture(int x, int y, float u, float v,
                                                        int w, int h, float tw, float th) {
            if (this.texture == null || w <= 0 || h <= 0) {
                return;
            }
            this.graphics.blit(this.texture, x, y, u, v, w, h, (int) tw, (int) th);
        }

        /** GuiScreen.drawTexturedModalRect(float,float,in */
        public void drawTexturedModalRect(float x, float y, int u, int v, int w, int h) {
            this.drawTexturedModalRect((int) x, (int) y, u, v, w, h);
        }

        /** GuiScreen.mc ( ) */
        public Object getMinecraft() {
            return net.minecraft.client.Minecraft.getInstance();
        }

        /** GuiScreen.fontRendererObj */
        public Font getFontRendererObj() {
            return this.font;
        }

        /** texture register bind (script path for) */
        public void bindTexture(String path) {
            ResourceLocation rl = jp.ngt.ngtlib.io.NGTFileLoader.resolvePackTexture(path);
            if (rl != null) {
                this.texture = rl;
            }
        }

        // ---- 1.7.10 GuiScreen/Gui MCP ( …

        /** Gui.drawTexturedModalRect(int,int,int,int,int, */
        public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h, float zLevel) {
            this.drawTexturedModalRect(x, y, u, v, w, h);
        }

        /** Gui.drawTexturedModalRect(float,float,int,int, */
        public void drawTexturedModalRect(float x, float y, int u, int v, int w, int h, float zLevel) {
            this.drawTexturedModalRect((int) x, (int) y, u, v, w, h);
        }

        /** Gui.drawModalRectWithCustomSizedTexture (float */
        public void drawModalRectWithCustomSizedTexture(float x, float y, float u, float v,
                                                        float w, float h, float tw, float th) {
            this.drawModalRectWithCustomSizedTexture((int) x, (int) y, u, v, (int) w, (int) h, tw, th);
        }

        /** GuiScreen.drawString(FontRenderer, String, int */
        public void drawString(Object fontRenderer, String s, int x, int y, int color) {
            this.graphics.drawString(this.font, s == null ? "" : s, x, y, color, false);
        }

        /** GuiScreen.drawString(FontRenderer, String, int */
        public void drawString(Object fontRenderer, String s, int x, int y, int color, boolean shadow) {
            this.graphics.drawString(this.font, s == null ? "" : s, x, y, color,
                shadow && com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
        }

        /** Gui.drawCenteredString(FontRenderer, String, i */
        public void drawCenteredString(Object fontRenderer, String s, int x, int y, int color) {
            String text = s == null ? "" : s;
            this.graphics.drawString(this.font, text, x - this.font.width(text) / 2, y, color,
                com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
        }

        /** Gui.drawHorizontalLine(int x1, int x2, int y) */
        public void drawHorizontalLine(int x1, int x2, int y) {
            this.drawHorizontalLine(x1, x2, y, -16777216);
        }

        /** Gui.drawVerticalLine(int x, int y1, int y2) */
        public void drawVerticalLine(int x, int y1, int y2) {
            this.drawVerticalLine(x, y1, y2, -16777216);
        }

        /** FontRenderer (fontRendererObj) */
        public static final class FontRendererCompat {
            public static final int FONT_HEIGHT = 9;
            private final GuiGraphics graphics;
            private final Font font;

            FontRendererCompat(GuiGraphics graphics, Font font) {
                this.graphics = graphics;
                this.font = font;
            }

            public int getStringWidth(String s) {
                return this.font.width(s == null ? "" : s);
            }

            public int drawString(String s, int x, int y, int color) {
                this.graphics.drawString(this.font, s == null ? "" : s, x, y, color, false);
                return x + this.getStringWidth(s);
            }

            public int drawStringWithShadow(String s, int x, int y, int color) {
                this.graphics.drawString(this.font, s == null ? "" : s, x, y, color,
                com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
                return x + this.getStringWidth(s);
            }

            public void drawSplitString(String s, int x, int y, int wrapWidth, int color) {
                // 1.21 Font.split FormattedText
                String text = s == null ? "" : s;
                if (text.indexOf('\n') < 0) {
                    this.graphics.drawString(this.font, text, x, y, color, false);
                    return;
                }
                for (String line : text.split("\n", -1)) {
                    this.graphics.drawString(this.font, line, x, y, color, false);
                    y += FONT_HEIGHT;
                }
            }
        }
    }

    /** guiTexture ( null call cab ) */
    public static ResourceLocation resolveGuiTexture(VehicleDefinition def) {
        if (def == null || def.getGuiTexture() == null || def.getGuiTexture().isBlank()) {
            return null;
        }
        try {
            return MqoModelLoader.resolvePackTexture(def.getPackName(), def.getGuiTexture());
        } catch (Exception e) {
            return null;
        }
    }
}
