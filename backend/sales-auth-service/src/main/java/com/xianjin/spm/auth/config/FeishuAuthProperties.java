package com.xianjin.spm.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.feishu")
public record FeishuAuthProperties(
        String mode,
        String appId,
        String appSecret,
        String endpoint,
        String verificationToken,
        String encryptKey,
        long tenantTokenCacheSeconds) {

    public boolean mockMode() {
        return mode == null || mode.isBlank() || "mock".equalsIgnoreCase(mode);
    }

    public String normalizedEndpoint() {
        if (endpoint == null || endpoint.isBlank()) {
            return "https://open.feishu.cn";
        }
        return endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
    }

    public long normalizedTenantTokenCacheSeconds() {
        return tenantTokenCacheSeconds <= 0 ? 6600 : tenantTokenCacheSeconds;
    }

    public boolean verificationTokenConfigured() {
        return verificationToken != null && !verificationToken.isBlank();
    }

    public boolean encryptKeyConfigured() {
        return encryptKey != null && !encryptKey.isBlank();
    }
}
