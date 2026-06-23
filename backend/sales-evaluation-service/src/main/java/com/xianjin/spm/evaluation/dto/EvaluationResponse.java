package com.xianjin.spm.evaluation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

/**
 * 每日评价响应。
 *
 * @param id 评价 ID
 * @param planId 工作计划 ID
 * @param resultId 工作结果 ID
 * @param evaluatedUserId 被评价人用户 ID
 * @param evaluatorUserId 评价人用户 ID
 * @param evaluationDate 评价日期
 * @param advantage 优点
 * @param problem 问题
 * @param suggestion 改进建议
 * @param tomorrowRequirement 明日要求
 * @param evaluationContent 评价内容
 * @param aiGenerated 是否 AI 生成：0 否，1 是
 * @param evaluationStatus 评价状态：0 无效，1 有效
 */
@Schema(description = "每日评价响应")
public record EvaluationResponse(
        @Schema(description = "评价 ID", example = "1") Long id,
        @Schema(description = "工作计划 ID", example = "1001") Long planId,
        @Schema(description = "工作结果 ID", example = "2001") Long resultId,
        @Schema(description = "被评价人用户 ID", example = "6") Long evaluatedUserId,
        @Schema(description = "评价人用户 ID", example = "5") Long evaluatorUserId,
        @Schema(description = "评价日期", example = "2026-06-18") LocalDate evaluationDate,
        @Schema(description = "优点", example = "计划清晰可量化") String advantage,
        @Schema(description = "问题", example = "终端拜访数量不足") String problem,
        @Schema(description = "改进建议", example = "补充未完成终端原因") String suggestion,
        @Schema(description = "明日要求", example = "完成剩余2家终端") String tomorrowRequirement,
        @Schema(description = "评价内容", example = "整体执行到位") String evaluationContent,
        @Schema(description = "是否 AI 生成：0 否，1 是", example = "0") Integer aiGenerated,
        @Schema(description = "评价状态：0 无效，1 有效", example = "1") Integer evaluationStatus
) {}
