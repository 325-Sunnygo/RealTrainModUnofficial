package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import javax.script.ScriptEngine;

/** 運転台 GUI のスクリプト */
public final class VehicleGuiScripts {

    private VehicleGuiScripts() {
    }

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

    public static void forget(String id) {
        if (id != null) {
            jp.ngt.rtm.modelpack.ModelPackManager.INSTANCE.forgetModelSet(id);
        }
    }

    public static final class Gui {
        private final GuiGraphics graphics;
        private final Font font;
        public final int width;
        public final int height;
        public final float zLevel = 0.0F;
        public final Object mc = net.minecraft.client.Minecraft.getInstance();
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

        public void bindTexture(ResourceLocation rl) {
            if (rl != null) {
                this.texture = rl;
            }
        }

        public void drawRectangle(int x, int y, int u, int v, int w, int h, int pxl) {
            if (this.texture == null || w <= 0 || h <= 0) {
                return;
            }
            int tex = pxl > 0 ? pxl : 512;
            this.graphics.blit(this.texture, x, y, (float) u, (float) v, w, h, tex, tex);
        }

        /** 本家は 512x512 として描く */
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

        public void drawRect(int x1, int y1, int x2, int y2, int color) {
            this.graphics.fill(x1, y1, x2, y2, color);
        }

        public int getStringWidth(String s) {
            return this.font.width(s == null ? "" : s);
        }

        public Font getFontRenderer() {
            return this.font;
        }

        public void drawHorizontalLine(int x1, int x2, int y, int color) {
            this.graphics.hLine(Math.min(x1, x2), Math.max(x1, x2), y, color);
        }

        public void drawVerticalLine(int x, int y1, int y2, int color) {
            this.graphics.vLine(x, Math.min(y1, y2), Math.max(y1, y2), color);
        }

        public void drawGradientRect(int x1, int y1, int x2, int y2, int color1, int color2) {
            this.graphics.fillGradient(x1, y1, x2, y2, color1, color2);
        }

        public void drawModalRectWithCustomSizedTexture(int x, int y, float u, float v,
                                                        int w, int h, float tw, float th) {
            if (this.texture == null || w <= 0 || h <= 0) {
                return;
            }
            this.graphics.blit(this.texture, x, y, u, v, w, h, (int) tw, (int) th);
        }

        public void drawTexturedModalRect(float x, float y, int u, int v, int w, int h) {
            this.drawTexturedModalRect((int) x, (int) y, u, v, w, h);
        }

        public Object getMinecraft() {
            return net.minecraft.client.Minecraft.getInstance();
        }

        public Font getFontRendererObj() {
            return this.font;
        }

        public void bindTexture(String path) {
            this.texture = PackTextures.find(path);
        }

        public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h, float zLevel) {
            this.drawTexturedModalRect(x, y, u, v, w, h);
        }

        public void drawTexturedModalRect(float x, float y, int u, int v, int w, int h, float zLevel) {
            this.drawTexturedModalRect((int) x, (int) y, u, v, w, h);
        }

        public void drawModalRectWithCustomSizedTexture(float x, float y, float u, float v,
                                                        float w, float h, float tw, float th) {
            this.drawModalRectWithCustomSizedTexture((int) x, (int) y, u, v, (int) w, (int) h, tw, th);
        }

        public void drawString(Object fontRenderer, String s, int x, int y, int color) {
            this.graphics.drawString(this.font, s == null ? "" : s, x, y, color, false);
        }

        public void drawString(Object fontRenderer, String s, int x, int y, int color, boolean shadow) {
            this.graphics.drawString(this.font, s == null ? "" : s, x, y, color,
                shadow && com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
        }

        public void drawCenteredString(Object fontRenderer, String s, int x, int y, int color) {
            String text = s == null ? "" : s;
            this.graphics.drawString(this.font, text, x - this.font.width(text) / 2, y, color,
                com.portofino.realtrainmodunofficial.client.screen.widget.PlainText.shadowReadable(color));
        }

        public void drawHorizontalLine(int x1, int x2, int y) {
            this.drawHorizontalLine(x1, x2, y, -16777216);
        }

        public void drawVerticalLine(int x, int y1, int y2) {
            this.drawVerticalLine(x, y1, y2, -16777216);
        }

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

    public static ResourceLocation resolveGuiTexture(VehicleDefinition def) {
        if (def == null || def.getGuiTexture() == null || def.getGuiTexture().isBlank()) {
            return null;
        }
        try {
            return PackTextures.find(def.getGuiTexture(), def.getPackName());
        } catch (Exception e) {
            return null;
        }
    }
}
