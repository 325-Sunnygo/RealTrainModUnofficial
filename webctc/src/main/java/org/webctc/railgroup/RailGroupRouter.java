package org.webctc.railgroup;

import com.sun.net.httpserver.HttpExchange;
import net.minecraft.server.MinecraftServer;
import org.webctc.HttpUtil;
import org.webctc.HttpUtil.Reply;
import org.webctc.railgroup.RailGroupData.RailGroup;
import org.webctc.railgroup.RailGroupData.RailGroupFolder;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 本家 org.webctc.router.api.RailGroupRouter の移植。
 * GET/POST /api/railgroups、GET/POST /api/railgroups/folders、
 * PUT/DELETE /api/railgroups(/folders)/{uuid}、GET /api/railgroups/state?uuids=a,b,c。
 * (本家の WebSocket 購読はポーリング API に置換。)
 */
public final class RailGroupRouter {

    private RailGroupRouter() {
    }

    public static void handle(HttpExchange exchange, String path, MinecraftServer server) throws IOException {
        String method = HttpUtil.method(exchange);
        String rest = path.substring("/api/railgroups".length()).replaceAll("^/+|/+$", "");
        String uuids = HttpUtil.queryParam(exchange, "uuids");
        String body = method.equals("PUT") ? HttpUtil.readBody(exchange) : "";
        HttpUtil.send(exchange, HttpUtil.onServer(server, () -> route(method, rest, uuids, body)));
    }

    /** サーバースレッドで実行される。 */
    private static Reply route(String method, String rest, String uuids, String body) {
        if (rest.isEmpty()) {
            switch (method) {
                case "GET" -> { return Reply.ok(RailGroupData.railGroupsJson()); }
                case "POST" -> {
                    RailGroup railGroup = new RailGroup();
                    RailGroupData.railGroupList.add(railGroup);
                    RailGroupData.markDirty();
                    return Reply.ok(RailGroupData.toJson(railGroup));
                }
                default -> { return Reply.error(405, "method not allowed"); }
            }
        }

        if (rest.equals("state")) {
            return Reply.ok(RailGroupData.stateJson(uuids == null || uuids.isBlank()
                    ? List.of() : Arrays.asList(uuids.split(","))));
        }

        if (rest.equals("folders")) {
            switch (method) {
                case "GET" -> { return Reply.ok(RailGroupData.foldersJson()); }
                case "POST" -> {
                    RailGroupFolder folder = new RailGroupFolder();
                    RailGroupData.folderList.add(folder);
                    RailGroupData.markDirty();
                    return Reply.ok(RailGroupData.toJson(folder));
                }
                default -> { return Reply.error(405, "method not allowed"); }
            }
        }

        if (rest.startsWith("folders/")) {
            String uuid = rest.substring("folders/".length());
            RailGroupFolder folder = RailGroupData.findFolder(uuid);
            if (folder == null) {
                return Reply.error(404, "not found");
            }
            switch (method) {
                case "PUT" -> {
                    RailGroupFolder updated = RailGroupData.parseFolder(body);
                    if (updated == null) {
                        return Reply.error(400, "bad body");
                    }
                    folder.name = updated.name;
                    folder.parentUuid = updated.parentUuid;
                    RailGroupData.markDirty();
                    return Reply.ok(RailGroupData.toJson(folder));
                }
                case "DELETE" -> {
                    //本家: 子フォルダ/所属 RailGroup は親フォルダへ付け替え
                    String parentUuid = folder.parentUuid;
                    RailGroupData.folderList.stream()
                            .filter(f -> folder.uuid.equals(f.parentUuid))
                            .forEach(f -> f.parentUuid = parentUuid);
                    RailGroupData.railGroupList.stream()
                            .filter(rg -> folder.uuid.equals(rg.folderUuid))
                            .forEach(rg -> rg.folderUuid = parentUuid);
                    RailGroupData.folderList.remove(folder);
                    RailGroupData.markDirty();
                    return Reply.ok("{\"ok\":true}");
                }
                default -> { return Reply.error(405, "method not allowed"); }
            }
        }

        ///api/railgroups/{uuid}
        RailGroup railGroup = RailGroupData.findRailGroup(rest);
        if (railGroup == null) {
            return Reply.error(404, "not found");
        }
        switch (method) {
            case "GET" -> { return Reply.ok(RailGroupData.toJson(railGroup)); }
            case "PUT" -> {
                RailGroup updated = RailGroupData.parseRailGroup(body);
                if (updated == null) {
                    return Reply.error(400, "bad body");
                }
                railGroup.updateBy(updated);
                RailGroupData.markDirty();
                return Reply.ok(RailGroupData.toJson(railGroup));
            }
            case "DELETE" -> {
                RailGroupData.railGroupList.remove(railGroup);
                RailGroupData.markDirty();
                return Reply.ok("{\"ok\":true}");
            }
            default -> { return Reply.error(405, "method not allowed"); }
        }
    }
}
