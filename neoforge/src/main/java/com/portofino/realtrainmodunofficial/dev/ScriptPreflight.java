package com.portofino.realtrainmodunofficial.dev;

import com.portofino.realtrainmodunofficial.script.PackScriptSource;
import jp.ngt.ngtlib.io.ScriptUtil;

import javax.script.ScriptEngine;
import javax.script.ScriptException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** 同梱スクリプトの検査 (開発用) */
public final class ScriptPreflight {

    private ScriptPreflight() {
    }

    public static void main(String[] args) throws Exception {
        var dist = Class.forName("net.neoforged.fml.loading.FMLLoader").getDeclaredField("dist");
        dist.setAccessible(true);
        dist.set(null, net.neoforged.api.distmarker.Dist.CLIENT);
        Path scriptsDir = Path.of(args.length > 0
                ? args[0]
                : "neoforge/src/main/resources/assets/minecraft/scripts");
        String only = args.length > 1 ? args[1] : null;
        if (!Files.isDirectory(scriptsDir)) {
            System.err.println("[preflight] scripts dir not found: " + scriptsDir.toAbsolutePath());
            System.exit(2);
            return;
        }

        List<Path> files;
        try (Stream<Path> s = Files.walk(scriptsDir)) {
            files = s.filter(p -> p.toString().endsWith(".js"))
                    .filter(p -> only == null || p.getFileName().toString().contains(only))
                    .sorted().toList();
        }

        int syntaxOk = 0;
        int syntaxFailed = 0;
        int envSkipped = 0;
        int bindWarn = 0;
        int runtimeSkipped = 0;
        int prepareFailed = 0;
        List<String> syntaxFailures = new ArrayList<>();
        List<String> binds = new ArrayList<>();

        for (Path f : files) {
            String rel = scriptsDir.relativize(f).toString().replace('\\', '/');
            String raw = PackScriptSource.decode(Files.readAllBytes(f));

            String prepared;
            boolean preparedOk = true;
            try {
                prepared = PackScriptSource.prepare(raw, rel, path -> readInclude(scriptsDir, path));
            } catch (Throwable t) {
                prepared = raw;
                preparedOk = false;
                prepareFailed++;
                binds.add(rel + " [prepare-failed] " + t);
            }

            try {
                ScriptEngine se = ScriptUtil.createEngine();
                se.put(ScriptEngine.FILENAME, rel);
                ((javax.script.Compilable) se).compile(prepared);
                syntaxOk++;
            } catch (ScriptException e) {
                syntaxFailed++;
                syntaxFailures.add(formatSyntaxError(rel, prepared, e));
                continue;
            } catch (Throwable t) {
                syntaxFailed++;
                syntaxFailures.add(rel + " :: syntax check unavailable: " + t);
                continue;
            }

            try {
                ScriptEngine se = ScriptUtil.createEngine();
                se.put(ScriptEngine.FILENAME, rel);
                se.eval(PackScriptSource.PRELUDE + prepared);
                String unknown = unknownNames(se, prepared);
                if (!unknown.isEmpty()) {
                    binds.add(rel + " [unknown-name] " + unknown);
                }
            } catch (Throwable t) {
                Throwable envCause = t;
                while (envCause.getCause() != null && envCause.getCause() != envCause) {
                    envCause = envCause.getCause();
                }
                String s = String.valueOf(t) + " | root=" + envCause;
                if (s.contains("mccompat") || s.contains("gameDir") || s.contains("FMLPaths")
                        || t instanceof NoClassDefFoundError || t instanceof ExceptionInInitializerError) {
                    envSkipped++;
                } else if (isParseError(t)) {
                    syntaxFailed++;
                    syntaxFailures.add(rel + " :: load parse error: " + s);
                } else {
                    runtimeSkipped++;
                    Throwable c = t; while (c.getCause() != null && c.getCause() != c) c = c.getCause();
                    binds.add(rel + " [runtime-skipped] " + t + " | root=" + c);
                }
            }
            if (!preparedOk) {
                binds.add(rel + " [prepare-env-fallback: 生ソースで構文検査]");
            }
        }

        List<String> bindFailures = new ArrayList<>();
        try {
            ScriptEngine se = ScriptUtil.createEngine();
            se.eval(PackScriptSource.PRELUDE);
            Object bad = se.eval(
                "(function(){ var b=[];"
                + " if (typeof GL11 !== 'function' || typeof GL11.glPushMatrix !== 'function') b.push('GL11');"
                + " if (typeof Parts !== 'function') b.push('Parts');"
                + " if (typeof ActionParts !== 'function') b.push('ActionParts');"
                + " if (typeof ResourceLocation !== 'function') b.push('ResourceLocation');"
                + " if (typeof NBTTagCompound !== 'function') b.push('NBTTagCompound');"
                + " return b.join(','); })()");
            if (bad != null && !bad.toString().isEmpty()) {
                bindFailures.add("prelude sanity: not callable/static -> " + bad);
            }
        } catch (Throwable t) {
            bindFailures.add("prelude sanity threw: " + t);
        }

        System.out.println("=== RTMU script preflight ===");
        System.out.println("total=" + files.size()
                + " syntaxOk=" + syntaxOk
                + " syntaxFailed=" + syntaxFailed
                + " prepareFailed=" + prepareFailed
                + " runtimeSkipped=" + runtimeSkipped
                + " envSkipped=" + envSkipped
                + " preludeBindWarn=" + bindWarn
                + " preludeSanityFailed=" + bindFailures.size());
        for (String m : bindFailures) {
            System.out.println("PRELUDE-FAIL " + m);
        }
        for (String m : syntaxFailures) {
            System.out.println("FAIL " + m);
        }
        if (envSkipped > 0) {
            System.out.println("ENV-SKIPPED " + envSkipped
                    + " (レジストリ/パス初期化が必要なため未検証。ゲーム内での確認が必要)");
        }
        for (String m : binds) {
            System.out.println("NOTE " + m);
        }
        if (syntaxFailed > 0 || prepareFailed > 0 || !bindFailures.isEmpty()) {
            System.exit(1);
        }
    }

