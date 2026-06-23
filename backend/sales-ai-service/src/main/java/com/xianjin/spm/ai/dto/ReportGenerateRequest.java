package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * AI总结或复盘生成请求。
 *
 * @param periodCode 周期编码
 * @param scopeType 范围类型：SELF、OFFICE、DIVISION、ALL
 * @param scopeId 范围ID
 */
@Schema(description = "AI总结或复盘生成请求")
public record ReportGenerateRequest(
        @Schema(description = "周期编码", example = "2026-W25")
        @NotBlank(message = "periodCode不能为空")
        String periodCode,
        @Schema(description = "范围类型：SELF、OFFICE、DIVISION、ALL", example = "DIVISION")
        @NotBlank(message = "scopeType不能为空")
        String scopeType,
        @Schema(description = "范围ID，ALL时可为0", example = "1")
        Long scopeId
) {
}
