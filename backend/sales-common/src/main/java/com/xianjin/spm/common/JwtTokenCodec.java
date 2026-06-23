package com.xianjin.spm.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * HS256 JWT 编解码工具。
 */
public final class JwtTokenCodec {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();
    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String ACCESS_TYPE = "access";
    private static final String REFRESH_TYPE = "refresh";

    private JwtTokenCodec() {
    }

    public static String createAccessToken(Long userId, String roleCodes, String secret, long ttlSeconds) {
        return createAccessToken(userId, roleCodes, "", "SELF", 0L, 0L, "", secret, ttlSeconds);
    }

    public static String createAccessToken(
            Long userId,
            String roleCodes,
            String apiPermissions,
            String dataScope,
            Long divisionId,
            Long officeId,
            String customUserIds,
            String secret,
            long ttlSeconds) {
        return createToken(userId, roleCodes, apiPermissions, dataScope, divisionId, officeId,
                customUserIds, ACCESS_TYPE, secret, ttlSeconds);
    }

    public static String createRefreshToken(Long userId, String secret, long ttlSeconds) {
        return createToken(userId, "", "", "SELF", 0L, 0L, "", REFRESH_TYPE, secret, ttlSeconds);
    }

    public static TokenClaims parseAccessToken(String token, String secret) {
        TokenClaims claims = parseToken(token, secret);
        if (!ACCESS_TYPE.equals(claims.tokenType())) {
            throw new BusinessException(401, "invalid access token");
        }
        return claims;
    }

    public static TokenClaims parseRefreshToken(String token, String secret) {
        TokenClaims claims = parseToken(token, secret);
        if (!REFRESH_TYPE.equals(claims.tokenType())) {
            throw new BusinessException(401, "invalid refresh token");
        }
        return claims;
    }

    private static String createToken(
            Long userId,
            String roleCodes,
            String apiPermissions,
            String dataScope,
            Long divisionId,
            Long officeId,
            String customUserIds,
            String tokenType,
            String secret,
            long ttlSeconds) {
        validateSecret(secret);
        long issuedAt = Instant.now().getEpochSecond();
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", String.valueOf(userId));
        payload.put("uid", userId);
        payload.put("roles", roleCodes == null ? "" : roleCodes);
        payload.put("apis", apiPermissions == null ? "" : apiPermissions);
        payload.put("dataScope", dataScope == null || dataScope.isBlank() ? "SELF" : dataScope);
        payload.put("divisionId", divisionId == null ? 0L : divisionId);
        payload.put("officeId", officeId == null ? 0L : officeId);
        payload.put("customUserIds", customUserIds == null ? "" : customUserIds);
        payload.put("type", tokenType);
        payload.put("iat", issuedAt);
        payload.put("exp", issuedAt + ttlSeconds);

        String unsignedToken = base64UrlJson(header) + "." + base64UrlJson(payload);
        return unsignedToken + "." + sign(unsignedToken, secret);
    }

    private static TokenClaims parseToken(String token, String secret) {
        validateSecret(secret);
        if (token == null || token.isBlank()) {
            throw new BusinessException(401, "missing access token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BusinessException(401, "invalid access token");
        }

        String unsignedToken = parts[0] + "." + parts[1];
        if (!signatureMatches(sign(unsignedToken, secret), parts[2])) {
            throw new BusinessException(401, "invalid access token");
        }

        Map<String, Object> claims = jsonMap(parts[1]);
        long expiresAt = longClaim(claims, "exp");
        if (expiresAt <= Instant.now().getEpochSecond()) {
            throw new BusinessException(401, "invalid access token");
        }

        return new TokenClaims(
                longClaim(claims, "uid"),
                stringClaim(claims, "roles"),
                stringClaim(claims, "apis"),
                stringClaim(claims, "dataScope"),
                longClaim(claims, "divisionId"),
                longClaim(claims, "officeId"),
                stringClaim(claims, "customUserIds"),
                stringClaim(claims, "type"),
                longClaim(claims, "iat"),
                expiresAt
        );
    }

    private static String base64UrlJson(Map<String, Object> value) {
        try {
            return BASE64_URL_ENCODER.encodeToString(OBJECT_MAPPER.writeValueAsBytes(value));
        } catch (Exception ex) {
            throw new IllegalStateException("failed to write jwt json", ex);
        }
    }

    private static Map<String, Object> jsonMap(String encodedJson) {
        try {
            byte[] json = BASE64_URL_DECODER.decode(encodedJson);
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {
            });
        } catch (Exception ex) {
            throw new BusinessException(401, "invalid access token");
        }
    }

    private static String sign(String unsignedToken, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            return BASE64_URL_ENCODER.encodeToString(mac.doFinal(unsignedToken.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("failed to sign jwt", ex);
        }
    }

    private static boolean signatureMatches(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.US_ASCII),
                actual.getBytes(StandardCharsets.US_ASCII));
    }

    private static String stringClaim(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private static long longClaim(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception ex) {
            throw new BusinessException(401, "invalid access token");
        }
    }

    private static void validateSecret(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new BusinessException(500, "jwt secret is not configured");
        }
    }

    public record TokenClaims(
            Long userId,
            String roleCodes,
            String apiPermissions,
            String dataScope,
            Long divisionId,
            Long officeId,
            String customUserIds,
            String tokenType,
            long issuedAt,
            long expiresAt) {
    }
}
