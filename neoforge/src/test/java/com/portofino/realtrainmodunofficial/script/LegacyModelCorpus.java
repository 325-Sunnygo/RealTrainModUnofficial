package com.portofino.realtrainmodunofficial.script;

import jp.ngt.ngtlib.renderer.model.*;
import java.nio.file.*;
import java.util.*;

/** 手元の全モデルの読み込み確認 */
public final class LegacyModelCorpus {
    public static void main(String[] args) throws Exception {
        List<Path> roots = List.of(Path.of("neoforge/src/main/resources/assets/minecraft/models"),
                Path.of("../reference/KaizPatchX-master/src/main/resources/assets/minecraft/models"),
                Path.of("bundled_pack_src"));
        int files = 0, faces = 0, flat = 0, materialLess = 0;
        List<String> failures = new ArrayList<>();
        for (Path root : roots) {
            if (!Files.isDirectory(root)) continue;
            List<Path> models;
            try (var paths = Files.walk(root)) {
                models = paths.filter(p -> p.toString().endsWith(".mqo") || p.toString().endsWith(".mqoz") || p.toString().endsWith(".obj")).sorted().toList();
            }
            for (Path path : models) {
                try {
                    PolygonModel model = ModelLoader.parse(Files.readAllBytes(path), path.getFileName().toString());
                    if (model.groupObjects.isEmpty()) throw new AssertionError("no objects");
                    for (GroupObject group : model.groupObjects) {
                        for (Face face : group.faces) {
                            if (face.vertices.length % 3 != 0) throw new AssertionError("incomplete triangle list");
                            for (Vertex vertex : face.vertices) {
                                if (vertex == null || !Float.isFinite(vertex.x) || !Float.isFinite(vertex.y) || !Float.isFinite(vertex.z))
                                    throw new AssertionError("invalid vertex");
                            }
                            if (face.faceNormal == null || face.vertexNormals == null) throw new AssertionError("no normal");
                            // 面積の無い面の向きは NaN (本家)
                            if (Float.isNaN(face.faceNormal.x)) flat++;
                            faces++;
                        }
                    }
                    // 写しと、後から読む版が同じ形になるか
                    PolygonModel copy = model.deepCopy(), outline = model.outline(() -> model);
                    for (int i = 0; i < model.groupObjects.size(); i++) {
                        int size = model.groupObjects.get(i).faces.size();
                        if (copy.groupObjects.get(i).faces.size() != size || outline.groupObjects.get(i).faces.size() != size
                                || !outline.groupObjects.get(i).name.equals(model.groupObjects.get(i).name)) {
                            throw new AssertionError("copy differs");
                        }
                    }
                    if (model.getMaterials().isEmpty()) materialLess++;
                    files++;
                } catch (Throwable failure) {
                    failures.add(path + " :: " + failure);
                }
            }
        }
        System.out.println("Legacy model corpus: files=" + files + " faces=" + faces + " flat=" + flat + " materialLess=" + materialLess + " failed=" + failures.size());
        failures.forEach(System.out::println);
        if (!failures.isEmpty()) throw new AssertionError("Model corpus failures: " + failures.size());
    }
}
