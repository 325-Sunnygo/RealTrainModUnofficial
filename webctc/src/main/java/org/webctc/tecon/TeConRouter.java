package org.webctc.tecon;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import net.minecraft.server.MinecraftServer;
import org.webctc.HttpUtil;
import org.webctc.HttpUtil.Reply;

import java.io.IOException;

/**
 * 本家 org.webctc.router.api.TeConRouter の移植。
 * GET/POST /api/tecons、GET/PUT/DELETE /api/tecons/{uuid}、
 * GET /api/tecons/{uuid}/runtime、POST /api/tecons/{uuid}/operate。
 */
public final class TeConRouter {

    private TeConRouter() {
    }

    public static void handle(HttpExchange exchange, String path, MinecraftServer server) throws IOException {
        String method = HttpUtil.method(exchange);
        String rest = path.substring("/api/tecons".length()).replaceAll("^/+|/+$", "");
        JsonObject body = method.equals("GET") ? null : HttpUtil.readJsonObject(exchange);
        HttpUtil.send(exchange, HttpUtil.onServer(server, () -> route(method, rest, body)));
    }

    /** サーバースレッドで実行される。 */
    private static Reply route(String method, String rest, JsonObject body) {
        if (rest.isEmpty()) {
            switch (method) {
                case "GET" -> { return Reply.ok(TeConData.listJson()); }
                case "POST" -> {
                    JsonObject teCon = TeConData.create();
                    TeConData.markDirty();
                    return Reply.ok(TeConData.toJson(teCon));
                }
                default -> { return Reply.error(405, "method not allowed"); }
            }
        }

        String uuid = rest.contains("/") ? rest.substring(0, rest.indexOf('/')) : rest;
        String sub = rest.contains("/") ? rest.substring(rest.indexOf('/') + 1) : "";
        JsonObject teCon = TeConData.teConList.get(uuid);
        if (teCon == null) {
            return Reply.error(404, "not found");
        }

        if (sub.equals("runtime")) {
            return Reply.ok(TeConRuntimeManager.runtimeStateJson(teCon));
        }

        if (sub.equals("operate")) {
            if (!"POST".equals(method)) {
                return Reply.error(405, "method not allowed");
            }
            JsonObject request = body;
            if (request == null || !request.has("leverId") || !request.has("side")
                    || !request.has("actionType")) {
                return Reply.error(400, "bad body");
            }
            String leverId = request.get("leverId").getAsString();
            String side = request.get("side").getAsString();
            String routeId = request.has("routeId") && !request.get("routeId").isJsonNull()
                    ? request.get("routeId").getAsString() : null;
            String actionType = request.get("actionType").getAsString();
            String response = TeConRuntimeManager.operate(teCon, leverId, side, routeId, actionType);
            return new Reply(response.startsWith("{\"ok\":true") ? 200 : 409, response);
        }

        switch (method) {
            case "GET" -> { return Reply.ok(TeConData.toJson(teCon)); }
            case "PUT" -> {
                JsonObject updated = body;
                if (updated == null) {
                    return Reply.error(400, "bad body");
                }
                TeConData.updateBy(teCon, updated);
                TeConData.markDirty();
                return Reply.ok(TeConData.toJson(teCon));
            }
            case "DELETE" -> {
                TeConData.delete(uuid);
                TeConData.markDirty();
                return Reply.ok("{\"ok\":true}");
            }
            default -> { return Reply.error(405, "method not allowed"); }
        }
    }
}
