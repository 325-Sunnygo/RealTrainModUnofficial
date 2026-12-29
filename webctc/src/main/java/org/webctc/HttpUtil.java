package org.webctc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** ルーター共通の HTTP ヘルパー。 */
public final class HttpUtil {

    private HttpUtil() {
    }

    private static final int MAX_BODY_BYTES = 4 * 1024 * 1024;
    private static final long SERVER_TIMEOUT_SECONDS = 5L;

    /** 応答の中身。サーバースレッドで作り、送信は HTTP スレッドで行う。 */
    public record Reply(int status, String body) {
        public static Reply ok(String body) {
            return new Reply(200, body);
        }

        public static Reply error(int status, String message) {
            return new Reply(status, "{\"error\":\"" + message + "\"}");
        }
    }

    /**
     * ワールド・列車・連動装置のデータはサーバースレッドの物なので、必ずここを通して触る。
     * (1.21 の Level.getBlockEntity は別スレッドから呼ぶと常に null を返す)
     */
    public static Reply onServer(net.minecraft.server.MinecraftServer server, java.util.function.Supplier<Reply> work)
            throws IOException {
        if (server == null || !server.isRunning()) {
            return Reply.error(503, "server not ready");
        }
        try {
            return server.submit(work).get(SERVER_TIMEOUT_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Reply.error(503, "interrupted");
        } catch (java.util.concurrent.TimeoutException e) {
            return Reply.error(503, "server busy");
        } catch (java.util.concurrent.ExecutionException e) {
            WebCTCCore.LOGGER.warn("Request failed", e.getCause());
            return Reply.error(500, "internal error");
        }
    }

    public static void send(HttpExchange exchange, Reply reply) throws IOException {
        sendJson(exchange, reply.status(), reply.body());
    }

    public static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    public static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            byte[] body = input.readNBytes(MAX_BODY_BYTES + 1);
            if (body.length > MAX_BODY_BYTES) {
                throw new IOException("Request body too large");
            }
            return new String(body, StandardCharsets.UTF_8);
        }
    }

    public static JsonObject readJsonObject(HttpExchange exchange) throws IOException {
        try {
            var el = JsonParser.parseString(readBody(exchange));
            return el.isJsonObject() ? el.getAsJsonObject() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static String method(HttpExchange exchange) {
        return exchange.getRequestMethod().toUpperCase();
    }

    public static String queryParam(HttpExchange exchange, String key) {
        String query = exchange.getRequestURI().getQuery();
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(key)) {
                return java.net.URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
