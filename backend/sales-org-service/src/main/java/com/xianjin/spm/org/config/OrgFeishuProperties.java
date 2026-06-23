package com.xianjin.spm.org.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "org.feishu")
public class OrgFeishuProperties {
    private String mode;
    private String endpoint;
    private String appId;
    private String appSecret;

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String normalizedMode() {
        return hasText(mode) ? mode.trim() : "real";
    }

    public String normalizedEndpoint() {
        String value = hasText(endpoint) ? endpoint.trim() : "https://open.feishu.cn";
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    public boolean appIdConfigured() {
        return hasText(appId);
    }

    public boolean appSecretConfigured() {
        return hasText(appSecret);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
