package com.xianjin.spm.auth.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.JwtTokenCodec;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * token 创建、解析和注销服务。
 */
@Service
public class TokenService {
    private static final long REFRESH_TOKEN_TTL_DAYS = 30;

    private final StringRedisTemplate redisTemplate;
    private final long tokenTtlSeconds;
    private final String jwtSecret;

    public TokenService(
            StringRedisTemplate redisTemplate,
            @Value("${auth.token-ttl-seconds}") long tokenTtlSeconds,
            @Value("${auth.jwt-secret}") String jwtSecret) {
        this.redisTemplate = redisTemplate;
        this.tokenTtlSeconds = tokenTtlSeconds;
        this.jwtSecret = jwtSecret;
    }

    /**
     * 创建 JWT accessToken。
     *
     * @param userId 用户 ID
     * @param roleCodes 逗号分隔的角色编码
     * @return accessToken
     */
    public String createAccessToken(Long userId, String roleCodes) {
        return JwtTokenCodec.createAccessToken(userId, roleCodes, jwtSecret, tokenTtlSeconds);
    }

    public String createAccessToken(Long userId, String roleCodes, String apiPermissions,
                                    String dataScope, Long divisionId, Long officeId, String customUserIds) {
        return JwtTokenCodec.createAccessToken(userId, roleCodes, apiPermissions, dataScope,
                divisionId, officeId, customUserIds, jwtSecret, tokenTtlSeconds);
    }

    /**
     * 创建 JWT refreshToken 并写入 Redis。
     *
     * @param userId 用户 ID
     * @return refreshToken
     */
    public String createRefreshToken(Long userId) {
        String token = JwtTokenCodec.createRefreshToken(userId, jwtSecret, Duration.ofDays(REFRESH_TOKEN_TTL_DAYS).toSeconds());
        redisTemplate.opsForValue().set(refreshKey(token), String.valueOf(userId), Duration.ofDays(REFRESH_TOKEN_TTL_DAYS));
        return token;
    }

    /**
     * 从 Authorization 请求头解析当前用户 ID。
     *
     * @param authorizationHeader Authorization 请求头
     * @return 当前用户 ID
     * @throws BusinessException token 缺失或无效
     */
    public Long resolveAccessToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new BusinessException(401, "missing access token");
        }
        String token = authorizationHeader.substring("Bearer ".length());
        return JwtTokenCodec.parseAccessToken(token, jwtSecret).userId();
    }

    /**
     * 解析 refreshToken 对应的用户 ID。
     *
     * @param refreshToken refreshToken 字符串
     * @return 用户 ID
     * @throws BusinessException refreshToken 无效
     */
    public Long resolveRefreshToken(String refreshToken) {
        JwtTokenCodec.TokenClaims claims = JwtTokenCodec.parseRefreshToken(refreshToken, jwtSecret);
        String userId = redisTemplate.opsForValue().get(refreshKey(refreshToken));
        if (userId == null) {
            throw new BusinessException(401, "invalid refresh token");
        }
        if (!claims.userId().equals(Long.valueOf(userId))) {
            throw new BusinessException(401, "invalid refresh token");
        }
        return Long.valueOf(userId);
    }

    /**
     * 注销 accessToken。
     *
     * @param authorizationHeader Authorization 请求头
     */
    public void revokeAccessToken(String authorizationHeader) {
        // JWT accessToken 为自包含令牌；退出登录不再删除 Redis access key。
    }

    /**
     * 获取 accessToken 有效期。
     *
     * @return accessToken 有效期，单位秒
     */
    public long tokenTtlSeconds() {
        return tokenTtlSeconds;
    }

    private String refreshKey(String token) {
        return "auth:refresh:" + token;
    }
}
