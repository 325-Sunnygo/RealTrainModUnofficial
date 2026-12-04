package com.portofino.realtrainmodunofficial.script;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** script importPackage fromreference class (JS frommethodcall) */
public final class LegacyPackageIndexHelper {
    private static final Map<String, String[]> BY_PACKAGE = buildByPackage();

    private static Map<String, String[]> buildByPackage() {
        Map<String, List<String>> grouped = new HashMap<>();
        for (String fqn : LegacyPackageIndex.PACKAGES.keySet()) {
            int dot = fqn.lastIndexOf('.');
            if (dot <= 0) {
                continue;
            }
            String pkg = fqn.substring(0, dot);
            grouped.computeIfAbsent(pkg, k -> new ArrayList<>()).add(fqn);
        }
        // 1.7.10 legacy package aliases used by RTM scripts
        grouped.put("org.lwjgl.opengl", List.of(
                "jp.ngt.ngtlib.renderer.GL11Facade",
                "jp.ngt.ngtlib.renderer.GL13Facade",
                "jp.ngt.ngtlib.renderer.GL14Facade"));
        grouped.put("org.lwjgl.input", List.of(
                "jp.ngt.mccompat.input.Keyboard",
                "jp.ngt.mccompat.input.Mouse"));
        grouped.put("net.minecraft.util", List.of(
                "jp.ngt.mccompat.ResourceLocation",
                "jp.ngt.mccompat.MathHelper",
                "jp.ngt.ngtlib.math.Vec3",
                "jp.ngt.mccompat.ChunkCoordinates",
                "jp.ngt.mccompat.AxisAlignedBB",
                "jp.ngt.mccompat.EnumParticleTypes",
                "jp.ngt.mccompat.MovingObjectPosition"));
        grouped.put("net.minecraft.util.math", List.of(
                "jp.ngt.mccompat.MathHelper",
                "net.minecraft.core.BlockPos"));
        grouped.put("net.minecraft.init", List.of("jp.ngt.mccompat.init.Blocks"));
        grouped.put("net.minecraft.client", List.of("jp.ngt.mccompat.Minecraft"));
        grouped.put("net.minecraft.client.renderer", List.of("jp.ngt.ngtlib.renderer.OpenGlHelperCompat"));
        grouped.put("net.minecraft.client.renderer.texture", List.of(
                "jp.ngt.mccompat.TextureMap",
                "jp.ngt.mccompat.TextureUtil",
                "jp.ngt.mccompat.DynamicTexture"));
        grouped.put("net.minecraft.nbt", List.of(
                "jp.ngt.mccompat.nbt.NBTTagCompound",
                "jp.ngt.mccompat.nbt.NBTTagList"));

        Map<String, String[]> out = new HashMap<>(grouped.size());
        for (Map.Entry<String, List<String>> e : grouped.entrySet()) {
            out.put(e.getKey(), e.getValue().toArray(new String[0]));
        }
        return Map.copyOf(out);
    }

    public String[] classesOf(String pkg) {
        if (pkg == null || pkg.isEmpty()) {
            return new String[0];
        }
        String[] classes = BY_PACKAGE.get(pkg);
        return classes == null ? new String[0] : classes;
    }
}
