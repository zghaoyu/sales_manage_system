package com.xianjin.spm.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 飞书事件回调占位请求。
 *
 * @param eventId 飞书事件 ID
 * @param eventType 飞书事件类型
 * @param bizType 业务类型
 * @param payload 原始事件内容，mock 阶段作为字符串透传
 */
@Schema(description = "飞书事件回调占位请求")
public record FeishuCallbackRequest(
        @Schema(description = "飞书事件 ID", example = "evt_mock_001")
        String eventId,

        @Schema(description = "飞书事件类型", example = "approval_instance")
        String eventType,

        @Schema(description = "业务类型", example = "TARGET_ADJUST")
        String bizType,

        @Schema(description = "原始回调内容 JSON 字符串", example = "{\"uuid\":\"mock\"}")
        String payload) {
}
