package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 保存飞书机器人配置请求。
 *
 * @param botName 机器人名称
 * @param webhookUrl 机器人 webhook 地址
 * @param enabled 是否启用
 */
@Schema(description = "保存飞书机器人配置请求")
public record FeishuBotConfigSaveRequest(
        @Schema(description = "机器人名称", example = "销售AI秘书")
        @NotBlank(message = "botName不能为空")
        String botName,

        @Schema(description = "机器人 webhook 地址", example = "https://open.feishu.cn/open-apis/bot/v2/hook/xxx")
        String webhookUrl,

        @Schema(description = "是否启用", example = "true")
        boolean enabled) {
}
