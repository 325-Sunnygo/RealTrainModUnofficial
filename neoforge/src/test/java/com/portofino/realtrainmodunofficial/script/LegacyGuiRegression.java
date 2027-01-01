package com.portofino.realtrainmodunofficial.script;

import jp.ngt.mccompat.gui.GuiScreen;
import jp.ngt.mccompat.input.Keyboard;
import jp.ngt.ngtlib.io.ScriptUtil;

import javax.script.ScriptEngine;
import java.util.Objects;

/** スクリプトが作る画面の確認 */
public final class LegacyGuiRegression {
    private static int checks;

    private static void equal(Object expected, Object actual) {
        checks++;
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    public static void main(String[] args) {
        ScriptEngine engine = ScriptUtil.doScript(PackScriptSource.PRELUDE + """
            var GuiScreen = Packages.net.minecraft.client.gui.GuiScreen;
            var GuiButton = Packages.net.minecraft.client.gui.GuiButton;
            var typed = "", drawn = 0, pressed = -1;
            var draw = function (x, y, partial) { drawn += x + y; };
            var Screen = Java.extend(GuiScreen, {
                drawScreen: draw,
                func_73863_a: draw,
                func_73869_a: function (c, key) { typed += key + ":" + c + ";"; },
                func_146284_a: function (button) { pressed = button.field_146127_k; },
                func_73868_f: function () { return false; }
            });
            var screen = new Screen();
            var plain = new GuiScreen();
            screen.field_146292_n.add(new GuiButton(7, 10, 20, 100, 20, "x"));
            screen.func_73863_a(3, 4, 0.5);
            screen.field_146294_l = 320;
            var width = screen.field_146294_l;
            var adapter = new (Java.extend(Packages.jp.ngt.ngtlib.gui.GuiScreenCustom, {
                func_73866_w_: function () { }
            }))();
            var button = new GuiButton(3, 0, 0, "text");
            var inside = button.func_146116_c(null, 5, 5), outside = button.func_146116_c(null, 250, 5);
            """, "gui-regression.js");
        equal(7.0D, ((Number) engine.get("drawn")).doubleValue());
        equal(320, ((Number) engine.get("width")).intValue());
        equal(true, engine.get("inside"));
        equal(false, engine.get("outside"));
        GuiScreen screen = (GuiScreen) engine.get("screen");
        equal(false, screen.isPauseScreen());
        equal(true, ((GuiScreen) engine.get("plain")).isPauseScreen());
        equal(true, engine.get("adapter") instanceof jp.ngt.ngtlib.gui.GuiScreenCustom);
        Keyboard.event('a', Keyboard.KEY_A, true);
        screen.func_146282_l();
        Keyboard.event((char) 0, Keyboard.KEY_A, false);
        screen.func_146282_l();
        equal("30:a;", String.valueOf(engine.get("typed")));
        System.out.println("Legacy GUI regressions: " + checks + " passed");
    }
}
