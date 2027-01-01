package jp.ngt.ngtlib.sound;

import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.ConstantFloat;

/** sounds.json に無くても鳴らせる音。名前か sounds/~.ogg で指す */
public class SoundCustom extends Sound {
    private static final String FOLDER = "sounds/", EXTENSION = ".ogg";

    public SoundCustom(ResourceLocation src) {
        super(src.withPath(name(src.getPath())), ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Type.FILE, false, false, 16);
    }

    private static String name(String path) {
        return path.startsWith(FOLDER) && path.endsWith(EXTENSION) ? path.substring(FOLDER.length(), path.length() - EXTENSION.length())
            : path.replace('.', '/');
    }
}
