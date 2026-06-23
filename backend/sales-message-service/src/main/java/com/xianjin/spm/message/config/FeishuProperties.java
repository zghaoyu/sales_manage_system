package com.xianjin.spm.message.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 飞书开放平台本地配置。
 *
 * <p>WHY: 当前阶段只做服务骨架和 mock 占位，真实 appSecret、验签密钥、encryptKey
 * 后续应接入配置中心或密钥管理，避免写入代码仓库。</p>
 *
 * @param appId 飞书应用 AppID
 * @param tenantKey 飞书租户 Key
 * @param callbackBaseUrl 飞书回调基础地址
 * @param mockEnabled 是否启用 mock 模式
 */
@ConfigurationProperties(prefix = "feishu")
public record FeishuProperties(
        String mode,
        String appId,
        String appSecret,
        String endpoint,
        String tenantKey,
        String callbackBaseUrl,
        boolean mockEnabled,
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
}
