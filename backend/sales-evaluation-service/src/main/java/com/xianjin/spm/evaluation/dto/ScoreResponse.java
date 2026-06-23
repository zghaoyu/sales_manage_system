package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * 周/月评分摘要响应。
 *
 * @param id 评分 ID
 * @param scorePeriod 评分周期：1 周，2 月
 * @param periodCode 周期编码
 * @param userId 被评分人用户 ID
 * @param planScore 计划得分
 * @param resultScore 结果得分
 * @param targetScore 目标得分
 * @param projectScore 重点项目得分
 * @param totalScore 系统计算总分
 * @param finalScore 最终得分
 * @param scoreStatus 评分状态：0 草稿，1 已提交，2 已确认
 */
@Schema(description = "周/月评分响应")
public record ScoreResponse(
        @Schema(description = "评分 ID", example = "1") Long id,
        @Schema(description = "评分周期：1 周，2 月", example = "1") Integer scorePeriod,
        @Schema(description = "周期编码", example = "2026-W25") String periodCode,
        @Schema(description = "被评分人用户 ID", example = "6") Long userId,
        @Schema(description = "计划得分", example = "88.00") BigDecimal planScore,
        @Schema(description = "结果得分", example = "82.00") BigDecimal resultScore,
        @Schema(description = "目标得分", example = "90.00") BigDecimal targetScore,
        @Schema(description = "重点项目得分", example = "85.00") BigDecimal projectScore,
        @Schema(description = "系统计算总分", example = "86.25") BigDecimal totalScore,
        @Schema(description = "最终得分", example = "86.00") BigDecimal finalScore,
        @Schema(description = "评分状态：0 草稿，1 已提交，2 已确认", example = "1") Integer scoreStatus
) {}
