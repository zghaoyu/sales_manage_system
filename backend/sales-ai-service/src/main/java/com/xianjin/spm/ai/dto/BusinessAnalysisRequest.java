package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * AI经营分析请求。
 *
 * @param analysisType 分析类型
 * @param periodCode 周期编码
 * @param scopeType 范围类型
 * @param scopeId 范围ID
 */
@Schema(description = "AI经营分析请求")
public record BusinessAnalysisRequest(
        @Schema(description = "分析类型", example = "CHAIRMAN_BRIEFING")
        @NotBlank(message = "analysisType不能为空")
        String analysisType,
        @Schema(description = "周期编码", example = "2026-06")
        @NotBlank(message = "periodCode不能为空")
        String periodCode,
        @Schema(description = "范围类型：SELF、OFFICE、DIVISION、ALL", example = "ALL")
        @NotBlank(message = "scopeType不能为空")
        String scopeType,
        @Schema(description = "范围ID，ALL时可为0", example = "0")
        Long scopeId
) {
}
