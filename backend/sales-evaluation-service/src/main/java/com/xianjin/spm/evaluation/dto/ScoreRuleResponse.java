package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 评分规则响应。
 *
 * @param id 规则 ID
 * @param ruleCode 规则编码
 * @param ruleName 规则名称
 * @param ruleType 规则类型：1 计划，2 结果，3 目标，4 项目，5 综合
 * @param weight 权重
 * @param formula 计算公式
 * @param ruleStatus 规则状态：0 禁用，1 启用
 * @param effectiveStart 生效开始日期
 * @param effectiveEnd 生效结束日期
 */
@Schema(description = "评分规则响应")
public record ScoreRuleResponse(
        @Schema(description = "规则 ID", example = "1") Long id,
        @Schema(description = "规则编码", example = "PLAN_COMPLETENESS") String ruleCode,
        @Schema(description = "规则名称", example = "计划完整性") String ruleName,
        @Schema(description = "规则类型：1 计划，2 结果，3 目标，4 项目，5 综合", example = "1") Integer ruleType,
        @Schema(description = "权重", example = "0.2000") BigDecimal weight,
        @Schema(description = "计算公式", example = "planScore*0.2") String formula,
        @Schema(description = "规则状态：0 禁用，1 启用", example = "1") Integer ruleStatus,
        @Schema(description = "生效开始日期", example = "2026-01-01") LocalDate effectiveStart,
        @Schema(description = "生效结束日期", example = "2026-12-31") LocalDate effectiveEnd
) {}
