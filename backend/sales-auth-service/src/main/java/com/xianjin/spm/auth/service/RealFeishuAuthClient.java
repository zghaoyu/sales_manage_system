package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.config.FeishuAuthProperties;
import com.xianjin.spm.auth.dto.FeishuLoginRequest;
import com.xianjin.spm.common.BusinessException;
import java.time.Duration;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(prefix = "auth.feishu", name = "mode", havingValue = "real")
public class RealFeishuAuthClient implements FeishuAuthClient {
    private static final String TENANT_TOKEN_CACHE_KEY = "auth:feishu:tenant_access_token";

    private final FeishuAuthProperties properties;
    private final StringRedisTemplate redisTemplate;
    private final RestClient restClient;

    public RealFeishuAuthClient(FeishuAuthProperties properties, StringRedisTemplate redisTemplate) {
        this.properties = properties;
        this.redisTemplate = redisTemplate;
        this.restClient = RestClient.builder().baseUrl(properties.normalizedEndpoint()).build();
    }

    @Override
    public FeishuIdentity resolveIdentity(FeishuLoginRequest request) {
        requireText(request.code(), "feishu code is required");
        Map<?, ?> tokenResponse = restClient.post()
                .uri("/open-apis/authen/v1/access_token")
                .body(Map.of("grant_type", "authorization_code", "code", request.code()))
                .header("Authorization", "Bearer " + tenantAccessToken())
                .retrieve()
                .body(Map.class);
        Map<?, ?> data = responseData(tokenResponse, "feishu code exchange failed");
        String employeeNo = text(data.get("employee_no"));
        String mobile = text(data.get("mobile"));
        String userId = text(data.get("user_id"));
        String openId = text(data.get("open_id"));
        String unionId = text(data.get("union_id"));
        if (!hasText(employeeNo) && !hasText(mobile) && !hasText(userId) && !hasText(openId) && !hasText(unionId)) {
            throw new BusinessException(401, "feishu identity is empty");
        }
        return new FeishuIdentity(employeeNo, mobile, userId, openId, unionId, false, "FEISHU_OPENAPI");
    }

    private String tenantAccessToken() {
        String cached = redisTemplate.opsForValue().get(TENANT_TOKEN_CACHE_KEY);
        if (hasText(cached)) {
            return cached;
        }
        requireText(properties.appId(), "auth.feishu.app-id is required in real mode");
        requireText(properties.appSecret(), "auth.feishu.app-secret is required in real mode");
        Map<?, ?> response = restClient.post()
                .uri("/open-apis/auth/v3/tenant_access_token/internal")
                .body(Map.of("app_id", properties.appId(), "app_secret", properties.appSecret()))
                .retrieve()
                .body(Map.class);
        Map<?, ?> data = responseData(response, "feishu tenant token failed");
        String token = text(data.get("tenant_access_token"));
        requireText(token, "feishu tenant token is empty");
        redisTemplate.opsForValue().set(TENANT_TOKEN_CACHE_KEY, token,
                Duration.ofSeconds(properties.normalizedTenantTokenCacheSeconds()));
        return token;
    }

    private Map<?, ?> responseData(Map<?, ?> response, String message) {
        if (response == null) {
            throw new BusinessException(502, message);
        }
        Object code = response.get("code");
        if (code instanceof Number number && number.intValue() != 0) {
            throw new BusinessException(502, message + ": " + text(response.get("msg")));
        }
        Object data = response.get("data");
        return data instanceof Map<?, ?> map ? map : response;
    }

    private void requireText(String value, String message) {
        if (!hasText(value)) {
            throw new BusinessException(400, message);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String text(Object value) {
        return value == null || value.toString().isBlank() ? null : value.toString().trim();
    }
}
