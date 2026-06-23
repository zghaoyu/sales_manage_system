package com.xianjin.spm.process.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "周报响应")
public record WeeklyReportResponse(
        @Schema(description = "周报ID") Long id,
        @Schema(description = "周报编号") String reportNo,
        @Schema(description = "周期编码") String periodCode,
        @Schema(description = "填报人用户ID") Long userId,
        @Schema(description = "周开始日期") LocalDate weekStartDate,
        @Schema(description = "周结束日期") LocalDate weekEndDate,
        @Schema(description = "目标达成总结") String targetSummary,
        @Schema(description = "本周工作总结") String workSummary,
        @Schema(description = "本周成果总结") String achievementSummary,
        @Schema(description = "问题与困难") String problemSummary,
        @Schema(description = "下周计划") String nextWeekPlan,
        @Schema(description = "提交时间") LocalDateTime submitTime,
        @Schema(description = "周报状态") String reportStatus,
        @Schema(description = "经理点评") String managerComment,
        @Schema(description = "点评人用户ID") Long managerUserId,
        @Schema(description = "点评时间") LocalDateTime managerCommentTime
) {}
