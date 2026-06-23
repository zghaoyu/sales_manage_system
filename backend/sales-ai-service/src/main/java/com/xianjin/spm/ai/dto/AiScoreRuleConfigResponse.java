package com.xianjin.spm.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * AI评分规则配置响应。
 *
 * @param id 评分规则ID
 * @param ruleCode 规则编码
 * @param ruleName 规则名称
 * @param sceneType 场景类型
 * @param dimensionCode 评分维度编码
 * @param dimensionName 评分维度名称
 * @param weight 权重
 * @param scoreStandard 评分标准
 * @param deductRule 扣分规则
 * @param ruleStatus 状态：0禁用，1启用
 */
@Schema(description = "AI评分规则配置响应")
public record AiScoreRuleConfigResponse(
        @Schema(description = "评分规则ID", example = "1")
        Long id,
        @Schema(description = "规则编码", example = "DAILY_PLAN_COMPLETENESS")
        String ruleCode,
        @Schema(description = "规则名称", example = "日报计划完整性评分")
        String ruleName,
        @Schema(description = "场景类型", example = "DAILY_REPORT")
        String sceneType,
        @Schema(description = "评分维度编码", example = "PLAN_COMPLETENESS")
        String dimensionCode,
        @Schema(description = "评分维度名称", example = "计划完整性")
        String dimensionName,
        @Schema(description = "权重", example = "20.0000")
        BigDecimal weight,
        @Schema(description = "评分标准", example = "计划清晰、可量化、关联目标")
        String scoreStandard,
        @Schema(description = "扣分规则", example = "描述空泛扣5分")
        String deductRule,
        @Schema(description = "状态：0禁用，1启用", example = "1")
        Integer ruleStatus
) {
}
