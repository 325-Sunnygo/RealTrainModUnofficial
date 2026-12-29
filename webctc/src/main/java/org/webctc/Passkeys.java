package org.webctc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Passkey (WebAuthn) の検証。本家 WebAuthnProcedure が webauthn4j に任せている部分を JDK だけで行う。
 * 本家と同じく ES256 / RS256 のみ、本人確認 (UV) 必須、アテステーションの証明書は検証しない。
 */
final class Passkeys {

    private static final int FLAG_USER_PRESENT = 0x01;
    private static final int FLAG_USER_VERIFIED = 0x04;
    private static final int FLAG_ATTESTED_DATA = 0x40;
    private static final int AUTH_DATA_HEADER = 37;

    private Passkeys() {
    }

    /** 登録応答を検証し、保存用の資格情報を返す。 */
    static JsonObject register(JsonObject response, String challenge, String origin, String rpId,
                               PlayerSessionManager.PlayerData player) throws GeneralSecurityException {
        checkClientData(decode(response, "clientDataJSON"), "webauthn.create", challenge, origin);
        if (!(new Cbor(ByteBuffer.wrap(decode(response, "attestationObject"))).read() instanceof Map<?, ?> attestation)
                || !(attestation.get("authData") instanceof byte[] authData)) {
            throw new GeneralSecurityException("bad attestation");
        }
        int counter = checkAuthenticatorData(authData, rpId);
        if ((authData[32] & FLAG_ATTESTED_DATA) == 0) {
            throw new GeneralSecurityException("no credential data");
        }
        ByteBuffer buffer = ByteBuffer.wrap(authData);
        buffer.position(AUTH_DATA_HEADER + 16); // AAGUID は使わない
        byte[] id = new byte[Short.toUnsignedInt(buffer.getShort())];
        buffer.get(id);
        if (!(new Cbor(buffer).read() instanceof Map<?, ?> cose)) {
            throw new GeneralSecurityException("bad key");
        }

        JsonObject credential = new JsonObject();
        credential.addProperty("uuid", player.uuid().toString());
        credential.addProperty("name", player.name());
        credential.addProperty("id", encode(id));
        credential.addProperty("alg", number(cose, 3));
        credential.addProperty("key", encode(publicKey(cose).getEncoded()));
        credential.addProperty("counter", Integer.toUnsignedLong(counter));
        return credential;
    }

    /** ログイン応答を検証する。成功すると資格情報の counter を進める。 */
    static PlayerSessionManager.PlayerData authenticate(JsonObject response, String challenge, String origin,
                                                        String rpId, JsonArray credentials)
            throws GeneralSecurityException {
        String owner = new String(decode(response, "userHandle"), StandardCharsets.UTF_8);
        String id = encode(decode(response, "id"));
        JsonObject credential = null;
        for (JsonElement element : credentials) {
            JsonObject candidate = element.getAsJsonObject();
            if (candidate.get("id").getAsString().equals(id) && candidate.get("uuid").getAsString().equals(owner)) {
                credential = candidate;
            }
        }
        if (credential == null) {
            throw new GeneralSecurityException("unknown credential");
        }

        byte[] clientData = decode(response, "clientDataJSON");
        byte[] authData = decode(response, "authenticatorData");
        checkClientData(clientData, "webauthn.get", challenge, origin);
        long counter = Integer.toUnsignedLong(checkAuthenticatorData(authData, rpId));

        boolean ec = credential.get("alg").getAsLong() == -7;
        PublicKey key = KeyFactory.getInstance(ec ? "EC" : "RSA")
                .generatePublic(new X509EncodedKeySpec(Base64.getUrlDecoder().decode(credential.get("key").getAsString())));
        Signature signature = Signature.getInstance(ec ? "SHA256withECDSA" : "SHA256withRSA");
        signature.initVerify(key);
        signature.update(authData);
        signature.update(sha256(clientData));
        if (!signature.verify(decode(response, "signature"))) {
            throw new GeneralSecurityException("bad signature");
        }
        // 複製された認証器の検出。0 のままの認証器は counter に対応していない
        long previous = credential.get("counter").getAsLong();
        if ((counter != 0 || previous != 0) && counter <= previous) {
            throw new GeneralSecurityException("counter went back");
        }
        credential.addProperty("counter", counter);
        return new PlayerSessionManager.PlayerData(credential.get("name").getAsString(), UUID.fromString(owner));
    }

    static String encode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private static byte[] decode(JsonObject object, String field) throws GeneralSecurityException {
        if (!object.has(field) || !object.get(field).isJsonPrimitive()) {
            throw new GeneralSecurityException("missing " + field);
        }
        return Base64.getUrlDecoder().decode(object.get(field).getAsString());
    }

