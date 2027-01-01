package com.portofino.realtrainmodunofficial.client.render.gpu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 影パックが面ごと (flat) に渡す向きを、頂点の間で滑らかに変える。
 * 長さは面ごとの値に合わせるので、頂点の値が全部同じ面では何も変わらない
 */
final class PackNormals {
    private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(void)?\\s*\\)");
    private static final Pattern FUNCTION = Pattern.compile("\\b\\w+\\s+(\\w+)\\s*\\([^(){};]*\\)\\s*\\{");
    private static final Pattern ASSIGNMENT = Pattern.compile("\\b(\\w+)\\s*(?:(?:\\.\\w+|\\[[^\\]]*\\])\\s*)*[-+*/]?=(?!=)([^;]*);");
    private static final String NORMAL = "iris_Normal";

    private PackNormals() {}

    /** {頂点, 画素}。変える物が無ければ null */
    static String[] smooth(String vertex, String fragment) {
        Map<String, String> flat = new LinkedHashMap<>();
        Matcher declared = declaration("out", "\\w+").matcher(vertex);
        while (declared.find()) flat.put(declared.group(2), declared.group(1));
        if (flat.isEmpty()) return null;
        flat.keySet().retainAll(fromNormal(vertex));
        String received = fragment;
        flat.keySet().removeIf(name -> !declaration("in", name).matcher(received).find() || usedOutside(received, name));
        if (flat.isEmpty()) return null;
        var send = new StringBuilder();
        var receive = new StringBuilder();
        for (var entry : flat.entrySet()) {
            String name = entry.getKey(), type = entry.getValue();
            boolean matrix = type.equals("mat3");
            String size = matrix ? "vec3" : "float";
            String globals = type + " " + name + ";\n%s " + type + " rtmu_smooth_" + name + ";\nflat %s " + size + " rtmu_size_" + name + ";";
            vertex = declaration("out", name).matcher(vertex).replaceFirst(globals.replace("%s", "out"));
            fragment = declaration("in", name).matcher(fragment).replaceFirst(globals.replace("%s", "in"));
            send.append("  rtmu_smooth_").append(name).append(" = ").append(name).append(";\n  rtmu_size_").append(name).append(" = ")
                .append(matrix ? "vec3(length(%1$s[0]), length(%1$s[1]), length(%1$s[2]))".formatted(name) : "length(" + name + ")").append(";\n");
            if (matrix) for (int i = 0; i < 3; i++) receive.append(resize(name, "[" + i + "]"));
            else receive.append(resize(name, ""));
        }
        return new String[]{
            MAIN.matcher(vertex).replaceFirst("void rtmu_main()") + "\nvoid main() {\n  rtmu_main();\n" + send + "}\n",
            MAIN.matcher(fragment).replaceFirst("void rtmu_main()") + "\nvoid main() {\n" + receive + "  rtmu_main();\n}\n"};
    }

    private static Pattern declaration(String direction, String name) {
        return Pattern.compile("\\bflat\\s+" + direction + "\\s+(vec3|mat3)\\s+(" + name + ")\\s*;");
    }

    private static String resize(String name, String column) {
        String smooth = "rtmu_smooth_" + name + column;
        return "  " + name + column + " = " + smooth + " * (rtmu_size_" + name + column + " / max(length(" + smooth + "), 1.0e-6));\n";
    }

    /** 法線から求めている名前。呼ぶ関数の中も辿る */
    private static Set<String> fromNormal(String source) {
        Set<String> names = new HashSet<>();
        names.add(NORMAL);
        Map<String, String> functions = new LinkedHashMap<>();
        Matcher function = FUNCTION.matcher(source);
        while (function.find()) functions.merge(function.group(1), body(source, function.end()), String::concat);
        List<String[]> assignments = new ArrayList<>();
        Matcher assignment = ASSIGNMENT.matcher(source);
        while (assignment.find()) assignments.add(new String[]{assignment.group(1), assignment.group(2)});
        for (int size = 0; size != names.size(); ) {
            size = names.size();
            functions.forEach((name, body) -> { if (!name.equals("main") && mentions(body, names)) names.add(name); });
            for (String[] pair : assignments) if (mentions(pair[1], names)) names.add(pair[0]);
        }
        return names;
    }

    private static String body(String source, int start) {
        int depth = 1, at = start;
        while (at < source.length() && depth > 0) {
            char c = source.charAt(at++);
            if (c == '{') depth++;
            else if (c == '}') depth--;
        }
        return source.substring(start, at);
    }

    private static boolean mentions(String text, Set<String> names) {
        Matcher word = Pattern.compile("(?<![\\w.])[A-Za-z_]\\w*").matcher(text);
        while (word.find()) if (names.contains(word.group())) return true;
        return false;
    }

    /** 関数の外の初期値で使うと、まだ決まっていない */
    private static boolean usedOutside(String source, String name) {
        Matcher word = Pattern.compile("(?<![\\w.])" + name + "\\b").matcher(source);
        int depth = 0, at = 0, found = 0;
        while (word.find()) {
            for (; at < word.start(); at++) {
                char c = source.charAt(at);
                if (c == '{') depth++;
                else if (c == '}') depth--;
            }
            if (depth == 0) found++;
        }
        return found > 1;
    }
}
