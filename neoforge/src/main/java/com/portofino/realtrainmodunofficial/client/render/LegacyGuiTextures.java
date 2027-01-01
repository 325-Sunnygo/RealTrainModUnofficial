package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

/** 今の Minecraft に無い GUI の画像を部品から組み立てる */
final class LegacyGuiTextures {
    /** 部品と置く所 */
    private record Piece(String sprite, int x, int y) {
    }

    private static final Piece[] WIDGETS = {
        new Piece("hud/hotbar", 0, 0), new Piece("hud/hotbar_selection", 0, 22),
        new Piece("widget/button_disabled", 0, 46), new Piece("widget/button", 0, 66), new Piece("widget/button_highlighted", 0, 86),
    };

    private static final Piece[] ICONS = {
        new Piece("hud/crosshair", 0, 0),
        new Piece("hud/heart/container", 16, 0), new Piece("hud/heart/container_blinking", 25, 0),
        new Piece("hud/heart/full", 52, 0), new Piece("hud/heart/half", 61, 0),
        new Piece("hud/heart/full_blinking", 70, 0), new Piece("hud/heart/half_blinking", 79, 0),
        new Piece("hud/heart/poisoned_full", 88, 0), new Piece("hud/heart/poisoned_half", 97, 0),
        new Piece("hud/heart/poisoned_full_blinking", 106, 0), new Piece("hud/heart/poisoned_half_blinking", 115, 0),
        new Piece("hud/heart/withered_full", 124, 0), new Piece("hud/heart/withered_half", 133, 0),
        new Piece("hud/heart/withered_full_blinking", 142, 0), new Piece("hud/heart/withered_half_blinking", 151, 0),
        new Piece("hud/heart/absorbing_full", 160, 0), new Piece("hud/heart/absorbing_half", 169, 0),
        new Piece("hud/armor_empty", 16, 9), new Piece("hud/armor_half", 25, 9), new Piece("hud/armor_full", 34, 9),
        new Piece("hud/heart/vehicle_container", 52, 9), new Piece("hud/heart/vehicle_full", 88, 9), new Piece("hud/heart/vehicle_half", 97, 9),
        new Piece("hud/air", 16, 18), new Piece("hud/air_bursting", 25, 18),
        new Piece("hud/food_empty", 16, 27), new Piece("hud/food_full", 52, 27), new Piece("hud/food_half", 61, 27),
        new Piece("hud/food_full_hunger", 88, 27), new Piece("hud/food_half_hunger", 97, 27), new Piece("hud/food_empty_hunger", 133, 27),
        new Piece("hud/experience_bar_background", 0, 64), new Piece("hud/experience_bar_progress", 0, 69),
        new Piece("hud/jump_bar_background", 0, 84), new Piece("hud/jump_bar_progress", 0, 89),
    };

    private static final Piece[] SLOT = {new Piece("container/slot", 0, 0)};

    private LegacyGuiTextures() {
    }

    /** 知らない画像なら null */
    static ResourceLocation find(String path) {
        return switch (path) {
            case "textures/gui/options_background.png" -> ResourceLocation.withDefaultNamespace("textures/block/dirt.png");
            case "textures/gui/widgets.png" -> compose("widgets", 256, WIDGETS);
            case "textures/gui/icons.png" -> compose("icons", 256, ICONS);
            case "textures/gui/container/stats_icons.png" -> compose("stats_icons", 128, SLOT);
            default -> null;
        };
    }

    private static ResourceLocation compose(String name, int size, Piece[] pieces) {
        NativeImage sheet = new NativeImage(size, size, true);
        for (Piece piece : pieces) {
            var resource = Minecraft.getInstance().getResourceManager()
                .getResource(ResourceLocation.withDefaultNamespace("textures/gui/sprites/" + piece.sprite() + ".png"));
            if (resource.isEmpty()) {
                continue;
            }
            try (var stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
                for (int y = 0; y < Math.min(image.getHeight(), size - piece.y()); y++) {
                    for (int x = 0; x < Math.min(image.getWidth(), size - piece.x()); x++) {
                        sheet.setPixelRGBA(piece.x() + x, piece.y() + y, image.getPixelRGBA(x, y));
                    }
                }
            } catch (IOException broken) {
                RealTrainModUnofficial.LOGGER.warn("[RTMU] 画像を読めません: {}", piece.sprite(), broken);
            }
        }
        var id = ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "dynamic/gui/" + name);
        DynamicTextureRegistry.register(id, sheet, LegacyTextureSampling.DEFAULT);
        return id;
    }
}
