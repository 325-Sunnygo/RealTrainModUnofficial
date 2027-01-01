package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.client.screen.ModelSelectScreen;
import jp.ngt.mccompat.client.RenderHelperCompat;
import jp.ngt.mccompat.lwjgl.Glu;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.gui.GuiButtonSelectModel;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetConnector;
import jp.ngt.rtm.modelpack.modelset.ModelSetOrnament;
import jp.ngt.rtm.modelpack.modelset.ModelSetRail;
import jp.ngt.rtm.modelpack.modelset.ModelSetSignal;
import jp.ngt.rtm.modelpack.modelset.ModelSetTrain;
import jp.ngt.rtm.modelpack.modelset.ModelSetVehicleBase;
import jp.ngt.rtm.modelpack.modelset.ModelSetWire;
import jp.ngt.rtm.render.ModelObject;

/** 旧 GUI で描くモデルとボタン (本家 ModelSet*Client) */
public final class ModelSetGui {
    private ModelSetGui() {
    }

    public static void button(ModelSetBase<?> set, GuiButtonSelectModel button, Object minecraft, int mouseX, int mouseY) {
        int x = button.field_146128_h, y = button.field_146129_i;
        GL11Facade.glPushMatrix();
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        boolean hovered = mouseX >= x && mouseY >= y && mouseX < x + button.field_146120_f && mouseY < y + button.field_146121_g;
        button.renderButtonNormal(minecraft);
        if (button.func_146114_a(hovered) == 2) {
            overlay(button, x, y, 0);
            GL11Facade.glTranslatef(x + (set instanceof ModelSetVehicleBase<?> ? 320 : 240), y + 16, 0.0D);
            if (!button.notCheckPos || !(set instanceof ModelSetRail) && !(set instanceof ModelSetOrnament)) {
                renderModel(set, minecraft);
            }
        } else if (button.isSelected) {
            overlay(button, x, y, 32);
        }
        GL11Facade.glPopMatrix();
    }

    private static void overlay(GuiButtonSelectModel button, int x, int y, int v) {
        NGTUtilClient.bindTexture(ModelSelectScreen.ButtonBlue);
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 0.5D);
        GL11Facade.glEnable(GL11Facade.GL_BLEND);
        GL11Facade.glBlendFunc(GL11Facade.GL_SRC_ALPHA, GL11Facade.GL_ONE_MINUS_SRC_ALPHA);
        button.func_73729_b(x, y, 0, v, 160, 32);
        GL11Facade.glDisable(GL11Facade.GL_BLEND);
    }

    /** 視野角 80 度で描く */
    public static void renderModel(ModelSetBase<?> set, Object minecraft) {
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
        GL11Facade.glPushMatrix();
        GL11Facade.glMatrixMode(GL11Facade.GL_PROJECTION);
        GL11Facade.glPushMatrix();
        GL11Facade.glLoadIdentity();
        Glu.gluPerspective(80.0F, 1.0F, 5.0F, 1000.0F);
        GL11Facade.glMatrixMode(GL11Facade.GL_MODELVIEW);
        GL11Facade.glLoadIdentity();
        RenderHelperCompat.func_74519_b();
        GL11Facade.glEnable(GL11Facade.GL_DEPTH_TEST);
        set.renderModelInGui(minecraft);
        GL11Facade.glDisable(GL11Facade.GL_DEPTH_TEST);
        GL11Facade.glMatrixMode(GL11Facade.GL_PROJECTION);
        GL11Facade.glPopMatrix();
        GL11Facade.glMatrixMode(GL11Facade.GL_MODELVIEW);
        GL11Facade.glPopMatrix();
        RenderHelperCompat.func_74518_a();
        GL11Facade.glColor4f(1.0D, 1.0D, 1.0D, 1.0D);
    }

    public static void model(ModelSetBase<?> set) {
        ModelObject model = set.getModelObject();
        if (model == null || !(set.getConfig() instanceof ModelConfig config)) {
            return;
        }
        if (set instanceof ModelSetRail || set instanceof ModelSetConnector || set instanceof ModelSetWire) {
            place(3.0D, -2.0D, -6.0D, 10.0D, -50.0D, 1.5D);
            NGTUtilClient.bindTexture(model.textures[0].material.texture);
            model.model.renderAll(false);
        } else if (set instanceof ModelSetVehicleBase<?>) {
            place(11.0D, -1.0D, -12.0D, 0.0D, -65.0D, 1.2D);
            model.render(null, config, 0, 0.0F);
            model.render(null, config, 1, 0.0F);
            if (set instanceof ModelSetTrain && config instanceof TrainConfig train) {
                // 台車は前だけ
                float[] bogie = train.getBogiePos()[0];
                GL11Facade.glTranslatef(bogie[0], bogie[1], bogie[2]);
                ModelSetModels.bogies(set.getDefinition())[0].render(null, config, 0, 0.0F);
            }
        } else if (set instanceof ModelSetSignal) {
            place(3.0D, -2.0D, -10.0D, 0.0D, -50.0D, 5.0D);
            model.render(null, config, 0, 0.0F);
            model.render(null, config, 1, 0.0F);
        } else {
            place(3.0D, -1.0D, -10.0D, 0.0D, -60.0D, 1.0D);
            model.render(null, config, 0, 0.0F);
        }
    }

    private static void place(double x, double y, double z, double roll, double yaw, double scale) {
        GL11Facade.glTranslatef(x, y, z);
        GL11Facade.glRotatef(roll, 0.0D, 0.0D, 1.0D);
        GL11Facade.glRotatef(yaw, 0.0D, 1.0D, 0.0D);
        GL11Facade.glScalef(scale, scale, scale);
    }
}
