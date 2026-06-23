package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * AI每日评价生成请求。
 *
 * @param userId 被评价用户ID
 * @param workDate 工作日期，格式yyyy-MM-dd
 * @param planId 计划ID
 * @param resultId 结果ID
 */
@Schema(description = "AI每日评价生成请求")
public record EvaluationGenerateRequest(
        @Schema(description = "被评价用户ID", example = "6")
        @NotNull(message = "userId不能为空")
        Long userId,
        @Schema(description = "工作日期，格式yyyy-MM-dd", example = "2026-06-17")
        String workDate,
        @Schema(description = "计划ID", example = "1001")
        Long planId,
        @Schema(description = "结果ID", example = "2001")
        Long resultId
) {
}
