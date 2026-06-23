package com.xianjin.spm.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "飞书通讯录同步配置状态")
public record FeishuConfigStatusResponse(
        @Schema(description = "同步模式", example = "real")
        String mode,
        @Schema(description = "飞书开放平台地址", example = "https://open.feishu.cn")
        String endpoint,
        @Schema(description = "是否已配置 App ID", example = "true")
        boolean appIdConfigured,
        @Schema(description = "是否已配置 App Secret", example = "true")
        boolean appSecretConfigured
) {
}
