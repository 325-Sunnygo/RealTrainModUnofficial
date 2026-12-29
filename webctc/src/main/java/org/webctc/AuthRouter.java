package org.webctc;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

/**
 * 本家 AuthRouter の移植。本家と同じく、閲覧用の GET API と地図は誰でも見られ、
 * /p/ 以下のページと、データを変更する API はログインが要る。
 */
final class AuthRouter {

    private static final String SESSION_COOKIE = "WEBCTC_SESSION";
    private static final String CHALLENGE_COOKIE = "WEBCTC_CHALLENGE";
    private static final String CREDENTIALS = "credentials";

    private AuthRouter() {
    }

    /** @return 応答済みなら true (ログインが必要な要求だった) */
    static boolean reject(HttpExchange exchange, String path) throws IOException {
        String method = HttpUtil.method(exchange);
        boolean read = method.equals("GET") || method.equals("HEAD");
        if (path.equals("/api") || path.startsWith("/api/")) {
            if (read && !path.endsWith("/notch") && !path.endsWith("/state") || path.equals("/api/railgroups/state")) {
                return false;
            }
            if (exchange.getRequestHeaders().containsKey("Origin") && origin(exchange) == null) {
                HttpUtil.send(exchange, HttpUtil.Reply.error(403, "origin forbidden"));
                return true;
            }
            if (sessionOf(exchange) == null) {
                HttpUtil.send(exchange, HttpUtil.Reply.error(401, "login required"));
                return true;
            }
            return false;
        }
        if ((path.equals("/p") || path.startsWith("/p/")) && sessionOf(exchange) == null) {
            redirect(exchange, "/login");
            return true;
        }
        return false;
    }

    static void handle(HttpExchange exchange, String path, MinecraftServer server) throws IOException {
        switch (path) {
            case "/auth/mc-session-login" -> keyLogin(exchange);
            case "/auth/profile" -> profile(exchange);
            case "/auth/logout" -> {
                PlayerSessionManager.logout(cookie(exchange, SESSION_COOKIE));
                setCookie(exchange, SESSION_COOKIE, "", 0);
                redirect(exchange, "/");
            }
            case "/auth/webauthn/auth-challenge", "/auth/webauthn/authenticate",
                 "/auth/webauthn/challenge", "/auth/webauthn/register" -> passkey(exchange, path, server);
            default -> HttpUtil.send(exchange, HttpUtil.Reply.error(404, "not found"));
        }
    }

    private static void keyLogin(HttpExchange exchange) throws IOException {
        // 本家と同じく、ブラウザ以外 (リンクのプレビュー取得など) にキーを消費させない
        String agent = exchange.getRequestHeaders().getFirst("User-Agent");
        if (agent == null || !agent.toLowerCase(java.util.Locale.ROOT).contains("mozilla")) {
            HttpUtil.send(exchange, HttpUtil.Reply.error(400, "browser required"));
            return;
        }
        String token = PlayerSessionManager.useKey(HttpUtil.queryParam(exchange, "key"));
        if (token == null) {
            redirect(exchange, "/login?failed");
            return;
        }
        setCookie(exchange, SESSION_COOKIE, token, PlayerSessionManager.SESSION_SECONDS);
        redirect(exchange, "/p/account");
    }

    private static void profile(HttpExchange exchange) throws IOException {
        PlayerSessionManager.PlayerData data = sessionOf(exchange);
        if (data == null) {
            HttpUtil.send(exchange, HttpUtil.Reply.error(401, "login required"));
            return;
        }
        JsonObject json = new JsonObject();
        json.addProperty("id", data.name());
        json.addProperty("uuid", data.uuid().toString());
        HttpUtil.send(exchange, HttpUtil.Reply.ok(json.toString()));
    }

    //------------------------------------------------------------ Passkey (本家 WebAuthnProcedure)

