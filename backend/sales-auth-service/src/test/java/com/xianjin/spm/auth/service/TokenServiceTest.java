package com.xianjin.spm.auth.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.JwtTokenCodec;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TokenService 单元测试，锁定 JWT 签发和解析契约。
 */
class TokenServiceTest {
    private static final String SECRET = "test-jwt-secret";

    private final InMemoryStringRedisTemplate redisTemplate = new InMemoryStringRedisTemplate();
    private final TokenService tokenService = new TokenService(redisTemplate, 7200, SECRET);

    @Test
    void createAccessTokenShouldReturnJwtWithUserContext() {
        String token = tokenService.createAccessToken(6L, "ROLE_SALES,ROLE_MANAGER",
                "api:process:work-plan-my-list", "OFFICE", 10L, 100L, "");

        assertThat(token.split("\\.")).hasSize(3);
        JwtTokenCodec.TokenClaims claims = JwtTokenCodec.parseAccessToken(token, SECRET);
        assertThat(claims.userId()).isEqualTo(6L);
        assertThat(claims.roleCodes()).isEqualTo("ROLE_SALES,ROLE_MANAGER");
        assertThat(claims.apiPermissions()).isEqualTo("api:process:work-plan-my-list");
        assertThat(claims.dataScope()).isEqualTo("OFFICE");
        assertThat(claims.divisionId()).isEqualTo(10L);
        assertThat(claims.officeId()).isEqualTo(100L);
    }

    @Test
    void resolveAccessTokenShouldParseBearerJwt() {
        String token = JwtTokenCodec.createAccessToken(8L, "ROLE_OFFICE", SECRET, 7200);

        assertThat(tokenService.resolveAccessToken("Bearer " + token)).isEqualTo(8L);
    }

    @Test
    void resolveAccessTokenShouldRejectMissingBearerToken() {
        assertThatThrownBy(() -> tokenService.resolveAccessToken(null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("missing access token");
    }

    @Test
    void createRefreshTokenShouldStoreJwtInRedis() {
        String token = tokenService.createRefreshToken(6L);

        assertThat(token.split("\\.")).hasSize(3);
        assertThat(redisTemplate.values).containsEntry("auth:refresh:" + token, "6");
    }

    @Test
    void resolveRefreshTokenShouldVerifyJwtAndRedisState() {
        String token = JwtTokenCodec.createRefreshToken(6L, SECRET, Duration.ofDays(30).toSeconds());
        redisTemplate.values.put("auth:refresh:" + token, "6");

        assertThat(tokenService.resolveRefreshToken(token)).isEqualTo(6L);
    }

    private static class InMemoryStringRedisTemplate extends StringRedisTemplate {
        private final Map<String, String> values = new HashMap<>();
        private final ValueOperations<String, String> valueOperations = valueOperationsProxy(values);

        @Override
        public ValueOperations<String, String> opsForValue() {
            return valueOperations;
        }
    }

    @SuppressWarnings("unchecked")
    private static ValueOperations<String, String> valueOperationsProxy(Map<String, String> values) {
        return (ValueOperations<String, String>) Proxy.newProxyInstance(
                TokenServiceTest.class.getClassLoader(),
                new Class<?>[]{ValueOperations.class},
                (proxy, method, args) -> {
                    if ("set".equals(method.getName()) && args.length >= 2) {
                        values.put((String) args[0], (String) args[1]);
                        return null;
                    }
                    if ("get".equals(method.getName()) && args.length == 1) {
                        return values.get(args[0]);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
