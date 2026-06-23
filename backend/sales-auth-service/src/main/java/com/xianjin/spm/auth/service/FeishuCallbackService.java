package com.xianjin.spm.auth.service;

import com.xianjin.spm.auth.config.FeishuAuthProperties;
import com.xianjin.spm.common.BusinessException;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FeishuCallbackService {
    private final FeishuAuthProperties properties;

    public FeishuCallbackService(FeishuAuthProperties properties) {
        this.properties = properties;
    }

    public Map<String, Object> handleCallback(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            throw new BusinessException(400, "empty feishu callback payload");
        }
        if (payload.containsKey("encrypt")) {
            if (!properties.encryptKeyConfigured()) {
                throw new BusinessException(400, "AUTH_FEISHU_ENCRYPT_KEY is required for encrypted feishu callback");
            }
            throw new BusinessException(501, "encrypted feishu callback decrypt is pending real credential integration");
        }
        verifyToken(text(payload.get("token")));
        String challenge = text(payload.get("challenge"));
        if (challenge != null) {
            return Map.of("challenge", challenge);
        }
        return Map.of("success", true);
    }

    private void verifyToken(String token) {
        if (!properties.verificationTokenConfigured()) {
            throw new BusinessException(400, "AUTH_FEISHU_VERIFICATION_TOKEN is required");
        }
        if (!properties.verificationToken().trim().equals(token)) {
            throw new BusinessException(401, "invalid feishu verification token");
        }
    }

    private String text(Object value) {
        return value == null || value.toString().isBlank() ? null : value.toString().trim();
    }
}
