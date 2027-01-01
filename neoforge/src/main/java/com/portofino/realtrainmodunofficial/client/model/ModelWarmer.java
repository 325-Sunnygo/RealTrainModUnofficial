package com.portofino.realtrainmodunofficial.client.model;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.modelpack.ModelSpec;
import com.portofino.realtrainmodunofficial.script.PackScriptSource;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import jp.ngt.ngtlib.io.ScriptUtil;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 現れた物のファイルを裏で先に読む。描く時にまだなら、描く側が待つ */
public final class ModelWarmer {
    private static final int THREADS = Math.clamp(Runtime.getRuntime().availableProcessors() / 3, 1, 3);
    private static final ExecutorService READERS = Executors.newFixedThreadPool(THREADS, task -> {
        Thread thread = new Thread(task, "RTMU-Model-Warmer");
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    });
    /** 頼んだ定義 */
    private static final Set<Object> ASKED = Collections.newSetFromMap(new WeakHashMap<>());

    private ModelWarmer() {}

    /** 描くスレッドから */
    public static void vehicle(VehicleDefinition vehicle) {
        if (vehicle == null || !ASKED.add(vehicle)) return;
        read(vehicle.getModel());
        for (int i = 0; i < 2; i++) read(vehicle.getBogieModel(i));
    }

    public static void object(InstalledObjectDefinition object) {
        if (object != null && ASKED.add(object)) read(object.getModel());
    }

    static void clear() { ASKED.clear(); }

    private static void read(ModelSpec spec) {
        if (!ModelShapes.kept(spec)) return;
        READERS.execute(() -> {
            try {
                var model = ModelShapes.load(spec);
                if (spec.smoothing()) model.calcVertexNormals();
                if (spec.scripted()) ScriptUtil.warm(PackScriptSource.load(spec.script(), spec.pack()), spec.script());
            } catch (RuntimeException broken) {
                // 描く時に同じ警告が出る
                RealTrainModUnofficial.LOGGER.debug("[RTMU] 先読みできません: {}", spec.file(), broken);
            }
        });
    }
}
