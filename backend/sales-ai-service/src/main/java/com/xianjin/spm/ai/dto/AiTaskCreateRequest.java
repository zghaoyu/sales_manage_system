package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * AI任务创建请求。
 *
 * @param taskType 任务类型
 * @param agentCode Agent编码
 * @param bizType 业务类型
 * @param bizId 业务ID
 * @param requestJson 请求上下文JSON
 */
@Schema(description = "AI任务创建请求")
public record AiTaskCreateRequest(
        @Schema(description = "任务类型", example = "BUSINESS_ANALYSIS")
        @NotBlank(message = "taskType不能为空")
        String taskType,
        @Schema(description = "Agent编码", example = "BUSINESS_ANALYSIS_AGENT")
        @NotBlank(message = "agentCode不能为空")
        String agentCode,
        @Schema(description = "业务类型", example = "DASHBOARD")
        String bizType,
        @Schema(description = "业务ID", example = "1001")
        Long bizId,
        @Schema(description = "请求上下文JSON", example = "{\"periodCode\":\"2026-06\"}")
        String requestJson
) {
}
