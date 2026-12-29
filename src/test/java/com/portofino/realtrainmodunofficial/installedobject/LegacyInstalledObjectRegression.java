package com.portofino.realtrainmodunofficial.installedobject;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.rtm.render.BasicSignalPartsRenderer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 種別判定と標準の信号機レンダラーが本家 KaizPatchX の規則どおりかを確かめる。 */
public final class LegacyInstalledObjectRegression {
    private static int checks;

    public static void main(String[] args) {
        classification();
        signal();
        System.out.println("Legacy installed object regressions: " + checks + " passed");
    }

    private static void classification() {
        type("ModelMachine_a.json", "machineType", Map.of(
            "Gate", InstalledObjectCategory.CROSSING, "Point", InstalledObjectCategory.POINT,
            "Turnstile", InstalledObjectCategory.TICKET_GATE, "Vendor", InstalledObjectCategory.TICKET_VENDOR,
            "Light", InstalledObjectCategory.LIGHT, "BumpingPost", InstalledObjectCategory.BUMPING_POST,
            "Antenna_Send", InstalledObjectCategory.ATC, "Antenna_Receive", InstalledObjectCategory.TRAIN_DETECTOR,
            "Speaker", InstalledObjectCategory.SPEAKER, "Transponder", InstalledObjectCategory.TRANSPONDER));
        type("ModelOrnament_a.json", "ornamentType", Map.of(
            "Lamp", InstalledObjectCategory.FLUORESCENT, "Stair", InstalledObjectCategory.STAIR,
            "Scaffold", InstalledObjectCategory.SCAFFOLD, "Pole", InstalledObjectCategory.OVERHEAD_LINE_POLE,
            "Pipe", InstalledObjectCategory.PIPE, "Plant", InstalledObjectCategory.PLANT));
        type("ModelConnector_a.json", "connectorType", Map.of(
            "Input", InstalledObjectCategory.CONNECTOR_INPUT, "Output", InstalledObjectCategory.CONNECTOR_OUTPUT,
            "Relay", InstalledObjectCategory.INSULATOR));
        // 名前では種別を変えない
        check(category("ModelMachine_CrossingFence_signboard.json", "machineType", "Point") == InstalledObjectCategory.POINT);
        check(category("ModelMachine_speaker.json", "machineType", "Light") == InstalledObjectCategory.LIGHT);
        check(category("ModelMachine_light.json", "machineType", "N") == null);
    }

    private static void type(String file, String key, Map<String, InstalledObjectCategory> expected) {
        expected.forEach((type, category) -> check(category(file, key, type) == category));
    }

    private static InstalledObjectCategory category(String file, String key, String type) {
        JsonObject json = new JsonObject();
        json.addProperty(key, type);
        return InstalledObjectPackLoader.categoryFor(json, file.toLowerCase(java.util.Locale.ROOT));
    }

    private static void signal() {
        List<InstalledObjectDefinition.LightParts> lights = InstalledObjectPackLoader.parseSignalLights(
            JsonParser.parseString("{\"lights\":[\"S(5) I(0) P(g)\",\"S(1) I(0) P(r top)\",\"S(3) I(10) P(y)\"]}").getAsJsonObject());
        check(lights.stream().map(InstalledObjectDefinition.LightParts::signalLevel).toList().equals(List.of(1, 3, 5)));
        check(lights.get(1).interval() == 10 && lights.get(0).parts().equals(List.of("r", "top")));
        InstalledObjectDefinition def = new InstalledObjectDefinition("signal:p:s", "s", "p", InstalledObjectCategory.SIGNAL,
            "s.mqo", "", "", Map.of(), Vec3.ZERO, 1.0F, false, 1.0F, 1.0F, 0.125F, "", "",
            lights, List.of("body"), Vec3.ZERO, 1, 1);
        def.setSignalParts(List.of("base"), Vec3.ZERO, false);
        check(def.getMaxSignalLevel() == 5);
        check(groups(def, 0, 0).equals(List.of(Set.of("base"), Set.of("body"))));
        // 2 は 3 の灯。点灯分は消灯側に出ない
        check(groups(def, 2, 2).equals(List.of(Set.of("y"), Set.of("r", "top"), Set.of("g"))));
        check(groups(def, 0, 2).equals(List.of(Set.of("r", "top"), Set.of("y"), Set.of("g"))));
    }

    private static List<Set<?>> groups(InstalledObjectDefinition def, int signal, int pass) {
        BasicSignalPartsRenderer renderer = new BasicSignalPartsRenderer(def) {
            @Override
            public int getSignal(Object tile) {
                return signal;
            }
        };
        GLRecorder recorder = new GLRecorder();
        GLRecorder.activate(recorder);
        try {
            renderer.render(null, pass, 0.0F);
        } finally {
            GLRecorder.deactivate();
        }
        List<Set<?>> drawn = new ArrayList<>();
        for (GLRecorder.Cmd command : recorder.getCommands()) {
            if (command.op == GLRecorder.Op.RENDER_GROUPS && command.payload instanceof Set<?> names && !names.isEmpty()) {
                drawn.add(names);
            }
        }
        return drawn;
    }

    private static void check(boolean condition) {
        checks++;
        if (!condition) {
            throw new AssertionError("installed object check " + checks);
        }
    }
}
