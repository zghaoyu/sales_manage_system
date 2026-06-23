package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 保存飞书应用配置请求。
 *
 * @param appId 飞书应用 AppID
 * @param appSecret 飞书应用密钥，后续应加密保存
 * @param tenantKey 租户 Key
 * @param redirectUri 登录回调地址
 */
@Schema(description = "保存飞书应用配置请求")
public record FeishuConfigSaveRequest(
        @Schema(description = "飞书应用 AppID", example = "cli_a123456789")
        @NotBlank(message = "appId不能为空")
        String appId,

        @Schema(description = "飞书应用 AppSecret", example = "secret_xxx")
        @NotBlank(message = "appSecret不能为空")
        String appSecret,

        @Schema(description = "飞书租户 Key", example = "tenant_xianjin")
        String tenantKey,

        @Schema(description = "飞书登录重定向地址", example = "https://spm.example.com/auth/feishu/callback")
        String redirectUri) {
}
