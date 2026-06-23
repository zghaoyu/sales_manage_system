package com.xianjin.spm.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.sfa")
public record SfaAuthProperties(
        String mode,
        String endpoint,
        String appKey,
        String appSecret) {

    public boolean mockMode() {
        return mode == null || mode.isBlank() || "mock".equalsIgnoreCase(mode);
    }

    public String normalizedEndpoint() {
        if (endpoint == null || endpoint.isBlank()) {
            return "";
        }
        return endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
    }
}
