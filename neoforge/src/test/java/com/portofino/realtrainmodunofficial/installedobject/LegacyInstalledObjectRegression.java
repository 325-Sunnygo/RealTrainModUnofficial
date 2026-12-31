package com.portofino.realtrainmodunofficial.installedobject;

import com.google.gson.JsonObject;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.rtm.render.BasicSignalPartsRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 設置物の種別と信号機の確認 */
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
        // 名前では決めない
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
        var config = new com.google.gson.Gson().fromJson("{signalName:'s',signalModel:'s.mqo',signalTexture:'s.png',"
            + "modelPartsFixture:{objects:['base']},modelPartsBody:{objects:['body']},"
            + "lights:['S(5) I(0) P(g)','S(1) I(0) P(r top)','S(3) I(10) P(y)']}", jp.ngt.rtm.modelpack.cfg.SignalConfig.class);
        config.init();
        // 古い書き方は default と Light の 1 行になる (本家)
        check(java.util.Arrays.equals(config.model.textures[0], new String[]{"default", "s.png", "Light"}));
        var set = new jp.ngt.rtm.modelpack.modelset.ModelSetSignal(config);
        check(set.maxSignalLevel == 5);
        var lights = jp.ngt.rtm.modelpack.modelset.ModelSetSignal.parseLightParts(config.lights);
        check(lights[0].signalLevel == 1 && lights[1].interval == 10 && List.of(lights[0].parts).equals(List.of("r", "top")));
        check(groups(config, set, 0, 0).equals(List.of(Set.of("base"), Set.of("body"))));
        // 2 は 3 の灯。点いた部品は消灯側に出ない
        check(groups(config, set, 2, 2).equals(List.of(Set.of("y"), Set.of("r"), Set.of("top"), Set.of("g"))));
        check(groups(config, set, 0, 2).equals(List.of(Set.of("r"), Set.of("top"), Set.of("y"), Set.of("g"))));
    }

    private static List<Set<?>> groups(jp.ngt.rtm.modelpack.cfg.SignalConfig config, Object set, int signal, int pass) {
        BasicSignalPartsRenderer renderer = new BasicSignalPartsRenderer(config) {
            @Override
            public int getSignal(Object tile) {
                return signal;
            }
        };
        var full = new jp.ngt.ngtlib.renderer.model.PolygonModel();
        for (String name : List.of("base", "body", "g", "r", "top", "y")) {
            full.groupObjects.add(new jp.ngt.ngtlib.renderer.model.GroupObject(name, 4));
        }
        renderer.init(set, new jp.ngt.rtm.render.ModelObject(full.outline(() -> full), config.model.textures));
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
