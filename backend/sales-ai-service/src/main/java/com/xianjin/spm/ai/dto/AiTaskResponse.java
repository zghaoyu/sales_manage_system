package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * AI任务响应。
 *
 * @param id 任务ID
 * @param taskNo 任务编号
 * @param taskType 任务类型
 * @param agentCode Agent编码
 * @param bizType 业务类型
 * @param bizId 业务ID
 * @param requestJson 请求上下文JSON
 * @param resultJson 结果JSON
 * @param taskStatus 任务状态
 * @param errorMessage 错误信息
 * @param createTime 创建时间
 */
@Schema(description = "AI任务响应")
public record AiTaskResponse(
        @Schema(description = "任务ID", example = "1")
        Long id,
        @Schema(description = "任务编号", example = "AIT20260619155713001")
        String taskNo,
        @Schema(description = "任务类型", example = "BUSINESS_ANALYSIS")
        String taskType,
        @Schema(description = "Agent编码", example = "BUSINESS_ANALYSIS_AGENT")
        String agentCode,
        @Schema(description = "业务类型", example = "DASHBOARD")
        String bizType,
        @Schema(description = "业务ID", example = "1001")
        Long bizId,
        @Schema(description = "请求上下文JSON", example = "{\"periodCode\":\"2026-06\"}")
        String requestJson,
        @Schema(description = "结果JSON", example = "{\"mock\":true}")
        String resultJson,
        @Schema(description = "任务状态：PENDING、SUCCESS、FAILED", example = "PENDING")
        String taskStatus,
        @Schema(description = "错误信息", example = "")
        String errorMessage,
        @Schema(description = "创建时间")
        LocalDateTime createTime
) {
}
