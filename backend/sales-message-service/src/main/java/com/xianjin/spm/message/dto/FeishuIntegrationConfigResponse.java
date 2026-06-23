package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书应用配置展示响应。
 *
 * @param appId 飞书应用 AppID
 * @param tenantKey 租户 Key
 * @param callbackBaseUrl 回调基础地址
 * @param mockEnabled 是否 mock 模式
 * @param configStatus 配置状态
 */
@Schema(description = "飞书应用配置响应")
public record FeishuIntegrationConfigResponse(
        @Schema(description = "飞书应用 AppID", example = "cli_a123456789")
        String appId,

        @Schema(description = "飞书租户 Key", example = "tenant_xianjin")
        String tenantKey,

        @Schema(description = "飞书回调基础地址", example = "https://spm.example.com/api/v1/feishu")
        String callbackBaseUrl,

        @Schema(description = "是否 mock 模式", example = "true")
        boolean mockEnabled,

        @Schema(description = "配置状态：MOCK、ENABLED、DISABLED", example = "MOCK")
        String configStatus) {
}
