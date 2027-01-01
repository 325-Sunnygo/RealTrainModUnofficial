package jp.ngt.rtm.block.decoration;

import jp.ngt.ngtlib.io.NGTLog;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** 装飾ブロックの一覧 */
public final class DecorationStore {
    public static final DecorationStore INSTANCE = new DecorationStore();

    public static final String PACKET_PREFIX = "decoration:";
    public static final String FILE_SUFFIX = ".json";
    public static final String SAVE_DIR = "ngt/rtm/decoration";
    private static final Pattern FILE_NAME = Pattern.compile("[^/\\\\:*?\"<>|\\p{Cntrl}]{1,128}");

    private final Map<String, DecorationModel> modelMap = new HashMap<>();
    private final Map<String, DecorationModel> serverModelMap = new HashMap<>();

    private DecorationStore() {
    }

    /** 画面側から登録する */
    public void registerModelOnClient(DecorationModel model) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
            new com.portofino.realtrainmodunofficial.network.DecorationRegisterPayload(model.toJson()));
    }

    /** 使えるテクスチャ。画面側だけ */
    public List<jp.ngt.mccompat.ResourceLocation> getAllIcon() {
        return com.portofino.realtrainmodunofficial.client.renderer.DecorationRenderer.listTextures().stream()
            .map(jp.ngt.mccompat.ResourceLocation::new).toList();
    }

    public void setModel(String json) {
        try {
            DecorationModel model = DecorationModel.fromJson(json);
            if (model != null && model.name != null) {
                this.modelMap.put(model.name, model);
            }
        } catch (Exception e) {
            NGTLog.debug("[DecorationStore] Sync failed", e);
        }
    }

    /** JSON か DecorationModel を登録 */
    public void registerModel(Object source, Object world) {
        DecorationModel model;
        try {
            model = source instanceof DecorationModel given ? given : DecorationModel.fromJson(String.valueOf(source));
        } catch (com.google.gson.JsonParseException e) {
            NGTLog.debug("[DecorationStore] Register parse failed", e);
            return;
        }
        // 名前はファイル名になる
        if (model == null || model.name == null || !FILE_NAME.matcher(model.name).matches()) {
            return;
        }
        this.serverModelMap.put(model.name, model);
        this.saveModel(model, world);
        net.neoforged.neoforge.network.PacketDistributor.sendToAllPlayers(
            new com.portofino.realtrainmodunofficial.network.DecorationSyncPayload(model.toJson()));
    }

    /** ワールドかサーバー */
    private static MinecraftServer serverOf(Object world) {
        return world instanceof MinecraftServer server ? server : jp.ngt.ngtlib.block.BlockUtil.toLevel(world).getServer();
    }

    public void saveModel(DecorationModel model, Object world) {
        try {
            Path folder = this.getSaveFolder(world).toPath();
            Files.writeString(folder.resolve(model.name + FILE_SUFFIX), model.toJson());
        } catch (IOException e) {
            NGTLog.debug("[DecorationStore] Save failed", e);
        }
    }

    public void loadModels(Object world) {
        this.serverModelMap.clear();
        try {
            Path folder = this.getSaveFolder(world).toPath();
            try (Stream<Path> stream = Files.list(folder)) {
                stream.filter(p -> p.getFileName().toString().endsWith(FILE_SUFFIX)).forEach(p -> {
                    try {
                        DecorationModel model = DecorationModel.fromJson(Files.readString(p));
                        if (model != null && model.name != null) {
                            this.serverModelMap.put(model.name, model);
                        }
                    } catch (Exception e) {
                        NGTLog.debug("[DecorationStore] Load failed", e);
                    }
                });
            }
        } catch (IOException e) {
            NGTLog.debug("[DecorationStore] Scan failed", e);
        }
    }

    public void syncAllTo(net.minecraft.server.level.ServerPlayer player) {
        for (DecorationModel model : this.serverModelMap.values()) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new com.portofino.realtrainmodunofficial.network.DecorationSyncPayload(model.toJson()));
        }
    }

    public java.io.File getSaveFolder(Object world) {
        java.io.File folder = serverOf(world).getWorldPath(LevelResource.ROOT).resolve(SAVE_DIR).toFile();
        folder.mkdirs();
        return folder;
    }

    public DecorationModel getModel(String name) {
        DecorationModel model = this.modelMap.get(name);
        return model != null ? model : DecorationModel.DEFAULT_MODEL;
    }

    public List<DecorationModel> getModels() {
        List<DecorationModel> list = new ArrayList<>(this.modelMap.values());
        list.sort(Comparator.comparing(m -> m.name));
        return list;
    }
}