    private static final java.util.regex.Pattern CLASS_NAME = java.util.regex.Pattern.compile("(?<![.\\w$])([A-Z][A-Za-z0-9_]*)\\s*[.(]");

    /** クラスらしい名前のうち、読み込んだ後も見つからない物 */
    private static String unknownNames(ScriptEngine se, String source) {
        String code = source.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("//[^\\n]*", " ")
            .replaceAll("\"(?:[^\"\\\\\\n]|\\\\.)*\"|'(?:[^'\\\\\\n]|\\\\.)*'", "\"\"");
        java.util.Set<String> names = new java.util.TreeSet<>();
        var matcher = CLASS_NAME.matcher(code);
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        List<String> unknown = new ArrayList<>();
        for (String name : names) {
            try {
                if ("undefined".equals(se.eval("typeof " + name))) {
                    unknown.add(name);
                }
            } catch (Throwable t) {
                unknown.add(name + "(" + t.getClass().getSimpleName() + ")");
            }
        }
        return String.join(", ", unknown);
    }

    private static byte[] readInclude(Path scriptsDir, String resource) {
        String path = resource.replace('\\', '/');
        int colon = path.indexOf(':');
        if (colon >= 0) path = path.substring(colon + 1);
        Path candidate = path.startsWith("scripts/")
            ? scriptsDir.resolve(path.substring(8)).normalize()
            : scriptsDir.getParent().resolve(path).normalize();
        if (!Files.isRegularFile(candidate)) candidate = scriptsDir.resolve(path).normalize();
        if (!Files.isRegularFile(candidate)) return null;
        try {
            return Files.readAllBytes(candidate);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static boolean isParseError(Throwable t) {
        if (t instanceof ScriptException se) {
            Throwable cause = se.getCause();
            if (cause != null && cause.getClass().getName().contains("ParserException")) {
                return true;
            }
            String m = String.valueOf(se.getMessage());
            return m.contains("Expected") || m.contains("Missing") || m.contains("Unexpected")
                    || m.contains("Invalid") || m.contains("Octal") || m.contains("SyntaxError");
        }
        return false;
    }

    private static String formatSyntaxError(String rel, String prepared, ScriptException e) {
        int line = e.getLineNumber();
        String src = "";
        if (line > 0) {
            String[] lines = prepared.split("\n", -1);
            if (line <= lines.length) {
                src = " | " + lines[line - 1].trim();
            }
        }
        return rel + " :: line " + line + ": " + e.getMessage() + src;
    }
}