    private static void checkClientData(byte[] json, String type, String challenge, String origin)
            throws GeneralSecurityException {
        JsonObject data = JsonParser.parseString(new String(json, StandardCharsets.UTF_8)).getAsJsonObject();
        if (!type.equals(data.get("type").getAsString())
                || !challenge.equals(data.get("challenge").getAsString())
                || !origin.equalsIgnoreCase(data.get("origin").getAsString())) {
            throw new GeneralSecurityException("client data mismatch");
        }
    }

    /** @return 署名カウンター */
    private static int checkAuthenticatorData(byte[] data, String rpId) throws GeneralSecurityException {
        if (data.length < AUTH_DATA_HEADER
                || !Arrays.equals(Arrays.copyOf(data, 32), sha256(rpId.getBytes(StandardCharsets.UTF_8)))) {
            throw new GeneralSecurityException("rp mismatch");
        }
        int required = FLAG_USER_PRESENT | FLAG_USER_VERIFIED;
        if ((data[32] & required) != required) {
            throw new GeneralSecurityException("user not verified");
        }
        return ByteBuffer.wrap(data).getInt(33);
    }

    private static PublicKey publicKey(Map<?, ?> cose) throws GeneralSecurityException {
        long type = number(cose, 1);
        long algorithm = number(cose, 3);
        if (type == 2 && algorithm == -7 && number(cose, -1) == 1) {
            AlgorithmParameters curve = AlgorithmParameters.getInstance("EC");
            curve.init(new ECGenParameterSpec("secp256r1"));
            return KeyFactory.getInstance("EC").generatePublic(new ECPublicKeySpec(
                    new ECPoint(integer(cose, -2), integer(cose, -3)), curve.getParameterSpec(ECParameterSpec.class)));
        }
        if (type == 3 && algorithm == -257) {
            return KeyFactory.getInstance("RSA").generatePublic(
                    new RSAPublicKeySpec(integer(cose, -1), integer(cose, -2)));
        }
        throw new GeneralSecurityException("unsupported key");
    }

    private static long number(Map<?, ?> map, long key) throws GeneralSecurityException {
        if (map.get(key) instanceof Long value) {
            return value;
        }
        throw new GeneralSecurityException("bad key");
    }

    private static BigInteger integer(Map<?, ?> map, long key) throws GeneralSecurityException {
        if (map.get(key) instanceof byte[] value) {
            return new BigInteger(1, value);
        }
        throw new GeneralSecurityException("bad key");
    }

    private static byte[] sha256(byte[] data) throws GeneralSecurityException {
        return MessageDigest.getInstance("SHA-256").digest(data);
    }

    /** WebAuthn が使う範囲の CBOR (整数・バイト列・文字列・配列・マップ・真偽値)。 */
    private record Cbor(ByteBuffer in) {
        private static final int MAX_DEPTH = 8;

        Object read() throws GeneralSecurityException {
            return read(0);
        }

        private Object read(int depth) throws GeneralSecurityException {
            if (depth > MAX_DEPTH) {
                throw new GeneralSecurityException("cbor too deep");
            }
            int head = Byte.toUnsignedInt(in.get());
            int info = head & 31;
            long value = switch (info) {
                case 24 -> Byte.toUnsignedLong(in.get());
                case 25 -> Short.toUnsignedLong(in.getShort());
                case 26 -> Integer.toUnsignedLong(in.getInt());
                case 27 -> in.getLong();
                default -> info;
            };
            if (info > 27 || value < 0) {
                throw new GeneralSecurityException("unsupported cbor");
            }
            switch (head >> 5) {
                case 0:
                    return value;
                case 1:
                    return -1 - value;
                case 2:
                    return bytes(value);
                case 3:
                    return new String(bytes(value), StandardCharsets.UTF_8);
                case 4: {
                    Object[] array = new Object[length(value)];
                    for (int i = 0; i < array.length; i++) {
                        array[i] = read(depth + 1);
                    }
                    return array;
                }
                case 5: {
                    Map<Object, Object> map = new HashMap<>();
                    for (int i = length(value); i > 0; i--) {
                        Object key = read(depth + 1);
                        map.put(key, read(depth + 1));
                    }
                    return map;
                }
                case 7:
                    if (info == 20 || info == 21) {
                        return info == 21;
                    }
                    // fall through
                default:
                    throw new GeneralSecurityException("unsupported cbor");
            }
        }

        private int length(long value) throws GeneralSecurityException {
            if (value > in.remaining()) {
                throw new GeneralSecurityException("truncated cbor");
            }
            return (int) value;
        }

        private byte[] bytes(long value) throws GeneralSecurityException {
            byte[] result = new byte[length(value)];
            in.get(result);
            return result;
        }
    }
}
