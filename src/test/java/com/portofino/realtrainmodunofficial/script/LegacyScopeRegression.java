package com.portofino.realtrainmodunofficial.script;

import jp.ngt.ngtlib.io.ScriptUtil;

import javax.script.ScriptEngine;

/** 1.7.10 / 1.12.2 の書き方の名前解決と、スクリプト間で変数が混ざらないことを確かめる。 */
public final class LegacyScopeRegression {
    private static int checks;

    public static void main(String[] args) throws Exception {
        // Packages の付く・付かない書き方、Java.type
        same("Packages.org.lwjgl.opengl.GL11", "org.lwjgl.opengl.GL11");
        same("Packages.org.lwjgl.opengl.GL11", "Java.type('org.lwjgl.opengl.GL11')");
        same("Packages.org.lwjgl.opengl.GL11", "GL11");
        same("Packages.jp.ngt.ngtlib.math.NGTMath", "NGTMath");
        same("Packages.net.minecraft.util.MathHelper", "Packages.net.minecraft.util.math.MathHelper");
        // import の後に本体、import が既定の名前より優先
        yes("importPackage(Packages.jp.ngt.rtm.entity.train.util); typeof FormationManager !== 'undefined'");
        yes("importPackage(java.util); var m = new HashMap(); m.put('a', 1); m.size() === 1");
        yes("importPackage(java.awt); new Point(3, 4).x === 3");
        yes("importPackage(Packages.jp.ngt.rtm.render, Packages.jp.ngt.ngtlib.io); typeof NGTText === 'function'");
        yes("importClass(java.util.ArrayList); new ArrayList().isEmpty()");
        yes("importClass(Packages.org.lwjgl.opengl.GL11); typeof GL11.glPushMatrix === 'function'");
        // 無い名前
        yes("typeof NoSuchThing === 'undefined'");
        yes("var failed = false; try { NoSuchThing; } catch (e) { failed = e instanceof ReferenceError; } failed");
        yes("String(Packages.a.b) === '[JavaPackage a.b]'");
        // スクリプト自身の変数が勝つ
        yes("var Point = 5; Point === 5");
        yes("function Parts() { return 7; } Parts() === 7");
        // 引数の数値型だけが違う呼び出しで迷わない
        yes("var p = new VehiclePartsRenderer(); p.rotate(1.5, 'X', 0, 1, 2); true");
        yes("var d = new DataMap(); d.setInt('a', 2.0, 0); d.setDouble('b', 1, 0); d.setBoolean('c', true, 0);"
            + "d.setString('s', 'x', 0); d.getInt('a') === 2 && d.getDouble('b') === 1 && d.getBoolean('c') && d.getString('s') == 'x'");

        ScriptEngine first = ScriptUtil.doScript("var shared = 1; function read() { return shared; }", "a.js");
        ScriptEngine second = ScriptUtil.doScript("var shared = 2; function read() { return shared; } String.prototype.mark = 1;", "b.js");
        check(((Number) ScriptUtil.doScriptFunction(first, "read")).intValue() == 1);
        check(((Number) ScriptUtil.doScriptFunction(second, "read")).intValue() == 2);
        check(Boolean.TRUE.equals(first.eval("'x'.mark === undefined")));
        System.out.println("Legacy scope regressions: " + checks + " passed");
    }

    private static void same(String left, String right) throws Exception {
        yes("(" + left + ") === (" + right + ")");
    }

    private static void yes(String script) throws Exception {
        checks++;
        Object result = ScriptUtil.createEngine().eval(script);
        if (!Boolean.TRUE.equals(result)) {
            throw new AssertionError(script + " -> " + result);
        }
    }

    private static void check(boolean condition) {
        checks++;
        if (!condition) {
            throw new AssertionError("scope check " + checks);
        }
    }
}
