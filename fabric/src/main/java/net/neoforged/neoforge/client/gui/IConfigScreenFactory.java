package net.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;

/** 設定画面の作り手 */
@FunctionalInterface
public interface IConfigScreenFactory {
    Screen createScreen(ModContainer container, Screen parent);
}