    private static void passkey(HttpExchange exchange, String path, MinecraftServer server) throws IOException {
        if (!HttpUtil.method(exchange).equals("POST")) {
            HttpUtil.send(exchange, HttpUtil.Reply.error(405, "method not allowed"));
            return;
        }
        URI origin = origin(exchange);
        if (origin == null) {
            HttpUtil.send(exchange, HttpUtil.Reply.error(403, "origin forbidden"));
            return;
        }
        PlayerSessionManager.PlayerData player = sessionOf(exchange);
        boolean registration = path.endsWith("/challenge") || path.endsWith("/register");
        if (registration && player == null) {
            HttpUtil.send(exchange, HttpUtil.Reply.error(401, "login required"));
            return;
        }
        if (path.endsWith("challenge")) {
            String challenge = Passkeys.encode(PlayerSessionManager.randomBytes(32));
            setCookie(exchange, CHALLENGE_COOKIE, PlayerSessionManager.createChallenge(challenge),
                    PlayerSessionManager.CHALLENGE_SECONDS);
            HttpUtil.send(exchange, HttpUtil.Reply.ok(options(challenge, origin.getHost(), registration ? player : null)));
            return;
        }

        String challenge = PlayerSessionManager.useChallenge(cookie(exchange, CHALLENGE_COOKIE));
        setCookie(exchange, CHALLENGE_COOKIE, "", 0);
        JsonObject body = HttpUtil.readJsonObject(exchange);
        if (challenge == null || body == null) {
            HttpUtil.send(exchange, HttpUtil.Reply.error(401, "passkey rejected"));
            return;
        }
        PlayerSessionManager.PlayerData[] loggedIn = new PlayerSessionManager.PlayerData[1];
        HttpUtil.Reply reply = HttpUtil.onServer(server, () -> {
            WebCTCSavedData data = WebCTCSavedData.get(server.overworld());
            JsonArray credentials = JsonParser.parseString(data.get(CREDENTIALS)).getAsJsonArray();
            try {
                if (registration) {
                    credentials.add(Passkeys.register(body, challenge, origin.toString(), origin.getHost(), player));
                } else {
                    loggedIn[0] = Passkeys.authenticate(body, challenge, origin.toString(), origin.getHost(), credentials);
                }
            } catch (GeneralSecurityException | RuntimeException e) {
                WebCTCCore.LOGGER.warn("Passkey rejected: {}", e.toString());
                return HttpUtil.Reply.error(401, "passkey rejected");
            }
            data.set(CREDENTIALS, credentials.toString());
            return HttpUtil.Reply.ok("{\"ok\":true}");
        });
        if (reply.status() == 200 && loggedIn[0] != null) {
            setCookie(exchange, SESSION_COOKIE, PlayerSessionManager.login(loggedIn[0]),
                    PlayerSessionManager.SESSION_SECONDS);
        }
        HttpUtil.send(exchange, reply);
    }

    /** player があれば登録用、無ければログイン用の要求。 */
    private static String options(String challenge, String host, PlayerSessionManager.PlayerData player) {
        JsonObject json = new JsonObject();
        json.addProperty("challenge", challenge);
        json.addProperty("timeout", PlayerSessionManager.CHALLENGE_SECONDS * 1000);
        if (player == null) {
            json.addProperty("rpId", host);
            json.addProperty("userVerification", "required");
            return json.toString();
        }
        JsonObject rp = new JsonObject();
        rp.addProperty("name", "WebCTC");
        rp.addProperty("id", host);
        json.add("rp", rp);
        JsonObject user = new JsonObject();
        user.addProperty("id", Passkeys.encode(player.uuid().toString().getBytes(StandardCharsets.UTF_8)));
        user.addProperty("name", player.name());
        user.addProperty("displayName", player.name());
        json.add("user", user);
        JsonArray algorithms = new JsonArray();
        for (int algorithm : new int[]{-7, -257}) {
            JsonObject entry = new JsonObject();
            entry.addProperty("type", "public-key");
            entry.addProperty("alg", algorithm);
            algorithms.add(entry);
        }
        json.add("pubKeyCredParams", algorithms);
        JsonObject selection = new JsonObject();
        selection.addProperty("residentKey", "required");
        selection.addProperty("requireResidentKey", true);
        selection.addProperty("userVerification", "required");
        json.add("authenticatorSelection", selection);
        return json.toString();
    }

    //------------------------------------------------------------ helpers

    /** Origin ヘッダーが WebCTC 自身のもの (Host か設定の access url) ならそれを、違えば null を返す。 */
    private static URI origin(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Origin");
        if (header == null) {
            return null;
        }
        try {
            URI origin = URI.create(header);
            String host = exchange.getRequestHeaders().getFirst("Host");
            boolean own = origin.getRawAuthority() != null && origin.getHost() != null
                    && (origin.getRawAuthority().equalsIgnoreCase(host) || header.equalsIgnoreCase(WebCTCConfig.accessUrlOrigin()));
            return own ? origin : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static PlayerSessionManager.PlayerData sessionOf(HttpExchange exchange) {
        return PlayerSessionManager.getSession(cookie(exchange, SESSION_COOKIE));
    }

    private static String cookie(HttpExchange exchange, String name) {
        var headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) {
            return null;
        }
        for (String header : headers) {
            for (String cookie : header.split(";")) {
                String[] pair = cookie.trim().split("=", 2);
                if (pair.length == 2 && pair[0].equals(name)) {
                    return pair[1];
                }
            }
        }
        return null;
    }

    private static void setCookie(HttpExchange exchange, String name, String value, int seconds) {
        URI origin = origin(exchange);
        boolean https = origin != null ? "https".equals(origin.getScheme())
                : WebCTCConfig.accessUrlOrigin().startsWith("https://");
        exchange.getResponseHeaders().add("Set-Cookie", name + "=" + value + "; Path=/; Max-Age=" + seconds
                + "; HttpOnly; SameSite=Lax" + (https ? "; Secure" : ""));
    }

    private static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }
}
