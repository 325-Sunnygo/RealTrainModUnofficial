package org.webctc;

import net.minecraft.server.level.ServerPlayer;

import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 本家 PlayerLoginKeys と Ktor のセッションの移植。
 * /webctc auth → ワンタイムキー発行 → ブラウザで /auth/mc-session-login?key= を開くとログインできる。
 */
public final class PlayerSessionManager {

    public record PlayerData(String name, UUID uuid) {
    }

    private record Entry<T>(T value, long expires) {
    }

    /** 期限付きの、推測できないキー → 値。 */
    private static final class Tokens<T> {
        private final Map<String, Entry<T>> entries = new ConcurrentHashMap<>();
        private final int length;
        private final long lifetime;

        Tokens(int length, long lifetimeSeconds) {
            this.length = length;
            this.lifetime = lifetimeSeconds * 1000L;
        }

        String issue(T value) {
            long now = System.currentTimeMillis();
            entries.values().removeIf(entry -> entry.expires() <= now);
            String key = generateKey(length);
            entries.put(key, new Entry<>(value, now + lifetime));
            return key;
        }

        T get(String key) {
            return live(key == null ? null : entries.get(key));
        }

        T consume(String key) {
            return live(key == null ? null : entries.remove(key));
        }

        private T live(Entry<T> entry) {
            return entry == null || entry.expires() <= System.currentTimeMillis() ? null : entry.value();
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    /** ログインの有効時間 (本家 user-session の maxAge)。 */
    static final int SESSION_SECONDS = 60 * 60 * 6;
    /** Passkey の応答を待つ時間。 */
    static final int CHALLENGE_SECONDS = 120;

    private static final Tokens<PlayerData> oneTimeKeys = new Tokens<>(16, 60 * 10);
    private static final Tokens<PlayerData> sessions = new Tokens<>(32, SESSION_SECONDS);
    private static final Tokens<String> challenges = new Tokens<>(32, CHALLENGE_SECONDS);

    private PlayerSessionManager() {
    }

    /** /webctc auth 用のワンタイムキー。 */
    public static String createSession(ServerPlayer player) {
        return oneTimeKeys.issue(new PlayerData(player.getGameProfile().getName(), player.getUUID()));
    }

    /** ワンタイムキーを消費してセッショントークンを発行。無効なら null。 */
    public static String useKey(String key) {
        PlayerData data = oneTimeKeys.consume(key);
        return data == null ? null : login(data);
    }

    public static String login(PlayerData data) {
        return sessions.issue(data);
    }

    public static PlayerData getSession(String token) {
        return sessions.get(token);
    }

    public static void logout(String token) {
        sessions.consume(token);
    }

    static String createChallenge(String challenge) {
        return challenges.issue(challenge);
    }

    static String useChallenge(String token) {
        return challenges.consume(token);
    }

    static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    /** サーバー停止時に全員をログアウトさせる。 */
    static void clear() {
        oneTimeKeys.entries.clear();
        sessions.entries.clear();
        challenges.entries.clear();
    }

    private static String generateKey(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
