package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

/**
 * AI mock分析响应。
 *
 * @param taskType AI任务类型
 * @param agentCode 使用的Agent编码
 * @param modelName 模型名称
 * @param mock 是否mock结果
 * @param score 综合评分
 * @param conclusion 分析结论
 * @param problems 发现问题
 * @param suggestions 改进建议
 */
@Schema(description = "AI mock分析响应")
public record AiMockAnalysisResponse(
        @Schema(description = "AI任务类型", example = "PLAN_COMPARE")
        String taskType,
        @Schema(description = "使用的Agent编码", example = "PLAN_RESULT_COMPARE_AGENT")
        String agentCode,
        @Schema(description = "模型名称", example = "MOCK_MODEL")
        String modelName,
        @Schema(description = "是否mock结果", example = "true")
        boolean mock,
        @Schema(description = "综合评分", example = "86.00")
        BigDecimal score,
        @Schema(description = "分析结论", example = "计划与结果整体匹配，存在部分数量差距")
        String conclusion,
        @Schema(description = "发现问题", example = "[\"终端拜访数量低于计划\"]")
        List<String> problems,
        @Schema(description = "改进建议", example = "[\"补充未完成终端原因\"]")
        List<String> suggestions
) {
}
