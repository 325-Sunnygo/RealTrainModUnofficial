package com.portofino.realtrainmodunofficial.client.renderer;

import jp.ngt.rtm.entity.npc.EntityMotorman;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Calendar;

/** 本家 RenderNPC の運転士 */
@OnlyIn(Dist.CLIENT)
public class MotormanRenderer extends BipedRenderer<EntityMotorman> {

    private static final Skin DEFAULT = builtin("motorman");
    private static final Skin SANTA = builtin("motorman_santa");
    private static final Skin SHISHI = builtin("motorman_shishi");

    private final Skin seasonal = pickSeasonal();

    public MotormanRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static Skin builtin(String name) {
        return new Skin(ResourceLocation.fromNamespaceAndPath("rtm", "textures/" + name + ".png"), false);
    }

    private static Skin pickSeasonal() {
        Calendar calendar = Calendar.getInstance();
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        if (month == 1 && day <= 3) {
            return SHISHI;
        }
        return month == 12 && day >= 24 && day <= 26 ? SANTA : DEFAULT;
    }

    @Override
    protected Skin skin(EntityMotorman entity) {
        String name = entity.getSkin();
        return switch (name) {
            case "" -> this.seasonal;
            case "default" -> DEFAULT;
            case "santa" -> SANTA;
            case "shishi" -> SHISHI;
            default -> {
                Skin custom = MotormanSkinLoader.get(name);
                yield custom == null ? DEFAULT : custom;
            }
        };
    }
}
