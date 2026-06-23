package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * AI计划结果比对响应。
 *
 * @param matchRate 匹配率
 * @param matchedItems 已匹配项
 * @param unmatchedItems 未匹配项
 * @param extraResults 计划外结果
 * @param missingResults 未完成计划
 * @param riskLevel 风险等级
 * @param comment 说明
 */
@Schema(description = "AI计划结果比对响应")
public record AiPlanResultCompareResponse(
        @Schema(description = "匹配率", example = "86")
        Integer matchRate,
        @Schema(description = "已匹配项", example = "[\"终端拜访\"]")
        List<String> matchedItems,
        @Schema(description = "未匹配项", example = "[\"陈列检查数量不足\"]")
        List<String> unmatchedItems,
        @Schema(description = "计划外结果", example = "[\"临时拜访经销商\"]")
        List<String> extraResults,
        @Schema(description = "未完成计划", example = "[\"剩余2家终端未拜访\"]")
        List<String> missingResults,
        @Schema(description = "风险等级：GREEN、YELLOW、ORANGE、RED", example = "YELLOW")
        String riskLevel,
        @Schema(description = "说明", example = "计划整体完成较好，但终端开发数量未达成")
        String comment
) {
}
