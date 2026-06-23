package com.xianjin.spm.message.feishu;

import com.xianjin.spm.message.config.FeishuProperties;
import java.time.Duration;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(prefix = "feishu", name = "mode", havingValue = "real")
public class RealFeishuMessageAdapter implements FeishuMessageAdapter {
    private static final String TENANT_TOKEN_CACHE_KEY = "message:feishu:tenant_access_token";

    private final FeishuProperties properties;
    private final StringRedisTemplate redisTemplate;
    private final RestClient restClient;

    public RealFeishuMessageAdapter(FeishuProperties properties, StringRedisTemplate redisTemplate) {
        this.properties = properties;
        this.redisTemplate = redisTemplate;
        this.restClient = RestClient.builder().baseUrl(properties.normalizedEndpoint()).build();
    }

    @Override
    public FeishuCardSendResult sendCard(FeishuCardSendCommand command) {
        try {
            Map<?, ?> response = restClient.post()
                    .uri("/open-apis/im/v1/messages?receive_id_type=user_id")
                    .header("Authorization", "Bearer " + tenantAccessToken())
                    .body(Map.of(
                            "receive_id", String.valueOf(command.receiverUserId()),
                            "msg_type", "interactive",
                            "content", command.cardJson() == null || command.cardJson().isBlank()
                                    ? command.content() : command.cardJson()))
                    .retrieve()
                    .body(Map.class);
            Object data = response == null ? null : response.get("data");
            Map<?, ?> payload = data instanceof Map<?, ?> map ? map : response;
            String messageId = payload == null || payload.get("message_id") == null
                    ? null : payload.get("message_id").toString();
            return new FeishuCardSendResult(true, false, messageId, null);
        } catch (RuntimeException ex) {
            return new FeishuCardSendResult(false, false, null, ex.getMessage());
        }
    }

    private String tenantAccessToken() {
        String cached = redisTemplate.opsForValue().get(TENANT_TOKEN_CACHE_KEY);
        if (cached != null && !cached.isBlank()) {
            return cached;
        }
        Map<?, ?> response = restClient.post()
                .uri("/open-apis/auth/v3/tenant_access_token/internal")
                .body(Map.of("app_id", safe(properties.appId()), "app_secret", safe(properties.appSecret())))
                .retrieve()
                .body(Map.class);
        String token = response == null || response.get("tenant_access_token") == null
                ? "" : response.get("tenant_access_token").toString();
        redisTemplate.opsForValue().set(TENANT_TOKEN_CACHE_KEY, token,
                Duration.ofSeconds(properties.normalizedTenantTokenCacheSeconds()));
        return token;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
