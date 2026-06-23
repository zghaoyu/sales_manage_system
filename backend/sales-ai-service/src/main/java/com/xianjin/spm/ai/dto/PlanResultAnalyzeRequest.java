package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * AI计划结果比对请求。
 *
 * @param planId 计划ID
 * @param resultId 结果ID
 * @param planText 计划文本
 * @param resultText 结果文本
 */
@Schema(description = "AI计划结果比对请求")
public record PlanResultAnalyzeRequest(
        @Schema(description = "计划ID", example = "1001")
        @NotNull(message = "planId不能为空")
        Long planId,
        @Schema(description = "结果ID", example = "2001")
        @NotNull(message = "resultId不能为空")
        Long resultId,
        @Schema(description = "计划文本", example = "拜访10家终端客户，完成龙涎陈列检查")
        @NotBlank(message = "planText不能为空")
        String planText,
        @Schema(description = "结果文本", example = "实际拜访8家终端客户，完成6家陈列检查")
        @NotBlank(message = "resultText不能为空")
        String resultText
) {
}
