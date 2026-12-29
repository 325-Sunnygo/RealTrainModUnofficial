package com.portofino.realtrainmodunofficial.client.screen;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.network.MotormanMacroPayload;
import jp.ngt.rtm.entity.npc.macro.MacroRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** 本家 GuiMotorman: マクロの選択 */
public final class MotormanScreen {
    private MotormanScreen() {
    }

    /** 本家と同じく、マクロが 1 つも無ければ開かない */
    public static void open(int entityId) {
        Path folder = MacroRecorder.macroFolder();
        try {
            Files.createDirectories(folder);
            try (var files = Files.list(folder)) {
                List<Path> macros = files.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                    .sorted().toList();
                if (!macros.isEmpty()) {
                    Minecraft.getInstance().setScreen(new SelectListScreen<>(null, macros,
                        file -> Component.literal(file.getFileName().toString()), file -> new ItemStack(Items.BOOK),
                        file -> select(entityId, file)));
                }
            }
        } catch (IOException e) {
            RealTrainModUnofficial.LOGGER.warn("[Motorman] macro folder: {}", e.toString());
        }
    }

    private static void select(int entityId, Path file) {
        try {
            PacketDistributor.sendToServer(new MotormanMacroPayload(entityId, String.join("\n", Files.readAllLines(file))));
            Minecraft.getInstance().player.displayClientMessage(Component.literal("Set macro : " + file.getFileName()), false);
        } catch (IOException e) {
            RealTrainModUnofficial.LOGGER.warn("[Motorman] macro read failed: {}", e.toString());
        }
    }
}
